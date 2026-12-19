package dev.ridill.oar.settings.data.remote

import dev.ridill.oar.account.domain.service.AuthorizationService
import dev.ridill.oar.core.domain.util.logD
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlin.experimental.ExperimentalNativeApi

/**
 * The Google Drive client on iOS: Android's client from app's SettingsModule, on the Darwin
 * engine (NSURLSession), so it follows the system's proxy and TLS settings.
 */
@OptIn(ExperimentalNativeApi::class)
internal fun buildIosGoogleApisHttpClient(
    authorizationService: AuthorizationService,
    json: Json
): HttpClient = HttpClient(Darwin) {
    expectSuccess = true
    defaultRequest { url(GOOGLE_APIS_BASE_URL) }
    install(ContentNegotiation) { json(json) }
    install(GoogleAccessTokenPlugin) { this.authorizationService = authorizationService }
    install(Logging) {
        // Bodies carry backup payloads, so only log request lines and headers in debug builds
        level = if (Platform.isDebugBinary) LogLevel.HEADERS else LogLevel.NONE
        sanitizeHeader { it == HttpHeaders.Authorization }
        logger = object : Logger {
            override fun log(message: String) = logD { message }
        }
    }
}

/** The same base URL as Android's BuildConfig.GOOGLE_APIS_BASE_URL. */
private const val GOOGLE_APIS_BASE_URL = "https://www.googleapis.com/"
