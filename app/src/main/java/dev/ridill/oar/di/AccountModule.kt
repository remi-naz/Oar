package dev.ridill.oar.di

import dev.ridill.oar.account.data.repository.AuthRepositoryImpl
import dev.ridill.oar.account.domain.repository.AuthRepository
import dev.ridill.oar.account.domain.service.AuthService
import dev.ridill.oar.account.domain.service.AuthorizationService
import dev.ridill.oar.account.data.service.FirebaseAuthService
import dev.ridill.oar.account.presentation.util.CredentialService
import dev.ridill.oar.account.presentation.util.DefaultAuthorizationService
import dev.ridill.oar.account.presentation.util.DefaultCredentialService
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val accountModule = module {
    factory<CredentialService> { DefaultCredentialService(androidContext()) }
    factory<AuthService> { FirebaseAuthService() }
    factory<AuthorizationService> { DefaultAuthorizationService(androidContext(), get()) }
    factoryOf(::AuthRepositoryImpl) bind AuthRepository::class
}
