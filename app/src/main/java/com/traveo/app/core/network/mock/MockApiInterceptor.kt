package com.traveo.app.core.network.mock

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import javax.inject.Inject

/**
 * OkHttp interceptor that routes matching requests to feature-provided [MockRouteHandler]s.
 * Runs on OkHttp's background dispatcher so simulated network latency behaves like real I/O.
 */
class MockApiInterceptor @Inject constructor(
    private val handlers: Set<@JvmSuppressWildcards MockRouteHandler>
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val method = request.method

        val handler = handlers.firstOrNull { it.matches(method, path) }
            ?: return chain.proceed(request)

        val mockResponse = handler.handle(request)
        if (mockResponse.delayMs > 0L) {
            Thread.sleep(mockResponse.delayMs)
        }

        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(mockResponse.code)
            .message(if (mockResponse.code in 200..299) "OK" else "Error")
            .body(mockResponse.body.toResponseBody("application/json; charset=utf-8".toMediaType()))
            .build()
    }
}
