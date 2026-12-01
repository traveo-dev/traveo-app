package com.traveo.app.feature.auth.domain.usecase

import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.auth.domain.model.AuthSession
import com.traveo.app.feature.auth.domain.model.OtpChannel
import com.traveo.app.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyOtpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        challengeId: String,
        channel: OtpChannel,
        destination: String,
        code: String
    ): AppResult<AuthSession> {
        val trimmedCode = code.trim()
        if (trimmedCode.length != 6 || !trimmedCode.all(Char::isDigit)) {
            return AppResult.Error("Enter the 6-digit verification code.")
        }
        return authRepository.verifyOtp(
            challengeId = challengeId,
            channel = channel,
            destination = destination,
            code = trimmedCode
        )
    }
}
