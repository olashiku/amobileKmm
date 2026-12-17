package com.exquisite.a_mobile_kmm.core.update

import kotlinx.serialization.Serializable

@Serializable
data class AppStoreLookupResponse(
    val resultCount: Int = 0,
    val results: List<AppStoreLookupResult> = emptyList(),
)

@Serializable
data class AppStoreLookupResult(
    val version: String? = null,
    val trackViewUrl: String? = null,
    val releaseNotes: String? = null,
    val minimumOsVersion: String? = null,
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(
        val latestVersion: String,
        val currentVersion: String,
        val appStoreUrl: String,
        val releaseNotes: String?,
    ) : UpdateState
    data class Error(val message: String) : UpdateState
}
