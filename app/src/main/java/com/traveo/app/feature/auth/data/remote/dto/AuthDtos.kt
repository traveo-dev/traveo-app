package com.traveo.app.feature.auth.data.remote.dto

import com.traveo.app.feature.auth.domain.model.AuthSession
import com.traveo.app.feature.auth.domain.model.AuthUser
import com.traveo.app.feature.auth.domain.model.OtpChallenge
import com.traveo.app.feature.auth.domain.model.OtpChannel
import kotlinx.serialization.Serializable

@Serializable
data class RequestOtpRequest(
    val identifier: String,
    val type: String
)

@Serializable
data class RequestOtpResponse(
    val message: String
)

@Serializable
data class VerifyOtpRequest(
    val identifier: String,
    val code: String
)

@Serializable
data class MessageResponse(
    val message: String
)

@Serializable
data class GoogleSignInRequest(
    val idToken: String
)

@Serializable
data class AuthUserDto(
    val id: String,
    val identifier: String? = null,
    val type: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val phoneNumber: String? = null
)

@Serializable
data class AuthSessionResponse(
    val token: String? = null,
    val accessToken: String? = null,
    val user: AuthUserDto
)

fun RequestOtpResponse.toDomain(
    channel: OtpChannel,
    destination: String
): OtpChallenge = OtpChallenge(
    challengeId = destination,
    destination = destination,
    channel = channel,
    resendCooldownSeconds = 39
)

fun AuthUserDto.toDomain(): AuthUser {
    val resolvedEmail = email ?: if (type.equals("email", ignoreCase = true)) identifier else null
    val resolvedPhone = phoneNumber ?: if (type.equals("phone", ignoreCase = true)) identifier else null
    val resolvedName = displayName
        ?: identifier?.substringBefore("@")?.replaceFirstChar(Char::uppercase)
        ?: "Traveo User"

    return AuthUser(
        id = id,
        displayName = resolvedName,
        email = resolvedEmail,
        phoneNumber = resolvedPhone
    )
}

fun AuthSessionResponse.toDomain(): AuthSession = AuthSession(
    accessToken = token ?: accessToken.orEmpty(),
    user = user.toDomain()
)
