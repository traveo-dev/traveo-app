package com.traveo.app.feature.profile.domain.model

data class UserProfile(
    val id: String,
    val identifier: String,
    val identifierType: String,
    val fullName: String,
    val avatarUrl: String?,
    val email: String?,
    val phoneNumber: String?,
    val dateOfBirth: String,
    val gender: String,
    val countryOfResidence: String,
    val homeAirport: String
)
