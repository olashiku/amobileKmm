package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.response

import com.exquisite.a_mobile_kmm.core.serialization.EmptyObjectAsNullSerializer
import kotlinx.serialization.Serializable

@Serializable
data class RequestToiletPurchaseResponseDto(
    @Serializable(with = ToiletPurchaseDataSerializer::class)
    val data: ToiletPurchaseDataDto? = null,
    val responseMessage: String = "",
    val responseCode: String = ""
)

object ToiletPurchaseDataSerializer :
    EmptyObjectAsNullSerializer<ToiletPurchaseDataDto>(ToiletPurchaseDataDto.serializer())

@Serializable
data class ToiletPurchaseDataDto(
    val reference: String? = null
)
