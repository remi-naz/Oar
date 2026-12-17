package dev.ridill.oar.core.data.firebase

import platform.Foundation.NSError

/**
 * The Firebase calls the shared code needs on iOS. The host app implements it in Swift with the
 * Firebase Apple SDK and passes it to `initOarKoin`, since the shared framework does not link
 * Firebase itself. Public for Swift.
 */
interface IosFirebase {

    /** Records a non-fatal error in Crashlytics, built from a Kotlin throwable. */
    fun recordError(name: String, reason: String, stackTrace: List<String>)

    /** Sets how long a Remote Config fetch may take. */
    fun setRemoteConfigFetchTimeout(seconds: Long)

    /** Fetches Remote Config if the last fetch is older than [intervalSeconds]; 0 always fetches. */
    fun fetchRemoteConfig(intervalSeconds: Long, onComplete: (error: NSError?) -> Unit)

    /** Activates the last fetched Remote Config; [onComplete] says whether any value changed. */
    fun activateRemoteConfig(onComplete: (changed: Boolean, error: NSError?) -> Unit)

    /** The active Remote Config string for [key], or an empty string when it has none. */
    fun remoteConfigString(key: String): String

    /** The active Remote Config boolean for [key], or false when it has none. */
    fun remoteConfigBoolean(key: String): Boolean
}
