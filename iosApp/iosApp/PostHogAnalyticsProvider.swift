import Foundation
import PostHog
import Shared

/// iOS implementation of the shared Kotlin `AnalyticsProvider` interface, backed by posthog-ios 3.x.
/// (posthog-ios 4.x requires Xcode 26 / Swift tools 6.2 — upgrade when the team moves to Xcode 26.)
/// Passed to Kotlin in `InitKoinKt.doInitKoin(analyticsProvider:)`.
final class PostHogAnalyticsProvider: NSObject, AnalyticsProvider {

    /// Returns nil when no API key is configured (analytics disabled).
    static func makeIfConfigured() -> PostHogAnalyticsProvider? {
        let apiKey = AnalyticsConfig.shared.apiKey
        guard !apiKey.isEmpty else {
            print("Analytics: POSTHOG_API_KEY not set - analytics disabled")
            return nil
        }
        return PostHogAnalyticsProvider(apiKey: apiKey, host: AnalyticsConfig.shared.host)
    }

    private init(apiKey: String, host: String) {
        let config = PostHogConfig(projectToken: apiKey, host: host)
        config.debug = AnalyticsConfig.shared.isDebug
        // Compose renders into a single UIViewController, so UIKit screen views are meaningless.
        // Screens are tracked from the shared NavController instead.
        config.captureScreenViews = false
        config.captureApplicationLifecycleEvents = true

        // Stuck-customer signals ($rageclick is on by default on iOS)
        config.captureElementInteractions = true

        // Crash tracking
        config.errorTrackingConfig.autoCapture = true

        // Session replay — also needs to be enabled in PostHog project settings.
        config.sessionReplay = true
        config.sessionReplayConfig.maskAllTextInputs = true
        config.sessionReplayConfig.maskAllImages = true
        // Compose draws with Metal, not UIKit views, so wireframe replay would be blank.
        config.sessionReplayConfig.screenshotMode = true

        PostHogSDK.shared.setup(config)
        super.init()
    }

    func capture(event: String, properties: [String: Any]) {
        PostHogSDK.shared.capture(event, properties: properties)
    }

    func screen(screenName: String, properties: [String: Any]) {
        PostHogSDK.shared.screen(screenName, properties: properties)
    }

    func identify(distinctId: String, userProperties: [String: Any]) {
        PostHogSDK.shared.identify(distinctId, userProperties: userProperties)
    }

    func registerSuperProperty(key: String, value: Any) {
        PostHogSDK.shared.register([key: value])
    }

    func reset() {
        PostHogSDK.shared.reset()
    }

    func flush() {
        PostHogSDK.shared.flush()
    }
}
