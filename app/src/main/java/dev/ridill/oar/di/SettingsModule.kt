package dev.ridill.oar.di

import dev.ridill.oar.BuildConfig
import dev.ridill.oar.account.domain.service.AuthorizationService
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.notification.NotificationHelper
import dev.ridill.oar.core.data.util.BuildUtil
import dev.ridill.oar.core.domain.util.logD
import dev.ridill.oar.settings.data.appInit.AppInitWorkManagerImpl
import dev.ridill.oar.settings.data.appLock.AlarmManagerAppLockScheduler
import dev.ridill.oar.settings.data.backup.BackupService
import dev.ridill.oar.settings.data.backup.BackupWorkManagerImpl
import dev.ridill.oar.settings.data.notification.AppInitNotificationHelper
import dev.ridill.oar.settings.data.notification.BackupNotificationHelper
import dev.ridill.oar.settings.data.remote.GDriveApi
import dev.ridill.oar.settings.data.remote.GoogleAccessTokenPlugin
import dev.ridill.oar.settings.data.repository.BackupRepositoryImpl
import dev.ridill.oar.settings.data.repository.BackupSettingsRepositoryImpl
import dev.ridill.oar.settings.data.repository.DataResetRepositoryImpl
import dev.ridill.oar.settings.data.repository.SettingsRepositoryImpl
import dev.ridill.oar.settings.domain.appInit.AppInitWorkManager
import dev.ridill.oar.settings.domain.appLock.AppLockScheduler
import dev.ridill.oar.settings.domain.backup.BackupWorkManager
import dev.ridill.oar.settings.domain.repositoty.BackupRepository
import dev.ridill.oar.settings.domain.repositoty.BackupSettingsRepository
import dev.ridill.oar.settings.domain.repositoty.DataResetRepository
import dev.ridill.oar.settings.domain.repositoty.SettingsRepository
import dev.ridill.oar.settings.presentation.backupEncryption.BackupEncryptionViewModel
import dev.ridill.oar.settings.presentation.backupSettings.BackupSettingsViewModel
import dev.ridill.oar.settings.presentation.help.HelpViewModel
import dev.ridill.oar.settings.presentation.securitySettings.SecuritySettingsViewModel
import dev.ridill.oar.settings.presentation.settings.SettingsViewModel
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
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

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
            dateFormatter = get(),
        )
    }
    factory<BackupWorkManager> { BackupWorkManagerImpl(androidContext()) }
    factory<NotificationHelper<String>>(OarQualifier.BackupNotifications) {
        BackupNotificationHelper(androidContext())
    }
    factory<AppLockScheduler> { AlarmManagerAppLockScheduler(androidContext()) }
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
