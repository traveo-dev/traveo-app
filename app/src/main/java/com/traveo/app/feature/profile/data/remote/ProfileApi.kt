package com.traveo.app.feature.profile.data.remote

import com.traveo.app.feature.auth.data.remote.dto.MessageResponse
import com.traveo.app.feature.profile.data.remote.dto.AddPaymentMethodRequestDto
import com.traveo.app.feature.profile.data.remote.dto.CreateDocumentRequestDto
import com.traveo.app.feature.profile.data.remote.dto.CreatePassengerRequestDto
import com.traveo.app.feature.profile.data.remote.dto.CreateSupportTicketRequestDto
import com.traveo.app.feature.profile.data.remote.dto.ExportDataResponseDto
import com.traveo.app.feature.profile.data.remote.dto.LinkGoogleRequest
import com.traveo.app.feature.profile.data.remote.dto.LocalePreferencesDto
import com.traveo.app.feature.profile.data.remote.dto.LoginActivityResponse
import com.traveo.app.feature.profile.data.remote.dto.PassengersDocsResponseDto
import com.traveo.app.feature.profile.data.remote.dto.PaymentMethodsResponseDto
import com.traveo.app.feature.profile.data.remote.dto.PrivacySettingsDto
import com.traveo.app.feature.profile.data.remote.dto.ProfileDto
import com.traveo.app.feature.profile.data.remote.dto.ProvidersResponse
import com.traveo.app.feature.profile.data.remote.dto.RedeemPromoRequestDto
import com.traveo.app.feature.profile.data.remote.dto.RedeemPromoResponseDto
import com.traveo.app.feature.profile.data.remote.dto.SubscribePlanRequestDto
import com.traveo.app.feature.profile.data.remote.dto.SubscriptionResponseDto
import com.traveo.app.feature.profile.data.remote.dto.SupportInfoResponseDto
import com.traveo.app.feature.profile.data.remote.dto.SupportTicketResponseDto
import com.traveo.app.feature.profile.data.remote.dto.TravelPreferencesDto
import com.traveo.app.feature.profile.data.remote.dto.TrustedDevicesResponse
import com.traveo.app.feature.profile.data.remote.dto.UpdateBillingRequestDto
import com.traveo.app.feature.profile.data.remote.dto.UpdateLocaleRequestDto
import com.traveo.app.feature.profile.data.remote.dto.UpdatePrivacyRequestDto
import com.traveo.app.feature.profile.data.remote.dto.UpdateProfileRequest
import com.traveo.app.feature.profile.data.remote.dto.UpdateSettingsRequest
import com.traveo.app.feature.profile.data.remote.dto.UpdateTravelPreferencesRequestDto
import com.traveo.app.feature.profile.data.remote.dto.UserSettingsDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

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

    @GET("profile/providers")
    suspend fun getProviders(): ProvidersResponse

    @POST("profile/providers/google")
    suspend fun linkGoogleProvider(@Body request: LinkGoogleRequest): ProvidersResponse

    @POST("profile/providers/email")
    suspend fun linkEmailProvider(): ProvidersResponse

    @DELETE("profile/providers/{provider}")
    suspend fun unlinkProvider(@Path("provider") provider: String): ProvidersResponse

    @GET("profile/login-activity")
    suspend fun getLoginActivity(): LoginActivityResponse

    @GET("profile/trusted-devices")
    suspend fun getTrustedDevices(): TrustedDevicesResponse

    @DELETE("profile/trusted-devices/{id}")
    suspend fun revokeTrustedDevice(@Path("id") id: String): TrustedDevicesResponse

    @DELETE("profile")
    suspend fun deleteAccount(): MessageResponse

    @GET("profile/subscription")
    suspend fun getSubscription(): SubscriptionResponseDto

    @POST("profile/subscription/subscribe")
    suspend fun subscribeToPlan(@Body request: SubscribePlanRequestDto): SubscriptionResponseDto

    @POST("profile/subscription/cancel")
    suspend fun cancelSubscription(): SubscriptionResponseDto

    @POST("profile/subscription/promo")
    suspend fun redeemPromo(@Body request: RedeemPromoRequestDto): RedeemPromoResponseDto

    @GET("profile/passengers-docs")
    suspend fun getPassengersDocs(): PassengersDocsResponseDto

    @POST("profile/passengers")
    suspend fun addPassenger(@Body request: CreatePassengerRequestDto): PassengersDocsResponseDto

    @DELETE("profile/passengers/{id}")
    suspend fun deletePassenger(@Path("id") id: String): PassengersDocsResponseDto

    @POST("profile/documents")
    suspend fun addDocument(@Body request: CreateDocumentRequestDto): PassengersDocsResponseDto

    @DELETE("profile/documents/{id}")
    suspend fun deleteDocument(@Path("id") id: String): PassengersDocsResponseDto

    @GET("profile/travel-preferences")
    suspend fun getTravelPreferences(): TravelPreferencesDto

    @PATCH("profile/travel-preferences")
    suspend fun updateTravelPreferences(@Body request: UpdateTravelPreferencesRequestDto): TravelPreferencesDto

    @POST("profile/travel-preferences/reset")
    suspend fun resetTravelPreferences(): TravelPreferencesDto

    @GET("profile/payment-methods")
    suspend fun getPaymentMethods(): PaymentMethodsResponseDto

    @POST("profile/payment-methods")
    suspend fun addPaymentMethod(@Body request: AddPaymentMethodRequestDto): PaymentMethodsResponseDto

    @PATCH("profile/payment-methods/{id}/default")
    suspend fun setDefaultPaymentMethod(@Path("id") id: String): PaymentMethodsResponseDto

    @DELETE("profile/payment-methods/{id}")
    suspend fun deletePaymentMethod(@Path("id") id: String): PaymentMethodsResponseDto

    @PATCH("profile/payment-methods/billing")
    suspend fun updateBillingSettings(@Body request: UpdateBillingRequestDto): PaymentMethodsResponseDto

    @GET("profile/locale")
    suspend fun getLocalePreferences(): LocalePreferencesDto

    @PATCH("profile/locale")
    suspend fun updateLocalePreferences(@Body request: UpdateLocaleRequestDto): LocalePreferencesDto

    @GET("profile/support")
    suspend fun getSupportInfo(): SupportInfoResponseDto

    @POST("profile/support/tickets")
    suspend fun submitSupportTicket(@Body request: CreateSupportTicketRequestDto): SupportTicketResponseDto

    @GET("profile/privacy")
    suspend fun getPrivacySettings(): PrivacySettingsDto

    @PATCH("profile/privacy")
    suspend fun updatePrivacySettings(@Body request: UpdatePrivacyRequestDto): PrivacySettingsDto

    @GET("profile/export")
    suspend fun exportUserData(): ExportDataResponseDto
}
