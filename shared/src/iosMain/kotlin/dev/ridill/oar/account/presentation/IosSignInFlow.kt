package dev.ridill.oar.account.presentation

import androidx.compose.runtime.Composable
import dev.ridill.oar.account.data.service.IosGoogleSignIn
import dev.ridill.oar.account.data.service.IosGoogleUser
import dev.ridill.oar.account.data.service.IosScopeResolution
import dev.ridill.oar.account.data.service.IosScopeResponse
import dev.ridill.oar.account.domain.model.CredentialError
import dev.ridill.oar.account.domain.service.AuthorizationResolution
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_sign_in_failed
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.compose.getKoin
import kotlin.coroutines.resume

/** The Google Sign-In bridge, or null when the app has no sign-in configured. */
@Composable
internal fun rememberIosGoogleSignIn(): IosGoogleSignIn? = getKoin().getOrNull()

/**
 * What Android's Credential Manager flow does, on iOS: an ID token, or the same errors with the same
 * message. With [silentOnly] it only restores an earlier sign-in and never shows Google's screen;
 * finding none is [CredentialError.NO_AUTHORIZED_CREDENTIAL], as Android's authorized-only request.
 */
internal suspend fun IosGoogleSignIn.getIdToken(silentOnly: Boolean): Result<String, CredentialError> {
    if (silentOnly) {
        val user = suspendCancellableCoroutine { continuation ->
            restorePreviousSignIn { user, _ -> continuation.resume(user) }
        }
        return user?.let { Result.Success(it.idToken) } ?: credentialError(CredentialError.NO_AUTHORIZED_CREDENTIAL)
    }
    val (user, failed) = suspendCancellableCoroutine<Pair<IosGoogleUser?, Boolean>> { continuation ->
        signIn { user, error, cancelled ->
            if (error != null && !cancelled) logW { "Google sign-in failed: ${error.domain} ${error.code}" }
            continuation.resume(user to (user == null))
        }
    }
    return if (user != null && !failed) Result.Success(user.idToken)
    else credentialError(CredentialError.CREDENTIAL_PROCESS_FAILED)
}

/**
 * Shows the consent screen an [AuthorizationResolution] asks for. Null when the user closed it, as
 * Android ignores a cancelled authorization intent; otherwise whether the scope was granted.
 */
internal suspend fun IosGoogleSignIn.resolve(resolution: AuthorizationResolution): IosScopeResponse? {
    if (resolution !is IosScopeResolution) return IosScopeResponse(granted = false)
    return suspendCancellableCoroutine { continuation ->
        addScope(resolution.scope) { granted, error, cancelled ->
            if (error != null && !cancelled) logW { "Google scope request failed: ${error.domain} ${error.code}" }
            continuation.resume(if (cancelled) null else IosScopeResponse(granted))
        }
    }
}

private fun credentialError(error: CredentialError): Result<String, CredentialError> =
    Result.Error(error, UiText.StringResource(Res.string.error_sign_in_failed, true))
