package com.exquisite.a_mobile_kmm.feature.booking.domain.model

import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletQuoteModel

data class ToiletRentalBookingModel(
    val bookingId: Int,
    val customerBookingId: Int,
    val quoteId: Int,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String,
    val paymentStatus: String,
    val serviceStatus: String,
    val withinLagos: Boolean,
    val area: String,
    val destination: String?,
    val eventStartDate: String,
    val eventEndDate: String,
    val address: String,
    val recipientName: String,
    val recipientPhone: String,
    val totalAmount: Double,
    val agentName: String?,
    val agentPhone: String?,
    val rating: Int?,
    val review: String?,
    val createdAt: String,
    val quote: ToiletQuoteModel
)
