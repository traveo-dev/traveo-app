package com.traveo.app.feature.profile.data.remote.dto

import com.traveo.app.feature.profile.domain.model.LinkedProvider
import com.traveo.app.feature.profile.domain.model.LoginActivityItem
import com.traveo.app.feature.profile.domain.model.TrustedDevice
import com.traveo.app.feature.profile.domain.model.UserProfile
import com.traveo.app.feature.profile.domain.model.UserSettings
import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    val id: String,
    val identifier: String,
    val identifierType: String,
    val fullName: String? = null,
    val avatarUrl: String? = null,
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val countryOfResidence: String? = null,
    val homeAirport: String? = null
)

@Serializable
data class UpdateProfileRequest(
    val fullName: String? = null,
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val countryOfResidence: String? = null,
    val homeAirport: String? = null
)

fun ProfileDto.toDomain(): UserProfile {
    val isEmail = identifierType.equals("email", ignoreCase = true)
    val isPhone = identifierType.equals("phone", ignoreCase = true)
    val fallbackName = identifier.substringBefore("@").replaceFirstChar(Char::uppercase)
    return UserProfile(
        id = id,
        identifier = identifier,
        identifierType = identifierType,
        fullName = fullName?.takeIf { it.isNotBlank() } ?: fallbackName,
        avatarUrl = avatarUrl?.takeIf { it.isNotBlank() },
        email = if (isEmail) identifier else null,
        phoneNumber = if (isPhone) identifier else null,
        dateOfBirth = dateOfBirth.orEmpty(),
        gender = gender.orEmpty(),
        countryOfResidence = countryOfResidence.orEmpty(),
        homeAirport = homeAirport.orEmpty()
    )
}

@Serializable
data class UserSettingsDto(
    val faceIdEnabled: Boolean,
    val twoFactorEnabled: Boolean,
    val pushNotifications: Boolean,
    val emailOffers: Boolean
)

@Serializable
data class UpdateSettingsRequest(
    val faceIdEnabled: Boolean? = null,
    val twoFactorEnabled: Boolean? = null,
    val pushNotifications: Boolean? = null,
    val emailOffers: Boolean? = null
)

fun UserSettingsDto.toDomain(): UserSettings = UserSettings(
    faceIdEnabled = faceIdEnabled,
    twoFactorEnabled = twoFactorEnabled,
    pushNotifications = pushNotifications,
    emailOffers = emailOffers
)

@Serializable
data class LinkedProviderDto(
    val provider: String,
    val identifier: String
)

@Serializable
data class ProvidersResponse(
    val providers: List<LinkedProviderDto>
)

@Serializable
data class LinkGoogleRequest(
    val idToken: String
)

fun LinkedProviderDto.toDomain(): LinkedProvider = LinkedProvider(
    provider = provider,
    identifier = identifier
)

@Serializable
data class LoginActivityDto(
    val id: String,
    val deviceInfo: String,
    val ipAddress: String? = null,
    val loginAt: String
)

@Serializable
data class LoginActivityResponse(
    val activities: List<LoginActivityDto>
)

@Serializable
data class TrustedDeviceDto(
    val id: String,
    val deviceInfo: String,
    val ipAddress: String? = null,
    val lastActiveAt: String,
    val isCurrent: Boolean = false
)

@Serializable
data class TrustedDevicesResponse(
    val devices: List<TrustedDeviceDto>
)

fun LoginActivityDto.toDomain(): LoginActivityItem = LoginActivityItem(
    id = id,
    deviceInfo = deviceInfo,
    ipAddress = ipAddress,
    loginAt = loginAt
)

fun TrustedDeviceDto.toDomain(): TrustedDevice = TrustedDevice(
    id = id,
    deviceInfo = deviceInfo,
    ipAddress = ipAddress,
    lastActiveAt = lastActiveAt,
    isCurrent = isCurrent
)
