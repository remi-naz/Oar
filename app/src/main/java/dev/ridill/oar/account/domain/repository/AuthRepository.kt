package dev.ridill.oar.account.domain.repository

import dev.ridill.oar.account.domain.model.AuthState
import dev.ridill.oar.account.domain.model.UserAccount
import dev.ridill.oar.account.domain.service.AuthorizationResolution
import dev.ridill.oar.account.domain.service.AuthorizationResponse
import dev.ridill.oar.account.domain.service.AuthorizationService
import dev.ridill.oar.core.domain.model.DataError
import dev.ridill.oar.core.domain.model.Result
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getSignedInAccount(): UserAccount?
    fun getAuthState(): Flow<AuthState>
    suspend fun signUserInWithToken(idToken: String): Result<Unit, DataError>
    suspend fun signUserOut(): Result<Unit, DataError>
    suspend fun authorizeUserAccount(): Result<AuthorizationResolution?, AuthorizationService.AuthorizationError>
    suspend fun decodeAuthorizationResult(response: AuthorizationResponse): Result<Unit, AuthorizationService.AuthorizationError>
    suspend fun deleteAccount(): Result<Unit, DataError>
}