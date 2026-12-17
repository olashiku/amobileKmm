package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase

import com.exquisite.a_mobile_kmm.core.network.Result
import com.exquisite.a_mobile_kmm.core.network.handleException
import com.exquisite.a_mobile_kmm.core.usecase.UseCaseResult
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.mapper.toToiletRentalResponseModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.CompleteToiletRentalPaymentRequestModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletRentalResponseModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.repository.ToiletRentalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class CompleteToiletRentalPaymentUseCase(private val repository: ToiletRentalRepository) {
    suspend operator fun invoke(request: CompleteToiletRentalPaymentRequestModel): Flow<UseCaseResult<ToiletRentalResponseModel>> {
        return repository.completeToiletRentalPayment(request).map { result ->
            when (result) {
                is Result.Success -> {
                    if (result.data.responseCode == "00") {
                        UseCaseResult.Success(result.data.toToiletRentalResponseModel())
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
