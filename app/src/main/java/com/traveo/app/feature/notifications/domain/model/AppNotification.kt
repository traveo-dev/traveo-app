package com.traveo.app.feature.notifications.domain.model

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val type: String,
    val isRead: Boolean,
    val createdAt: String
)

data class NotificationFeed(
    val notifications: List<AppNotification>,
    val unreadCount: Int
)
