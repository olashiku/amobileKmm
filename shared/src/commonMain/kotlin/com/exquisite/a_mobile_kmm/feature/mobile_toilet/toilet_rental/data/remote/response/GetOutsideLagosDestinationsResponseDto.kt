package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.response

import com.exquisite.a_mobile_kmm.core.serialization.EmptyObjectAsNullSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer

@Serializable
data class GetOutsideLagosDestinationsResponseDto(
    @Serializable(with = OutsideLagosDestinationListSerializer::class)
    val data: List<OutsideLagosDestinationDto>? = null,
    val responseMessage: String = "",
    val responseCode: String = ""
)

object OutsideLagosDestinationListSerializer :
    EmptyObjectAsNullSerializer<List<OutsideLagosDestinationDto>>(
        ListSerializer(OutsideLagosDestinationDto.serializer())
    )

@Serializable
data class OutsideLagosDestinationDto(
    val destinationId: Int,
    val destination: String = "",
    val minUnits: Int? = null,
    val requiresContact: Boolean = false,
    val note: String? = null,
    val isDefault: Boolean = false,
    val displayOrder: Int = 0
)
