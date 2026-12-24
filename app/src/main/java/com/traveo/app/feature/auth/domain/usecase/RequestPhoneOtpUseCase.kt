package com.traveo.app.feature.auth.domain.usecase

import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.auth.domain.model.OtpChallenge
import com.traveo.app.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RequestPhoneOtpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(dialCode: String, phoneNumber: String): AppResult<OtpChallenge> {
        val digitsOnly = phoneNumber.filter(Char::isDigit)
        if (digitsOnly.length < 6) {
            return AppResult.Error("Please enter a valid phone number.")
        }
        return authRepository.requestPhoneOtp(dialCode.trim(), digitsOnly)
    }
}
