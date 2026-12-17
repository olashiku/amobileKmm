package com.exquisite.a_mobile_kmm.core.update

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class AppStoreUpdateChecker(private val httpClient: HttpClient) {

    suspend fun check(bundleId: String, currentVersion: String): UpdateState {
        if (bundleId.isBlank() || currentVersion.isBlank()) {
            return UpdateState.Error("Missing bundle id or current version")
        }
        return try {
            val response: AppStoreLookupResponse = httpClient
                .get(ITUNES_LOOKUP_URL) {
                    parameter("bundleId", bundleId)
                }
                .body()

            val result = response.results.firstOrNull()
            val latest = result?.version
            val storeUrl = result?.trackViewUrl

            when {
                response.resultCount == 0 || latest.isNullOrBlank() || storeUrl.isNullOrBlank() ->
                    UpdateState.UpToDate // app not published yet → treat as no update
                compareVersions(currentVersion, latest) < 0 ->
                    UpdateState.Available(
                        latestVersion = latest,
                        currentVersion = currentVersion,
                        appStoreUrl = storeUrl,
                        releaseNotes = result.releaseNotes,
                    )
                else -> UpdateState.UpToDate
            }
        } catch (t: Throwable) {
            UpdateState.Error(t.message ?: "Unknown error")
        }
    }

    private companion object {
        const val ITUNES_LOOKUP_URL = "https://itunes.apple.com/lookup"
    }
}

internal fun compareVersions(a: String, b: String): Int {
    val aParts = a.split(".").map { it.toIntOrNull() ?: 0 }
    val bParts = b.split(".").map { it.toIntOrNull() ?: 0 }
    val n = maxOf(aParts.size, bParts.size)
    for (i in 0 until n) {
        val av = aParts.getOrElse(i) { 0 }
        val bv = bParts.getOrElse(i) { 0 }
        if (av != bv) return av.compareTo(bv)
    }
    return 0
}
