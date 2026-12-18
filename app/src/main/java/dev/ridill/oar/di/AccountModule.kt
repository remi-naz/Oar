package dev.ridill.oar.di

import dev.ridill.oar.account.data.service.AndroidCredentialStateCleaner
import dev.ridill.oar.account.domain.service.AuthService
import dev.ridill.oar.account.domain.service.AuthorizationService
import dev.ridill.oar.account.domain.service.CredentialStateCleaner
import dev.ridill.oar.account.data.service.FirebaseAuthService
import dev.ridill.oar.account.presentation.util.DefaultAuthorizationService
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

internal val accountModule = module {
    factory<AuthService> { FirebaseAuthService() }
    factory<AuthorizationService> { DefaultAuthorizationService(androidContext(), get()) }
    factory<CredentialStateCleaner> { AndroidCredentialStateCleaner(androidContext()) }
}
