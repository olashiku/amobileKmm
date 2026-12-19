package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.repository

import com.exquisite.a_mobile_kmm.core.network.Result
import com.exquisite.a_mobile_kmm.core.network.safeApiCall
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.mapper.toRequestDto
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.request.InitToiletRentalPaymentRequestDto
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.response.*
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.CompleteToiletRentalPaymentRequestModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletPurchaseRequestModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletQuoteRequestModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.repository.ToiletRentalRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.coroutines.flow.Flow

class ToiletRentalRepositoryImpl(private val httpClient: HttpClient) : ToiletRentalRepository {

    override suspend fun getToiletZones(): Flow<Result<GetToiletZonesResponseDto>> {
        return safeApiCall {
            httpClient.get("api/v1/toilet_zones/get_toilet_zones")
        }
    }

    override suspend fun getToiletLevels(): Flow<Result<GetToiletLevelsResponseDto>> {
        return safeApiCall {
            httpClient.get("api/v1/toilet_levels/get_toilet_levels")
        }
    }

    override suspend fun getOutsideLagosDestinations(): Flow<Result<GetOutsideLagosDestinationsResponseDto>> {
        return safeApiCall {
            httpClient.get("api/v1/outside_lagos_rates/get_outside_lagos_destinations")
        }
    }

    override suspend fun getToiletAddons(): Flow<Result<GetToiletAddonsResponseDto>> {
        return safeApiCall {
            httpClient.get("api/v1/toilet_addons/get_toilet_addons")
        }
    }

    override suspend fun getToiletQuote(request: ToiletQuoteRequestModel): Flow<Result<GetToiletQuoteResponseDto>> {
        return safeApiCall {
            httpClient.post("api/v1/toilet_quote/get_toilet_quote") {
                setBody(request.toRequestDto())
            }
        }
    }

    override suspend fun initToiletRentalPayment(quoteId: Int): Flow<Result<InitToiletRentalPaymentResponseDto>> {
        return safeApiCall {
            httpClient.post("api/v1/toilet_rental/init_toilet_rental_payment") {
                setBody(InitToiletRentalPaymentRequestDto(quoteId = quoteId))
            }
        }
    }

    override suspend fun completeToiletRentalPayment(
        request: CompleteToiletRentalPaymentRequestModel
    ): Flow<Result<CompleteToiletRentalPaymentResponseDto>> {
        return safeApiCall {
            httpClient.post("api/v1/toilet_rental/complete_toilet_rental_payment") {
                setBody(request.toRequestDto())
            }
        }
    }

    override suspend fun getToiletRentalBooking(bookingId: Int): Flow<Result<GetToiletRentalBookingResponseDto>> {
        return safeApiCall {
            httpClient.get("api/v1/toilet_rental/get_toilet_rental_booking") {
                parameter("bookingId", bookingId)
            }
        }
    }

    // TODO(backend): confirm this path — no purchase endpoint was provided yet.
    override suspend fun requestToiletPurchase(
        request: ToiletPurchaseRequestModel
    ): Flow<Result<RequestToiletPurchaseResponseDto>> {
        return safeApiCall {
            httpClient.post("api/v1/toilet_purchase/request_toilet_purchase") {
                setBody(request.toRequestDto())
            }
        }
    }
}
