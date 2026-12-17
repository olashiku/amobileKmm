package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model

data class ToiletZoneModel(
    val id: Int,
    val name: String,
    val minUnits: Int,
    val logisticsFee: Double?,
    val displayOrder: Int,
    val areas: List<ToiletZoneAreaModel>
)

data class ToiletZoneAreaModel(
    val id: Int,
    val name: String
)
