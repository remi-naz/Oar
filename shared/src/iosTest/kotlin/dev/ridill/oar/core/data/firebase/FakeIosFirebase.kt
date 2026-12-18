package dev.ridill.oar.core.data.firebase

import platform.Foundation.NSError

/** Records what the shared code asks of Firebase and answers with the values a test sets. */
class FakeIosFirebase : IosFirebase {

    val recordedErrors = mutableListOf<Triple<String, String, List<String>>>()
    var fetchTimeoutSeconds: Long? = null
        private set
    val fetchIntervals = mutableListOf<Long>()

    var fetchError: NSError? = null
    var activateChanged: Boolean = false
    var activateError: NSError? = null
    val strings = mutableMapOf<String, String>()
    val booleans = mutableMapOf<String, Boolean>()

    override fun recordError(name: String, reason: String, stackTrace: List<String>) {
        recordedErrors += Triple(name, reason, stackTrace)
    }

    override fun setRemoteConfigFetchTimeout(seconds: Long) {
        fetchTimeoutSeconds = seconds
    }

    override fun fetchRemoteConfig(intervalSeconds: Long, onComplete: (error: NSError?) -> Unit) {
        fetchIntervals += intervalSeconds
        onComplete(fetchError)
    }

    override fun activateRemoteConfig(onComplete: (changed: Boolean, error: NSError?) -> Unit) {
        onComplete(activateChanged, activateError)
    }

    override fun remoteConfigString(key: String): String = strings[key].orEmpty()

    override fun remoteConfigBoolean(key: String): Boolean = booleans[key] ?: false

    var user: IosFirebaseUser? = null
        set(value) {
            field = value
            authListeners.values.forEach { it(value) }
        }
    val signIns = mutableListOf<Pair<String, String>>()
    var signInError: NSError? = null
    var signOutError: NSError? = null
    var deleteError: NSError? = null
    private val authListeners = mutableMapOf<Int, (IosFirebaseUser?) -> Unit>()
    private var nextListener = 0
    val authListenerCount: Int get() = authListeners.size

    override fun signInWithGoogle(idToken: String, accessToken: String, onComplete: (error: NSError?) -> Unit) {
        signIns += idToken to accessToken
        if (signInError == null) user = IosFirebaseUser("uid", "someone@example.com", "Someone", "")
        onComplete(signInError)
    }

    override fun currentUser(): IosFirebaseUser? = user

    override fun addAuthStateListener(onChange: (user: IosFirebaseUser?) -> Unit): Any {
        val handle = nextListener++
        authListeners[handle] = onChange
        onChange(user)
        return handle
    }

    override fun removeAuthStateListener(handle: Any) {
        authListeners.remove(handle)
    }

    override fun signOutOfFirebase(): NSError? {
        if (signOutError == null) user = null
        return signOutError
    }

    override fun deleteCurrentUser(onComplete: (error: NSError?) -> Unit) {
        if (deleteError == null) user = null
        onComplete(deleteError)
    }
}
