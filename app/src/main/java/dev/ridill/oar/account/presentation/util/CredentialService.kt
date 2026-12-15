package dev.ridill.oar.account.presentation.util

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import dev.ridill.oar.account.domain.model.CredentialError
import dev.ridill.oar.core.domain.model.Result

internal typealias IdToken = String

internal interface CredentialService {

    suspend fun startGetCredentialFlow(
        filterByAuthorizedUsers: Boolean,
        activityContext: Context
    ): Result<IdToken, CredentialError>

    suspend fun startManualGetCredentialFlow(
        activityContext: Context
    ): Result<IdToken, CredentialError>

    suspend fun clearCredentials()
}

@Composable
internal fun rememberCredentialService(
    context: Context = LocalContext.current
): CredentialService = remember(context) {
    DefaultCredentialService(context)
}