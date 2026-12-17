package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.response

import com.exquisite.a_mobile_kmm.core.serialization.EmptyObjectAsNullSerializer
import kotlinx.serialization.Serializable

@Serializable
data class GetToiletQuoteResponseDto(
    @Serializable(with = ToiletQuoteDataSerializer::class)
    val data: ToiletQuoteDto? = null,
    val responseMessage: String = "",
    val responseCode: String = ""
)

object ToiletQuoteDataSerializer :
    EmptyObjectAsNullSerializer<ToiletQuoteDto>(ToiletQuoteDto.serializer())

@Serializable
data class ToiletQuoteDto(
    val quoteId: Int,
    val status: String = "",
    val expiresAt: String? = null,
    val expired: Boolean = false,
    val withinLagos: Boolean = true,
    val eventStartDate: String = "",
    val eventEndDate: String = "",
    val eventDays: Int = 0,
    val address: String = "",
    val recipientName: String = "",
    val recipientPhone: String = "",
    val units: Int = 0,
    val levelId: Int = 0,
    val levelName: String = "",
    val unitPrice: Double = 0.0,
    val toiletsTotal: Double = 0.0,
    val lagos: LagosQuoteBreakdownDto? = null,
    val outsideLagos: OutsideLagosQuoteBreakdownDto? = null,
    val deliveryTotal: Double = 0.0,
    val addons: List<ToiletQuoteAddonDto> = emptyList(),
    val addonsTotal: Double = 0.0,
    val subtotal: Double = 0.0,
    val vatRate: Double = 0.0,
    val vat: Double = 0.0,
    val total: Double = 0.0,
    val requiresContact: Boolean = false,
    val note: String? = null
)

@Serializable
data class LagosQuoteBreakdownDto(
    val zoneId: Int = 0,
    val zone: String = "",
    val area: String = "",
    val units: Int = 0,
    val minUnits: Int = 0,
    val levelId: Int = 0,
    val levelName: String = "",
    val unitPrice: Double = 0.0,
    val toiletsTotal: Double = 0.0,
    val logisticsFee: Double? = null,
    val subtotal: Double = 0.0,
    val vatRate: Double = 0.0,
    val vat: Double = 0.0,
    val total: Double = 0.0,
    val addons: List<ToiletQuoteAddonDto> = emptyList(),
    val addonsTotal: Double = 0.0
)

@Serializable
data class OutsideLagosQuoteBreakdownDto(
    val rateId: Int = 0,
    val requestedDestination: String = "",
    val destination: String = "",
    val usedDefaultRate: Boolean = false,
    val units: Int = 0,
    val minUnits: Int? = null,
    val levelId: Int = 0,
    val levelName: String = "",
    val unitPrice: Double = 0.0,
    val toiletsTotal: Double = 0.0,
    val logisticsFee: Double? = null,
    val emptyingFee: Double? = null,
    val lodgingFee: Double? = null,
    val wagesFee: Double? = null,
    val supportTotal: Double = 0.0,
    val subtotal: Double = 0.0,
    val vatRate: Double = 0.0,
    val vat: Double = 0.0,
    val total: Double = 0.0,
    val requiresContact: Boolean = false,
    val note: String? = null,
    val addons: List<ToiletQuoteAddonDto> = emptyList(),
    val addonsTotal: Double = 0.0
)

/**
 * Sample responses only return empty addon lists, so the line-item shape is
 * inferred. Every field is optional so an unexpected shape won't break parsing.
 */
@Serializable
data class ToiletQuoteAddonDto(
    val addonId: Int? = null,
    val name: String? = null,
    val quantity: Int? = null,
    val unitPrice: Double? = null,
    val total: Double? = null
)
