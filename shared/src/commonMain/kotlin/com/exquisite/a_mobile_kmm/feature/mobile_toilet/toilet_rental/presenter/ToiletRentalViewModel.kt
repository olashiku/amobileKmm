package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exquisite.a_mobile_kmm.core.usecase.UseCaseResult
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.CompleteToiletRentalPaymentRequestModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletQuoteAddonRequestModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletQuoteRequestModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.CompleteToiletRentalPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.GetOutsideLagosDestinationsUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.GetToiletAddonsUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.GetToiletLevelsUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.GetToiletQuoteUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.GetToiletZonesUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.InitToiletRentalPaymentUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/**
 * Shared by all 6 rental steps (scoped to the ToiletRentalGraph nav graph).
 */
class ToiletRentalViewModel(
    private val getToiletZonesUseCase: GetToiletZonesUseCase,
    private val getToiletLevelsUseCase: GetToiletLevelsUseCase,
    private val getOutsideLagosDestinationsUseCase: GetOutsideLagosDestinationsUseCase,
    private val getToiletAddonsUseCase: GetToiletAddonsUseCase,
    private val getToiletQuoteUseCase: GetToiletQuoteUseCase,
    private val initToiletRentalPaymentUseCase: InitToiletRentalPaymentUseCase,
    private val completeToiletRentalPaymentUseCase: CompleteToiletRentalPaymentUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ToiletRentalUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<ToiletRentalEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadRentalOptions()
    }

    /** Fetches zones, levels, outside-Lagos destinations and add-ons in parallel. */
    fun loadRentalOptions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingOptions = true, errorMessage = null) }
            listOf(
                launch {
                    collectInto(getToiletZonesUseCase()) { s, d ->
                        s.copy(zones = d.sortedBy { it.displayOrder })
                    }
                },
                launch {
                    collectInto(getToiletLevelsUseCase()) { s, d ->
                        val levels = d.sortedBy { it.displayOrder }
                        // Pre-select the "most popular" tier like the design does.
                        val defaultLevel = s.form.levelId
                            ?: (levels.firstOrNull { it.isPopular } ?: levels.firstOrNull())?.id
                        s.copy(levels = levels, form = s.form.copy(levelId = defaultLevel))
                    }
                },
                launch {
                    collectInto(getOutsideLagosDestinationsUseCase()) { s, d ->
                        s.copy(outsideLagosDestinations = d.sortedBy { it.displayOrder })
                    }
                },
                launch { collectInto(getToiletAddonsUseCase()) { s, d -> s.copy(addons = d) } }
            ).joinAll()
            _uiState.update { it.copy(isLoadingOptions = false) }
        }
    }

    // region Form updates

    fun selectServiceType(type: RentalServiceType) = updateForm { it.copy(serviceType = type) }

    fun selectLevel(levelId: Int) = updateForm { it.copy(levelId = levelId) }

    fun selectScope(scope: RentalLocationScope) {
        if (_uiState.value.form.scope == scope) return
        updateForm { it.copy(scope = scope, zoneId = null, area = null, destinationId = null) }
    }

    fun selectZone(zoneId: Int) {
        updateForm { it.copy(zoneId = zoneId, area = null) }
        clampUnits()
    }

    fun selectArea(area: String) = updateForm { it.copy(area = area) }

    fun selectDestination(destinationId: Int) {
        updateForm { it.copy(destinationId = destinationId) }
        clampUnits()
    }

    fun updateAddress(value: String) = updateForm { it.copy(address = value) }
    fun updateLandmark(value: String) = updateForm { it.copy(landmark = value) }
    fun updateRecipientName(value: String) = updateForm { it.copy(recipientName = value) }
    fun updateRecipientPhone(value: String) =
        updateForm { it.copy(recipientPhone = value.filter { c -> c.isDigit() || c == '+' }.take(15)) }

    fun changeUnits(delta: Int) {
        val min = _uiState.value.minUnits
        updateForm { it.copy(units = (it.units + delta).coerceIn(min, MAX_UNITS)) }
    }

    fun setStartDate(date: LocalDate) = updateForm {
        val end = it.endDate?.takeIf { e -> e >= date } ?: date
        it.copy(startDate = date, endDate = end)
    }

    fun setEndDate(date: LocalDate) = updateForm { it.copy(endDate = date) }

    fun toggleAddon(addonId: Int) = updateForm {
        val current = it.addons[addonId] ?: 0
        val updated = if (current > 0) it.addons - addonId else it.addons + (addonId to 1)
        it.copy(addons = updated)
    }

    fun changeAddonQuantity(addonId: Int, delta: Int) = updateForm {
        val qty = ((it.addons[addonId] ?: 0) + delta).coerceIn(0, MAX_UNITS)
        it.copy(addons = if (qty == 0) it.addons - addonId else it.addons + (addonId to qty))
    }

    fun setGatePolicyAccepted(accepted: Boolean) = updateForm { it.copy(gatePolicyAccepted = accepted) }

    private fun clampUnits() {
        val min = _uiState.value.minUnits
        updateForm { it.copy(units = it.units.coerceIn(min, MAX_UNITS)) }
    }

    private inline fun updateForm(crossinline block: (ToiletRentalForm) -> ToiletRentalForm) {
        _uiState.update { it.copy(form = block(it.form)) }
    }

    // endregion

    // region Validation (return an error message or null)

    fun validateLocation(): String? {
        val s = _uiState.value
        val f = s.form
        return when {
            f.withinLagos && f.zoneId == null -> "Please select a Lagos zone"
            f.withinLagos && s.selectedZone?.areas?.isNotEmpty() == true && f.area.isNullOrBlank() ->
                "Please select your area"
            !f.withinLagos && f.destinationId == null -> "Please select a destination state"
            f.address.isBlank() -> "Please enter the exact service address"
            f.recipientName.isBlank() -> "Please enter the on-site contact name"
            f.recipientPhone.length < 10 -> "Please enter a valid contact phone number"
            else -> null
        }
    }

    fun validateDates(): String? {
        val f = _uiState.value.form
        return when {
            f.startDate == null || f.endDate == null -> "Please select both start and end dates"
            f.rentalDays == null -> "End date cannot be earlier than start date"
            f.units < _uiState.value.minUnits -> "Minimum order is ${_uiState.value.minUnits} units"
            else -> null
        }
    }

    // endregion

    /** Builds the quote request from the form and calls get_toilet_quote. Emits [ToiletRentalEvent.QuoteReady]. */
    fun requestQuote() {
        val state = _uiState.value
        val f = state.form
        val levelId = f.levelId
        val start = f.startDate
        val end = f.endDate
        if (levelId == null || start == null || end == null) {
            _uiState.update { it.copy(errorMessage = "Please complete all the previous steps") }
            return
        }
        val area = f.area ?: state.selectedZone?.name

        val request = ToiletQuoteRequestModel(
            levelId = levelId,
            units = f.units,
            withinLagos = f.withinLagos,
            zoneId = if (f.withinLagos) f.zoneId else null,
            area = if (f.withinLagos) area else null,
            destinationId = if (f.withinLagos) null else f.destinationId,
            eventStartDate = start.toString(), // ISO yyyy-MM-dd
            eventEndDate = end.toString(),
            address = f.fullAddress,
            recipientName = f.recipientName.trim(),
            recipientPhone = f.recipientPhone.trim(),
            addons = f.addons
                .filterValues { it > 0 }
                .map { (addonId, quantity) -> ToiletQuoteAddonRequestModel(addonId, quantity) }
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, quote = null, payment = null)
            }
            getToiletQuoteUseCase(request).collect { response ->
                when (response) {
                    is UseCaseResult.Success -> {
                        _uiState.update { it.copy(isLoading = false, quote = response.data) }
                        _events.send(ToiletRentalEvent.QuoteReady)
                    }
                    is UseCaseResult.Error -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = response.message)
                    }
                }
            }
        }
    }

    /** Initialises payment for the current quote; emits [ToiletRentalEvent.OpenPaymentLink]. */
    fun initPayment() {
        val state = _uiState.value
        val quote = state.quote
        when {
            quote == null -> {
                _uiState.update { it.copy(errorMessage = "Please get a quote first") }
                return
            }
            quote.expired -> {
                _uiState.update { it.copy(errorMessage = "This quote has expired, please request a new one") }
                return
            }
            !state.form.gatePolicyAccepted -> {
                _uiState.update { it.copy(errorMessage = "Please accept the gate fee policy to continue") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            initToiletRentalPaymentUseCase(quote.quoteId).collect { response ->
                when (response) {
                    is UseCaseResult.Success -> {
                        _uiState.update { it.copy(isLoading = false, payment = response.data) }
                        if (response.data.paymentLink.isNotBlank()) {
                            _events.send(ToiletRentalEvent.OpenPaymentLink(response.data.paymentLink))
                        } else {
                            _uiState.update { it.copy(errorMessage = "Unable to open payment page") }
                        }
                    }
                    is UseCaseResult.Error -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = response.message)
                    }
                }
            }
        }
    }

    /** Call with the gateway transaction reference after checkout returns. */
    fun completePayment(txnRef: String) {
        val ref = _uiState.value.payment?.ref
        if (ref.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessage = "Payment reference not found") }
            return
        }
        if (txnRef.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Payment was not completed") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            completeToiletRentalPaymentUseCase(
                CompleteToiletRentalPaymentRequestModel(ref = ref, txnRef = txnRef)
            ).collect { response ->
                when (response) {
                    is UseCaseResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                paymentCompleted = true,
                                paymentCompletedMessage = response.data.message
                            )
                        }
                        _events.send(ToiletRentalEvent.PaymentCompleted(response.data.message, ref))
                    }
                    is UseCaseResult.Error -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = response.message)
                    }
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /** Clears quote/payment so a new booking can start; keeps the loaded lookup data. */
    fun resetBooking() {
        _uiState.update {
            it.copy(
                isLoading = false,
                form = ToiletRentalForm(levelId = it.form.levelId),
                quote = null,
                payment = null,
                paymentCompleted = false,
                paymentCompletedMessage = null,
                errorMessage = null
            )
        }
    }

    private suspend fun <T> collectInto(
        flow: Flow<UseCaseResult<T>>,
        onSuccess: (ToiletRentalUiState, T) -> ToiletRentalUiState
    ) {
        flow.collect { response ->
            when (response) {
                is UseCaseResult.Success -> _uiState.update { onSuccess(it, response.data) }
                is UseCaseResult.Error -> _uiState.update { it.copy(errorMessage = response.message) }
            }
        }
    }

    private companion object {
        const val MAX_UNITS = 50
    }
}
