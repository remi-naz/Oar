package dev.ridill.oar.account.domain.service

import dev.ridill.oar.core.domain.model.Error

/** Grants the app access to the user's Google Drive app folder. */
interface AuthorizationService {
    /**
     * Requests access without UI.
     * Throws [AuthorizationNeedsResolutionThrowable] when the user has to grant it first.
     */
    suspend fun requestAuthorization()

    /** Checks what the platform returned after the user completed an [AuthorizationResolution]. */
    fun verifyAuthorizationResponse(response: AuthorizationResponse)

    suspend fun getAccessToken(): String

    enum class AuthorizationError : Error {
        NEEDS_RESOLUTION,
        AUTHORIZATION_FAILED
    }
}

/**
 * A step the user must complete to grant access, such as Google's consent screen. Shared code
 * only passes it from the service to the screen, which knows how to launch it on its platform.
 */
interface AuthorizationResolution

/** What the platform returned once the user finished an [AuthorizationResolution]. */
interface AuthorizationResponse

class AuthorizationNeedsResolutionThrowable(val resolution: AuthorizationResolution?) : Throwable()
class AuthorizationFailedThrowable : Throwable()
