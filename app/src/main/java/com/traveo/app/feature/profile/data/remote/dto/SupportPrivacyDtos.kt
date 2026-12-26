package com.traveo.app.feature.profile.data.remote.dto

import com.traveo.app.feature.profile.domain.model.PrivacySettingsModel
import com.traveo.app.feature.profile.domain.model.SupportFaqItem
import com.traveo.app.feature.profile.domain.model.SupportInfoModel
import kotlinx.serialization.Serializable

@Serializable
data class SupportFaqDto(
    val question: String,
    val answer: String
)

@Serializable
data class SupportInfoResponseDto(
    val supportEmail: String = "support@traveo.com",
    val supportPhone: String = "+18884021190",
    val faqs: List<SupportFaqDto> = emptyList()
)

@Serializable
data class CreateSupportTicketRequestDto(
    val subject: String,
    val message: String,
    val channel: String = "in_app"
)

@Serializable
data class SupportTicketResponseDto(
    val id: String,
    val status: String,
    val message: String
)

@Serializable
data class PrivacySettingsDto(
    val version: String = "4.2",
    val lastUpdated: String = "12 June 2026",
    val analyticsEnabled: Boolean = true,
    val personalisedOffersEnabled: Boolean = false
)

@Serializable
data class UpdatePrivacyRequestDto(
    val analyticsEnabled: Boolean? = null,
    val personalisedOffersEnabled: Boolean? = null
)

@Serializable
data class ExportDataResponseDto(
    val exportedAt: String,
    val summary: String
)

fun SupportInfoResponseDto.toDomain() = SupportInfoModel(
    supportEmail = supportEmail,
    supportPhone = supportPhone,
    faqs = faqs.map { SupportFaqItem(question = it.question, answer = it.answer) }
)

fun PrivacySettingsDto.toDomain() = PrivacySettingsModel(
    version = version,
    lastUpdated = lastUpdated,
    analyticsEnabled = analyticsEnabled,
    personalisedOffersEnabled = personalisedOffersEnabled
)
