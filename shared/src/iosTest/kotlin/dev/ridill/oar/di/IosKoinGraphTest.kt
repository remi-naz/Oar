package dev.ridill.oar.di

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.navigation3.runtime.NavKey
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.ridill.oar.account.data.repository.AuthRepositoryImpl
import dev.ridill.oar.account.data.repository.SignedOutAuthRepository
import dev.ridill.oar.account.data.service.FakeIosGoogleSignIn
import dev.ridill.oar.account.data.service.IosGoogleSignIn
import dev.ridill.oar.account.domain.repository.AuthRepository
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.budgetCycles.presentation.cycleSelection.CycleSelectionViewModel
import dev.ridill.oar.core.data.crashlytics.IosFirebaseCrashlyticsManager
import dev.ridill.oar.core.data.crashlytics.LoggingCrashlyticsManager
import dev.ridill.oar.core.data.crypto.InMemoryPrivateKeyStore
import dev.ridill.oar.core.data.crypto.IosKeystoreCryptoManager
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.firebase.FakeIosFirebase
import dev.ridill.oar.core.data.firebase.IosFirebase
import dev.ridill.oar.core.data.db.TagTrigramBackfillSpec
import dev.ridill.oar.core.data.db.configureOarDatabase
import dev.ridill.oar.core.data.notification.FakeLocalNotificationCenter
import dev.ridill.oar.core.data.notification.LocalNotificationCenter
import dev.ridill.oar.core.data.preferences.PreferencesManager
import dev.ridill.oar.core.data.preferences.animPreferences.AnimPreferencesManager
import dev.ridill.oar.core.data.preferences.backupEncryption.buildIosBackupEncryptionDataStore
import dev.ridill.oar.core.data.preferences.buildIosPreferencesDataStore
import dev.ridill.oar.core.data.remoteConfig.DefaultRemoteConfigService
import dev.ridill.oar.core.data.remoteConfig.IosFirebaseRemoteConfigService
import dev.ridill.oar.core.domain.crashlytics.CrashlyticsManager
import dev.ridill.oar.core.domain.crypto.KeystoreCryptoManager
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.remoteConfig.RemoteConfigService
import dev.ridill.oar.core.ui.navigation.AddEditFolderSheetRoute
import dev.ridill.oar.core.ui.navigation.AddEditMoneyPileRoute
import dev.ridill.oar.core.ui.navigation.AddEditScheduleRoute
import dev.ridill.oar.core.ui.navigation.AddEditTagSheetRoute
import dev.ridill.oar.core.ui.navigation.AddEditTransactionRoute
import dev.ridill.oar.core.ui.navigation.CycleSelectionSheetRoute
import dev.ridill.oar.core.ui.navigation.FolderDetailsRoute
import dev.ridill.oar.core.ui.navigation.FolderSelectionSheetRoute
import dev.ridill.oar.core.ui.navigation.MoneyPileDetailsRoute
import dev.ridill.oar.core.ui.navigation.MoneyPileFundMovementRoute
import dev.ridill.oar.core.ui.navigation.PileSweepOutConfirmationSheetRoute
import dev.ridill.oar.folders.presentation.addEditFolder.AddEditFolderViewModel
import dev.ridill.oar.folders.presentation.folderDetails.FolderDetailsViewModel
import dev.ridill.oar.folders.presentation.folderSelection.FolderSelectionViewModel
import dev.ridill.oar.moneyPiles.presentation.addEditPile.AddEditPileViewModel
import dev.ridill.oar.moneyPiles.presentation.movePileFund.MovePileFundViewModel
import dev.ridill.oar.moneyPiles.presentation.pileDetails.PileDetailViewModel
import dev.ridill.oar.moneyPiles.presentation.sweepout.PileSweepOutViewModel
import dev.ridill.oar.schedules.presentation.addEditSchedule.AddEditScheduleViewModel
import dev.ridill.oar.settings.domain.appInit.AppInitWorkManager
import dev.ridill.oar.tags.presentation.addEditTag.AddEditTagViewModel
import dev.ridill.oar.transactions.presentation.addEditTransaction.AddEditTransactionViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okio.FileSystem
import okio.Path.Companion.toPath
import org.koin.core.Koin
import org.koin.core.annotation.KoinInternalApi
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.definition.BeanDefinition
import org.koin.core.parameter.ParametersHolder
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import kotlin.reflect.KClass
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * The iOS counterpart of app's KoinGraphTest: every definition in [oarIosModules] resolves, with
 * only storage swapped for in-memory and temporary copies.
 */
class IosKoinGraphTest {

    private val directory = NSTemporaryDirectory() + NSUUID().UUIDString
    private val viewModelStore = ViewModelStore()
    private lateinit var koin: Koin

    @AfterTest
    fun tearDown() {
        viewModelStore.clear()
        koin.getOrNull<OarDatabase>()?.close()
        stopKoin()
        FileSystem.SYSTEM.deleteRecursively(directory.toPath())
    }

    @OptIn(KoinInternalApi::class)
    @Test
    fun everyDefinitionResolves() {
        koin = startTestKoin()

        val definitions = koin.instanceRegistry.instances.values
            .map { it.beanDefinition }
            .distinct()
        val failures = definitions.mapNotNull { definition ->
            runCatching {
                val instance = koin.get<Any>(definition.primaryType, definition.qualifier) {
                    parametersFor(definition)
                }
                if (instance is ViewModel) viewModelStore.put(definition.describe(), instance)
            }.exceptionOrNull()?.let { "${definition.describe()}: $it" }
        }

        assertTrue(failures.isEmpty(), "Koin definitions that failed to resolve:\n${failures.joinToString("\n")}")
        assertTrue(definitions.size > 50, "Only ${definitions.size} definitions were checked")
    }

