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
