import FirebaseAuth
import FirebaseCore
import FirebaseCrashlytics
import FirebaseRemoteConfig
import Foundation
import Shared

/// Gives the shared code Crashlytics, Remote Config and Auth through the Firebase Apple SDK, as the
/// Android app's FirebaseCrashlyticsManager, FirebaseRemoteConfigService and FirebaseAuthService do.
final class OarFirebase: IosFirebase {

    /// Configures Firebase and returns it, or nil when GoogleService-Info.plist is not in the app,
    /// such as in CI or a checkout without it. The shared code then uses its local stand-ins.
    static func configure() -> OarFirebase? {
        guard Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist") != nil else {
            return nil
        }
        FirebaseApp.configure()
        return OarFirebase()
    }

    private var remoteConfig: FirebaseRemoteConfig.RemoteConfig { FirebaseRemoteConfig.RemoteConfig.remoteConfig() }

    func recordError(name: String, reason: String, stackTrace: [String]) {
        let model = ExceptionModel(name: name, reason: reason)
        model.stackTrace = stackTrace.map { StackFrame(symbol: $0, file: "", line: 0) }
        Crashlytics.crashlytics().record(exceptionModel: model)
    }

    func setRemoteConfigFetchTimeout(seconds: Int64) {
        let settings = RemoteConfigSettings()
        settings.fetchTimeout = TimeInterval(seconds)
        remoteConfig.configSettings = settings
    }

    func fetchRemoteConfig(intervalSeconds: Int64, onComplete: @escaping (Swift.Error?) -> Void) {
        remoteConfig.fetch(withExpirationDuration: TimeInterval(intervalSeconds)) { _, error in
            onComplete(error)
        }
    }

    func activateRemoteConfig(onComplete: @escaping (KotlinBoolean, Swift.Error?) -> Void) {
        remoteConfig.activate { changed, error in
            onComplete(KotlinBoolean(value: changed), error)
        }
    }

    func remoteConfigString(key: String) -> String {
        remoteConfig.configValue(forKey: key).stringValue
    }

    func remoteConfigBoolean(key: String) -> Bool {
        remoteConfig.configValue(forKey: key).boolValue
    }

    private var auth: Auth { Auth.auth() }

    func signInWithGoogle(idToken: String, accessToken: String, onComplete: @escaping (Swift.Error?) -> Void) {
        let credential = GoogleAuthProvider.credential(withIDToken: idToken, accessToken: accessToken)
        auth.signIn(with: credential) { _, error in onComplete(error) }
    }

    func currentUser() -> IosFirebaseUser? {
        auth.currentUser.map(Self.iosUser)
    }

    func addAuthStateListener(onChange: @escaping (IosFirebaseUser?) -> Void) -> Any {
        auth.addStateDidChangeListener { _, user in onChange(user.map(Self.iosUser)) }
    }

    func removeAuthStateListener(handle: Any) {
        guard let handle = handle as? AuthStateDidChangeListenerHandle else { return }
        auth.removeStateDidChangeListener(handle)
    }

    func signOutOfFirebase() -> Swift.Error? {
        do {
            try auth.signOut()
            return nil
        } catch {
            return error
        }
    }

    func deleteCurrentUser(onComplete: @escaping (Swift.Error?) -> Void) {
        guard let user = auth.currentUser else {
            onComplete(nil)
            return
        }
        user.delete { error in onComplete(error) }
    }

    private static func iosUser(_ user: User) -> IosFirebaseUser {
        IosFirebaseUser(
            uid: user.uid,
            email: user.email ?? "",
            displayName: user.displayName ?? "",
            photoUrl: user.photoURL?.absoluteString ?? ""
        )
    }
}
