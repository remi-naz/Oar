package dev.ridill.oar.account.data.service

import okio.IOException
import platform.Foundation.NSError
import platform.Foundation.NSURLErrorDomain

/**
 * An error from Firebase Auth or Google Sign-In as a Kotlin throwable. Network failures become
 * [IOException], so `tryNetworkCall` shows "no internet" for them, as on Android.
 */
internal fun NSError.toThrowable(): Throwable =
    if (isNetworkError()) IOException(localizedDescription)
    else IosAuthException(domain.orEmpty(), code, localizedDescription)

private fun NSError.isNetworkError(): Boolean =
    domain == NSURLErrorDomain ||
            (domain == FIREBASE_AUTH_ERROR_DOMAIN && code == FIREBASE_AUTH_NETWORK_ERROR) ||
            (userInfo["NSUnderlyingError"] as? NSError)?.isNetworkError() == true

internal class IosAuthException(val domain: String, val code: Long, message: String) :
    Exception(message)

/** The user closed Google's sign-in or consent screen. */
internal class SignInCancelledException : Exception("Sign-in was cancelled")

private const val FIREBASE_AUTH_ERROR_DOMAIN = "FIRAuthErrorDomain"
private const val FIREBASE_AUTH_NETWORK_ERROR = 17020L
