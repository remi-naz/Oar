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
}
