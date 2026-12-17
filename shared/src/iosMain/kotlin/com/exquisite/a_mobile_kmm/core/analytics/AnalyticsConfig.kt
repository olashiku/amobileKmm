package com.exquisite.a_mobile_kmm.core.analytics

import com.exquisite.a_mobile_kmm.core.BuildKonfig

/** Exposes PostHog settings to Swift (BuildKonfig itself is internal to the framework). */
object AnalyticsConfig {
    val apiKey: String get() = BuildKonfig.POSTHOG_API_KEY
    val host: String get() = BuildKonfig.POSTHOG_HOST
    val isDebug: Boolean get() = BuildKonfig.IS_DEBUG
}
