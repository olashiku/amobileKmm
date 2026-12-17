package com.exquisite.a_mobile_kmm.core.network

expect fun isDebugBuild(): Boolean

object ApiConfig {
    val BASE_URL = getBaseUrl()

    // Timeout configurations
    // Standard timeouts for regular API calls
    const val CONNECT_TIMEOUT = 15000L
    const val REQUEST_TIMEOUT = 50000L
    const val SOCKET_TIMEOUT = 50000L

    // Extended timeouts for long-running operations (e.g., Google Virtual Try-On API)
    // Virtual Try-On takes approximately 90 seconds, so we set timeout to 120 seconds for safety margin
    const val EXTENDED_REQUEST_TIMEOUT = 120000L
    const val EXTENDED_SOCKET_TIMEOUT = 120000L
}

fun getBaseUrl(): String {
    return if (isDebugBuild()) {
        "https://u4aa5otkf0.execute-api.us-east-1.amazonaws.com/dev/"
    } else {
        "https://t9k322ri70.execute-api.us-east-1.amazonaws.com/prod/"
    }
}
