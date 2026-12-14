package dev.ridill.oar.account.domain.model

import dev.ridill.oar.core.domain.model.Error

/** Why the platform credential flow did not return an ID token. */
enum class CredentialError : Error {
    NO_AUTHORIZED_CREDENTIAL,
    CREDENTIAL_PROCESS_FAILED
}
