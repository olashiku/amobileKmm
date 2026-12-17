package com.exquisite.a_mobile_kmm.core.platformUtils

expect fun openUrl(url: String)

/** Returns "ANDROID" or "IOS" depending on the running platform. */
expect fun currentPlatformName(): String
