package com.traveo.app.feature.auth.data.remote

import com.traveo.app.core.common.result.AppResult
import com.traveo.app.core.network.mock.MockApiInterceptor
import com.traveo.app.core.network.safeApiCall
import com.traveo.app.feature.auth.data.remote.dto.RequestOtpRequest
import com.traveo.app.feature.auth.data.remote.dto.VerifyOtpRequest
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class AuthApiMockPipelineTest {

    private lateinit var json: Json
    private lateinit var authApi: AuthApi

    @Before
    fun setUp() {
        json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            encodeDefaults = true
        }
        val mockInterceptor = MockApiInterceptor(setOf(AuthMockHandler(json)))
        val client = OkHttpClient.Builder()
            .addInterceptor(mockInterceptor)
            .build()
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.traveo.mock/v1/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        authApi = retrofit.create(AuthApi::class.java)
    }

    @Test
    fun `requestOtp and verifyOtp succeed through Retrofit mock pipeline`() = runTest {
        val otpResult = safeApiCall(json) {
            authApi.requestOtp(RequestOtpRequest(channel = "EMAIL", destination = "alex@traveo.com"))
        }
        assertTrue(otpResult is AppResult.Success)
        val challenge = (otpResult as AppResult.Success).data
        assertEquals("alex@traveo.com", challenge.destination)

        val verifyResult = safeApiCall(json) {
            authApi.verifyOtp(
                VerifyOtpRequest(
                    challengeId = challenge.challengeId,
                    channel = "EMAIL",
                    destination = challenge.destination,
                    code = "123456"
                )
            )
        }
        assertTrue(verifyResult is AppResult.Success)
        val session = (verifyResult as AppResult.Success).data
        assertEquals("alex@traveo.com", session.user.email)
    }

    @Test
    fun `verifyOtp with 000000 returns HTTP 400 mapped to AppResult Error`() = runTest {
        val errorResult = safeApiCall(json) {
            authApi.verifyOtp(
                VerifyOtpRequest(
                    challengeId = "chl_123",
                    channel = "PHONE",
                    destination = "+1 5551234567",
                    code = "000000"
                )
            )
        }
        assertTrue(errorResult is AppResult.Error)
        val error = errorResult as AppResult.Error
        assertEquals(400, error.code)
        assertTrue(error.message.contains("Invalid verification code"))
    }
}
