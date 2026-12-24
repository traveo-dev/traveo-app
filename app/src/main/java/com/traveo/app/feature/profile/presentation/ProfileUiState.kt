package com.traveo.app.feature.profile.presentation

import com.traveo.app.feature.profile.domain.model.LinkedProvider
import com.traveo.app.feature.profile.domain.model.UserProfile
import com.traveo.app.feature.profile.domain.model.UserSettings

data class ProfileUiState(
    val profile: UserProfile? = null,
    val settings: UserSettings? = null,
    val providers: List<LinkedProvider> = emptyList(),
    val isLoading: Boolean = false,
    val isSettingsLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

sealed interface ProfileUiEvent {
    data object ProfileSaved : ProfileUiEvent
    data class ShowMessage(val message: String) : ProfileUiEvent
}
