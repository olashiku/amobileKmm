package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.response

import com.exquisite.a_mobile_kmm.core.serialization.EmptyObjectAsNullSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer

@Serializable
data class GetToiletLevelsResponseDto(
    @Serializable(with = ToiletLevelListSerializer::class)
    val data: List<ToiletLevelDto>? = null,
    val responseMessage: String = "",
    val responseCode: String = ""
)

object ToiletLevelListSerializer :
    EmptyObjectAsNullSerializer<List<ToiletLevelDto>>(ListSerializer(ToiletLevelDto.serializer()))

@Serializable
data class ToiletLevelDto(
    val id: Int,
    val name: String = "",
    val tagline: String? = null,
    val description: String? = null,
    val amount: Double = 0.0,
    val iconUrl: String? = null,
    val isPopular: Boolean = false,
    val displayOrder: Int = 0,
    val features: List<ToiletLevelFeatureDto> = emptyList()
)

@Serializable
data class ToiletLevelFeatureDto(
    val featureId: Int,
    val name: String = "",
    val isEnabled: Boolean = false,
    val displayOrder: Int = 0
)
