package dev.ridill.oar.account.data.service

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import dev.ridill.oar.account.domain.service.CredentialStateCleaner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Clears Credential Manager's state, as [dev.ridill.oar.account.presentation.util.CredentialService] does. */
internal class AndroidCredentialStateCleaner(
    private val context: Context
) : CredentialStateCleaner {
    override suspend fun clearCredentialState() = withContext(Dispatchers.IO) {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }
}
