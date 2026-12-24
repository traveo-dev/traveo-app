package com.traveo.app.feature.profile.data.remote

import com.traveo.app.feature.profile.data.remote.dto.ProfileDto
import com.traveo.app.feature.profile.data.remote.dto.UpdateProfileRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH

interface ProfileApi {
    @GET("profile")
    suspend fun getProfile(): ProfileDto

    @PATCH("profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): ProfileDto
}
