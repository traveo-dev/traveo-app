package com.traveo.app.feature.profile.domain.model

data class LocalePreferencesModel(
    val language: String = "English",
    val currency: String = "USD",
    val dateFormat: String = "DD.MM.YYYY",
    val timeFormat: String = "24-hour",
    val units: String = "Metric · km"
)
