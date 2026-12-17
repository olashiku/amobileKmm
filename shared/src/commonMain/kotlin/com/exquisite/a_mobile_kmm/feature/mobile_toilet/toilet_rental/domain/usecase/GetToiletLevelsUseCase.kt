package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase

import com.exquisite.a_mobile_kmm.core.network.Result
import com.exquisite.a_mobile_kmm.core.network.handleException
import com.exquisite.a_mobile_kmm.core.usecase.UseCaseResult
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.mapper.toToiletLevelModelList
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletLevelModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.repository.ToiletRentalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class GetToiletLevelsUseCase(private val repository: ToiletRentalRepository) {
    suspend operator fun invoke(): Flow<UseCaseResult<List<ToiletLevelModel>>> {
        return repository.getToiletLevels().map { result ->
            when (result) {
                is Result.Success -> {
                    if (result.data.responseCode == "00" && result.data.data != null) {
                        val model = result.data.toToiletLevelModelList()
                        if (model != null) {
                            UseCaseResult.Success(model)
                        } else {
                            UseCaseResult.Error("No data found")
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
