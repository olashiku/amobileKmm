package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.buy

const val PURCHASE_TOTAL_STEPS = 4

/** Units offered for sale. Price & stock are confirmed by sales, so these are static. */
enum class PurchaseUnit(
    val title: String,
    val shortName: String,
    val subtitle: String,
    val galleryBadge: String,
    val specTitle: String,
    val specBody: String,
    val pill: String,
    val metaLine: String,
    val footRowLabel: String,
    val footRowValue: String,
    val warrantyShort: String
) {
    REFURBISHED(
        title = "Refurbished toilet",
        shortName = "Refurbished",
        subtitle = "Restored & sanitized unit",
        galleryBadge = "Refurbished · Inspected",
        specTitle = "About Refurbished units",
        specBody = "Pre-owned HDPE cabin restored with new flush seals, deep chemical sanitization, structural check, and 6-month warranty.",
        pill = "Refurbished",
        metaLine = "Availability on request",
        footRowLabel = "Stock",
        footRowValue = "Ask us",
        warrantyShort = "6-mo warranty"
    ),
    NEW_BASIC_STANDARD(
        title = "New basic standard",
        shortName = "New basic standard",
        subtitle = "Brand-new factory cabin",
        galleryBadge = "Brand New · Factory Fresh",
        specTitle = "About New basic standard units",
        specBody = "Unused factory-molded HDPE portable cabin with virgin hardware fittings, lockable door, and 1-year structural warranty.",
        pill = "Specs on request",
        metaLine = "Specs and stock on request",
        footRowLabel = "Warranty",
        footRowValue = "1-year structural",
        warrantyShort = "1-yr warranty"
    )
}

data class ToiletPurchaseForm(
    val unit: PurchaseUnit = PurchaseUnit.REFURBISHED,
    val name: String = "",
    val phone: String = "",
    val deliveryArea: String = "",
    val message: String = ""
)

/** Per-field validation messages, shown after the first submit attempt. */
data class ToiletPurchaseErrors(
    val name: String? = null,
    val phone: String? = null,
    val deliveryArea: String? = null
) {
    val hasErrors: Boolean get() = name != null || phone != null || deliveryArea != null
}

data class ToiletPurchaseUiState(
    val form: ToiletPurchaseForm = ToiletPurchaseForm(),
    val showErrors: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val fieldErrors: ToiletPurchaseErrors
        get() = ToiletPurchaseErrors(
            name = if (form.name.isBlank()) "Please enter your full name." else null,
            phone = if (form.phone.count { it.isDigit() } < 7) "Please enter a valid phone or WhatsApp number." else null,
            deliveryArea = if (form.deliveryArea.isBlank()) "Please enter your delivery city or estate." else null
        )
}

sealed interface ToiletPurchaseEvent {
    data class InquirySent(val unit: PurchaseUnit, val message: String, val reference: String?) : ToiletPurchaseEvent
}
