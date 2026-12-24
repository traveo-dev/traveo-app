package com.traveo.app.feature.auth.data.remote

import com.traveo.app.feature.auth.data.remote.dto.AuthSessionResponse
import com.traveo.app.feature.auth.data.remote.dto.GoogleSignInRequest
import com.traveo.app.feature.auth.data.remote.dto.MessageResponse
import com.traveo.app.feature.auth.data.remote.dto.RequestOtpRequest
import com.traveo.app.feature.auth.data.remote.dto.RequestOtpResponse
import com.traveo.app.feature.auth.data.remote.dto.VerifyOtpRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/otp/request")
    suspend fun requestOtp(@Body request: RequestOtpRequest): RequestOtpResponse

    @POST("auth/otp/verify")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): AuthSessionResponse

    @POST("auth/firebase")
    suspend fun signInWithGoogle(@Body request: GoogleSignInRequest): AuthSessionResponse

    @POST("auth/logout")
    suspend fun logout(): MessageResponse
}
