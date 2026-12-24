package com.traveo.app.feature.profile.domain.repository

import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.profile.domain.model.UserProfile

interface ProfileRepository {
    suspend fun getProfile(): AppResult<UserProfile>
    suspend fun updateProfile(
        fullName: String,
        dateOfBirth: String,
        gender: String,
        countryOfResidence: String,
        homeAirport: String
    ): AppResult<UserProfile>
}
