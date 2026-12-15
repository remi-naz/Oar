package dev.ridill.oar.settings.data.remote

import dev.ridill.oar.account.domain.service.AuthorizationService
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import java.io.IOException

internal class GoogleAccessTokenPluginConfig {
    lateinit var authorizationService: AuthorizationService
}

/**
 * Attaches a fresh Google access token to every request.
 * Fails with [GoogleAuthorizationRequiredException] when a token cannot be obtained.
 */
internal val GoogleAccessTokenPlugin = createClientPlugin("GoogleAccessToken", ::GoogleAccessTokenPluginConfig) {
    val authorizationService = pluginConfig.authorizationService
    onRequest { request, _ ->
        val token = try {
            authorizationService.getAccessToken()
        } catch (t: Throwable) {
            t.rethrowIfCoroutineCancellation()
            logW { "Access token fetch failed: ${t::class.simpleName}" }
            throw GoogleAuthorizationRequiredException(t)
        }
        request.header(HttpHeaders.Authorization, "Bearer $token")
    }
}

/**
 * Thrown when a Google access token cannot be obtained silently,
 * e.g. the user revoked access and needs to authorize the app again.
 */
internal class GoogleAuthorizationRequiredException(cause: Throwable) : IOException(cause)
