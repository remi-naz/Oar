package dev.ridill.oar.di

import dev.ridill.oar.account.data.repository.SignedOutAuthRepository
import dev.ridill.oar.account.data.service.IosAuthorizationService
import dev.ridill.oar.account.data.service.IosCredentialStateCleaner
import dev.ridill.oar.account.data.service.IosFirebaseAuthService
import dev.ridill.oar.account.data.service.IosGoogleSignIn
import dev.ridill.oar.account.domain.repository.AuthRepository
import dev.ridill.oar.account.domain.service.AuthService
import dev.ridill.oar.account.domain.service.AuthorizationService
import dev.ridill.oar.account.domain.service.CredentialStateCleaner
import dev.ridill.oar.budgetCycles.data.cycleManager.IosCycleManager
import dev.ridill.oar.budgetCycles.domain.cycleManager.CycleManager
import dev.ridill.oar.core.data.crashlytics.IosFirebaseCrashlyticsManager
import dev.ridill.oar.core.data.crashlytics.LoggingCrashlyticsManager
import dev.ridill.oar.core.data.firebase.IosFirebase
import dev.ridill.oar.core.data.crypto.IosKeystoreCryptoManager
import dev.ridill.oar.core.data.crypto.IosArgon2CryptoManager
import dev.ridill.oar.core.data.crypto.UnsupportedLegacyCryptoManager
import dev.ridill.oar.core.data.db.DatabaseCleaner
import dev.ridill.oar.core.data.db.SqliteDatabaseCleaner
import dev.ridill.oar.core.data.db.TagTrigramBackfillSpec
import dev.ridill.oar.core.data.db.buildIosOarDatabase
import dev.ridill.oar.core.data.logging.UnsupportedLogExporter
import dev.ridill.oar.core.data.notification.LocalNotificationCenter
import dev.ridill.oar.core.data.notification.LocalNotificationScheduler
import dev.ridill.oar.core.data.notification.UserNotificationCenter
import dev.ridill.oar.core.data.preferences.PreferencesManager
import dev.ridill.oar.core.data.preferences.animPreferences.AnimPreferencesManager
import dev.ridill.oar.core.data.preferences.backupEncryption.buildIosBackupEncryptionDataStore
import dev.ridill.oar.core.data.preferences.buildIosPreferencesDataStore
import dev.ridill.oar.core.data.reminders.IosReminderCatchUp
import dev.ridill.oar.core.data.remoteConfig.DefaultRemoteConfigService
import dev.ridill.oar.core.data.remoteConfig.IosFirebaseRemoteConfigService
import dev.ridill.oar.core.data.service.IosBiometricAuthenticator
import dev.ridill.oar.core.data.service.IosCurrencyInfoProvider
import dev.ridill.oar.core.data.service.IosDateFormatter
import dev.ridill.oar.core.data.service.IosNumberFormatter
import dev.ridill.oar.core.data.service.IosUnicodeNormalizer
import dev.ridill.oar.core.data.service.NoOpReceiverService
import dev.ridill.oar.core.data.util.ConnectivityObserver
import dev.ridill.oar.core.data.util.IosConnectivityObserver
import dev.ridill.oar.core.domain.crashlytics.CrashlyticsManager
import dev.ridill.oar.core.domain.crypto.KeystoreCryptoManager
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.logging.LogExporter
import dev.ridill.oar.core.domain.remoteConfig.RemoteConfigService
import dev.ridill.oar.core.domain.service.BiometricAuthenticator
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.service.ReceiverService
import dev.ridill.oar.core.domain.service.UnicodeNormalizer
import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.moneyPiles.data.pileReminder.IosPileReminder
import dev.ridill.oar.moneyPiles.domain.pileReminder.PileReminder
import dev.ridill.oar.schedules.data.scheduleReminder.IosScheduleReminder
import dev.ridill.oar.schedules.domain.scheduleReminder.ScheduleReminder
import dev.ridill.oar.settings.data.appInit.IosAppInitWorkManager
import dev.ridill.oar.settings.data.appInit.IosForegroundWork
import dev.ridill.oar.settings.data.appLock.IosAppLockScheduler
import dev.ridill.oar.settings.data.backup.BackupFileStore
import dev.ridill.oar.settings.data.backup.BackupService
import dev.ridill.oar.settings.data.backup.IosBackupFileStore
import dev.ridill.oar.settings.data.backup.IosBackupWorkManager
import dev.ridill.oar.settings.data.backup.IosStagedRestore
import dev.ridill.oar.settings.data.backup.UnsupportedBackupRepository
import dev.ridill.oar.settings.data.remote.GDriveApi
import dev.ridill.oar.settings.data.remote.buildIosGoogleApisHttpClient
import dev.ridill.oar.settings.data.backup.UnsupportedBackupWorkManager
import dev.ridill.oar.settings.domain.appInit.AppInitWorkManager
import dev.ridill.oar.settings.domain.appLock.AppLockScheduler
import dev.ridill.oar.settings.domain.backup.BackupWorkManager
import dev.ridill.oar.settings.domain.repositoty.BackupRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okio.FileSystem
import org.koin.dsl.module

