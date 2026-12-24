package com.traveo.app.feature.profile.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.profile.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _events = Channel<ProfileUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun loadProfile(forceRefresh: Boolean = false) {
        if (_uiState.value.isLoading) return
        if (!forceRefresh && _uiState.value.profile != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = profileRepository.getProfile()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(profile = result.data, isLoading = false, errorMessage = null)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun updateProfile(
        fullName: String,
        dateOfBirth: String,
        gender: String,
        countryOfResidence: String,
        homeAirport: String
    ) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (
                val result = profileRepository.updateProfile(
                    fullName = fullName,
                    dateOfBirth = dateOfBirth,
                    gender = gender,
                    countryOfResidence = countryOfResidence,
                    homeAirport = homeAirport
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(profile = result.data, isSaving = false, errorMessage = null)
                    }
                    _events.send(ProfileUiEvent.ShowMessage("Profile updated"))
                    _events.send(ProfileUiEvent.ProfileSaved)
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun uploadAvatar(imageUri: Uri) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.uploadAvatar(imageUri)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(profile = result.data, isSaving = false, errorMessage = null)
                    }
                    _events.send(ProfileUiEvent.ShowMessage("Profile photo updated"))
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun removeAvatar() {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.removeAvatar()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(profile = result.data, isSaving = false, errorMessage = null)
                    }
                    _events.send(ProfileUiEvent.ShowMessage("Profile photo removed"))
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun clearSessionState() {
        _uiState.value = ProfileUiState()
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
