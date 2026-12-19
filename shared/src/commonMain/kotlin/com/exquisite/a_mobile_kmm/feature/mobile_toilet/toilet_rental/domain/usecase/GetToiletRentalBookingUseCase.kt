package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase

import com.exquisite.a_mobile_kmm.core.network.Result
import com.exquisite.a_mobile_kmm.core.network.handleException
import com.exquisite.a_mobile_kmm.core.usecase.UseCaseResult
import com.exquisite.a_mobile_kmm.feature.booking.domain.model.ToiletRentalBookingModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.mapper.toToiletRentalBookingModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.repository.ToiletRentalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class GetToiletRentalBookingUseCase(private val toiletRentalRepository: ToiletRentalRepository) {

    suspend operator fun invoke(bookingId: Int): Flow<UseCaseResult<ToiletRentalBookingModel>> {
        return toiletRentalRepository.getToiletRentalBooking(bookingId).map { result ->
            when (result) {
                is Result.Success -> {
                    if (result.data.responseCode == "00") {
                        val rentalBookingModel = result.data.toToiletRentalBookingModel()
                        if (rentalBookingModel != null) {
                            UseCaseResult.Success(rentalBookingModel)
                        } else {
                            UseCaseResult.Error("Invalid toilet rental booking response data")
                        }
                    } else {
                        UseCaseResult.Error(result.data.responseMessage)
                    }
                }
                is Result.Exception -> {
                    UseCaseResult.Error(result.exception.handleException())
                }
            }
        }.catch { exception ->
            emit(UseCaseResult.Error(exception.handleException()))
        }.flowOn(Dispatchers.IO)
    }
}
