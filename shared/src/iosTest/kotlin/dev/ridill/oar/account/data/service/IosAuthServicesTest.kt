package dev.ridill.oar.account.data.service

import dev.ridill.oar.account.data.repository.AuthRepositoryImpl
import dev.ridill.oar.account.domain.model.AuthState
import dev.ridill.oar.account.domain.service.AuthorizationFailedThrowable
import dev.ridill.oar.account.domain.service.AuthorizationNeedsResolutionThrowable
import dev.ridill.oar.account.domain.service.AuthorizationService
import dev.ridill.oar.core.data.firebase.FakeIosFirebase
import dev.ridill.oar.core.data.firebase.IosFirebaseUser
import dev.ridill.oar.core.domain.model.DataError
import dev.ridill.oar.core.domain.model.Result
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import okio.IOException
import platform.Foundation.NSError
import platform.Foundation.NSURLErrorDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IosAuthServicesTest {

    private val firebase = FakeIosFirebase()
    private val googleSignIn = FakeIosGoogleSignIn()
    private val authService = IosFirebaseAuthService(firebase, googleSignIn)
    private val authorizationService = IosAuthorizationService(googleSignIn)
    private val repo = AuthRepositoryImpl(IosCredentialStateCleaner(googleSignIn), authService, authorizationService)

    @Test
    fun signIn_passesTheIdTokenAndAFreshAccessTokenToFirebase() = runTest {
        googleSignIn.accessToken = "fresh"

        assertIs<Result.Success<*, *>>(repo.signUserInWithToken("id-token"))

        assertEquals(listOf("id-token" to "fresh"), firebase.signIns)
        assertEquals("someone@example.com", repo.getSignedInAccount()?.email)
    }

    @Test
    fun signIn_offline_isANetworkError() = runTest {
        firebase.signInError = NSError.errorWithDomain(NSURLErrorDomain, -1009, null)

        val result = repo.signUserInWithToken("id-token")

        assertIs<Result.Error<*, *>>(result)
        assertEquals(DataError.Network.NO_INTERNET, result.error)
    }

    @Test
    fun firebaseNetworkError_becomesIOException() {
        assertIs<IOException>(NSError.errorWithDomain("FIRAuthErrorDomain", 17020, null).toThrowable())
        assertIs<IosAuthException>(NSError.errorWithDomain("FIRAuthErrorDomain", 17011, null).toThrowable())
    }

    @Test
    fun authState_followsFirebaseAndRemovesItsListener() = runTest {
        val states = mutableListOf<AuthState>()
        val job = launch { repo.getAuthState().take(2).toList(states) }
        runCurrent()

        firebase.user = IosFirebaseUser("uid", "someone@example.com", "Someone", "https://photo")
        job.join()

        assertEquals(AuthState.UnAuthenticated, states[0])
        assertEquals("https://photo", (states[1] as AuthState.Authenticated).account.photoUrl)
        assertEquals(0, firebase.authListenerCount)
    }

    @Test
    fun signOut_signsOutOfFirebaseAndGoogle() = runTest {
        firebase.user = IosFirebaseUser("uid", "someone@example.com", "", "")

        assertIs<Result.Success<*, *>>(repo.signUserOut())

        assertNull(firebase.user)
        assertEquals(1, googleSignIn.signOutCount)
        assertEquals(AuthState.UnAuthenticated, repo.getAuthState().first())
    }

    @Test
    fun deleteAccount_withoutAUser_fails() = runTest {
        assertFailsWith<CurrentUserUnavailableThrowable> { authService.deleteAccount() }
        assertIs<Result.Error<*, *>>(repo.deleteAccount())
    }

    @Test
    fun deleteAccount_deletesTheFirebaseUser() = runTest {
        firebase.user = IosFirebaseUser("uid", "someone@example.com", "", "")

        assertIs<Result.Success<*, *>>(repo.deleteAccount())

        assertNull(firebase.user)
    }

    @Test
    fun authorization_withoutTheDriveScope_needsAScopeResolution() = runTest {
        googleSignIn.user = IosGoogleUser("id", "access", "someone@example.com")

        val result = repo.authorizeUserAccount()

        assertIs<Result.Error<*, *>>(result)
        assertEquals(AuthorizationService.AuthorizationError.NEEDS_RESOLUTION, result.error)
        assertEquals("https://www.googleapis.com/auth/drive.appdata", (result.data as IosScopeResolution).scope)
    }

    @Test
    fun authorization_withTheDriveScope_succeedsAndGivesAFreshToken() = runTest {
        googleSignIn.user = IosGoogleUser("id", "access", "someone@example.com")
        googleSignIn.scopes = listOf(DRIVE_APP_DATA_SCOPE)
        googleSignIn.accessToken = "fresh"

        assertIs<Result.Success<*, *>>(repo.authorizeUserAccount())
        assertEquals("fresh", authorizationService.getAccessToken())
    }

    @Test
    fun accessToken_withoutTheDriveScope_needsResolution() = runTest {
        googleSignIn.user = IosGoogleUser("id", "access", "someone@example.com")

        assertFailsWith<AuthorizationNeedsResolutionThrowable> { authorizationService.getAccessToken() }
    }

    @Test
    fun scopeResponse_grantedPasses_deniedFails() = runTest {
        assertIs<Result.Success<*, *>>(repo.decodeAuthorizationResult(IosScopeResponse(granted = true)))
        assertFailsWith<AuthorizationFailedThrowable> {
            authorizationService.verifyAuthorizationResponse(IosScopeResponse(granted = false))
        }
        assertTrue(repo.decodeAuthorizationResult(IosScopeResponse(granted = false)) is Result.Error)
    }
}
