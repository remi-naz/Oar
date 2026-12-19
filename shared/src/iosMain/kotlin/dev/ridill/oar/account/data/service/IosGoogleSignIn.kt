package dev.ridill.oar.account.data.service

import platform.Foundation.NSError

/**
 * The Google Sign-In calls the shared code needs on iOS. The host app implements it in Swift with
 * GoogleSignIn-iOS and passes it to `initOarKoin`, or passes nil when Google sign-in is not
 * configured (no `CLIENT_ID` in `GoogleService-Info.plist`). Callbacks may arrive on any thread.
 * Public for Swift.
 */
interface IosGoogleSignIn {

    /** Shows Google's sign-in. [cancelled] is true when the user closed it. */
    fun signIn(onResult: (user: IosGoogleUser?, error: NSError?, cancelled: Boolean) -> Unit)

    /** Restores the account signed in on an earlier launch, without UI; null user when there is none. */
    fun restorePreviousSignIn(onResult: (user: IosGoogleUser?, error: NSError?) -> Unit)

    /** The OAuth scopes the current user has granted; empty when nobody is signed in. */
    fun grantedScopes(): List<String>

    /**
     * Asks the user to grant [scope], signing in first if nobody is. [granted] is true when the
     * scope is granted afterwards; [cancelled] is true when the user closed the screen.
     */
    fun addScope(scope: String, onResult: (granted: Boolean, error: NSError?, cancelled: Boolean) -> Unit)

    /** An access token refreshed if needed. Never stored: ask again for each request. */
    fun freshAccessToken(onResult: (token: String?, error: NSError?) -> Unit)

    /** Forgets the signed-in user on this device, as Credential Manager's clear does on Android. */
    fun signOut()

    /** Revokes the app's access to the account, then signs out. */
    fun disconnect(onComplete: (error: NSError?) -> Unit)
}

/** The Google account a sign-in returned. Public for Swift. */
class IosGoogleUser(
    val idToken: String,
    val accessToken: String,
    val email: String
)
