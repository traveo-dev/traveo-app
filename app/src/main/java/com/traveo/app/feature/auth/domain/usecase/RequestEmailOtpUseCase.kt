package com.traveo.app.feature.auth.domain.usecase

import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.auth.domain.model.OtpChallenge
import com.traveo.app.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RequestEmailOtpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String): AppResult<OtpChallenge> {
        val normalized = email.trim()
        if (!EMAIL_REGEX.matches(normalized)) {
            return AppResult.Error("Please enter a valid email address.")
        }
        return authRepository.requestEmailOtp(normalized)
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
