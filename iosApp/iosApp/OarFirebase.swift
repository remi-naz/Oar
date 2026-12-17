import FirebaseCore
import FirebaseCrashlytics
import FirebaseRemoteConfig
import Foundation
import Shared

/// Gives the shared code Crashlytics and Remote Config through the Firebase Apple SDK, as the
/// Android app's FirebaseCrashlyticsManager and FirebaseRemoteConfigService do.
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
}
