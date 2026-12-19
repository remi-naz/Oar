package dev.ridill.oar.account.data.repository

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_authorization_failed
import dev.ridill.oar.shared.resources.error_authorization_required
import dev.ridill.oar.account.domain.model.AuthState
import dev.ridill.oar.account.domain.model.UserAccount
import dev.ridill.oar.account.domain.repository.AuthRepository
import dev.ridill.oar.account.domain.service.AuthService
import dev.ridill.oar.account.domain.service.AuthorizationFailedThrowable
import dev.ridill.oar.account.domain.service.AuthorizationNeedsResolutionThrowable
import dev.ridill.oar.account.domain.service.AuthorizationResolution
import dev.ridill.oar.account.domain.service.AuthorizationResponse
import dev.ridill.oar.account.domain.service.AuthorizationService
import dev.ridill.oar.account.domain.service.CredentialStateCleaner
import dev.ridill.oar.core.data.util.tryNetworkCall
import dev.ridill.oar.core.domain.model.DataError
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import kotlinx.coroutines.flow.Flow

internal class AuthRepositoryImpl(
    private val credentialStateCleaner: CredentialStateCleaner,
    private val authService: AuthService,
    private val authorizationService: AuthorizationService
) : AuthRepository {
    override fun getSignedInAccount(): UserAccount? = authService
        .getSignedInAccount()

    override fun getAuthState(): Flow<AuthState> = authService
        .getAuthStateFlow()

    override suspend fun signUserInWithToken(
        idToken: String
    ): Result<Unit, DataError> = tryNetworkCall {
        authService.signinUserWithIdToken(idToken)
        logI { "User signed in" }
        Result.Success(Unit)
    }

    override suspend fun signUserOut(): Result<Unit, DataError> = tryNetworkCall {
        authService.signUserOut()
        credentialStateCleaner.clearCredentialState()
        logI { "User signed out" }
        Result.Success(Unit)
    }

    override suspend fun authorizeUserAccount(): Result<AuthorizationResolution?, AuthorizationService.AuthorizationError> =
        try {
            authorizationService.requestAuthorization()
            Result.Success(null)
        } catch (t: AuthorizationNeedsResolutionThrowable) {
            logI { "Authorization needs user resolution" }
            Result.Error(
                error = AuthorizationService.AuthorizationError.NEEDS_RESOLUTION,
                message = UiText.StringResource(Res.string.error_authorization_required, true),
                data = t.resolution
            )
        } catch (_: AuthorizationFailedThrowable) {
            logW { "Authorization request failed" }
            Result.Error(
                error = AuthorizationService.AuthorizationError.AUTHORIZATION_FAILED,
                message = UiText.StringResource(Res.string.error_authorization_failed, true)
            )
        } catch (t: Throwable) {
            t.rethrowIfCoroutineCancellation()
            logW { "Authorization request failed: ${t::class.simpleName}" }
            Result.Error(
                error = AuthorizationService.AuthorizationError.AUTHORIZATION_FAILED,
                message = UiText.StringResource(Res.string.error_authorization_failed, true)
            )
        }

    override suspend fun decodeAuthorizationResult(response: AuthorizationResponse): Result<Unit, AuthorizationService.AuthorizationError> =
        try {
            authorizationService.verifyAuthorizationResponse(response)
            Result.Success(Unit)
        } catch (_: AuthorizationNeedsResolutionThrowable) {
            logI { "Authorization result needs user resolution" }
            Result.Error(
                error = AuthorizationService.AuthorizationError.NEEDS_RESOLUTION,
                message = UiText.StringResource(Res.string.error_authorization_required, true)
            )
        } catch (_: AuthorizationFailedThrowable) {
            logW { "Authorization result verification failed" }
            Result.Error(
                error = AuthorizationService.AuthorizationError.AUTHORIZATION_FAILED,
                message = UiText.StringResource(Res.string.error_authorization_failed, true)
            )
        } catch (t: Throwable) {
            t.rethrowIfCoroutineCancellation()
            logW { "Authorization result verification failed: ${t::class.simpleName}" }
            Result.Error(
                error = AuthorizationService.AuthorizationError.AUTHORIZATION_FAILED,
                message = UiText.StringResource(Res.string.error_authorization_failed, true)
            )
        }

    override suspend fun deleteAccount(): Result<Unit, DataError> = tryNetworkCall {
        authService.deleteAccount()
        Result.Success(Unit)
    }
}