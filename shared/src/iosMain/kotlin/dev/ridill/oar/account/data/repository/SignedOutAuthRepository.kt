package dev.ridill.oar.account.data.repository

import dev.ridill.oar.account.domain.model.AuthState
import dev.ridill.oar.account.domain.model.UserAccount
import dev.ridill.oar.account.domain.repository.AuthRepository
import dev.ridill.oar.account.domain.service.AuthorizationResolution
import dev.ridill.oar.account.domain.service.AuthorizationResponse
import dev.ridill.oar.account.domain.service.AuthorizationService
import dev.ridill.oar.core.domain.model.DataError
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_feature_not_supported_on_device
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * [AuthRepository] for iOS until Google sign-in is built there: always signed out, and signing in
 * or authorizing Drive fails with a message saying so. Signing out and deleting the account
 * succeed, since there is no account.
 */
internal class SignedOutAuthRepository : AuthRepository {
    override fun getSignedInAccount(): UserAccount? = null

    override fun getAuthState(): Flow<AuthState> = flowOf(AuthState.UnAuthenticated)

    override suspend fun signUserInWithToken(idToken: String): Result<Unit, DataError> =
        Result.Error(DataError.Network.UNKNOWN, notSupported())

    override suspend fun signUserOut(): Result<Unit, DataError> = Result.Success(Unit)

    override suspend fun authorizeUserAccount(): Result<AuthorizationResolution?, AuthorizationService.AuthorizationError> =
        Result.Error(AuthorizationService.AuthorizationError.AUTHORIZATION_FAILED, notSupported())

    override suspend fun decodeAuthorizationResult(
        response: AuthorizationResponse
    ): Result<Unit, AuthorizationService.AuthorizationError> =
        Result.Error(AuthorizationService.AuthorizationError.AUTHORIZATION_FAILED, notSupported())

    override suspend fun deleteAccount(): Result<Unit, DataError> = Result.Success(Unit)

    private fun notSupported() = UiText.StringResource(Res.string.error_feature_not_supported_on_device, true)
}
