package dev.ridill.oar.di

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import dev.ridill.oar.account.domain.model.AuthState
import dev.ridill.oar.account.domain.model.UserAccount
import dev.ridill.oar.account.domain.service.AuthService
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.crashlytics.CrashlyticsManager
import dev.ridill.oar.core.domain.crypto.EncryptionResult
import dev.ridill.oar.core.domain.crypto.HashSalt
import dev.ridill.oar.core.domain.crypto.KeystoreCryptoManager
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.crypto.SaltedHash
import dev.ridill.oar.core.domain.remoteConfig.RemoteConfigService
import dev.ridill.oar.fakes.FakeRemoteConfigService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.Koin
import org.koin.core.annotation.KoinInternalApi
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.definition.BeanDefinition
import org.koin.core.parameter.ParametersHolder
import org.koin.core.parameter.emptyParametersHolder
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner

/**
 * Replaces Hilt's compile-time graph check: every Koin definition must resolve, so a missing or
 * mistyped binding fails here instead of at runtime on a user's device.
 */
@RunWith(RobolectricTestRunner::class)
class KoinGraphTest {

    private lateinit var koin: Koin

    @After
    fun tearDown() {
        koin.getOrNull<OarDatabase>()?.close()
        stopKoin()
    }

    @OptIn(KoinInternalApi::class)
    @Test
    fun everyDefinitionResolves() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        koin = startKoin {
            androidContext(context)
            allowOverride(true)
            modules(oarModules + platformFakes)
        }.koin

        val definitions = koin.instanceRegistry.instances.values
            .map { it.beanDefinition }
            .distinct()
        val failures = definitions.mapNotNull { definition ->
            runCatching {
                koin.get<Any>(definition.primaryType, definition.qualifier) {
                    parametersFor(definition)
                }
            }.exceptionOrNull()?.let { "${definition.describe()}: ${it.rootCause()}" }
        }

        assertWithMessage("Koin definitions that failed to resolve:\n${failures.joinToString("\n")}")
            .that(failures)
            .isEmpty()
        assertWithMessage("No definitions were checked").that(definitions.size).isGreaterThan(50)
    }

    /** Parameters a definition expects from its call site. */
    private fun parametersFor(definition: BeanDefinition<*>): ParametersHolder =
        emptyParametersHolder()

    /**
     * Leaf classes that need the real Android platform in their constructors: Firebase (a
     * configured FirebaseApp), the Android Keystore and the argon2 native library. None of them
     * take dependencies, so swapping them for fakes loses no wiring coverage.
     */
    private val platformFakes = module {
        factory<KeystoreCryptoManager> { UnusedKeystoreCryptoManager }
        factory<PasswordBasedCryptoManager>(OarQualifier.Argon2CryptoManager) {
            UnusedPasswordBasedCryptoManager
        }
        factory<CrashlyticsManager> {
            object : CrashlyticsManager {
                override fun recordError(t: Throwable) = Unit
            }
        }
        factory<RemoteConfigService> { FakeRemoteConfigService() }
        factory<AuthService> {
            object : AuthService {
                override fun getSignedInAccount(): UserAccount? = null
                override fun getAuthStateFlow(): Flow<AuthState> = emptyFlow()
                override suspend fun signinUserWithIdToken(idToken: String) = Unit
                override suspend fun signUserOut() = Unit
                override suspend fun deleteAccount() = Unit
            }
        }
    }
}

private object UnusedKeystoreCryptoManager : KeystoreCryptoManager {
    override fun encrypt(rawData: ByteArray, alias: String): EncryptionResult = unused()
    override fun decrypt(encryptedData: ByteArray, iv: ByteArray, alias: String): ByteArray = unused()
    override fun deleteKey(alias: String) = unused()
}

private object UnusedPasswordBasedCryptoManager : PasswordBasedCryptoManager {
    override fun encrypt(rawData: ByteArray, password: String, salt: String): EncryptionResult =
        unused()

    override fun decrypt(
        encryptedData: ByteArray,
        iv: ByteArray,
        password: String,
        salt: String
    ): ByteArray = unused()

    override fun generateSalt(): HashSalt = unused()
    override fun hash(message: String, salt: String): SaltedHash = unused()
    override fun areHashesMatch(value: String?, hash2: String?): Boolean = unused()
}

private fun unused(): Nothing = error("Not used by the graph test")

private fun BeanDefinition<*>.describe(): String =
    primaryType.simpleName + (qualifier?.let { " (${it.value})" } ?: "")

private fun Throwable.rootCause(): String {
    var t: Throwable = this
    while (t.cause != null && t.cause !== t) t = t.cause!!
    return "${t::class.simpleName}: ${t.message}"
}
