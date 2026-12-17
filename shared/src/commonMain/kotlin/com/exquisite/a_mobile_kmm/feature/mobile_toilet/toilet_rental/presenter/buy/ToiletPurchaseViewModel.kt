package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.buy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exquisite.a_mobile_kmm.core.usecase.UseCaseResult
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletPurchaseRequestModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.RequestToiletPurchaseUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Shared by the Buy steps (gallery → unit → request), scoped to the ToiletRentalGraph. */
class ToiletPurchaseViewModel(
    private val requestToiletPurchaseUseCase: RequestToiletPurchaseUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ToiletPurchaseUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<ToiletPurchaseEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun selectUnit(unit: PurchaseUnit) = updateForm { it.copy(unit = unit) }
    fun updateName(value: String) = updateForm { it.copy(name = value.take(80)) }
    fun updatePhone(value: String) =
        updateForm { it.copy(phone = value.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18)) }
    fun updateDeliveryArea(value: String) = updateForm { it.copy(deliveryArea = value.take(120)) }
    fun updateMessage(value: String) = updateForm { it.copy(message = value.take(500)) }

    fun submitInquiry() {
        val state = _uiState.value
        if (state.fieldErrors.hasErrors) {
            _uiState.update { it.copy(showErrors = true) }
            return
        }
        val f = state.form
        val request = ToiletPurchaseRequestModel(
            unitType = f.unit.title,
            name = f.name.trim(),
            phone = f.phone.filter { it.isDigit() || it == '+' },
            deliveryArea = f.deliveryArea.trim(),
            message = f.message.trim().ifBlank { null }
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            requestToiletPurchaseUseCase(request).collect { response ->
                when (response) {
                    is UseCaseResult.Success -> {
                        _uiState.update { it.copy(isLoading = false) }
                        _events.send(
                            ToiletPurchaseEvent.InquirySent(f.unit, response.data.message, response.data.reference)
                        )
                    }
                    is UseCaseResult.Error -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = response.message)
                    }
                }
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }

    private inline fun updateForm(crossinline block: (ToiletPurchaseForm) -> ToiletPurchaseForm) {
        _uiState.update { it.copy(form = block(it.form)) }
    }
}
