package com.traveo.app.feature.auth.data.remote.dto

import com.traveo.app.feature.auth.domain.model.AuthSession
import com.traveo.app.feature.auth.domain.model.AuthUser
import com.traveo.app.feature.auth.domain.model.OtpChallenge
import com.traveo.app.feature.auth.domain.model.OtpChannel
import kotlinx.serialization.Serializable

@Serializable
data class RequestOtpRequest(
    val channel: String,
    val destination: String
)

@Serializable
data class RequestOtpResponse(
    val challengeId: String,
    val destination: String,
    val channel: String,
    val resendCooldownSeconds: Int
)

@Serializable
data class VerifyOtpRequest(
    val challengeId: String,
    val channel: String,
    val destination: String,
    val code: String
)

@Serializable
data class GoogleSignInRequest(
    val idToken: String
)

@Serializable
data class AuthUserDto(
    val id: String,
    val displayName: String,
    val email: String? = null,
    val phoneNumber: String? = null
)

@Serializable
data class AuthSessionResponse(
    val accessToken: String,
    val user: AuthUserDto
)

fun RequestOtpResponse.toDomain(): OtpChallenge = OtpChallenge(
    challengeId = challengeId,
    destination = destination,
    channel = if (channel.equals("EMAIL", ignoreCase = true)) OtpChannel.EMAIL else OtpChannel.PHONE,
    resendCooldownSeconds = resendCooldownSeconds
)

fun AuthUserDto.toDomain(): AuthUser = AuthUser(
    id = id,
    displayName = displayName,
    email = email,
    phoneNumber = phoneNumber
)

fun AuthSessionResponse.toDomain(): AuthSession = AuthSession(
    accessToken = accessToken,
    user = user.toDomain()
)
