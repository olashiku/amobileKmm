package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.response

import com.exquisite.a_mobile_kmm.core.serialization.EmptyObjectAsNullSerializer
import kotlinx.serialization.Serializable

@Serializable
data class InitToiletRentalPaymentResponseDto(
    @Serializable(with = ToiletRentalPaymentDataSerializer::class)
    val data: ToiletRentalPaymentDataDto? = null,
    val responseMessage: String = "",
    val responseCode: String = ""
)

object ToiletRentalPaymentDataSerializer :
    EmptyObjectAsNullSerializer<ToiletRentalPaymentDataDto>(ToiletRentalPaymentDataDto.serializer())

@Serializable
data class ToiletRentalPaymentDataDto(
    val ref: String = "",
    val paymentLink: String = ""
)
