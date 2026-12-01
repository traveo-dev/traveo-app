package com.traveo.app.feature.auth.domain.usecase

import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.auth.domain.model.AuthSession
import com.traveo.app.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class SignInWithGoogleUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(idToken: String): AppResult<AuthSession> {
        if (idToken.isBlank()) {
            return AppResult.Error("Google sign-in token is missing.")
        }
        return authRepository.signInWithGoogle(idToken)
    }
}