/**
 * iOS implementations of what `app` binds on Android, so the shared modules resolve on iOS. The
 * same qualifiers and scopes as Android: one database, one DataStore per file, one application
 * scope.
 */
internal val sharedIosModule = module {
    single { buildIosOarDatabase(TagTrigramBackfillSpec(get())) }

    single(OarQualifier.AppPreferences) { buildIosPreferencesDataStore(PreferencesManager.NAME) }
    single(OarQualifier.AnimPreferences) { buildIosPreferencesDataStore(AnimPreferencesManager.NAME) }
    single(OarQualifier.BackupEncryptionPreferences) {
        buildIosBackupEncryptionDataStore(keystoreCryptoManager = get())
    }

    factory<CoroutineDispatcher>(OarQualifier.DefaultDispatcher) { Dispatchers.Default }

    // Single so every injection site shares one process-wide scope. Never cancelled.
    single(OarQualifier.ApplicationScope) {
        val crashlyticsManager: CrashlyticsManager = get()
        CoroutineScope(
            SupervisorJob() + get<CoroutineDispatcher>(OarQualifier.DefaultDispatcher) +
                CoroutineExceptionHandler { _, throwable ->
                    logE(throwable) { "Uncaught exception in application scope" }
                    crashlyticsManager.recordError(throwable)
                }
        )
    }

    single {
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    }

    // Lambdas, not singleOf: the formatters' locale parameters have defaults Koin can't supply
    single<CurrencyInfoProvider> { IosCurrencyInfoProvider() }
    single<NumberFormatter> { IosNumberFormatter(get()) }
    single<DateFormatter> { IosDateFormatter() }
    factory<UnicodeNormalizer> { IosUnicodeNormalizer() }
    factory<DatabaseCleaner> { SqliteDatabaseCleaner(get()) }

    factory<ConnectivityObserver> { IosConnectivityObserver() }
    factory<KeystoreCryptoManager> { IosKeystoreCryptoManager() }
    factory<PasswordBasedCryptoManager>(OarQualifier.Argon2CryptoManager) { IosArgon2CryptoManager() }
    // Pre-1.4.1 backups only; restoring one on iOS shows "back up again from Android"
    factory<PasswordBasedCryptoManager> { UnsupportedLegacyCryptoManager() }
    factory<BiometricAuthenticator> { IosBiometricAuthenticator() }
    factory<AppLockScheduler> { IosAppLockScheduler() }

    factory<LocalNotificationCenter> { UserNotificationCenter() }
    // Single so every reminder change goes through one ordered queue
    single { LocalNotificationScheduler(get(), get(OarQualifier.ApplicationScope)) }
    factory<ScheduleReminder> { IosScheduleReminder(get()) }
    factory<PileReminder> { IosPileReminder(get(), get()) }
    factory<CycleManager> { IosCycleManager() }
    factory { IosReminderCatchUp(get(), get(), get(), get(), get(), get()) }
    single<AppInitWorkManager> {
        IosAppInitWorkManager(
            currencyRepo = get(),
            cycleRepo = get(),
            catchUp = get(),
            applicationScope = get(OarQualifier.ApplicationScope)
        )
    }
    factory { IosForegroundWork(get(), get(), getOrNull()) }

    // Not built for iOS yet: see each class
    factory<LogExporter> { UnsupportedLogExporter() }
    factory<ReceiverService> { NoOpReceiverService() }
}

