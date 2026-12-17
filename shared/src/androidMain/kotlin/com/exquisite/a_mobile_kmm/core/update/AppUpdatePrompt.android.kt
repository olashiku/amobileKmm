package com.exquisite.a_mobile_kmm.core.update

import androidx.compose.runtime.Composable

/**
 * Android handles in-app updates via Play In-App Updates (see
 * androidApp/.../update/InAppUpdateManager.kt), so this composable is intentionally a no-op.
 */
@Composable
actual fun AppUpdatePrompt() = Unit

actual fun currentAppVersion(): String = ""

actual fun appBundleId(): String = ""

actual fun openAppStore(url: String) = Unit
