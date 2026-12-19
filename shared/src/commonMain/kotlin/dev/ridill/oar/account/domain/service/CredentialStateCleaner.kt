package dev.ridill.oar.account.domain.service

/**
 * Clears the platform's saved sign-in state on sign-out, so the next sign-in asks which account
 * to use instead of reusing the last one.
 */
interface CredentialStateCleaner {
    suspend fun clearCredentialState()
}
