package dev.ridill.oar.di

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.navigation3.runtime.NavKey
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import dev.ridill.oar.account.domain.model.AuthState
import dev.ridill.oar.account.domain.model.UserAccount
import dev.ridill.oar.account.domain.service.AuthService
import dev.ridill.oar.budgetCycles.presentation.cycleSelection.CycleSelectionViewModel
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.crashlytics.CrashlyticsManager
import dev.ridill.oar.core.domain.crypto.EncryptionResult
import dev.ridill.oar.core.domain.crypto.HashSalt
import dev.ridill.oar.core.domain.crypto.KeystoreCryptoManager
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.crypto.SaltedHash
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
import dev.ridill.oar.fakes.FakeRemoteConfigService
import dev.ridill.oar.folders.presentation.addEditFolder.AddEditFolderViewModel
import dev.ridill.oar.folders.presentation.folderDetails.FolderDetailsViewModel
import dev.ridill.oar.folders.presentation.folderSelection.FolderSelectionViewModel
import dev.ridill.oar.moneyPiles.presentation.addEditPile.AddEditPileViewModel
import dev.ridill.oar.moneyPiles.presentation.movePileFund.MovePileFundViewModel
import dev.ridill.oar.moneyPiles.presentation.pileDetails.PileDetailViewModel
import dev.ridill.oar.moneyPiles.presentation.sweepout.PileSweepOutViewModel
import dev.ridill.oar.schedules.presentation.addEditSchedule.AddEditScheduleViewModel
import dev.ridill.oar.tags.presentation.addEditTag.AddEditTagViewModel
import dev.ridill.oar.transactions.presentation.addEditTransaction.AddEditTransactionViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.factory.KoinWorkerFactory
import org.koin.core.Koin
import org.koin.core.annotation.KoinInternalApi
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.definition.BeanDefinition
import org.koin.core.parameter.ParametersHolder
import org.koin.core.parameter.emptyParametersHolder
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import java.io.File
import kotlin.reflect.KClass

/**
 * Replaces Hilt's compile-time graph check: every Koin definition must resolve, so a missing or
 * mistyped binding fails here instead of at runtime on a user's device.
 */
@RunWith(RobolectricTestRunner::class)
class KoinGraphTest {

    private lateinit var koin: Koin

    // Holds the ViewModels the test creates, so clearing it cancels their coroutines
    private val viewModelStore = ViewModelStore()

    @After
    fun tearDown() {
        viewModelStore.clear()
        koin.getOrNull<OarDatabase>()?.close()
        stopKoin()
    }

    @OptIn(KoinInternalApi::class)
    @Test
    fun everyDefinitionResolves() {
        koin = startTestKoin(ApplicationProvider.getApplicationContext())

        val definitions = koin.instanceRegistry.instances.values
            .map { it.beanDefinition }
            .distinct()
            // Workers need WorkerParameters, so they're built through WorkManager's path below
            .filterNot { it.primaryType.extends(ListenableWorker::class) }
        val failures = definitions.mapNotNull { definition ->
            runCatching {
                val instance = koin.get<Any>(definition.primaryType, definition.qualifier) {
                    parametersFor(definition)
                }
                if (instance is ViewModel) viewModelStore.put(definition.describe(), instance)
            }.exceptionOrNull()?.let { "${definition.describe()}: ${it.rootCause()}" }
        }

        assertWithMessage("Koin definitions that failed to resolve:\n${failures.joinToString("\n")}")
            .that(failures)
            .isEmpty()
        assertWithMessage("No definitions were checked").that(definitions.size).isGreaterThan(50)
    }

    @Test
    fun sharedModulesAreInTheGraph() {
        koin = startTestKoin(ApplicationProvider.getApplicationContext())

        assertWithMessage("oarModules must include the shared module's definitions")
            .that(oarModules)
            .containsAtLeast(sharedModule, sharedDataModule, sharedAndroidModule, sharedViewModelModule)
    }

    @OptIn(KoinInternalApi::class)
    @Test
    fun everyWorkerIsCreatedByKoinWorkerFactory() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        koin = startTestKoin(context)

        val workerClasses = koin.instanceRegistry.instances.values
            .map { it.beanDefinition.primaryType }
            .filter { it.extends(ListenableWorker::class) }
            .distinct()
            .map {
                @Suppress("UNCHECKED_CAST")
                it.java as Class<out ListenableWorker>
            }
        val failures = workerClasses.mapNotNull { workerClass ->
            runCatching {
                // Falls back to reflection if Koin returns null, which fails for these constructors
                TestListenableWorkerBuilder.from(context, workerClass)
                    .setWorkerFactory(KoinWorkerFactory())
                    .build()
            }.exceptionOrNull()?.let { "${workerClass.simpleName}: ${it.rootCause()}" }
        }

