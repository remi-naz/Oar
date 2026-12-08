package dev.ridill.oar.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.ridill.oar.BuildConfig
import dev.ridill.oar.account.domain.repository.AuthRepository
import dev.ridill.oar.account.presentation.util.AuthorizationService
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.preferences.PreferencesManager
import dev.ridill.oar.core.data.preferences.backupEncryption.BackupEncryptionPreferencesManager
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.notification.NotificationHelper
import dev.ridill.oar.core.domain.util.BuildUtil
import dev.ridill.oar.settings.data.local.ConfigDao
import dev.ridill.oar.core.domain.util.logD
import dev.ridill.oar.settings.data.remote.GDriveApi
import dev.ridill.oar.settings.data.remote.GoogleAccessTokenPlugin
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.url
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import dev.ridill.oar.settings.data.repository.BackupRepositoryImpl
import dev.ridill.oar.settings.domain.appInit.AppInitWorkManager
import dev.ridill.oar.settings.domain.appInit.AppInitWorkManagerImpl
import dev.ridill.oar.settings.domain.appLock.AppLockScheduler
import dev.ridill.oar.settings.domain.backup.BackupService
import dev.ridill.oar.settings.domain.backup.BackupWorkManager
import dev.ridill.oar.settings.domain.backup.BackupWorkManagerImpl
import dev.ridill.oar.settings.domain.notification.AppInitNotificationHelper
import dev.ridill.oar.settings.domain.notification.BackupNotificationHelper
import dev.ridill.oar.settings.domain.repositoty.BackupRepository
import kotlinx.serialization.json.Json
import javax.inject.Qualifier
import javax.inject.Singleton
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module
import dev.ridill.oar.settings.data.repository.BackupSettingsRepositoryImpl
import dev.ridill.oar.settings.data.repository.DataResetRepositoryImpl
import dev.ridill.oar.settings.data.repository.SettingsRepositoryImpl
import dev.ridill.oar.settings.domain.repositoty.DataResetRepository
import dev.ridill.oar.settings.domain.repositoty.BackupSettingsRepository
import dev.ridill.oar.settings.domain.repositoty.SettingsRepository
import dev.ridill.oar.settings.presentation.backupEncryption.BackupEncryptionViewModel
import dev.ridill.oar.settings.presentation.backupSettings.BackupSettingsViewModel
import dev.ridill.oar.settings.presentation.help.HelpViewModel
import dev.ridill.oar.settings.presentation.securitySettings.SecuritySettingsViewModel
import dev.ridill.oar.settings.presentation.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf

@Module
@InstallIn(SingletonComponent::class)
object SettingsSingletonModule {

    @Provides
    fun provideConfigDao(database: OarDatabase): ConfigDao = database.configDao()

    @GoogleApis
    @Singleton
    @Provides
    fun provideGoogleApisHttpClient(): HttpClient = koin.get(OarQualifier.GoogleApis)

    @Provides
    fun provideGDriveApi(@GoogleApis client: HttpClient): GDriveApi = GDriveApi(client)

    @Provides
    fun provideBackupService(
        @ApplicationContext context: Context,
        database: OarDatabase,
        @Argon2PasswordBasedCryptoManager cryptoManager: PasswordBasedCryptoManager,
        legacyCryptoManager: PasswordBasedCryptoManager
    ): BackupService = BackupService(
        context = context,
        database = database,
        argon2CryptoManager = cryptoManager,
        legacyCryptoManager = legacyCryptoManager
    )

    @Provides
    fun provideBackupRepository(
        @ApplicationContext context: Context,
        backupService: BackupService,
        gDriveApi: GDriveApi,
        preferencesManager: PreferencesManager,
        backupEncryptionPreferencesManager: BackupEncryptionPreferencesManager,
        configDao: ConfigDao,
        backupWorkManager: BackupWorkManager,
        authRepository: AuthRepository,
        @Argon2PasswordBasedCryptoManager cryptoManager: PasswordBasedCryptoManager,
        legacyCryptoManager: PasswordBasedCryptoManager,
        json: Json,
    ): BackupRepository = BackupRepositoryImpl(
        context = context,
        backupService = backupService,
        gDriveApi = gDriveApi,
        preferencesManager = preferencesManager,
        backupEncryptionPreferencesManager = backupEncryptionPreferencesManager,
        configDao = configDao,
        backupWorkManager = backupWorkManager,
        authRepo = authRepository,
        argon2CryptoManager = cryptoManager,
        defaultCryptoManager = legacyCryptoManager,
        json = json,
    )

