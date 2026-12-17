package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model

data class ToiletQuoteModel(
    val quoteId: Int,
    val status: String,
    val expiresAt: String?,
    val expired: Boolean,
    val withinLagos: Boolean,
    val eventStartDate: String,
    val eventEndDate: String,
    val eventDays: Int,
    val address: String,
    val recipientName: String,
    val recipientPhone: String,
    val units: Int,
    val levelId: Int,
    val levelName: String,
    val unitPrice: Double,
    val toiletsTotal: Double,
    val lagos: LagosQuoteBreakdownModel?,
    val outsideLagos: OutsideLagosQuoteBreakdownModel?,
    val deliveryTotal: Double,
    val addons: List<ToiletQuoteAddonModel>,
    val addonsTotal: Double,
    val subtotal: Double,
    val vatRate: Double,
    val vat: Double,
    val total: Double,
    val requiresContact: Boolean,
    val note: String?
)

data class LagosQuoteBreakdownModel(
    val zoneId: Int,
    val zone: String,
    val area: String,
    val units: Int,
    val minUnits: Int,
    val logisticsFee: Double?,
    val subtotal: Double,
    val vat: Double,
    val total: Double
)

data class OutsideLagosQuoteBreakdownModel(
    val rateId: Int,
    val requestedDestination: String,
    val destination: String,
    val usedDefaultRate: Boolean,
    val units: Int,
    val minUnits: Int?,
    val logisticsFee: Double?,
    val emptyingFee: Double?,
    val lodgingFee: Double?,
    val wagesFee: Double?,
    val supportTotal: Double,
    val subtotal: Double,
    val vat: Double,
    val total: Double,
    val requiresContact: Boolean,
    val note: String?
)

data class ToiletQuoteAddonModel(
    val addonId: Int?,
    val name: String?,
    val quantity: Int?,
    val unitPrice: Double?,
    val total: Double?
)
