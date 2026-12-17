package com.exquisite.a_mobile_kmm.core.analytics

import kotlin.time.Clock

/**
 * The single entry point shared code uses for analytics.
 *
 * - Attaches the current screen to every event so errors / API failures can be tied to
 *   the place the customer was when they hit them.
 * - Never throws: analytics must not be able to crash the app.
 */
class AnalyticsTracker(
    private val provider: AnalyticsProvider,
    private val logEvents: Boolean = false,
) {

    var currentScreen: String? = null
        private set
    private var currentScreenEnteredAt: Long = 0L

    fun track(event: String, properties: Map<String, Any?> = emptyMap()) = safe {
        val props = withContext(properties)
        log(event, props)
        provider.capture(event, props)
    }

    /**
     * Records a screen view and a `screen_left` event (with time spent) for the previous screen.
     * Long `duration_ms` on a screen followed by app exit / back navigation is a strong
     * "customer got stuck" signal.
     */
    fun screen(name: String, properties: Map<String, Any?> = emptyMap()) = safe {
        if (name == currentScreen) return@safe
        val now = Clock.System.now().toEpochMilliseconds()
        val previous = currentScreen
        if (previous != null) {
            val leftProps: Map<String, Any> = mapOf(
                AnalyticsProps.SCREEN to previous,
                AnalyticsProps.DURATION_MS to (now - currentScreenEnteredAt),
                "next_screen" to name,
            )
            log(AnalyticsEvents.SCREEN_LEFT, leftProps)
            provider.capture(AnalyticsEvents.SCREEN_LEFT, leftProps)
        }
        currentScreen = name
        currentScreenEnteredAt = now
        val screenProps = (properties + (AnalyticsProps.PREVIOUS_SCREEN to previous)).clean()
        log("\$screen [$name]", screenProps)
        provider.screen(name, screenProps)
    }

    fun identify(userId: String, userProperties: Map<String, Any?> = emptyMap()) = safe {
        if (userId.isBlank()) return@safe
        provider.identify(userId, userProperties.clean())
    }

    fun registerSuperProperty(key: String, value: Any) = safe {
        provider.registerSuperProperty(key, value)
    }

    /** Call on logout so the next user on this device is not merged with the previous one. */
    fun reset() = safe {
        provider.reset()
    }

    fun flush() = safe { provider.flush() }

    private fun withContext(properties: Map<String, Any?>): Map<String, Any> {
        val screen = currentScreen
        val base = if (screen != null && !properties.containsKey(AnalyticsProps.SCREEN)) {
            properties + (AnalyticsProps.SCREEN to screen)
        } else properties
        return base.clean()
    }

    private fun log(event: String, properties: Map<String, Any>) {
        if (logEvents) println("Analytics: $event $properties")
    }

    private fun Map<String, Any?>.clean(): Map<String, Any> =
        buildMap { this@clean.forEach { (k, v) -> if (v != null) put(k, v) } }

    private inline fun safe(block: () -> Unit) {
        try {
            block()
        } catch (t: Throwable) {
            println("Analytics: ignored failure - ${t.message}")
        }
    }
}
