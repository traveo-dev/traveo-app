package com.traveo.app.feature.notifications.presentation

import com.traveo.app.feature.notifications.domain.model.AppNotification

data class NotificationsUiState(
    val notifications: List<AppNotification> = emptyList(),
    val unreadCount: Int = 0,
    val isLoading: Boolean = false,
    val isSendingTest: Boolean = false,
    val errorMessage: String? = null
)

sealed interface NotificationsUiEvent {
    data class ShowMessage(val message: String) : NotificationsUiEvent
}
