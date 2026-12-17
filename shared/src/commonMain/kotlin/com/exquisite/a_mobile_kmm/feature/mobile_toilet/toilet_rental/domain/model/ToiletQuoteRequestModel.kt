package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model

data class ToiletQuoteRequestModel(
    val levelId: Int,
    val units: Int,
    val withinLagos: Boolean,
    val zoneId: Int? = null,
    val area: String? = null,
    val destinationId: Int? = null,
    val eventStartDate: String,
    val eventEndDate: String,
    val address: String,
    val recipientName: String,
    val recipientPhone: String,
    val addons: List<ToiletQuoteAddonRequestModel> = emptyList()
)

data class ToiletQuoteAddonRequestModel(
    val addonId: Int,
    val quantity: Int
)
