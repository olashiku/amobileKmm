package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.mapper

import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.request.*
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.response.*
import com.exquisite.a_mobile_kmm.feature.booking.domain.model.ToiletRentalBookingModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.*

// region Requests

fun ToiletQuoteRequestModel.toRequestDto(): GetToiletQuoteRequestDto {
    return GetToiletQuoteRequestDto(
        levelId = levelId,
        units = units,
        withinLagos = withinLagos,
        zoneId = zoneId,
        area = area,
        destinationId = destinationId,
        eventStartDate = eventStartDate,
        eventEndDate = eventEndDate,
        address = address,
        recipientName = recipientName,
        recipientPhone = recipientPhone,
        addons = addons.map { ToiletQuoteAddonRequestDto(addonId = it.addonId, quantity = it.quantity) }
    )
}

fun CompleteToiletRentalPaymentRequestModel.toRequestDto(): CompleteToiletRentalPaymentRequestDto {
    return CompleteToiletRentalPaymentRequestDto(ref = ref, txnRef = txnRef)
}

// endregion

// region Responses

fun GetToiletZonesResponseDto.toToiletZoneModelList(): List<ToiletZoneModel>? {
    return data?.map { it.toToiletZoneModel() }?.sortedBy { it.displayOrder }
}

fun ToiletZoneDto.toToiletZoneModel(): ToiletZoneModel {
    return ToiletZoneModel(
        id = id,
        name = name,
        minUnits = minUnits,
        logisticsFee = logisticsFee,
        displayOrder = displayOrder,
        areas = areas.map { ToiletZoneAreaModel(id = it.id, name = it.name) }
    )
}

fun GetToiletLevelsResponseDto.toToiletLevelModelList(): List<ToiletLevelModel>? {
    return data?.map { it.toToiletLevelModel() }?.sortedBy { it.displayOrder }
}

fun ToiletLevelDto.toToiletLevelModel(): ToiletLevelModel {
    return ToiletLevelModel(
        id = id,
        name = name,
        tagline = tagline,
        description = description,
        amount = amount,
        iconUrl = iconUrl,
        isPopular = isPopular,
        displayOrder = displayOrder,
        features = features
            .map {
                ToiletLevelFeatureModel(
                    featureId = it.featureId,
                    name = it.name,
                    isEnabled = it.isEnabled,
                    displayOrder = it.displayOrder
                )
            }
            .sortedBy { it.displayOrder }
    )
}

fun GetOutsideLagosDestinationsResponseDto.toOutsideLagosDestinationModelList(): List<OutsideLagosDestinationModel>? {
    return data?.map { it.toOutsideLagosDestinationModel() }?.sortedBy { it.displayOrder }
}

fun OutsideLagosDestinationDto.toOutsideLagosDestinationModel(): OutsideLagosDestinationModel {
    return OutsideLagosDestinationModel(
        destinationId = destinationId,
        destination = destination,
        minUnits = minUnits,
        requiresContact = requiresContact,
        note = note,
        isDefault = isDefault,
        displayOrder = displayOrder
    )
}

fun GetToiletAddonsResponseDto.toToiletAddonModelList(): List<ToiletAddonModel>? {
    return data
        ?.filter { it.isActive }
        ?.map { it.toToiletAddonModel() }
        ?.sortedBy { it.displayOrder }
}

fun ToiletAddonDto.toToiletAddonModel(): ToiletAddonModel {
    return ToiletAddonModel(
        id = id,
        name = name,
        description = description,
        price = price,
        isActive = isActive,
        displayOrder = displayOrder
    )
}

fun GetToiletQuoteResponseDto.toToiletQuoteModel(): ToiletQuoteModel? {
    return data?.toToiletQuoteModel()
}

// Shared with the booking-detail mapper, which receives the quote nested in a booking.
fun ToiletQuoteDto.toToiletQuoteModel(): ToiletQuoteModel {
    val quote = this
    return ToiletQuoteModel(
        quoteId = quote.quoteId,
        status = quote.status,
        expiresAt = quote.expiresAt,
        expired = quote.expired,
        withinLagos = quote.withinLagos,
        eventStartDate = quote.eventStartDate,
        eventEndDate = quote.eventEndDate,
        eventDays = quote.eventDays,
        address = quote.address,
        recipientName = quote.recipientName,
        recipientPhone = quote.recipientPhone,
        units = quote.units,
        levelId = quote.levelId,
        levelName = quote.levelName,
        unitPrice = quote.unitPrice,
        toiletsTotal = quote.toiletsTotal,
        lagos = quote.lagos?.toLagosQuoteBreakdownModel(),
        outsideLagos = quote.outsideLagos?.toOutsideLagosQuoteBreakdownModel(),
        deliveryTotal = quote.deliveryTotal,
        addons = quote.addons.map { it.toToiletQuoteAddonModel() },
        addonsTotal = quote.addonsTotal,
        subtotal = quote.subtotal,
        vatRate = quote.vatRate,
        vat = quote.vat,
        total = quote.total,
        requiresContact = quote.requiresContact,
        note = quote.note
    )
}

