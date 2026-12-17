package com.exquisite.a_mobile_kmm.feature.profile_and_settings.presenter.feedback

import com.exquisite.a_mobile_kmm.feature.profile_and_settings.domain.model.ProfileResponseModel

sealed class FeedbackState {
    data object Idle : FeedbackState()
    data object Loading : FeedbackState()
    data class Success(val data: ProfileResponseModel) : FeedbackState()
    data class Error(val message: String) : FeedbackState()
}
