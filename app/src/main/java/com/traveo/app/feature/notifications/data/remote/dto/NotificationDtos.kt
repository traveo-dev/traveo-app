package com.traveo.app.feature.notifications.data.remote.dto

import com.traveo.app.feature.notifications.domain.model.AppNotification
import com.traveo.app.feature.notifications.domain.model.NotificationFeed
import kotlinx.serialization.Serializable

@Serializable
data class NotificationDto(
    val id: String,
    val title: String,
    val body: String,
    val type: String,
    val isRead: Boolean,
    val createdAt: String
)

@Serializable
data class NotificationsResponse(
    val notifications: List<NotificationDto>,
    val unreadCount: Int
)

@Serializable
data class RegisterTokenRequest(
    val token: String
)

@Serializable
data class SendTestNotificationRequest(
    val title: String? = null,
    val body: String? = null
)

fun NotificationDto.toDomain(): AppNotification = AppNotification(
    id = id,
    title = title,
    body = body,
    type = type,
    isRead = isRead,
    createdAt = createdAt
)

fun NotificationsResponse.toDomain(): NotificationFeed = NotificationFeed(
    notifications = notifications.map { it.toDomain() },
    unreadCount = unreadCount
)
