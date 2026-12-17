package com.exquisite.a_mobile_kmm.core.update

import androidx.compose.runtime.Composable

/**
 * Host-level update prompt.
 * - iOS: calls iTunes Lookup and shows [UpdateAvailableDialog] when a newer App Store build exists.
 * - Android: no-op (handled natively by Play In-App Updates in MainActivity).
 */
@Composable
expect fun AppUpdatePrompt()

/** Current app version as shown to the user (e.g. "1.2"). */
expect fun currentAppVersion(): String

/** App bundle identifier (iOS) — used as the iTunes Lookup key. */
expect fun appBundleId(): String

/** Deep-link into the App Store listing. */
expect fun openAppStore(url: String)
