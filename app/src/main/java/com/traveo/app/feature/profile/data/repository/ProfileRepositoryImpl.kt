package com.traveo.app.feature.profile.data.repository

import com.traveo.app.core.common.di.IoDispatcher
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.core.common.result.onSuccess
import com.traveo.app.core.datastore.SessionManager
import com.traveo.app.core.network.safeApiCall
import com.traveo.app.feature.profile.data.remote.ProfileApi
import com.traveo.app.feature.profile.data.remote.dto.UpdateProfileRequest
import com.traveo.app.feature.profile.data.remote.dto.toDomain
import com.traveo.app.feature.profile.domain.model.UserProfile
import com.traveo.app.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val profileApi: ProfileApi,
    private val sessionManager: SessionManager,
    private val json: Json,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ProfileRepository {

    override suspend fun getProfile(): AppResult<UserProfile> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.getProfile().toDomain()
        }.onSuccess { syncSessionDisplay(it) }
    }

    override suspend fun updateProfile(
        fullName: String,
        dateOfBirth: String,
        gender: String,
        countryOfResidence: String,
        homeAirport: String
    ): AppResult<UserProfile> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.updateProfile(
                UpdateProfileRequest(
                    fullName = fullName.trim().ifBlank { null },
                    dateOfBirth = dateOfBirth.trim().ifBlank { null },
                    gender = gender.trim().ifBlank { null },
                    countryOfResidence = countryOfResidence.trim().ifBlank { null },
                    homeAirport = homeAirport.trim().ifBlank { null }
                )
            ).toDomain()
        }.onSuccess { syncSessionDisplay(it) }
    }

    private suspend fun syncSessionDisplay(profile: UserProfile) {
        val current = sessionManager.sessionFlow.first() ?: return
        sessionManager.saveSession(
            current.copy(
                displayName = profile.fullName,
                email = profile.email ?: current.email,
                phoneNumber = profile.phoneNumber ?: current.phoneNumber
            )
        )
    }
}
