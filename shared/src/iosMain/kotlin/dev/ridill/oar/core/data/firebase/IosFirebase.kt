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

    /** Signs in to Firebase Auth with a Google account's tokens. */
    fun signInWithGoogle(idToken: String, accessToken: String, onComplete: (error: NSError?) -> Unit)

    /** The signed-in Firebase user, or null. */
    fun currentUser(): IosFirebaseUser?

    /**
     * Calls [onChange] with the current user now and on every sign-in and sign-out. Returns a
     * handle for [removeAuthStateListener].
     */
    fun addAuthStateListener(onChange: (user: IosFirebaseUser?) -> Unit): Any

    fun removeAuthStateListener(handle: Any)

    /** Signs out of Firebase Auth; the error is null when it succeeded. */
    fun signOutOfFirebase(): NSError?

    /** Deletes the signed-in Firebase user. */
    fun deleteCurrentUser(onComplete: (error: NSError?) -> Unit)
}

/** A Firebase Auth user, as the host app reads it. Empty strings for missing values. Public for Swift. */
class IosFirebaseUser(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String
)