    @Test
    fun initWork_fillsCurrenciesAndStartsACycle() = runBlocking {
        koin = startTestKoin()
        val appInit = koin.get<AppInitWorkManager>()

        appInit.startAppInitWorker()
        appInit.startAlarmsAndReminderInitWorkers()

        withTimeout(10_000) {
            while (koin.get<BudgetCycleRepository>().getActiveCycle() == null) delay(50)
            while (koin.get<OarDatabase>().currencyListDao().isTableEmpty()) delay(50)
        }
    }

    @Test
    fun firebaseGiven_crashlyticsAndRemoteConfigUseIt() {
        koin = startTestKoin(firebase = FakeIosFirebase())

        assertIs<IosFirebaseCrashlyticsManager>(koin.get<CrashlyticsManager>())
        assertIs<IosFirebaseRemoteConfigService>(koin.get<RemoteConfigService>())
    }

    @Test
    fun firebaseAndGoogleSignInGiven_authUsesTheSharedRepository() {
        koin = startTestKoin(firebase = FakeIosFirebase(), googleSignIn = FakeIosGoogleSignIn())

        assertIs<AuthRepositoryImpl>(koin.get<AuthRepository>())
    }

    @Test
    fun googleSignInMissing_authStaysSignedOut() {
        koin = startTestKoin(firebase = FakeIosFirebase())

        assertIs<SignedOutAuthRepository>(koin.get<AuthRepository>())
    }

    @Test
    fun firebaseMissing_authStaysSignedOut() {
        koin = startTestKoin(googleSignIn = FakeIosGoogleSignIn())

        assertIs<SignedOutAuthRepository>(koin.get<AuthRepository>())
    }

    @OptIn(KoinInternalApi::class)
    @Test
    fun everyDefinitionResolves_withSignIn() {
        koin = startTestKoin(firebase = FakeIosFirebase(), googleSignIn = FakeIosGoogleSignIn())

        val failures = koin.instanceRegistry.instances.values.map { it.beanDefinition }.distinct()
            .mapNotNull { definition ->
                runCatching {
                    val instance = koin.get<Any>(definition.primaryType, definition.qualifier) {
                        parametersFor(definition)
                    }
                    if (instance is ViewModel) viewModelStore.put(definition.describe(), instance)
                }.exceptionOrNull()?.let { "${definition.describe()}: $it" }
            }

        assertTrue(failures.isEmpty(), "Koin definitions that failed to resolve:\n${failures.joinToString("\n")}")
    }

    @Test
    fun noFirebase_crashlyticsAndRemoteConfigUseTheLocalStandIns() {
        koin = startTestKoin()

        assertIs<LoggingCrashlyticsManager>(koin.get<CrashlyticsManager>())
        assertIs<DefaultRemoteConfigService>(koin.get<RemoteConfigService>())
    }

    private fun startTestKoin(firebase: IosFirebase? = null, googleSignIn: IosGoogleSignIn? = null): Koin = startKoin {
        allowOverride(true)
        modules(oarIosModules(firebase, googleSignIn) + storageForTests)
    }.koin

    private val storageForTests = module {
        single {
            Room.inMemoryDatabaseBuilder<OarDatabase>()
                .setDriver(BundledSQLiteDriver())
                .configureOarDatabase(TagTrigramBackfillSpec(get()))
                .build()
        }
        single(OarQualifier.AppPreferences) { buildIosPreferencesDataStore(PreferencesManager.NAME, directory) }
        single(OarQualifier.AnimPreferences) { buildIosPreferencesDataStore(AnimPreferencesManager.NAME, directory) }
        single(OarQualifier.BackupEncryptionPreferences) {
            buildIosBackupEncryptionDataStore(keystoreCryptoManager = get(), directory = directory)
        }
        // Test binaries have no Keychain or notification permission
        single<KeystoreCryptoManager> { IosKeystoreCryptoManager(InMemoryPrivateKeyStore()) }
        single<LocalNotificationCenter> { FakeLocalNotificationCenter() }
    }

    /** What koinViewModel and the screens pass: a SavedStateHandle, and the route where there is one. */
    private fun parametersFor(definition: BeanDefinition<*>): ParametersHolder {
        val route = routes[definition.primaryType]
        return if (route == null) parametersOf(SavedStateHandle())
        else parametersOf(SavedStateHandle(), route)
    }

    private val routes: Map<KClass<*>, NavKey> = mapOf(
        CycleSelectionViewModel::class to CycleSelectionSheetRoute(),
        AddEditFolderViewModel::class to AddEditFolderSheetRoute(),
        FolderDetailsViewModel::class to FolderDetailsRoute(folderId = 1L),
        FolderSelectionViewModel::class to FolderSelectionSheetRoute(),
        AddEditPileViewModel::class to AddEditMoneyPileRoute(),
        MovePileFundViewModel::class to MoneyPileFundMovementRoute(pileId = 1L, movement = FundMovement.IN),
        PileDetailViewModel::class to MoneyPileDetailsRoute(pileId = 1L),
        PileSweepOutViewModel::class to PileSweepOutConfirmationSheetRoute(pileId = 1L),
        AddEditScheduleViewModel::class to AddEditScheduleRoute(),
        AddEditTagViewModel::class to AddEditTagSheetRoute(),
        AddEditTransactionViewModel::class to AddEditTransactionRoute(),
    )
}

private fun BeanDefinition<*>.describe(): String =
    primaryType.simpleName + (qualifier?.let { " (${it.value})" } ?: "")
