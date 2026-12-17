package dev.ridill.oar.core.data.remoteConfig

import dev.ridill.oar.core.data.firebase.FakeIosFirebase
import dev.ridill.oar.core.domain.model.DataError
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.remoteConfig.RemoteConfig
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSError
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorNotConnectedToInternet
import platform.Foundation.NSURLErrorTimedOut
import platform.Foundation.NSUnderlyingErrorKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class IosFirebaseRemoteConfigServiceTest {

    private val firebase = FakeIosFirebase()
    private val service = IosFirebaseRemoteConfigService(firebase)

    @Test
    fun init_setsAndroidsFetchTimeout() {
        service.init()

        assertEquals(30L, firebase.fetchTimeoutSeconds)
    }

    @Test
    fun fetch_passesTheIntervalAndSucceeds() = runTest {
        val result = service.fetch(interval = 0)

        assertIs<Result.Success<Unit, *>>(result)
        assertEquals(listOf(0L), firebase.fetchIntervals)
    }

    @Test
    fun fetch_offline_isNoInternet() = runTest {
        firebase.fetchError = urlError(NSURLErrorNotConnectedToInternet)

        assertEquals(DataError.Network.NO_INTERNET, errorOf(service.fetch()))
    }

    @Test
    fun fetch_timeoutWrappedByFirebase_isRequestTimeout() = runTest {
        firebase.fetchError = NSError.errorWithDomain(
            domain = "com.google.remoteconfig.ErrorDomain",
            code = 8001,
            userInfo = mapOf<Any?, Any?>(NSUnderlyingErrorKey to urlError(NSURLErrorTimedOut))
        )

        assertEquals(DataError.Network.REQUEST_TIMEOUT, errorOf(service.fetch()))
    }

    @Test
    fun fetch_otherFirebaseError_isUnknown() = runTest {
        firebase.fetchError = NSError.errorWithDomain(
            domain = "com.google.remoteconfig.ErrorDomain",
            code = 8002,
            userInfo = null
        )

        assertEquals(DataError.Network.UNKNOWN, errorOf(service.fetch()))
    }

    @Test
    fun activate_returnsWhetherValuesChanged() = runTest {
        firebase.activateChanged = true

        assertEquals(Result.Success<Boolean, DataError>(true), service.activate())
    }

    @Test
    fun getConfig_readsAndroidsKeys() {
        firebase.strings["website_url"] = "https://example.com"
        firebase.strings["privacy_policy_url"] = "https://example.com/privacy"
        firebase.booleans["delete_account_feature_enabled"] = true

        assertEquals(
            RemoteConfig(
                websiteUrl = "https://example.com",
                privacyPolicyUrl = "https://example.com/privacy",
                deleteAccountFeatureEnabled = true
            ),
            service.getConfig()
        )
    }

    @Test
    fun getConfig_beforeAnyFetch_matchesTheLocalStandIn() {
        assertEquals(DefaultRemoteConfigService().getConfig(), service.getConfig())
    }

    private fun urlError(code: Long) = NSError.errorWithDomain(
        domain = NSURLErrorDomain,
        code = code,
        userInfo = null
    )

    private fun errorOf(result: Result<*, DataError>): DataError =
        assertIs<Result.Error<*, DataError>>(result).error
}
