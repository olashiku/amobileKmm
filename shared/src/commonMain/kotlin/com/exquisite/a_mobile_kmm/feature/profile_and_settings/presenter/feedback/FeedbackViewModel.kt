package com.exquisite.a_mobile_kmm.feature.profile_and_settings.presenter.feedback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exquisite.a_mobile_kmm.core.update.currentAppVersion
import com.exquisite.a_mobile_kmm.core.usecase.UseCaseResult
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.domain.model.FeedbackCategory
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.domain.model.FeedbackPlatform
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.domain.model.SubmitFeedbackRequest
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.domain.usecase.SubmitFeedbackUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FeedbackViewModel(
    private val submitFeedbackUseCase: SubmitFeedbackUseCase
) : ViewModel() {

    private val _feedbackState = MutableStateFlow<FeedbackState>(FeedbackState.Idle)
    val feedbackState = _feedbackState.asStateFlow()

    /**
     * Platform and app version are resolved automatically from the running device.
     */
    fun submitFeedback(rating: Int, category: FeedbackCategory, message: String) {
        val request = SubmitFeedbackRequest(
            rating = rating,
            category = category,
            message = message.trim(),
            platform = FeedbackPlatform.current(),
            appVersion = currentAppVersion()
        )
        viewModelScope.launch {
            _feedbackState.value = FeedbackState.Loading
            submitFeedbackUseCase.invoke(request).collect { response ->
                when (response) {
                    is UseCaseResult.Success -> _feedbackState.value = FeedbackState.Success(response.data)
                    is UseCaseResult.Error -> _feedbackState.value = FeedbackState.Error(response.message)
                }
            }
        }
    }

    fun resetState() {
        _feedbackState.value = FeedbackState.Idle
    }
}
