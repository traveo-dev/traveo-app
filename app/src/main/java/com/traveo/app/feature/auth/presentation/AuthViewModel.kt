package com.traveo.app.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.auth.domain.model.OtpChannel
import com.traveo.app.feature.auth.domain.repository.AuthRepository
import com.traveo.app.feature.auth.domain.usecase.RequestEmailOtpUseCase
import com.traveo.app.feature.auth.domain.usecase.RequestPhoneOtpUseCase
import com.traveo.app.feature.auth.domain.usecase.SignInWithGoogleUseCase
import com.traveo.app.feature.auth.domain.usecase.SignOutUseCase
import com.traveo.app.feature.auth.domain.usecase.VerifyOtpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val requestPhoneOtpUseCase: RequestPhoneOtpUseCase,
    private val requestEmailOtpUseCase: RequestEmailOtpUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val signOutUseCase: SignOutUseCase,
    authRepository: AuthRepository
) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean?> = authRepository.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _events = Channel<AuthUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun requestPhoneOtp(dialCode: String, phoneNumber: String) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = requestPhoneOtpUseCase(dialCode, phoneNumber)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, pendingChallenge = result.data)
                    }
                    _events.send(AuthUiEvent.NavigateToOtp(OtpChannel.PHONE))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun requestEmailOtp(email: String) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = requestEmailOtpUseCase(email)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, pendingChallenge = result.data)
                    }
                    _events.send(AuthUiEvent.NavigateToOtp(OtpChannel.EMAIL))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun resendOtp() {
        val challenge = _uiState.value.pendingChallenge ?: return
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = when (challenge.channel) {
                OtpChannel.PHONE -> {
                    val parts = challenge.destination.split(" ", limit = 2)
                    val dialCode = parts.getOrElse(0) { "" }
                    val phone = parts.getOrElse(1) { challenge.destination }
                    requestPhoneOtpUseCase(dialCode, phone)
                }
                OtpChannel.EMAIL -> requestEmailOtpUseCase(challenge.destination)
            }
            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, pendingChallenge = result.data) }
                    _events.send(AuthUiEvent.ShowMessage("Verification code resent"))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun verifyOtp(code: String) {
        if (_uiState.value.isLoading) return
        val challenge = _uiState.value.pendingChallenge
        if (challenge == null) {
            _uiState.update { it.copy(errorMessage = "Session expired. Please request a new code.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = verifyOtpUseCase(
                    challengeId = challenge.challengeId,
                    channel = challenge.channel,
                    destination = challenge.destination,
                    code = code
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, pendingChallenge = null) }
                    _events.send(AuthUiEvent.NavigateToHome)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun signInWithGoogle(idToken: String = "mock_google_id_token") {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = signInWithGoogleUseCase(idToken)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(AuthUiEvent.NavigateToHome)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            signOutUseCase()
            _uiState.value = AuthUiState()
            _events.send(AuthUiEvent.NavigateToWelcome)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
