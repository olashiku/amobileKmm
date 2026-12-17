package com.exquisite.a_mobile_kmm.core.analytics

/**
 * Central catalogue of event names. Use snake_case "object_action" naming so events group
 * nicely in PostHog. Add new events here instead of hard-coding strings in screens.
 */
object AnalyticsEvents {
    // Navigation / engagement
    const val SCREEN_LEFT = "screen_left"

    // Friction signals — these are what we use to detect stuck customers
    const val ERROR_SHOWN = "error_shown"
    const val WARNING_SHOWN = "warning_shown"
    const val API_ERROR = "api_error"
    const val API_NETWORK_FAILURE = "api_network_failure"

    // Auth
    const val LOGIN_SUCCEEDED = "login_succeeded"
    const val LOGGED_OUT = "logged_out"
}

object AnalyticsProps {
    const val SCREEN = "screen"
    const val PREVIOUS_SCREEN = "previous_screen"
    const val DURATION_MS = "duration_ms"
    const val MESSAGE = "message"
    const val ENDPOINT = "endpoint"
    const val METHOD = "method"
    const val STATUS_CODE = "status_code"
    const val ERROR_TYPE = "error_type"
    const val ROLE = "role"
    const val PLATFORM = "platform"
    const val ENVIRONMENT = "environment"
}
