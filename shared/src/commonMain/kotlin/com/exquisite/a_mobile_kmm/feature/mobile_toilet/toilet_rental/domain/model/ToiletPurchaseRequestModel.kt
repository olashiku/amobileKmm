package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model

/** Purchase inquiry sent from the "Buy a toilet" flow. Sales follows up with price & availability. */
data class ToiletPurchaseRequestModel(
    val unitType: String,
    val name: String,
    val phone: String,
    val deliveryArea: String,
    val message: String?
)

data class ToiletPurchaseResultModel(
    val message: String,
    val reference: String?
)
