package com.exquisite.a_mobile_kmm.feature.profile_and_settings.domain.model

data class SubmitFeedbackRequest(
    val rating: Int,
    val category: FeedbackCategory,
    val message: String,
    val platform: FeedbackPlatform,
    val appVersion: String
)
