package dev.ridill.oar.account.data.service

import dev.ridill.oar.account.domain.service.AuthorizationFailedThrowable
import dev.ridill.oar.account.domain.service.AuthorizationNeedsResolutionThrowable
import dev.ridill.oar.account.domain.service.AuthorizationResolution
import dev.ridill.oar.account.domain.service.AuthorizationResponse
import dev.ridill.oar.account.domain.service.AuthorizationService
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Drive access on iOS: the app folder scope, as on Android. When the signed-in user has not
 * granted it, [requestAuthorization] and [getAccessToken] throw
 * [AuthorizationNeedsResolutionThrowable] with an [IosScopeResolution] for the screen to launch.
 */
internal class IosAuthorizationService(
    private val googleSignIn: IosGoogleSignIn
) : AuthorizationService {

    override suspend fun requestAuthorization() {
        googleSignIn.awaitRestorePreviousSignIn()
        if (DRIVE_APP_DATA_SCOPE !in googleSignIn.grantedScopes()) {
            throw AuthorizationNeedsResolutionThrowable(IosScopeResolution(DRIVE_APP_DATA_SCOPE))
        }
    }

    override fun verifyAuthorizationResponse(response: AuthorizationResponse) {
        if (response !is IosScopeResponse || !response.granted) throw AuthorizationFailedThrowable()
    }

    override suspend fun getAccessToken(): String {
        requestAuthorization()
        return googleSignIn.awaitFreshAccessToken()
    }
}

/** Ask the user to grant [scope] through [IosGoogleSignIn.addScope]. */
class IosScopeResolution internal constructor(val scope: String) : AuthorizationResolution

/** Whether the user granted the scope an [IosScopeResolution] asked for. */
class IosScopeResponse internal constructor(val granted: Boolean) : AuthorizationResponse

/** Google Drive's hidden app folder, where backups live. Same scope as Android. */
internal const val DRIVE_APP_DATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"

private suspend fun IosGoogleSignIn.awaitRestorePreviousSignIn(): IosGoogleUser? =
    suspendCancellableCoroutine { continuation ->
        // No previous sign-in is not an error here: the scope check below then asks for consent
        restorePreviousSignIn { user, _ -> continuation.resume(user) }
    }
