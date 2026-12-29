package com.exquisite.a_mobile_kmm.core.network

import com.exquisite.a_mobile_kmm.core.BuildKonfig

// Driven by `app.isDebug` in gradle.properties.
actual fun isDebugBuild(): Boolean = BuildKonfig.IS_DEBUG
