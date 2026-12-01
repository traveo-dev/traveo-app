package com.traveo.app.feature.auth.data.remote

import com.traveo.app.core.network.ApiErrorDto
import com.traveo.app.core.network.mock.MockHttpResponse
import com.traveo.app.core.network.mock.MockRouteHandler
import com.traveo.app.feature.auth.data.remote.dto.AuthSessionResponse
import com.traveo.app.feature.auth.data.remote.dto.AuthUserDto
import com.traveo.app.feature.auth.data.remote.dto.RequestOtpRequest
import com.traveo.app.feature.auth.data.remote.dto.RequestOtpResponse
import com.traveo.app.feature.auth.data.remote.dto.VerifyOtpRequest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Request
import okio.Buffer
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Simulates the Traveo auth backend endpoints for [AuthApi].
 * Replace or disable this handler when pointing [NetworkModule] at a live backend.
 */
@Singleton
class AuthMockHandler @Inject constructor(
    private val json: Json
) : MockRouteHandler {

    override fun matches(method: String, path: String): Boolean {
        if (!method.equals("POST", ignoreCase = true)) return false
        return path.endsWith("/auth/otp/request") ||
            path.endsWith("/auth/otp/verify") ||
            path.endsWith("/auth/google")
    }

    override fun handle(request: Request): MockHttpResponse {
        val path = request.url.encodedPath
        val rawBody = readRequestBody(request)

        return when {
            path.endsWith("/auth/otp/request") -> handleRequestOtp(rawBody)
            path.endsWith("/auth/otp/verify") -> handleVerifyOtp(rawBody)
            path.endsWith("/auth/google") -> handleGoogleSignIn()
            else -> MockHttpResponse(
                code = 404,
                body = json.encodeToString(ApiErrorDto(message = "Endpoint not found"))
            )
        }
    }

    private fun handleRequestOtp(rawBody: String): MockHttpResponse {
        val payload = json.decodeFromString<RequestOtpRequest>(rawBody)
        val response = RequestOtpResponse(
            challengeId = "chl_${UUID.randomUUID().toString().take(8)}",
            destination = payload.destination,
            channel = payload.channel,
            resendCooldownSeconds = 39
        )
        return MockHttpResponse(
            code = 200,
            body = json.encodeToString(response),
            delayMs = 550L
        )
    }

    private fun handleVerifyOtp(rawBody: String): MockHttpResponse {
        val payload = json.decodeFromString<VerifyOtpRequest>(rawBody)
        // Simulate server-side rejection for code "000000" so error states can be tested cleanly.
        if (payload.code == "000000") {
            return MockHttpResponse(
                code = 400,
                body = json.encodeToString(
                    ApiErrorDto(message = "Invalid verification code. Try any code other than 000000.")
                ),
                delayMs = 450L
            )
        }

        val isEmail = payload.channel.equals("EMAIL", ignoreCase = true)
        val response = AuthSessionResponse(
            accessToken = "mock_jwt_${UUID.randomUUID().toString().take(12)}",
            user = AuthUserDto(
                id = "usr_01",
                displayName = if (isEmail) {
                    payload.destination.substringBefore("@").replaceFirstChar(Char::uppercase)
                } else {
                    "Traveo Explorer"
                },
                email = if (isEmail) payload.destination else null,
                phoneNumber = if (!isEmail) payload.destination else null
            )
        )
        return MockHttpResponse(
            code = 200,
            body = json.encodeToString(response),
            delayMs = 600L
        )
    }

    private fun handleGoogleSignIn(): MockHttpResponse {
        val response = AuthSessionResponse(
            accessToken = "mock_google_jwt_${UUID.randomUUID().toString().take(12)}",
            user = AuthUserDto(
                id = "usr_google_01",
                displayName = "Alex Rivera",
                email = "alex.rivera@gmail.com"
            )
        )
        return MockHttpResponse(
            code = 200,
            body = json.encodeToString(response),
            delayMs = 500L
        )
    }

    private fun readRequestBody(request: Request): String {
        val body = request.body ?: return "{}"
        val buffer = Buffer()
        body.writeTo(buffer)
        return buffer.readUtf8()
    }
}
