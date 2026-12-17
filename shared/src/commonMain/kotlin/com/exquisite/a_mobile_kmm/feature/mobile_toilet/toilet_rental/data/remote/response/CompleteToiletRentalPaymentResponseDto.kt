package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.response

import kotlinx.serialization.Serializable

@Serializable
data class CompleteToiletRentalPaymentResponseDto(
    val responseMessage: String = "",
    val responseCode: String = ""
)
