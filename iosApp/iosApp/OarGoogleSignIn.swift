import Foundation
import GoogleSignIn
import Shared
import UIKit

/// Gives the shared code Google sign-in and Drive access through GoogleSignIn-iOS, as Credential
/// Manager and Google Identity Services do on Android. Access tokens are refreshed on every request
/// and never stored by the app.
final class OarGoogleSignIn: IosGoogleSignIn {

    /// Configures Google Sign-In with the CLIENT_ID in GoogleService-Info.plist, or returns nil when
    /// there is none, such as in CI. The shared code then stays signed out.
    static func configure() -> OarGoogleSignIn? {
        guard let path = Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist"),
              let plist = NSDictionary(contentsOfFile: path),
              let clientID = plist["CLIENT_ID"] as? String,
              !clientID.isEmpty
        else {
            return nil
        }
        GIDSignIn.sharedInstance.configuration = GIDConfiguration(clientID: clientID)
        return OarGoogleSignIn()
    }

    /// Hands the sign-in redirect back to Google Sign-In; true when it was one.
    static func handle(url: URL) -> Bool {
        GIDSignIn.sharedInstance.handle(url)
    }

    private var signIn: GIDSignIn { GIDSignIn.sharedInstance }

    func signIn(onResult: @escaping (IosGoogleUser?, Swift.Error?, KotlinBoolean) -> Void) {
        DispatchQueue.main.async {
            guard let presenter = Self.topViewController() else {
                onResult(nil, Self.noPresenterError, KotlinBoolean(value: false))
                return
            }
            self.signIn.signIn(withPresenting: presenter) { result, error in
                onResult(result.flatMap { Self.iosUser($0.user) }, error, KotlinBoolean(value: Self.isCancel(error)))
            }
        }
    }

    func restorePreviousSignIn(onResult: @escaping (IosGoogleUser?, Swift.Error?) -> Void) {
        DispatchQueue.main.async {
            if let user = self.signIn.currentUser {
                onResult(Self.iosUser(user), nil)
                return
            }
            guard self.signIn.hasPreviousSignIn() else {
                onResult(nil, nil)
                return
            }
            self.signIn.restorePreviousSignIn { user, error in
                onResult(user.flatMap(Self.iosUser), error)
            }
        }
    }

    func grantedScopes() -> [String] {
        signIn.currentUser?.grantedScopes ?? []
    }

    func addScope(scope: String, onResult: @escaping (KotlinBoolean, Swift.Error?, KotlinBoolean) -> Void) {
        DispatchQueue.main.async {
            guard let presenter = Self.topViewController() else {
                onResult(KotlinBoolean(value: false), Self.noPresenterError, KotlinBoolean(value: false))
                return
            }
            let completion: (GIDSignInResult?, Swift.Error?) -> Void = { result, error in
                if (error as NSError?)?.code == GIDSignInError.scopesAlreadyGranted.rawValue {
                    onResult(KotlinBoolean(value: true), nil, KotlinBoolean(value: false))
                    return
                }
                let granted = result?.user.grantedScopes?.contains(scope) ?? false
                onResult(KotlinBoolean(value: granted), error, KotlinBoolean(value: Self.isCancel(error)))
            }
            if let user = self.signIn.currentUser {
                user.addScopes([scope], presenting: presenter, completion: completion)
            } else {
                self.signIn.signIn(withPresenting: presenter, hint: nil, additionalScopes: [scope], completion: completion)
            }
        }
    }

    func freshAccessToken(onResult: @escaping (String?, Swift.Error?) -> Void) {
        DispatchQueue.main.async {
            guard let user = self.signIn.currentUser else {
                onResult(nil, nil)
                return
            }
            user.refreshTokensIfNeeded { user, error in
                onResult(user?.accessToken.tokenString, error)
            }
        }
    }

    func signOut() {
        DispatchQueue.main.async { self.signIn.signOut() }
    }

    func disconnect(onComplete: @escaping (Swift.Error?) -> Void) {
        DispatchQueue.main.async {
            self.signIn.disconnect { error in onComplete(error) }
        }
    }

    private static func iosUser(_ user: GIDGoogleUser) -> IosGoogleUser? {
        guard let idToken = user.idToken?.tokenString else { return nil }
        return IosGoogleUser(
            idToken: idToken,
            accessToken: user.accessToken.tokenString,
            email: user.profile?.email ?? ""
        )
    }

    private static func isCancel(_ error: Swift.Error?) -> Bool {
        (error as NSError?)?.code == GIDSignInError.canceled.rawValue
    }

    private static let noPresenterError = NSError(
        domain: "dev.ridill.oar.signin",
        code: 1,
        userInfo: [NSLocalizedDescriptionKey: "No screen to show Google sign-in on"]
    )

    /// The view controller on top, so Google's screens show over any sheet that is open.
    private static func topViewController() -> UIViewController? {
        let window = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap { $0.windows }
            .first { $0.isKeyWindow }
        var top = window?.rootViewController
        while let presented = top?.presentedViewController {
            top = presented
        }
        return top
    }
}
