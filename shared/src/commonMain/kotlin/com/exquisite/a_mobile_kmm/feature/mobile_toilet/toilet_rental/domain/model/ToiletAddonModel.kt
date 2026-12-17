package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model

data class ToiletAddonModel(
    val id: Int,
    val name: String,
    val description: String?,
    val price: Double?,
    val isActive: Boolean,
    val displayOrder: Int
)