/**
 * Crashlytics and Remote Config through [firebase] when the host app gives it, and the local
 * stand-ins otherwise, such as in a build without `GoogleService-Info.plist`.
 */
internal fun firebaseIosModule(firebase: IosFirebase?) = module {
    if (firebase == null) {
        factory<CrashlyticsManager> { LoggingCrashlyticsManager() }
        factory<RemoteConfigService> { DefaultRemoteConfigService() }
    } else {
        single { firebase }
        factory<CrashlyticsManager> { IosFirebaseCrashlyticsManager(get()) }
        factory<RemoteConfigService> { IosFirebaseRemoteConfigService(get()) }
    }
}

/**
 * Google sign-in through Firebase Auth when the host app gives both [firebase] and [googleSignIn]:
 * the services sharedDataModule's AuthRepositoryImpl needs. Otherwise [SignedOutAuthRepository]
 * overrides it, so the app stays signed out and hides its account rows.
 */
internal fun authIosModule(firebase: IosFirebase?, googleSignIn: IosGoogleSignIn?) = module {
    if (firebase == null || googleSignIn == null) {
        factory<AuthRepository> { SignedOutAuthRepository() }
    } else {
        single { googleSignIn }
        factory<AuthService> { IosFirebaseAuthService(firebase, get()) }
        factory<AuthorizationService> { IosAuthorizationService(get()) }
        factory<CredentialStateCleaner> { IosCredentialStateCleaner(get()) }
    }
}

/**
 * Drive backup when Google sign-in is available: the services sharedDataModule's
 * BackupRepositoryImpl needs, and the backup runs on the application scope. Otherwise the
 * stand-ins override it: no backup can be found and no work runs.
 */
internal fun backupIosModule(signInAvailable: Boolean) = module {
    if (!signInAvailable) {
        factory<BackupRepository> { UnsupportedBackupRepository() }
        factory<BackupWorkManager> { UnsupportedBackupWorkManager() }
    } else {
        factory<BackupFileStore> { get<IosBackupFileStore>() }
        single { IosBackupFileStore(FileSystem.SYSTEM) }
        factory {
            val fileStore = get<IosBackupFileStore>()
            IosStagedRestore(FileSystem.SYSTEM, fileStore.databasePath, fileStore.restoreDirectory)
        }
        factory {
            BackupService(
                fileStore = get(),
                fileSystem = FileSystem.SYSTEM,
                database = get(),
                argon2CryptoManager = get(OarQualifier.Argon2CryptoManager),
                legacyCryptoManager = get(),
                fileFormat = get()
            )
        }
        single(OarQualifier.GoogleApis) {
            buildIosGoogleApisHttpClient(authorizationService = get(), json = get())
        }
        factory { GDriveApi(get(OarQualifier.GoogleApis), FileSystem.SYSTEM) }
        // Single: the run states live in it, as WorkManager keeps them on Android
        single {
            IosBackupWorkManager(
                backupRepository = lazy { get<BackupRepository>() },
                stagedRestore = get(),
                preferencesManager = get(),
                configDao = get(),
                json = get(),
                applicationScope = get(OarQualifier.ApplicationScope)
            )
        }
        factory<BackupWorkManager> { get<IosBackupWorkManager>() }
    }
}

/** Every Koin module on iOS, for [initOarKoin] and the graph test. */
internal fun oarIosModules(firebase: IosFirebase?, googleSignIn: IosGoogleSignIn?) = listOf(
    sharedModule,
    sharedDataModule,
    sharedViewModelModule,
    sharedIosModule,
    firebaseIosModule(firebase),
    authIosModule(firebase, googleSignIn),
    backupIosModule(signInAvailable = firebase != null && googleSignIn != null),
)