    @Provides
    fun provideBackupWorkManager(
        @ApplicationContext context: Context
    ): BackupWorkManager = BackupWorkManagerImpl(context)

    @BackupFeature
    @Provides
    fun provideBackupNotificationHelper(
        @ApplicationContext context: Context
    ): NotificationHelper<String> = BackupNotificationHelper(context)

    @Provides
    fun provideAppLockScheduler(
        @ApplicationContext context: Context
    ): AppLockScheduler = AppLockScheduler(context)

    @AppInitFeature
    @Provides
    fun provideAppInitNotificationHelper(
        @ApplicationContext context: Context
    ): NotificationHelper<Unit> = AppInitNotificationHelper(context)

    @Provides
    fun provideAppInitWorkManager(
        @ApplicationContext context: Context
    ): AppInitWorkManager = AppInitWorkManagerImpl(context)
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GoogleApis

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BackupFeature

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AppInitFeature

val settingsModule = module {
    factory { get<OarDatabase>().configDao() }
    single(OarQualifier.GoogleApis) {
        buildGoogleApisHttpClient(authorizationService = get(), json = get())
    }
    factory { GDriveApi(get(OarQualifier.GoogleApis)) }
    factory {
        BackupService(
            context = androidContext(),
            database = get(),
            argon2CryptoManager = get(OarQualifier.Argon2CryptoManager),
            legacyCryptoManager = get()
        )
    }
    factory<BackupRepository> {
        BackupRepositoryImpl(
            context = androidContext(),
            backupService = get(),
            gDriveApi = get(),
            preferencesManager = get(),
            backupEncryptionPreferencesManager = get(),
            configDao = get(),
            backupWorkManager = get(),
            authRepo = get(),
            argon2CryptoManager = get(OarQualifier.Argon2CryptoManager),
            defaultCryptoManager = get(),
            json = get(),
        )
    }
    factory<BackupWorkManager> { BackupWorkManagerImpl(androidContext()) }
    factory<NotificationHelper<String>>(OarQualifier.BackupNotifications) {
        BackupNotificationHelper(androidContext())
    }
    factory { AppLockScheduler(androidContext()) }
    factory<NotificationHelper<Unit>>(OarQualifier.AppInitNotifications) {
        AppInitNotificationHelper(androidContext())
    }
    factory<AppInitWorkManager> { AppInitWorkManagerImpl(androidContext()) }

    factoryOf(::SettingsRepositoryImpl) bind SettingsRepository::class
    factory<BackupSettingsRepository> {
        BackupSettingsRepositoryImpl(
            dao = get(),
            preferencesManager = get(),
            backupWorkManager = get(),
            backupEncryptionPreferencesManager = get(),
            argon2CryptoManager = get(OarQualifier.Argon2CryptoManager),
            legacyCryptoManager = get()
        )
    }
    factoryOf(::DataResetRepositoryImpl) bind DataResetRepository::class

    viewModelOf(::BackupEncryptionViewModel)
    viewModelOf(::BackupSettingsViewModel)
    viewModelOf(::HelpViewModel)
    viewModelOf(::SecuritySettingsViewModel)
    viewModelOf(::SettingsViewModel)
}

private fun buildGoogleApisHttpClient(
    authorizationService: AuthorizationService,
    json: Json
): HttpClient = HttpClient(OkHttp) {
    expectSuccess = true
    defaultRequest { url(BuildConfig.GOOGLE_APIS_BASE_URL) }
    install(ContentNegotiation) { json(json) }
    install(GoogleAccessTokenPlugin) { this.authorizationService = authorizationService }
    install(Logging) {
        // Bodies carry backup payloads, so only log request lines and headers in debug builds
        level = if (BuildUtil.isDebug) LogLevel.HEADERS else LogLevel.NONE
        sanitizeHeader { it == HttpHeaders.Authorization }
        logger = object : Logger {
            override fun log(message: String) = logD { message }
        }
    }
}
