package com.traveo.app.feature.profile.domain.repository

import android.net.Uri
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.profile.domain.model.LinkedProvider
import com.traveo.app.feature.profile.domain.model.LocalePreferencesModel
import com.traveo.app.feature.profile.domain.model.LoginActivityItem
import com.traveo.app.feature.profile.domain.model.PassengersDocsData
import com.traveo.app.feature.profile.domain.model.PaymentMethodsData
import com.traveo.app.feature.profile.domain.model.PrivacySettingsModel
import com.traveo.app.feature.profile.domain.model.PromoRedeemResult
import com.traveo.app.feature.profile.domain.model.SubscriptionSummary
import com.traveo.app.feature.profile.domain.model.SupportInfoModel
import com.traveo.app.feature.profile.domain.model.TravelPreferencesModel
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
    suspend fun getPassengersDocs(): AppResult<PassengersDocsData>
    suspend fun addPassenger(
        fullName: String,
        passengerType: String,
        passportNumber: String?,
        isSelf: Boolean = false
    ): AppResult<PassengersDocsData>
    suspend fun deletePassenger(id: String): AppResult<PassengersDocsData>
    suspend fun addDocument(
        docType: String,
        holderName: String,
        documentNumber: String,
        expiryDate: String?
    ): AppResult<PassengersDocsData>
    suspend fun deleteDocument(id: String): AppResult<PassengersDocsData>
    suspend fun getTravelPreferences(): AppResult<TravelPreferencesModel>
    suspend fun updateTravelPreferences(
        cabinClass: String? = null,
        seatPreference: String? = null,
        mealPreference: String? = null,
        directFlightsOnly: Boolean? = null,
        preferredAirlines: String? = null,
        roomType: String? = null,
        minimumRating: String? = null,
        priceDropAlerts: Boolean? = null,
        gateUpdates: Boolean? = null
    ): AppResult<TravelPreferencesModel>
    suspend fun resetTravelPreferences(): AppResult<TravelPreferencesModel>
    suspend fun getPaymentMethods(): AppResult<PaymentMethodsData>
    suspend fun addPaymentMethod(
        provider: String,
        lastFour: String? = null,
        expiryDate: String? = null,
        isDefault: Boolean = false
    ): AppResult<PaymentMethodsData>
    suspend fun setDefaultPaymentMethod(id: String): AppResult<PaymentMethodsData>
    suspend fun deletePaymentMethod(id: String): AppResult<PaymentMethodsData>
    suspend fun updateBillingSettings(
        billingAddress: String? = null,
        saveCardsForCheckout: Boolean? = null
    ): AppResult<PaymentMethodsData>
    suspend fun getLocalePreferences(): AppResult<LocalePreferencesModel>
    suspend fun updateLocalePreferences(
        language: String? = null,
        currency: String? = null,
        dateFormat: String? = null,
        timeFormat: String? = null,
        units: String? = null
    ): AppResult<LocalePreferencesModel>
    suspend fun getSupportInfo(): AppResult<SupportInfoModel>
    suspend fun submitSupportTicket(subject: String, message: String, channel: String): AppResult<String>
    suspend fun getPrivacySettings(): AppResult<PrivacySettingsModel>
    suspend fun updatePrivacySettings(
        analyticsEnabled: Boolean? = null,
        personalisedOffersEnabled: Boolean? = null
    ): AppResult<PrivacySettingsModel>
    suspend fun exportUserData(): AppResult<String>
}
