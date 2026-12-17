package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.response

import com.exquisite.a_mobile_kmm.core.serialization.EmptyObjectAsNullSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer

@Serializable
data class GetToiletZonesResponseDto(
    @Serializable(with = ToiletZoneListSerializer::class)
    val data: List<ToiletZoneDto>? = null,
    val responseMessage: String = "",
    val responseCode: String = ""
)

object ToiletZoneListSerializer :
    EmptyObjectAsNullSerializer<List<ToiletZoneDto>>(ListSerializer(ToiletZoneDto.serializer()))

@Serializable
data class ToiletZoneDto(
    val id: Int,
    val name: String = "",
    val minUnits: Int = 0,
    val logisticsFee: Double? = null,
    val displayOrder: Int = 0,
    val areas: List<ToiletZoneAreaDto> = emptyList()
)

@Serializable
data class ToiletZoneAreaDto(
    val id: Int,
    val name: String = ""
)
