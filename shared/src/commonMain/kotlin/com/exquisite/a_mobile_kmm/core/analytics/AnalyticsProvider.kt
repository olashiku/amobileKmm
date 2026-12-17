package com.exquisite.a_mobile_kmm.core.analytics

/**
 * Platform bridge to the analytics backend (PostHog).
 *
 * - Android: implemented in androidMain with the posthog-android SDK.
 * - iOS: implemented in Swift (iosApp/PostHogAnalyticsProvider.swift) with the posthog-ios SDK
 *   and handed to Kotlin via `doInitKoin(analyticsProvider:)`.
 *
 * Keep the signatures simple (no default args, no generics) so they map cleanly to a Swift protocol.
 * Shared code should not call this directly — use [AnalyticsTracker].
 */
interface AnalyticsProvider {
    fun capture(event: String, properties: Map<String, Any>)
    fun screen(screenName: String, properties: Map<String, Any>)
    fun identify(distinctId: String, userProperties: Map<String, Any>)
    fun registerSuperProperty(key: String, value: Any)
    fun reset()
    fun flush()
}

/** Used when no provider is configured (e.g. missing API key, previews, tests). */
object NoOpAnalyticsProvider : AnalyticsProvider {
    override fun capture(event: String, properties: Map<String, Any>) = Unit
    override fun screen(screenName: String, properties: Map<String, Any>) = Unit
    override fun identify(distinctId: String, userProperties: Map<String, Any>) = Unit
    override fun registerSuperProperty(key: String, value: Any) = Unit
    override fun reset() = Unit
    override fun flush() = Unit
}
