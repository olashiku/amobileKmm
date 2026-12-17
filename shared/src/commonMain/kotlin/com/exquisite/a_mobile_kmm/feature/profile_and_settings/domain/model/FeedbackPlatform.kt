package com.exquisite.a_mobile_kmm.feature.profile_and_settings.domain.model

import com.exquisite.a_mobile_kmm.core.platformUtils.currentPlatformName

enum class FeedbackPlatform {
    ANDROID,
    IOS,
    WEB;

    companion object {
        fun current(): FeedbackPlatform =
            entries.firstOrNull { it.name == currentPlatformName() } ?: ANDROID
    }
}
