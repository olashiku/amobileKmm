package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.request

import kotlinx.serialization.Serializable

/**
 * Null fields are omitted from the JSON body (encodeDefaults = false), so
 * Lagos requests send zoneId/area and outside-Lagos requests send destinationId.
 */
@Serializable
data class GetToiletQuoteRequestDto(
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
    val addons: List<ToiletQuoteAddonRequestDto> = emptyList()
)

@Serializable
data class ToiletQuoteAddonRequestDto(
    val addonId: Int,
    val quantity: Int
)
