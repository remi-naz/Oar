package dev.ridill.oar.account.data.service

import platform.Foundation.NSError

/** A Google Sign-In that answers with the values a test sets. */
class FakeIosGoogleSignIn : IosGoogleSignIn {

    var user: IosGoogleUser? = null
    var scopes: List<String> = emptyList()
    var signInError: NSError? = null
    var signInCancelled = false
    var accessToken: String? = "access-token"
    var tokenError: NSError? = null
    var grantScopeOnRequest = true
    var signOutCount = 0
        private set
    val requestedScopes = mutableListOf<String>()

    override fun signIn(onResult: (user: IosGoogleUser?, error: NSError?, cancelled: Boolean) -> Unit) {
        if (signInError == null && !signInCancelled) user = IosGoogleUser("id-token", "access-token", "someone@example.com")
        onResult(user.takeUnless { signInCancelled || signInError != null }, signInError, signInCancelled)
    }

    override fun restorePreviousSignIn(onResult: (user: IosGoogleUser?, error: NSError?) -> Unit) =
        onResult(user, null)

    override fun grantedScopes(): List<String> = if (user == null) emptyList() else scopes

    override fun addScope(scope: String, onResult: (granted: Boolean, error: NSError?, cancelled: Boolean) -> Unit) {
        requestedScopes += scope
        if (grantScopeOnRequest) scopes = scopes + scope
        onResult(grantScopeOnRequest, null, !grantScopeOnRequest)
    }

    override fun freshAccessToken(onResult: (token: String?, error: NSError?) -> Unit) =
        onResult(accessToken.takeIf { tokenError == null }, tokenError)

    override fun signOut() {
        signOutCount++
        user = null
    }

    override fun disconnect(onComplete: (error: NSError?) -> Unit) {
        signOut()
        scopes = emptyList()
        onComplete(null)
    }
}