        assertWithMessage("Workers Koin failed to create:\n${failures.joinToString("\n")}")
            .that(failures)
            .isEmpty()
        assertWithMessage("No workers were checked").that(workerClasses).isNotEmpty()
    }

    /**
     * Koin only fails when a class is first requested, so a ViewModel or worker that was never
     * registered would crash its screen or job at runtime. This catches it from the source tree.
     */
    @OptIn(KoinInternalApi::class)
    @Test
    fun everyViewModelAndWorkerIsRegistered() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        koin = startTestKoin(context)
        val registered = koin.instanceRegistry.instances.values
            .map { it.beanDefinition.primaryType.simpleName }
            .toSet()

        // ViewModels live in shared since Phase 13, so both source trees are scanned
        val declared = listOf(File("src/main/java"), File("../shared/src/commonMain/kotlin"))
            .flatMap { it.walkTopDown() }
            .filter { it.extension == "kt" }
            .flatMap { file -> DECLARATION.findAll(file.readText()).map { it.groupValues[1] } }
            .toSet()

        assertWithMessage("Source scan found nothing; is the working directory the app module?")
            .that(declared).isNotEmpty()
        assertWithMessage("ViewModels or workers with no Koin definition")
            .that(declared - registered)
            .isEmpty()
    }

    private fun startTestKoin(context: Context): Koin {
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        return startKoin {
            androidContext(context)
            allowOverride(true)
            modules(oarModules + platformFakes)
        }.koin
    }

    /**
     * Parameters a definition expects from its call site: koinViewModel supplies a
     * SavedStateHandle to every ViewModel, and screens pass their route with parametersOf.
     */
    private fun parametersFor(definition: BeanDefinition<*>): ParametersHolder {
        if (!definition.primaryType.extends(ViewModel::class)) return emptyParametersHolder()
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
        MovePileFundViewModel::class to MoneyPileFundMovementRoute(
            pileId = 1L,
            movement = FundMovement.IN
        ),
        PileDetailViewModel::class to MoneyPileDetailsRoute(pileId = 1L),
        PileSweepOutViewModel::class to PileSweepOutConfirmationSheetRoute(pileId = 1L),
        AddEditScheduleViewModel::class to AddEditScheduleRoute(),
        AddEditTagViewModel::class to AddEditTagSheetRoute(),
        AddEditTransactionViewModel::class to AddEditTransactionRoute(),
    )

    /**
     * Leaf classes that need the real Android platform in their constructors: Firebase (a
     * configured FirebaseApp), the Android Keystore and the argon2 native library. None of them
     * take dependencies, so swapping them for fakes loses no wiring coverage.
     */
    private val platformFakes = module {
        factory<KeystoreCryptoManager> { UnusedKeystoreCryptoManager }
        factory<PasswordBasedCryptoManager>(OarQualifier.Argon2CryptoManager) {
            UnusedPasswordBasedCryptoManager
        }
        factory<CrashlyticsManager> {
            object : CrashlyticsManager {
                override fun recordError(t: Throwable) = Unit
            }
        }
        factory<RemoteConfigService> { FakeRemoteConfigService() }
        factory<AuthService> {
            object : AuthService {
                override fun getSignedInAccount(): UserAccount? = null
                override fun getAuthStateFlow(): Flow<AuthState> = emptyFlow()
                override suspend fun signinUserWithIdToken(idToken: String) = Unit
                override suspend fun signUserOut() = Unit
                override suspend fun deleteAccount() = Unit
            }
        }
    }
}

private object UnusedKeystoreCryptoManager : KeystoreCryptoManager {
    override fun encrypt(rawData: ByteArray, alias: String): EncryptionResult = unused()
    override fun decrypt(encryptedData: ByteArray, iv: ByteArray, alias: String): ByteArray = unused()
    override fun deleteKey(alias: String) = unused()
}

private object UnusedPasswordBasedCryptoManager : PasswordBasedCryptoManager {
    override fun encrypt(rawData: ByteArray, password: String, salt: String): EncryptionResult =
        unused()

    override fun decrypt(
        encryptedData: ByteArray,
        iv: ByteArray,
        password: String,
        salt: String
    ): ByteArray = unused()

    override fun generateSalt(): HashSalt = unused()
    override fun hash(message: String, salt: String): SaltedHash = unused()
    override fun areHashesMatch(value: String?, hash2: String?): Boolean = unused()
}

private fun unused(): Nothing = error("Not used by the graph test")

// A class extending ViewModel or a WorkManager worker type
private val DECLARATION =
    Regex("""class (\w+)\s*(?:\([^{]*?\))?\s*:\s*(?:ViewModel|CoroutineWorker|Worker|ListenableWorker)\(""")

private fun KClass<*>.extends(type: KClass<*>): Boolean = type.java.isAssignableFrom(java)

private fun BeanDefinition<*>.describe(): String =
    primaryType.simpleName + (qualifier?.let { " (${it.value})" } ?: "")

private fun Throwable.rootCause(): String {
    var t: Throwable = this
    while (t.cause != null && t.cause !== t) t = t.cause!!
    return "${t::class.simpleName}: ${t.message}"
}
