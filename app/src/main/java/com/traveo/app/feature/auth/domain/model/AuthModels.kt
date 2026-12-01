package com.traveo.app.feature.auth.domain.model

enum class OtpChannel {
    PHONE,
    EMAIL
}

data class AuthUser(
    val id: String,
    val displayName: String,
    val email: String? = null,
    val phoneNumber: String? = null
)

data class AuthSession(
    val accessToken: String,
    val user: AuthUser
)

data class OtpChallenge(
    val challengeId: String,
    val destination: String,
    val channel: OtpChannel,
    val resendCooldownSeconds: Int
)
