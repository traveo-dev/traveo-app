package com.traveo.app.feature.profile.data.remote

import com.traveo.app.feature.profile.data.remote.dto.ProfileDto
import com.traveo.app.feature.profile.data.remote.dto.UpdateProfileRequest
import com.traveo.app.feature.profile.data.remote.dto.UpdateSettingsRequest
import com.traveo.app.feature.profile.data.remote.dto.UserSettingsDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part

interface ProfileApi {
    @GET("profile")
    suspend fun getProfile(): ProfileDto

    @PATCH("profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): ProfileDto

    @Multipart
    @POST("profile/avatar")
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): ProfileDto

    @DELETE("profile/avatar")
    suspend fun removeAvatar(): ProfileDto

    @GET("profile/settings")
    suspend fun getSettings(): UserSettingsDto

    @PATCH("profile/settings")
    suspend fun updateSettings(@Body request: UpdateSettingsRequest): UserSettingsDto
}
