package com.traveo.app.feature.notifications.domain.repository

import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.notifications.domain.model.NotificationFeed

interface NotificationsRepository {
    suspend fun getNotifications(): AppResult<NotificationFeed>
    suspend fun registerToken(token: String): AppResult<Unit>
    suspend fun markAsRead(id: String): AppResult<NotificationFeed>
    suspend fun markAllAsRead(): AppResult<NotificationFeed>
    suspend fun sendTestNotification(title: String? = null, body: String? = null): AppResult<String>
}
