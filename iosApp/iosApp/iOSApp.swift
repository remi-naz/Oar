import SwiftUI
import Shared

@main
struct iOSApp: App {
    @Environment(\.scenePhase) private var scenePhase

    init() {
        // Once, before any shared screen, as OarApplication does on Android
        OarIosKt.doInitOarKoin()
    }

    var body: some Scene {
        WindowGroup {
            ComposeView()
                .ignoresSafeArea()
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
