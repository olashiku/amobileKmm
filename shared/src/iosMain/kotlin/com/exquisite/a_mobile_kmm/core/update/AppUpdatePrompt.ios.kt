package com.exquisite.a_mobile_kmm.core.update

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.exquisite.a_mobile_kmm.core.network.HttpClientFactory
import io.ktor.client.engine.HttpClientEngine
import org.koin.compose.koinInject
import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.UIKit.UIApplication

@Composable
actual fun AppUpdatePrompt() {
    val engine: HttpClientEngine = koinInject()
    val checker = remember { AppStoreUpdateChecker(HttpClientFactory.createHttpClientFullUtl(engine)) }
    var state: UpdateState by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }

    LaunchedEffect(Unit) {
        state = UpdateState.Checking
        state = checker.check(
            bundleId = appBundleId(),
            currentVersion = currentAppVersion(),
        )
    }

    val available = state as? UpdateState.Available ?: return
    UpdateAvailableDialog(
        state = available,
        onUpdate = {
            openAppStore(available.appStoreUrl)
            state = UpdateState.Idle
        },
        onDismiss = { state = UpdateState.Idle },
    )
}

actual fun currentAppVersion(): String =
    NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String
        ?: ""

actual fun appBundleId(): String =
    NSBundle.mainBundle.bundleIdentifier ?: ""

actual fun openAppStore(url: String) {
    val nsUrl = NSURL.URLWithString(url) ?: return
    UIApplication.sharedApplication.openURL(
        url = nsUrl,
        options = emptyMap<Any?, Any>(),
        completionHandler = null,
    )
}
