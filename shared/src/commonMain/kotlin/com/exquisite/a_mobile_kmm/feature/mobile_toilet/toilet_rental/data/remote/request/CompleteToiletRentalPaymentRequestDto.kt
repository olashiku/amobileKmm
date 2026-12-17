package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.request

import kotlinx.serialization.Serializable

@Serializable
data class CompleteToiletRentalPaymentRequestDto(
    val ref: String,
    val txnRef: String
)
