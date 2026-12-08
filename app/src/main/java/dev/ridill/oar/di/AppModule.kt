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
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.ridill.oar.application.OarViewModel
import dev.ridill.oar.core.data.db.FtsQueryFormatter
import dev.ridill.oar.core.data.db.MIGRATION_5_6
import dev.ridill.oar.core.data.db.MIGRATION_6_7
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.logging.LogFileManager
import dev.ridill.oar.core.data.preferences.PreferencesManager
import dev.ridill.oar.core.data.preferences.PreferencesManagerImpl
import dev.ridill.oar.core.data.preferences.animPreferences.AnimPreferencesManager
import dev.ridill.oar.core.data.preferences.animPreferences.AnimPreferencesManagerImpl
import dev.ridill.oar.core.data.preferences.backupEncryption.LegacyBackupEncryptionPreferencesMigration
import dev.ridill.oar.core.data.preferences.backupEncryption.BACKUP_ENCRYPTION_STORE_FILE_NAME
import dev.ridill.oar.core.data.preferences.backupEncryption.BackupEncryptionPreferencesManager
import dev.ridill.oar.core.data.preferences.backupEncryption.BackupEncryptionPreferencesManagerImpl
import dev.ridill.oar.core.data.preferences.backupEncryption.backupEncryptionPreferencesSerializer
import dev.ridill.oar.core.data.crypto.Argon2CryptoManager
import dev.ridill.oar.core.data.crypto.DefaultCryptoManager
import dev.ridill.oar.core.data.crypto.DefaultKeystoreCryptoManager
import dev.ridill.oar.core.data.util.AndroidConnectivityObserver
import dev.ridill.oar.core.data.util.ConnectivityObserver
import dev.ridill.oar.core.domain.crashlytics.CrashlyticsManager
import dev.ridill.oar.core.domain.crashlytics.FirebaseCrashlyticsManager
import dev.ridill.oar.core.domain.crypto.KeystoreCryptoManager
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.logging.LogRedactor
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
import dev.ridill.oar.core.domain.messaging.PushMessagingManager
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import javax.inject.Qualifier
import javax.inject.Singleton
import org.koin.core.module.dsl.viewModel

private const val DB_TAG = "OarDatabase"

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // Stateful singletons are owned by Koin while Hilt and Koin coexist, so both graphs share one instance
    @Singleton
    @Provides
    fun provideDatabase(): OarDatabase = koin.get()

    @AppPreferences
    @Singleton
    @Provides
    fun provideAppPrefDataStoreInstance(): DataStore<Preferences> =
        koin.get(OarQualifier.AppPreferences)

    @Provides
    fun providePreferencesManager(
        @AppPreferences dataStore: DataStore<Preferences>
    ): PreferencesManager = PreferencesManagerImpl(dataStore)

    @AnimPreferences
    @Singleton
    @Provides
    fun provideAnimPrefDataStoreInstance(): DataStore<Preferences> =
        koin.get(OarQualifier.AnimPreferences)

    @Provides
    fun provideAnimPreferencesManager(
        @AnimPreferences dataStore: DataStore<Preferences>
    ): AnimPreferencesManager = AnimPreferencesManagerImpl(dataStore)

    @BackupEncryptionPreferences
    @Singleton
    @Provides
    fun provideBackupEncryptionPrefDataStoreInstance(): DataStore<Preferences> =
        koin.get(OarQualifier.BackupEncryptionPreferences)

    @Provides
    fun provideBackupEncryptionPreferencesManager(
        @BackupEncryptionPreferences dataStore: DataStore<Preferences>
    ): BackupEncryptionPreferencesManager = BackupEncryptionPreferencesManagerImpl(dataStore)

    @Provides
    fun provideExpressionEvaluationService(): ExpEvalService = ExpEvalService()

    @Dispatcher(OarDispatchers.Default)
    @Provides
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

    @ApplicationScope
    @Singleton
    @Provides
    fun provideApplicationScope(): CoroutineScope = koin.get(OarQualifier.ApplicationScope)

    @Provides
    fun provideReceiverService(
        @ApplicationContext context: Context
    ): ReceiverService = ReceiverService(context)

    @Provides
    fun provideOarEventBus(): EventBus<OarViewModel.OarEvent> = EventBus()

    @Provides
    fun provideDefaultPasswordBasedCryptoManager(): PasswordBasedCryptoManager =
        DefaultCryptoManager()

    @Argon2PasswordBasedCryptoManager
    @Provides
    fun provideArgon2PasswordBasedCryptoManager(): PasswordBasedCryptoManager =
        Argon2CryptoManager()

    @Provides
    fun provideKeystoreCryptoManager(): KeystoreCryptoManager = DefaultKeystoreCryptoManager()

    @Provides
    @Singleton
    fun provideJson(): Json = koin.get()

    @Provides
    fun provideRemoteConfigService(): RemoteConfigService = FirebaseRemoteConfigService()

    @Provides
    fun provideConnectivityObserver(
        @ApplicationContext context: Context
    ): ConnectivityObserver = AndroidConnectivityObserver(context)

    @Provides
    fun provideCrashlyticsManager(): CrashlyticsManager = FirebaseCrashlyticsManager()

    @Provides
    fun provideLogRedactor(): LogRedactor = LogRedactor()

    @Singleton
    @Provides
    fun provideLogFileManager(): LogFileManager = koin.get()

    @Singleton
    @Provides
    fun provideFtsQueryFormatter(): FtsQueryFormatter = koin.get()
}

/** The running Koin graph, for Hilt providers that hand out Koin-owned singletons. */
internal val koin get() = GlobalContext.get()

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

    factory { ReceiverService(androidContext()) }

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
            eventBus = get()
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

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

enum class OarDispatchers { Default }

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val dispatcher: OarDispatchers)

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AppPreferences

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AnimPreferences

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BackupEncryptionPreferences

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class Argon2PasswordBasedCryptoManager

private fun SQLiteConnection.userVersion(): Int =
    prepare("PRAGMA user_version").use { if (it.step()) it.getInt(0) else 0 }
