package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model

data class OutsideLagosDestinationModel(
    val destinationId: Int,
    val destination: String,
    val minUnits: Int?,
    val requiresContact: Boolean,
    val note: String?,
    val isDefault: Boolean,
    val displayOrder: Int
)
