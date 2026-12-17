package dev.ridill.oar.core.data.remoteConfig

import dev.ridill.oar.core.data.firebase.IosFirebase
import dev.ridill.oar.core.domain.model.DataError
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.remoteConfig.RemoteConfig
import dev.ridill.oar.core.domain.remoteConfig.RemoteConfigService
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_no_internet_connection
import dev.ridill.oar.shared.resources.error_request_timeout
import dev.ridill.oar.shared.resources.error_unknown
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSError
import platform.Foundation.NSURLErrorCannotConnectToHost
import platform.Foundation.NSURLErrorCannotFindHost
import platform.Foundation.NSURLErrorDNSLookupFailed
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorNetworkConnectionLost
import platform.Foundation.NSURLErrorNotConnectedToInternet
import platform.Foundation.NSURLErrorTimedOut
import platform.Foundation.NSUnderlyingErrorKey
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds

/**
 * [RemoteConfigService] backed by Firebase Remote Config through the host app, with the keys and
 * fetch timeout of `FirebaseRemoteConfigService` on Android.
 */
internal class IosFirebaseRemoteConfigService(
    private val firebase: IosFirebase
) : RemoteConfigService {

    override fun init() {
        firebase.setRemoteConfigFetchTimeout(DEFAULT_FETCH_TIMEOUT.inWholeSeconds)
    }

    override suspend fun fetch(interval: Long): Result<Unit, DataError> {
        logI(TAG) { "fetch() called with: interval = $interval" }
        val error = suspendCancellableCoroutine { continuation ->
            firebase.fetchRemoteConfig(interval) { error ->
                if (continuation.isActive) continuation.resume(error)
            }
        }
        return if (error == null) Result.Success(Unit) else failure(error)
    }

    override suspend fun activate(): Result<Boolean, DataError> {
        logI(TAG) { "activate() called" }
        val (changed, error) = suspendCancellableCoroutine { continuation ->
            firebase.activateRemoteConfig { changed, error ->
                if (continuation.isActive) continuation.resume(changed to error)
            }
        }
        return if (error == null) Result.Success(changed) else failure(error)
    }

    override fun getConfig(): RemoteConfig = RemoteConfig(
        websiteUrl = firebase.remoteConfigString(Keys.WEBSITE_URL),
        privacyPolicyUrl = firebase.remoteConfigString(Keys.PRIVACY_POLICY_URL),
        deleteAccountFeatureEnabled = firebase.remoteConfigBoolean(
            Keys.DELETE_ACCOUNT_FEATURE_ENABLED
        )
    )

    private fun failure(error: NSError): Result.Error<Nothing, DataError> {
        logW(TAG) { "Remote Config call failed: ${error.domain} ${error.code}" }
        return networkErrorFor(error)
    }

    /** The keys `FirebaseRemoteConfigService` reads on Android. Never rename them. */
    internal object Keys {
        const val WEBSITE_URL = "website_url"
        const val PRIVACY_POLICY_URL = "privacy_policy_url"
        const val DELETE_ACCOUNT_FEATURE_ENABLED = "delete_account_feature_enabled"
    }

    private companion object {
        const val TAG = "IosFirebaseRemoteConfigService"
        val DEFAULT_FETCH_TIMEOUT = 30.seconds
    }
}

/**
 * Maps a failed Firebase call to the errors Android's `tryNetworkCall` gives. Firebase wraps
 * network failures, so the error it wraps is checked too.
 */
internal fun networkErrorFor(error: NSError): Result.Error<Nothing, DataError> {
    val urlError = urlErrorOf(error)
    return when (urlError?.code) {
        NSURLErrorTimedOut -> Result.Error(
            DataError.Network.REQUEST_TIMEOUT,
            UiText.StringResource(Res.string.error_request_timeout)
        )

        NSURLErrorNotConnectedToInternet,
        NSURLErrorNetworkConnectionLost,
        NSURLErrorCannotConnectToHost,
        NSURLErrorCannotFindHost,
        NSURLErrorDNSLookupFailed -> Result.Error(
            DataError.Network.NO_INTERNET,
            UiText.StringResource(Res.string.error_no_internet_connection)
        )

        else -> Result.Error(
            DataError.Network.UNKNOWN,
            UiText.StringResource(Res.string.error_unknown)
        )
    }
}

private fun urlErrorOf(error: NSError): NSError? {
    if (error.domain == NSURLErrorDomain) return error
    val underlying = error.userInfo[NSUnderlyingErrorKey] as? NSError ?: return null
    return urlErrorOf(underlying)
}
