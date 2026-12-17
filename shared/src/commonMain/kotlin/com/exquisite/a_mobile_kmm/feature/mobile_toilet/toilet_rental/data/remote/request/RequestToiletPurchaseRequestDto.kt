package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.request

import kotlinx.serialization.Serializable

@Serializable
data class RequestToiletPurchaseRequestDto(
    val unitType: String,
    val name: String,
    val phone: String,
    val deliveryArea: String,
    val message: String? = null
)
