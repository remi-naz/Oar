package dev.ridill.oar.account.presentation

import dev.ridill.oar.account.data.service.FakeIosGoogleSignIn
import dev.ridill.oar.account.data.service.IosGoogleUser
import dev.ridill.oar.account.data.service.IosScopeResolution
import dev.ridill.oar.account.domain.model.CredentialError
import dev.ridill.oar.account.domain.service.AuthorizationResolution
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.onboarding.domain.model.OnboardingPage
import dev.ridill.oar.onboarding.presentation.iosOnboardingPages
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IosSignInFlowTest {

    private val googleSignIn = FakeIosGoogleSignIn()

    @Test
    fun silent_withoutAnEarlierSignIn_isNoAuthorizedCredential() = runTest {
        val result = googleSignIn.getIdToken(silentOnly = true)

        assertIs<Result.Error<*, *>>(result)
        assertEquals(CredentialError.NO_AUTHORIZED_CREDENTIAL, result.error)
    }

    @Test
    fun silent_withAnEarlierSignIn_givesItsIdToken() = runTest {
        googleSignIn.user = IosGoogleUser("earlier-id-token", "access", "someone@example.com")

        assertEquals(Result.Success("earlier-id-token"), googleSignIn.getIdToken(silentOnly = true))
    }

    @Test
    fun manual_givesTheIdToken() = runTest {
        assertEquals(Result.Success("id-token"), googleSignIn.getIdToken(silentOnly = false))
    }

    @Test
    fun manual_cancelledOrFailed_isProcessFailed() = runTest {
        googleSignIn.signInCancelled = true
        val cancelled = googleSignIn.getIdToken(silentOnly = false)
        googleSignIn.signInCancelled = false
        googleSignIn.signInError = NSError.errorWithDomain("com.google.GIDSignIn", -1, null)
        val failed = googleSignIn.getIdToken(silentOnly = false)

        assertEquals(CredentialError.CREDENTIAL_PROCESS_FAILED, (cancelled as Result.Error).error)
        assertEquals(CredentialError.CREDENTIAL_PROCESS_FAILED, (failed as Result.Error).error)
    }

    @Test
    fun resolve_grantsTheScope() = runTest {
        val response = googleSignIn.resolve(IosScopeResolution("scope"))

        assertTrue(response!!.granted)
        assertEquals(listOf("scope"), googleSignIn.requestedScopes)
    }

    @Test
    fun resolve_cancelled_isNull() = runTest {
        googleSignIn.grantScopeOnRequest = false

        assertNull(googleSignIn.resolve(IosScopeResolution("scope")))
    }

    @Test
    fun resolve_otherResolution_isNotGranted() = runTest {
        assertFalse(googleSignIn.resolve(object : AuthorizationResolution {})!!.granted)
    }

    @Test
    fun onboardingPages_showTheAccountPageOnlyWithSignIn() {
        assertTrue(OnboardingPage.ACCOUNT_SIGN_IN_AND_DATA_RESTORE in iosOnboardingPages(signInAvailable = true))
        assertEquals(
            listOf(OnboardingPage.WELCOME, OnboardingPage.APP_PERMISSIONS, OnboardingPage.SETUP_BUDGET_CYCLES),
            iosOnboardingPages(signInAvailable = false)
        )
    }
}
