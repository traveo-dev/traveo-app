package com.traveo.app.feature.profile.domain.model

data class UserSettings(
    val faceIdEnabled: Boolean = false,
    val twoFactorEnabled: Boolean = false,
    val pushNotifications: Boolean = true,
    val emailOffers: Boolean = false
)

data class LinkedProvider(
    val provider: String,
    val identifier: String
)

data class LoginActivityItem(
    val id: String,
    val deviceInfo: String,
    val ipAddress: String?,
    val loginAt: String
)

data class TrustedDevice(
    val id: String,
    val deviceInfo: String,
    val ipAddress: String?,
    val lastActiveAt: String,
    val isCurrent: Boolean
)
