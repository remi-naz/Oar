import SwiftUI
import Shared
import UserNotifications

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) private var appDelegate
    @Environment(\.scenePhase) private var scenePhase

    init() {
        // Once, before any shared screen, as OarApplication does on Android
        OarIosKt.doInitOarKoin(firebase: OarFirebase.configure(), googleSignIn: OarGoogleSignIn.configure())
    }

    var body: some Scene {
        WindowGroup {
            ComposeView()
                .ignoresSafeArea()
                // Google sign-in returns here through the reversed client ID URL scheme
                .onOpenURL { url in _ = OarGoogleSignIn.handle(url: url) }
        }
        .onChange(of: scenePhase) { _, phase in
            // Completes an overdue cycle and sets the reminders again, as Android's
            // receivers and workers do in the background
            if phase == .active {
                OarIosKt.onOarAppForeground()
            }
        }
    }
}

/// Hosts the shared Compose UI.
struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

/// Shows notifications while the app is open too. The cycle completion notification is posted
/// when the app comes to the foreground, and iOS hides it otherwise.
final class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        UNUserNotificationCenter.current().delegate = self
        return true
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification
    ) async -> UNNotificationPresentationOptions {
        [.banner, .list, .sound]
    }
}
