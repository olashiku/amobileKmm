package com.exquisite.a_mobile_kmm.feature.profile_and_settings.data.remote.response

import kotlinx.serialization.Serializable

@Serializable
data class SubmitFeedbackResponseDto(
    val responseMessage: String = "",
    val responseCode: String = ""
)
