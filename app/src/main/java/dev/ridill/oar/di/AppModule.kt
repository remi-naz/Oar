package dev.ridill.oar.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesFileSerializer
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import dev.ridill.oar.application.OarViewModel
import dev.ridill.oar.core.data.crypto.Argon2CryptoManager
import dev.ridill.oar.core.data.crypto.DefaultCryptoManager
import dev.ridill.oar.core.data.crypto.DefaultKeystoreCryptoManager
import dev.ridill.oar.core.data.db.FtsQueryFormatter
import dev.ridill.oar.core.data.db.MIGRATION_5_6
import dev.ridill.oar.core.data.db.MIGRATION_6_7
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.logging.LogFileManager
import dev.ridill.oar.core.data.preferences.PreferencesManager
import dev.ridill.oar.core.data.preferences.PreferencesManagerImpl
import dev.ridill.oar.core.data.preferences.animPreferences.AnimPreferencesManager
import dev.ridill.oar.core.data.preferences.animPreferences.AnimPreferencesManagerImpl
import dev.ridill.oar.core.data.preferences.backupEncryption.BACKUP_ENCRYPTION_STORE_FILE_NAME
import dev.ridill.oar.core.data.preferences.backupEncryption.BackupEncryptionPreferencesManager
import dev.ridill.oar.core.data.preferences.backupEncryption.BackupEncryptionPreferencesManagerImpl
import dev.ridill.oar.core.data.preferences.backupEncryption.LegacyBackupEncryptionPreferencesMigration
import dev.ridill.oar.core.data.preferences.backupEncryption.backupEncryptionPreferencesSerializer
import dev.ridill.oar.core.data.service.AndroidReceiverService
import dev.ridill.oar.core.data.util.AndroidConnectivityObserver
import dev.ridill.oar.core.data.util.ConnectivityObserver
import dev.ridill.oar.core.domain.crashlytics.CrashlyticsManager
import dev.ridill.oar.core.domain.crashlytics.FirebaseCrashlyticsManager
import dev.ridill.oar.core.domain.crypto.KeystoreCryptoManager
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.logging.LogRedactor
import dev.ridill.oar.core.domain.messaging.PushMessagingManager
import dev.ridill.oar.core.domain.remoteConfig.FirebaseRemoteConfigService
import dev.ridill.oar.core.domain.remoteConfig.RemoteConfigService
import dev.ridill.oar.core.domain.service.ExpEvalService
import dev.ridill.oar.core.domain.service.ReceiverService
import dev.ridill.oar.core.domain.util.EventBus
import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

private const val DB_TAG = "OarDatabase"

val appModule = module {
    single { buildOarDatabase(androidContext()) }

    single(OarQualifier.AppPreferences) {
        androidContext().buildPreferencesDataStore(PreferencesManager.NAME)
    }
    factory<PreferencesManager> { PreferencesManagerImpl(get(OarQualifier.AppPreferences)) }

    single(OarQualifier.AnimPreferences) {
        androidContext().buildPreferencesDataStore(AnimPreferencesManager.NAME)
    }
    factory<AnimPreferencesManager> { AnimPreferencesManagerImpl(get(OarQualifier.AnimPreferences)) }

    single(OarQualifier.BackupEncryptionPreferences) {
        androidContext().buildBackupEncryptionDataStore(keystoreCryptoManager = get())
    }
    factory<BackupEncryptionPreferencesManager> {
        BackupEncryptionPreferencesManagerImpl(get(OarQualifier.BackupEncryptionPreferences))
    }

    factoryOf(::ExpEvalService)

    factory<CoroutineDispatcher>(OarQualifier.DefaultDispatcher) { Dispatchers.Default }

    // Single so every injection site shares one process-wide scope. Never cancelled.
    single(OarQualifier.ApplicationScope) {
        buildApplicationScope(
            dispatcher = get(OarQualifier.DefaultDispatcher),
            crashlyticsManager = get()
        )
    }

    factory<ReceiverService> { AndroidReceiverService(androidContext()) }

    // Koin keys definitions by class, so this one definition serves every EventBus<T>.
    // Each injection gets its own bus, as with Hilt's unscoped providers.
    factory { EventBus<Any?>() }

    factory<PasswordBasedCryptoManager> { DefaultCryptoManager() }
    factory<PasswordBasedCryptoManager>(OarQualifier.Argon2CryptoManager) { Argon2CryptoManager() }
    factory<KeystoreCryptoManager> { DefaultKeystoreCryptoManager() }

    single {
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    }

    factory<RemoteConfigService> { FirebaseRemoteConfigService() }
    factory<ConnectivityObserver> { AndroidConnectivityObserver(androidContext()) }
    factory<CrashlyticsManager> { FirebaseCrashlyticsManager() }
    factoryOf(::LogRedactor)
    single {
        LogFileManager(
            context = androidContext(),
            applicationScope = get(OarQualifier.ApplicationScope)
        )
    }
    singleOf(::FtsQueryFormatter)
    factoryOf(::PushMessagingManager)

    viewModel {
        OarViewModel(
            preferencesManager = get(),
            receiverService = get(),
            appLockScheduler = get(),
            applicationScope = get(OarQualifier.ApplicationScope),
            appInitWorkManager = get(),
            remoteConfigService = get(),
            cycleRepo = get(),
            eventBus = get(),
            currencyInfo = get()
        )
    }
}

