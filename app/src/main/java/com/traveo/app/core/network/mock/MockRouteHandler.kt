package com.traveo.app.core.network.mock

import okhttp3.Request

/**
 * Simulated HTTP response returned by a [MockRouteHandler].
 */
data class MockHttpResponse(
    val code: Int = 200,
    val body: String,
    val delayMs: Long = 450L
)

/**
 * Feature-scoped mock handler plugged into [MockApiInterceptor] via Hilt multibinding.
 * Keeps `core/network` decoupled from individual feature modules.
 */
interface MockRouteHandler {
    fun matches(method: String, path: String): Boolean
    fun handle(request: Request): MockHttpResponse
}
