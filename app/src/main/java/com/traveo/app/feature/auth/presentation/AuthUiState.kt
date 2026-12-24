package com.traveo.app.feature.auth.presentation

import com.traveo.app.feature.auth.domain.model.OtpChallenge
import com.traveo.app.feature.auth.domain.model.OtpChannel

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val pendingChallenge: OtpChallenge? = null
)

sealed interface AuthUiEvent {
    data class NavigateToOtp(val channel: OtpChannel) : AuthUiEvent
    data object NavigateToHome : AuthUiEvent
    data object NavigateToWelcome : AuthUiEvent
    data class ShowMessage(val message: String) : AuthUiEvent
}
