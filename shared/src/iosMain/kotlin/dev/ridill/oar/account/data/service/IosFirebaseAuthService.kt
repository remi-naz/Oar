package dev.ridill.oar.account.data.service

import dev.ridill.oar.account.domain.model.AuthState
import dev.ridill.oar.account.domain.model.UserAccount
import dev.ridill.oar.account.domain.service.AuthService
import dev.ridill.oar.core.data.firebase.IosFirebase
import dev.ridill.oar.core.data.firebase.IosFirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Firebase Auth on iOS, as Android's `FirebaseAuthService`. Firebase on iOS needs the Google
 * access token with the ID token, so sign-in takes it from [googleSignIn].
 */
internal class IosFirebaseAuthService(
    private val firebase: IosFirebase,
    private val googleSignIn: IosGoogleSignIn
) : AuthService {

    override fun getSignedInAccount(): UserAccount? = firebase.currentUser()?.toUserAccount()

    override fun getAuthStateFlow(): Flow<AuthState> = callbackFlow {
        val handle = firebase.addAuthStateListener { user ->
            trySend(user?.let { AuthState.Authenticated(it.toUserAccount()) } ?: AuthState.UnAuthenticated)
        }
        awaitClose { firebase.removeAuthStateListener(handle) }
    }

    override suspend fun signinUserWithIdToken(idToken: String) {
        val accessToken = googleSignIn.awaitFreshAccessToken()
        suspendCancellableCoroutine { continuation ->
            firebase.signInWithGoogle(idToken, accessToken) { error ->
                if (error == null) continuation.resume(Unit)
                else continuation.resumeWithException(error.toThrowable())
            }
        }
    }

    override suspend fun signUserOut() {
        firebase.signOutOfFirebase()?.let { throw it.toThrowable() }
    }

    override suspend fun deleteAccount() {
        firebase.currentUser() ?: throw CurrentUserUnavailableThrowable()
        suspendCancellableCoroutine { continuation ->
            firebase.deleteCurrentUser { error ->
                if (error == null) continuation.resume(Unit)
                else continuation.resumeWithException(error.toThrowable())
            }
        }
    }
}

internal fun IosFirebaseUser.toUserAccount(): UserAccount = UserAccount(
    email = email,
    displayName = displayName,
    photoUrl = photoUrl
)

internal class CurrentUserUnavailableThrowable : Throwable()

internal suspend fun IosGoogleSignIn.awaitFreshAccessToken(): String =
    suspendCancellableCoroutine { continuation ->
        freshAccessToken { token, error ->
            when {
                token != null -> continuation.resume(token)
                error != null -> continuation.resumeWithException(error.toThrowable())
                else -> continuation.resumeWithException(IllegalStateException("No Google account is signed in"))
            }
        }
    }
