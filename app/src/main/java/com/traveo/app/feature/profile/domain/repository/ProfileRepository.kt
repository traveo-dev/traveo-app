package com.traveo.app.feature.profile.domain.repository

import android.net.Uri
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.profile.domain.model.LinkedProvider
import com.traveo.app.feature.profile.domain.model.LoginActivityItem
import com.traveo.app.feature.profile.domain.model.PromoRedeemResult
import com.traveo.app.feature.profile.domain.model.SubscriptionSummary
import com.traveo.app.feature.profile.domain.model.TrustedDevice
import com.traveo.app.feature.profile.domain.model.UserProfile
import com.traveo.app.feature.profile.domain.model.UserSettings

interface ProfileRepository {
    suspend fun getProfile(): AppResult<UserProfile>
    suspend fun updateProfile(
        fullName: String,
        dateOfBirth: String,
        gender: String,
        countryOfResidence: String,
        homeAirport: String
    ): AppResult<UserProfile>
    suspend fun uploadAvatar(imageUri: Uri): AppResult<UserProfile>
    suspend fun removeAvatar(): AppResult<UserProfile>
    suspend fun getSettings(): AppResult<UserSettings>
    suspend fun updateSettings(
        faceIdEnabled: Boolean? = null,
        twoFactorEnabled: Boolean? = null,
        pushNotifications: Boolean? = null,
        emailOffers: Boolean? = null
    ): AppResult<UserSettings>
    suspend fun getProviders(): AppResult<List<LinkedProvider>>
    suspend fun linkGoogleProvider(idToken: String): AppResult<List<LinkedProvider>>
    suspend fun linkEmailProvider(): AppResult<List<LinkedProvider>>
    suspend fun unlinkProvider(provider: String): AppResult<List<LinkedProvider>>
    suspend fun getLoginActivity(): AppResult<List<LoginActivityItem>>
    suspend fun getTrustedDevices(): AppResult<List<TrustedDevice>>
    suspend fun revokeTrustedDevice(id: String): AppResult<List<TrustedDevice>>
    suspend fun deleteAccount(): AppResult<Unit>
    suspend fun getSubscription(): AppResult<SubscriptionSummary>
    suspend fun subscribeToPlan(plan: String): AppResult<SubscriptionSummary>
    suspend fun cancelSubscription(): AppResult<SubscriptionSummary>
    suspend fun redeemPromo(code: String): AppResult<PromoRedeemResult>
}
