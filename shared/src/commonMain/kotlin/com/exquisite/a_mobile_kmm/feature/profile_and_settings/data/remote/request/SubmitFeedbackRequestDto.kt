package com.exquisite.a_mobile_kmm.feature.profile_and_settings.data.remote.request

import kotlinx.serialization.Serializable

@Serializable
data class SubmitFeedbackRequestDto(
    val rating: Int,
    val category: String,
    val message: String,
    val platform: String,
    val appVersion: String
)
