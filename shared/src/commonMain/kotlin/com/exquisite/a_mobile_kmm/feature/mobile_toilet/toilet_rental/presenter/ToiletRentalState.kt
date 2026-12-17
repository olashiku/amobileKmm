package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter

import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.OutsideLagosDestinationModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletAddonModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletLevelModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletQuoteModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletRentalPaymentModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletZoneModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

enum class RentalServiceType { RENT, BUY }

enum class RentalLocationScope { WITHIN_LAGOS, OUTSIDE_LAGOS }

/** Everything the customer enters across the 6 steps. */
data class ToiletRentalForm(
    val serviceType: RentalServiceType = RentalServiceType.RENT,
    // Step 2
    val levelId: Int? = null,
    // Step 3
    val scope: RentalLocationScope = RentalLocationScope.WITHIN_LAGOS,
    val zoneId: Int? = null,
    val area: String? = null,
    val destinationId: Int? = null,
    val address: String = "",
    val landmark: String = "",
    val recipientName: String = "",
    val recipientPhone: String = "",
    // Step 4
    val units: Int = 1,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    /** addonId -> quantity */
    val addons: Map<Int, Int> = emptyMap(),
    // Step 6
    val gatePolicyAccepted: Boolean = false
) {
    val withinLagos: Boolean get() = scope == RentalLocationScope.WITHIN_LAGOS

    /** Inclusive day count, or null when dates are missing / invalid. */
    val rentalDays: Int?
        get() {
            val start = startDate ?: return null
            val end = endDate ?: return null
            val days = start.daysUntil(end) + 1
            return if (days >= 1) days else null
        }

    /** Address sent to the API; the optional landmark is appended so the crew sees it. */
    val fullAddress: String
        get() = if (landmark.isBlank()) address.trim()
        else "${address.trim()} (Landmark: ${landmark.trim()})"
}

data class ToiletRentalUiState(
    // Lookup data
    val isLoadingOptions: Boolean = false,
    val zones: List<ToiletZoneModel> = emptyList(),
    val levels: List<ToiletLevelModel> = emptyList(),
    val outsideLagosDestinations: List<OutsideLagosDestinationModel> = emptyList(),
    val addons: List<ToiletAddonModel> = emptyList(),

    // Form
    val form: ToiletRentalForm = ToiletRentalForm(),

    // Quote + payment
    val isLoading: Boolean = false,
    val quote: ToiletQuoteModel? = null,
    val payment: ToiletRentalPaymentModel? = null,
    val paymentCompleted: Boolean = false,
    val paymentCompletedMessage: String? = null,

    val errorMessage: String? = null
) {
    val selectedLevel: ToiletLevelModel? get() = levels.firstOrNull { it.id == form.levelId }
    val selectedZone: ToiletZoneModel? get() = zones.firstOrNull { it.id == form.zoneId }
    val selectedDestination: OutsideLagosDestinationModel?
        get() = outsideLagosDestinations.firstOrNull { it.destinationId == form.destinationId }

    /** Minimum units for the chosen location (falls back to 1). */
    val minUnits: Int
        get() = (if (form.withinLagos) selectedZone?.minUnits else selectedDestination?.minUnits)
            ?.takeIf { it > 0 } ?: 1

    /** Short label for the chosen location, e.g. "Zone 2 · Lekki" or "Abuja". */
    val locationLabel: String?
        get() = if (form.withinLagos) {
            selectedZone?.let { zone -> listOfNotNull(zone.name, form.area).joinToString(" · ") }
        } else selectedDestination?.destination

    val activeAddons: List<ToiletAddonModel>
        get() = addons.filter { it.isActive }.sortedBy { it.displayOrder }
}

/** One-shot events the screens react to (navigation). */
sealed interface ToiletRentalEvent {
    data object QuoteReady : ToiletRentalEvent
    data class OpenPaymentLink(val url: String) : ToiletRentalEvent
    data class PaymentCompleted(val message: String, val reference: String?) : ToiletRentalEvent
}
