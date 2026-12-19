package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.response

import com.exquisite.a_mobile_kmm.core.serialization.EmptyObjectAsNullSerializer
import kotlinx.serialization.Serializable

@Serializable
data class GetToiletRentalBookingResponseDto(
    @Serializable(with = ToiletRentalBookingDataSerializer::class)
    val data: ToiletRentalBookingDataDto? = null,
    val responseMessage: String = "",
    val responseCode: String = ""
)

object ToiletRentalBookingDataSerializer :
    EmptyObjectAsNullSerializer<ToiletRentalBookingDataDto>(ToiletRentalBookingDataDto.serializer())

@Serializable
data class ToiletRentalBookingDataDto(
    val bookingId: Int? = null,
    val customerBookingId: Int? = null,
    val quoteId: Int? = null,
    val customerName: String? = null,
    val customerEmail: String? = null,
    val customerPhone: String? = null,
    val paymentStatus: String? = null,
    val serviceStatus: String? = null,
    val withinLagos: Boolean? = null,
    val area: String? = null,
    val destination: String? = null,
    val eventStartDate: String? = null,
    val eventEndDate: String? = null,
    val address: String? = null,
    val recipientName: String? = null,
    val recipientPhone: String? = null,
    val totalAmount: Double? = null,
    val agentName: String? = null,
    val agentPhone: String? = null,
    val rating: Int? = null,
    val review: String? = null,
    val createdAt: String? = null,
    val quote: ToiletQuoteDto? = null
)
