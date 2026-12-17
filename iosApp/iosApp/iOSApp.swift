import SwiftUI
import Shared


class AppDelegate: NSObject, UIApplicationDelegate {

    func application(_ application: UIApplication,
                     didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey : Any]? = nil) -> Bool {

        // Koin start-up is not throwing. Analytics is passed in (nil = disabled when no API key is set).
        InitKoinKt.doInitKoin(analyticsProvider: PostHogAnalyticsProvider.makeIfConfigured())
        print("✅ Koin initialized")
        return true
    }
}
@main
struct iOSApp: App {

    @UIApplicationDelegateAdaptor(AppDelegate.self) var delegate

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
