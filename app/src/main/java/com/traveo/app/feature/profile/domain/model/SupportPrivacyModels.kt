package com.traveo.app.feature.profile.domain.model

data class SupportFaqItem(
    val question: String,
    val answer: String
)

data class SupportInfoModel(
    val supportEmail: String = "support@traveo.com",
    val supportPhone: String = "+18884021190",
    val faqs: List<SupportFaqItem> = emptyList()
)

data class PrivacySettingsModel(
    val version: String = "4.2",
    val lastUpdated: String = "12 June 2026",
    val analyticsEnabled: Boolean = true,
    val personalisedOffersEnabled: Boolean = false
)
