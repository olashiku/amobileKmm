package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.remote.response

import com.exquisite.a_mobile_kmm.core.serialization.EmptyObjectAsNullSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer

@Serializable
data class GetToiletAddonsResponseDto(
    @Serializable(with = ToiletAddonListSerializer::class)
    val data: List<ToiletAddonDto>? = null,
    val responseMessage: String = "",
    val responseCode: String = ""
)

object ToiletAddonListSerializer :
    EmptyObjectAsNullSerializer<List<ToiletAddonDto>>(ListSerializer(ToiletAddonDto.serializer()))

@Serializable
data class ToiletAddonDto(
    val id: Int,
    val name: String = "",
    val description: String? = null,
    val price: Double? = null,
    val isActive: Boolean = true,
    val displayOrder: Int = 0
)
