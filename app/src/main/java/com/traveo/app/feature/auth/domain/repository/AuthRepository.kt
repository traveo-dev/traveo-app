package com.traveo.app.feature.auth.domain.repository

import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.auth.domain.model.AuthSession
import com.traveo.app.feature.auth.domain.model.OtpChallenge
import com.traveo.app.feature.auth.domain.model.OtpChannel
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val isLoggedIn: Flow<Boolean>
    suspend fun requestPhoneOtp(dialCode: String, phoneNumber: String): AppResult<OtpChallenge>
    suspend fun requestEmailOtp(email: String): AppResult<OtpChallenge>
    suspend fun verifyOtp(
        challengeId: String,
        channel: OtpChannel,
        destination: String,
        code: String
    ): AppResult<AuthSession>

    suspend fun signInWithGoogle(idToken: String): AppResult<AuthSession>
    suspend fun signOut()
}