private fun buildOarDatabase(context: Context): OarDatabase = Room
    .databaseBuilder(
        context = context,
        klass = OarDatabase::class.java,
        name = OarDatabase.NAME
    )
    // Platform SQLite through the KMP driver API: same SQLite build and FTS support as before
    .setDriver(AndroidSQLiteDriver())
    .addMigrations(MIGRATION_5_6, MIGRATION_6_7)
    .fallbackToDestructiveMigration(dropAllTables = false)
    .addCallback(object : RoomDatabase.Callback() {
        // SQLiteConnection overrides: with a driver, Room never calls the SupportSQLiteDatabase ones
        override fun onOpen(connection: SQLiteConnection) {
            logI(DB_TAG) { "Database opened, version = ${connection.userVersion()}" }
        }

        override fun onDestructiveMigration(connection: SQLiteConnection) {
            logW(DB_TAG) { "Destructive migration performed, version = ${connection.userVersion()}" }
        }
    })
    .build()

private fun Context.buildBackupEncryptionDataStore(
    keystoreCryptoManager: KeystoreCryptoManager
): DataStore<Preferences> = DataStore.Builder(
    storage = FileStorage(
        serializer = backupEncryptionPreferencesSerializer(),
        produceFile = { preferencesDataStoreFile(BACKUP_ENCRYPTION_STORE_FILE_NAME) }
    ),
    context = Dispatchers.IO + SupervisorJob()
)
    .setCorruptionHandler(ReplaceFileCorruptionHandler { emptyPreferences() })
    .addMigrations(listOf(LegacyBackupEncryptionPreferencesMigration(this, keystoreCryptoManager)))
    .build()

// The handler keeps an uncaught failure in a launch from crashing the app
private fun buildApplicationScope(
    dispatcher: CoroutineDispatcher,
    crashlyticsManager: CrashlyticsManager
): CoroutineScope = CoroutineScope(
    SupervisorJob() + dispatcher + CoroutineExceptionHandler { _, throwable ->
        logE(throwable) { "Uncaught exception in application scope" }
        crashlyticsManager.recordError(throwable)
    }
)

private fun Context.buildPreferencesDataStore(
    name: String
): DataStore<Preferences> = DataStore.Builder(
    storage = FileStorage(
        serializer = PreferencesFileSerializer,
        produceFile = { this.preferencesDataStoreFile(name) }
    ),
    context = Dispatchers.IO + SupervisorJob()
).setCorruptionHandler(
    ReplaceFileCorruptionHandler { emptyPreferences() }
).build()

private fun SQLiteConnection.userVersion(): Int =
    prepare("PRAGMA user_version").use { if (it.step()) it.getInt(0) else 0 }