fun LagosQuoteBreakdownDto.toLagosQuoteBreakdownModel(): LagosQuoteBreakdownModel {
    return LagosQuoteBreakdownModel(
        zoneId = zoneId,
        zone = zone,
        area = area,
        units = units,
        minUnits = minUnits,
        logisticsFee = logisticsFee,
        subtotal = subtotal,
        vat = vat,
        total = total
    )
}

fun OutsideLagosQuoteBreakdownDto.toOutsideLagosQuoteBreakdownModel(): OutsideLagosQuoteBreakdownModel {
    return OutsideLagosQuoteBreakdownModel(
        rateId = rateId,
        requestedDestination = requestedDestination,
        destination = destination,
        usedDefaultRate = usedDefaultRate,
        units = units,
        minUnits = minUnits,
        logisticsFee = logisticsFee,
        emptyingFee = emptyingFee,
        lodgingFee = lodgingFee,
        wagesFee = wagesFee,
        supportTotal = supportTotal,
        subtotal = subtotal,
        vat = vat,
        total = total,
        requiresContact = requiresContact,
        note = note
    )
}

fun ToiletQuoteAddonDto.toToiletQuoteAddonModel(): ToiletQuoteAddonModel {
    return ToiletQuoteAddonModel(
        addonId = addonId,
        name = name,
        quantity = quantity,
        unitPrice = unitPrice,
        total = total
    )
}

fun InitToiletRentalPaymentResponseDto.toToiletRentalPaymentModel(): ToiletRentalPaymentModel? {
    val payment = data ?: return null
    return ToiletRentalPaymentModel(ref = payment.ref, paymentLink = payment.paymentLink)
}

fun CompleteToiletRentalPaymentResponseDto.toToiletRentalResponseModel(): ToiletRentalResponseModel {
    return ToiletRentalResponseModel(message = responseMessage)
}

// region Booking detail

/**
 * Maps GetToiletRentalBookingResponseDto to ToiletRentalBookingModel.
 * Returns null when the payload or its required fields (including the quote) are missing.
 */
fun GetToiletRentalBookingResponseDto.toToiletRentalBookingModel(): ToiletRentalBookingModel? {
    val rentalData = data ?: return null
    return rentalData.toToiletRentalBookingDomainModel()
}

fun ToiletRentalBookingDataDto.toToiletRentalBookingDomainModel(): ToiletRentalBookingModel? {
    val id = bookingId ?: return null
    val customerBookingRef = customerBookingId ?: return null
    val quoteRef = quoteId ?: return null
    val quoteDto = quote ?: return null

    return ToiletRentalBookingModel(
        bookingId = id,
        customerBookingId = customerBookingRef,
        quoteId = quoteRef,
        customerName = customerName.orEmpty(),
        customerEmail = customerEmail.orEmpty(),
        customerPhone = customerPhone.orEmpty(),
        paymentStatus = paymentStatus.orEmpty(),
        serviceStatus = serviceStatus.orEmpty(),
        withinLagos = withinLagos ?: true,
        area = area.orEmpty(),
        destination = destination,
        eventStartDate = eventStartDate.orEmpty(),
        eventEndDate = eventEndDate.orEmpty(),
        address = address.orEmpty(),
        recipientName = recipientName.orEmpty(),
        recipientPhone = recipientPhone.orEmpty(),
        totalAmount = totalAmount ?: quoteDto.total,
        agentName = agentName,
        agentPhone = agentPhone,
        rating = rating,
        review = review,
        createdAt = createdAt.orEmpty(),
        quote = quoteDto.toToiletQuoteModel()
    )
}

// endregion

// endregion

// region Purchase

fun ToiletPurchaseRequestModel.toRequestDto(): RequestToiletPurchaseRequestDto {
    return RequestToiletPurchaseRequestDto(
        unitType = unitType,
        name = name,
        phone = phone,
        deliveryArea = deliveryArea,
        message = message?.takeIf { it.isNotBlank() }
    )
}

fun RequestToiletPurchaseResponseDto.toToiletPurchaseResultModel(): ToiletPurchaseResultModel {
    return ToiletPurchaseResultModel(
        message = responseMessage,
        reference = data?.reference?.takeIf { it.isNotBlank() }
    )
}

// endregion
