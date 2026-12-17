package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model

data class ToiletLevelModel(
    val id: Int,
    val name: String,
    val tagline: String?,
    val description: String?,
    val amount: Double,
    val iconUrl: String?,
    val isPopular: Boolean,
    val displayOrder: Int,
    val features: List<ToiletLevelFeatureModel>
)

data class ToiletLevelFeatureModel(
    val featureId: Int,
    val name: String,
    val isEnabled: Boolean,
    val displayOrder: Int
)
