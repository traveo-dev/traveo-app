package com.traveo.app.feature.notifications.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.notifications.domain.repository.NotificationsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val notificationsRepository: NotificationsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    private val _events = Channel<NotificationsUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun syncFcmToken() {
        viewModelScope.launch {
            runCatching { FirebaseMessaging.getInstance().token.await() }
                .onSuccess { token ->
                    if (token.isNotBlank()) {
                        notificationsRepository.registerToken(token)
                    }
                }
        }
    }

    fun loadNotifications(forceRefresh: Boolean = false) {
        if (_uiState.value.isLoading) return
        if (!forceRefresh && _uiState.value.notifications.isNotEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = notificationsRepository.getNotifications()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            notifications = result.data.notifications,
                            unreadCount = result.data.unreadCount,
                            isLoading = false,
                            errorMessage = null
                        )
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

    fun markAsRead(id: String) {
        viewModelScope.launch {
            when (val result = notificationsRepository.markAsRead(id)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            notifications = result.data.notifications,
                            unreadCount = result.data.unreadCount
                        )
                    }
                }
                is AppResult.Error -> {
                    _events.send(NotificationsUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            when (val result = notificationsRepository.markAllAsRead()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            notifications = result.data.notifications,
                            unreadCount = result.data.unreadCount
                        )
                    }
                }
                is AppResult.Error -> {
                    _events.send(NotificationsUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun sendTestNotification() {
        if (_uiState.value.isSendingTest) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingTest = true) }
            when (val result = notificationsRepository.sendTestNotification()) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSendingTest = false) }
                    _events.send(NotificationsUiEvent.ShowMessage(result.data))
                    loadNotifications(forceRefresh = true)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSendingTest = false) }
                    _events.send(NotificationsUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun clearSessionState() {
        _uiState.value = NotificationsUiState()
    }
}
