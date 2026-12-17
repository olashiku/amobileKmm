package com.exquisite.a_mobile_kmm

import com.exquisite.a_mobile_kmm.core.analytics.AnalyticsProvider
import com.exquisite.a_mobile_kmm.core.di.initKoin
import org.koin.dsl.module

/**
 * Helper function for iOS to initialize Koin
 * Called from Swift AppDelegate before any other initialization.
 *
 * @param analyticsProvider Swift PostHog implementation (PostHogAnalyticsProvider.swift),
 *   or null to disable analytics.
 */
fun doInitKoin(analyticsProvider: AnalyticsProvider?) {
    initKoin {
        if (analyticsProvider != null) {
            modules(module { single<AnalyticsProvider> { analyticsProvider } })
        }
    }
}
