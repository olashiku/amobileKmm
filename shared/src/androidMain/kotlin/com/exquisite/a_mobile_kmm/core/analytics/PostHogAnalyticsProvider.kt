package com.exquisite.a_mobile_kmm.core.analytics

import android.content.Context
import com.exquisite.a_mobile_kmm.core.BuildKonfig
import com.posthog.PostHog
import com.posthog.android.PostHogAndroid
import com.posthog.android.PostHogAndroidConfig

/**
 * Android PostHog implementation. Created eagerly by Koin at app start (see platformModule).
 */
class PostHogAnalyticsProvider(context: Context) : AnalyticsProvider {

    init {
        val config = PostHogAndroidConfig(
            projectToken = BuildKonfig.POSTHOG_API_KEY,
            host = BuildKonfig.POSTHOG_HOST,
        ).apply {
            debug = BuildKonfig.IS_DEBUG
            // Single-Activity Compose app: Activity-based screen views are meaningless.
            // Screens are tracked from the NavController instead (TrackScreenViews).
            captureScreenViews = false
            captureApplicationLifecycleEvents = true // Application Installed/Updated/Opened/Backgrounded
            captureDeepLinks = true

            // Stuck-customer signals
            captureRageClicks = true // $rageclick: 4 rapid taps on the same target
            captureDeadClicks = true // $dead_click: tap with no UI response for 3s
            captureElementInteractions = true // $autocapture taps (no text/input values are sent)

            // Crash / exception tracking
            errorTrackingConfig.autoCapture = true

            // Session replay — also needs to be enabled in PostHog project settings.
            // All text inputs and images are masked by default (passwords, card details, ID uploads).
            sessionReplay = true
            sessionReplayConfig.maskAllTextInputs = true
            sessionReplayConfig.maskAllImages = true
        }
        PostHogAndroid.setup(context, config)
    }

    override fun capture(event: String, properties: Map<String, Any>) =
        PostHog.capture(event = event, properties = properties)

    override fun screen(screenName: String, properties: Map<String, Any>) =
        PostHog.screen(screenTitle = screenName, properties = properties)

    override fun identify(distinctId: String, userProperties: Map<String, Any>) =
        PostHog.identify(distinctId = distinctId, userProperties = userProperties)

    override fun registerSuperProperty(key: String, value: Any) = PostHog.register(key, value)

    override fun reset() = PostHog.reset()

    override fun flush() = PostHog.flush()
}
