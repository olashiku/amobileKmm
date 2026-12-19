package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.repository

import com.exquisite.a_mobile_kmm.core.network.Result
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.response.*
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.CompleteToiletRentalPaymentRequestModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletPurchaseRequestModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletQuoteRequestModel
import kotlinx.coroutines.flow.Flow

interface ToiletRentalRepository {
    suspend fun getToiletZones(): Flow<Result<GetToiletZonesResponseDto>>
    suspend fun getToiletLevels(): Flow<Result<GetToiletLevelsResponseDto>>
    suspend fun getOutsideLagosDestinations(): Flow<Result<GetOutsideLagosDestinationsResponseDto>>
    suspend fun getToiletAddons(): Flow<Result<GetToiletAddonsResponseDto>>
    suspend fun getToiletQuote(request: ToiletQuoteRequestModel): Flow<Result<GetToiletQuoteResponseDto>>
    suspend fun initToiletRentalPayment(quoteId: Int): Flow<Result<InitToiletRentalPaymentResponseDto>>
    suspend fun completeToiletRentalPayment(request: CompleteToiletRentalPaymentRequestModel): Flow<Result<CompleteToiletRentalPaymentResponseDto>>
    suspend fun requestToiletPurchase(request: ToiletPurchaseRequestModel): Flow<Result<RequestToiletPurchaseResponseDto>>
    suspend fun getToiletRentalBooking(bookingId: Int): Flow<Result<GetToiletRentalBookingResponseDto>>
}
