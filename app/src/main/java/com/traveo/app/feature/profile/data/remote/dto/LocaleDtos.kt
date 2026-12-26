package com.traveo.app.feature.profile.data.remote.dto

import com.traveo.app.feature.profile.domain.model.LocalePreferencesModel
import kotlinx.serialization.Serializable

@Serializable
data class LocalePreferencesDto(
    val language: String = "English",
    val currency: String = "USD",
    val dateFormat: String = "DD.MM.YYYY",
    val timeFormat: String = "24-hour",
    val units: String = "Metric · km"
)

@Serializable
data class UpdateLocaleRequestDto(
    val language: String? = null,
    val currency: String? = null,
    val dateFormat: String? = null,
    val timeFormat: String? = null,
    val units: String? = null
)

fun LocalePreferencesDto.toDomain() = LocalePreferencesModel(
    language = language,
    currency = currency,
    dateFormat = dateFormat,
    timeFormat = timeFormat,
    units = units
)
