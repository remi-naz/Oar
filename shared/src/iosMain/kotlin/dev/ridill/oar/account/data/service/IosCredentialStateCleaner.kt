package dev.ridill.oar.account.data.service

import dev.ridill.oar.account.domain.service.CredentialStateCleaner

/** Signs out of Google Sign-In, so the next sign-in asks which account to use. */
internal class IosCredentialStateCleaner(
    private val googleSignIn: IosGoogleSignIn
) : CredentialStateCleaner {
    override suspend fun clearCredentialState() = googleSignIn.signOut()
}
