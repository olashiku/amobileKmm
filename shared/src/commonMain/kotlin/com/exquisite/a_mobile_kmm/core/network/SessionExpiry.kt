package com.exquisite.a_mobile_kmm.core.network

import io.ktor.client.call.HttpClientCall
import io.ktor.client.call.save
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.channels.BufferOverflow

/**
 * Broadcasts "session expired" events from the network layer to the UI layer.
 * The backend signals an expired/invalid session with `responseCode = "92"` in the JSON body.
 */
object SessionEvents {
    private val _expired = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val expired: SharedFlow<Unit> = _expired.asSharedFlow()

    fun notifyExpired() {
        _expired.tryEmit(Unit)
    }
}

internal const val SESSION_EXPIRED_RESPONSE_CODE = "92"

private val sessionExpiredRegex =
    Regex("\"responseCode\"\\s*:\\s*\"$SESSION_EXPIRED_RESPONSE_CODE\"")

/**
 * Inspects a response body for the session-expired code.
 * The body is buffered first so callers can still read it afterwards.
 * Non-text responses (images, files) are returned untouched.
 */
suspend fun HttpClientCall.detectSessionExpiry(): HttpClientCall {
    val type = response.contentType()
    val isTextual = type == null ||
            type.match(ContentType.Application.Json) ||
            type.match(ContentType.Text.Plain)
    if (!isTextual) return this

    val buffered = save()
    val body = buffered.response.bodyAsText()
    if (sessionExpiredRegex.containsMatchIn(body)) {
        SessionEvents.notifyExpired()
    }
    return buffered
}
