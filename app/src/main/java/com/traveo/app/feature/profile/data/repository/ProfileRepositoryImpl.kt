package com.traveo.app.feature.profile.data.repository

import android.content.Context
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.traveo.app.core.common.di.IoDispatcher
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.core.common.result.onSuccess
import com.traveo.app.core.datastore.SessionManager
import com.traveo.app.core.network.safeApiCall
import com.traveo.app.feature.profile.data.remote.ProfileApi
import com.traveo.app.feature.profile.data.remote.dto.AddPaymentMethodRequestDto
import com.traveo.app.feature.profile.data.remote.dto.CreateDocumentRequestDto
import com.traveo.app.feature.profile.data.remote.dto.CreatePassengerRequestDto
import com.traveo.app.feature.profile.data.remote.dto.CreateSupportTicketRequestDto
import com.traveo.app.feature.profile.data.remote.dto.LinkGoogleRequest
import com.traveo.app.feature.profile.data.remote.dto.RedeemPromoRequestDto
import com.traveo.app.feature.profile.data.remote.dto.SubscribePlanRequestDto
import com.traveo.app.feature.profile.data.remote.dto.UpdateBillingRequestDto
import com.traveo.app.feature.profile.data.remote.dto.UpdateLocaleRequestDto
import com.traveo.app.feature.profile.data.remote.dto.UpdatePrivacyRequestDto
import com.traveo.app.feature.profile.data.remote.dto.UpdateProfileRequest
import com.traveo.app.feature.profile.data.remote.dto.UpdateSettingsRequest
import com.traveo.app.feature.profile.data.remote.dto.UpdateTravelPreferencesRequestDto
import com.traveo.app.feature.profile.data.remote.dto.toDomain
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
import com.traveo.app.feature.profile.domain.repository.ProfileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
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

    override suspend fun uploadAvatar(imageUri: Uri): AppResult<UserProfile> = withContext(ioDispatcher) {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(imageUri) ?: "image/jpeg"
        val bytes = resolver.openInputStream(imageUri)?.use { it.readBytes() }
            ?: return@withContext AppResult.Error("Unable to read selected image.")

        val ext = when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("file", "avatar.$ext", requestBody)

        safeApiCall(json) {
            profileApi.uploadAvatar(part).toDomain()
        }.onSuccess { syncSessionDisplay(it) }
    }

    override suspend fun removeAvatar(): AppResult<UserProfile> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.removeAvatar().toDomain()
        }.onSuccess { syncSessionDisplay(it) }
    }

    override suspend fun getSettings(): AppResult<UserSettings> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.getSettings().toDomain()
        }
    }

    override suspend fun updateSettings(
        faceIdEnabled: Boolean?,
        twoFactorEnabled: Boolean?,
        pushNotifications: Boolean?,
        emailOffers: Boolean?
    ): AppResult<UserSettings> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.updateSettings(
                UpdateSettingsRequest(
                    faceIdEnabled = faceIdEnabled,
                    twoFactorEnabled = twoFactorEnabled,
                    pushNotifications = pushNotifications,
                    emailOffers = emailOffers
                )
            ).toDomain()
        }
    }

    override suspend fun getSupportInfo(): AppResult<SupportInfoModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getSupportInfo().toDomain()
            }
        }

    override suspend fun submitSupportTicket(
        subject: String,
        message: String,
        channel: String
    ): AppResult<String> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.submitSupportTicket(
                CreateSupportTicketRequestDto(subject = subject, message = message, channel = channel)
            ).message
        }
    }

    override suspend fun getPrivacySettings(): AppResult<PrivacySettingsModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getPrivacySettings().toDomain()
            }
        }

    override suspend fun updatePrivacySettings(
        analyticsEnabled: Boolean?,
        personalisedOffersEnabled: Boolean?
    ): AppResult<PrivacySettingsModel> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.updatePrivacySettings(
                UpdatePrivacyRequestDto(
                    analyticsEnabled = analyticsEnabled,
                    personalisedOffersEnabled = personalisedOffersEnabled
                )
            ).toDomain()
        }
    }

    override suspend fun exportUserData(): AppResult<String> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.exportUserData().summary
            }
        }

    override suspend fun getProviders(): AppResult<List<LinkedProvider>> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.getProviders().providers.map { it.toDomain() }
        }
    }

    override suspend fun linkGoogleProvider(idToken: String): AppResult<List<LinkedProvider>> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.linkGoogleProvider(LinkGoogleRequest(idToken = idToken))
                    .providers
                    .map { it.toDomain() }
            }
        }

    override suspend fun linkEmailProvider(): AppResult<List<LinkedProvider>> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.linkEmailProvider().providers.map { it.toDomain() }
            }
        }

    override suspend fun unlinkProvider(provider: String): AppResult<List<LinkedProvider>> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.unlinkProvider(provider).providers.map { it.toDomain() }
            }
        }

    override suspend fun getLoginActivity(): AppResult<List<LoginActivityItem>> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getLoginActivity().activities.map { it.toDomain() }
            }
        }

    override suspend fun getTrustedDevices(): AppResult<List<TrustedDevice>> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getTrustedDevices().devices.map { it.toDomain() }
            }
        }

    override suspend fun revokeTrustedDevice(id: String): AppResult<List<TrustedDevice>> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.revokeTrustedDevice(id).devices.map { it.toDomain() }
            }
        }

    override suspend fun deleteAccount(): AppResult<Unit> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.deleteAccount()
            Unit
        }.onSuccess {
            runCatching { FirebaseAuth.getInstance().signOut() }
            sessionManager.clearSession()
        }
    }

    override suspend fun getSubscription(): AppResult<SubscriptionSummary> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getSubscription().toDomain()
            }
        }

    override suspend fun subscribeToPlan(plan: String): AppResult<SubscriptionSummary> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.subscribeToPlan(SubscribePlanRequestDto(plan)).toDomain()
            }
        }

    override suspend fun cancelSubscription(): AppResult<SubscriptionSummary> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.cancelSubscription().toDomain()
            }
        }

    override suspend fun redeemPromo(code: String): AppResult<PromoRedeemResult> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.redeemPromo(RedeemPromoRequestDto(code)).toDomain()
            }
        }

    override suspend fun getPassengersDocs(): AppResult<PassengersDocsData> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getPassengersDocs().toDomain()
            }
        }

    override suspend fun addPassenger(
        fullName: String,
        passengerType: String,
        passportNumber: String?,
        isSelf: Boolean
    ): AppResult<PassengersDocsData> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.addPassenger(
                CreatePassengerRequestDto(
                    fullName = fullName,
                    passengerType = passengerType,
                    isSelf = isSelf,
                    passportNumber = passportNumber
                )
            ).toDomain()
        }
    }

    override suspend fun getSupportInfo(): AppResult<SupportInfoModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getSupportInfo().toDomain()
            }
        }

    override suspend fun submitSupportTicket(
        subject: String,
        message: String,
        channel: String
    ): AppResult<String> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.submitSupportTicket(
                CreateSupportTicketRequestDto(subject = subject, message = message, channel = channel)
            ).message
        }
    }

    override suspend fun getPrivacySettings(): AppResult<PrivacySettingsModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getPrivacySettings().toDomain()
            }
        }

    override suspend fun updatePrivacySettings(
        analyticsEnabled: Boolean?,
        personalisedOffersEnabled: Boolean?
    ): AppResult<PrivacySettingsModel> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.updatePrivacySettings(
                UpdatePrivacyRequestDto(
                    analyticsEnabled = analyticsEnabled,
                    personalisedOffersEnabled = personalisedOffersEnabled
                )
            ).toDomain()
        }
    }

    override suspend fun exportUserData(): AppResult<String> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.exportUserData().summary
            }
        }

    override suspend fun deletePassenger(id: String): AppResult<PassengersDocsData> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.deletePassenger(id).toDomain()
            }
        }

    override suspend fun addDocument(
        docType: String,
        holderName: String,
        documentNumber: String,
        expiryDate: String?
    ): AppResult<PassengersDocsData> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.addDocument(
                CreateDocumentRequestDto(
                    docType = docType,
                    holderName = holderName,
                    documentNumber = documentNumber,
                    expiryDate = expiryDate
                )
            ).toDomain()
        }
    }

    override suspend fun getSupportInfo(): AppResult<SupportInfoModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getSupportInfo().toDomain()
            }
        }

    override suspend fun submitSupportTicket(
        subject: String,
        message: String,
        channel: String
    ): AppResult<String> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.submitSupportTicket(
                CreateSupportTicketRequestDto(subject = subject, message = message, channel = channel)
            ).message
        }
    }

    override suspend fun getPrivacySettings(): AppResult<PrivacySettingsModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getPrivacySettings().toDomain()
            }
        }

    override suspend fun updatePrivacySettings(
        analyticsEnabled: Boolean?,
        personalisedOffersEnabled: Boolean?
    ): AppResult<PrivacySettingsModel> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.updatePrivacySettings(
                UpdatePrivacyRequestDto(
                    analyticsEnabled = analyticsEnabled,
                    personalisedOffersEnabled = personalisedOffersEnabled
                )
            ).toDomain()
        }
    }

    override suspend fun exportUserData(): AppResult<String> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.exportUserData().summary
            }
        }

    override suspend fun deleteDocument(id: String): AppResult<PassengersDocsData> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.deleteDocument(id).toDomain()
            }
        }

    override suspend fun getTravelPreferences(): AppResult<TravelPreferencesModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getTravelPreferences().toDomain()
            }
        }

    override suspend fun updateTravelPreferences(
        cabinClass: String?,
        seatPreference: String?,
        mealPreference: String?,
        directFlightsOnly: Boolean?,
        preferredAirlines: String?,
        roomType: String?,
        minimumRating: String?,
        priceDropAlerts: Boolean?,
        gateUpdates: Boolean?
    ): AppResult<TravelPreferencesModel> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.updateTravelPreferences(
                UpdateTravelPreferencesRequestDto(
                    cabinClass = cabinClass,
                    seatPreference = seatPreference,
                    mealPreference = mealPreference,
                    directFlightsOnly = directFlightsOnly,
                    preferredAirlines = preferredAirlines,
                    roomType = roomType,
                    minimumRating = minimumRating,
                    priceDropAlerts = priceDropAlerts,
                    gateUpdates = gateUpdates
                )
            ).toDomain()
        }
    }

    override suspend fun getSupportInfo(): AppResult<SupportInfoModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getSupportInfo().toDomain()
            }
        }

    override suspend fun submitSupportTicket(
        subject: String,
        message: String,
        channel: String
    ): AppResult<String> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.submitSupportTicket(
                CreateSupportTicketRequestDto(subject = subject, message = message, channel = channel)
            ).message
        }
    }

    override suspend fun getPrivacySettings(): AppResult<PrivacySettingsModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getPrivacySettings().toDomain()
            }
        }

    override suspend fun updatePrivacySettings(
        analyticsEnabled: Boolean?,
        personalisedOffersEnabled: Boolean?
    ): AppResult<PrivacySettingsModel> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.updatePrivacySettings(
                UpdatePrivacyRequestDto(
                    analyticsEnabled = analyticsEnabled,
                    personalisedOffersEnabled = personalisedOffersEnabled
                )
            ).toDomain()
        }
    }

    override suspend fun exportUserData(): AppResult<String> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.exportUserData().summary
            }
        }

    override suspend fun resetTravelPreferences(): AppResult<TravelPreferencesModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.resetTravelPreferences().toDomain()
            }
        }

    override suspend fun getPaymentMethods(): AppResult<PaymentMethodsData> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getPaymentMethods().toDomain()
            }
        }

    override suspend fun addPaymentMethod(
        provider: String,
        lastFour: String?,
        expiryDate: String?,
        isDefault: Boolean
    ): AppResult<PaymentMethodsData> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.addPaymentMethod(
                AddPaymentMethodRequestDto(
                    provider = provider,
                    lastFour = lastFour,
                    expiryDate = expiryDate,
                    isDefault = isDefault
                )
            ).toDomain()
        }
    }

    override suspend fun getSupportInfo(): AppResult<SupportInfoModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getSupportInfo().toDomain()
            }
        }

    override suspend fun submitSupportTicket(
        subject: String,
        message: String,
        channel: String
    ): AppResult<String> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.submitSupportTicket(
                CreateSupportTicketRequestDto(subject = subject, message = message, channel = channel)
            ).message
        }
    }

    override suspend fun getPrivacySettings(): AppResult<PrivacySettingsModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getPrivacySettings().toDomain()
            }
        }

    override suspend fun updatePrivacySettings(
        analyticsEnabled: Boolean?,
        personalisedOffersEnabled: Boolean?
    ): AppResult<PrivacySettingsModel> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.updatePrivacySettings(
                UpdatePrivacyRequestDto(
                    analyticsEnabled = analyticsEnabled,
                    personalisedOffersEnabled = personalisedOffersEnabled
                )
            ).toDomain()
        }
    }

    override suspend fun exportUserData(): AppResult<String> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.exportUserData().summary
            }
        }

    override suspend fun setDefaultPaymentMethod(id: String): AppResult<PaymentMethodsData> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.setDefaultPaymentMethod(id).toDomain()
            }
        }

    override suspend fun deletePaymentMethod(id: String): AppResult<PaymentMethodsData> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.deletePaymentMethod(id).toDomain()
            }
        }

    override suspend fun updateBillingSettings(
        billingAddress: String?,
        saveCardsForCheckout: Boolean?
    ): AppResult<PaymentMethodsData> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.updateBillingSettings(
                UpdateBillingRequestDto(
                    billingAddress = billingAddress,
                    saveCardsForCheckout = saveCardsForCheckout
                )
            ).toDomain()
        }
    }

    override suspend fun getSupportInfo(): AppResult<SupportInfoModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getSupportInfo().toDomain()
            }
        }

    override suspend fun submitSupportTicket(
        subject: String,
        message: String,
        channel: String
    ): AppResult<String> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.submitSupportTicket(
                CreateSupportTicketRequestDto(subject = subject, message = message, channel = channel)
            ).message
        }
    }

    override suspend fun getPrivacySettings(): AppResult<PrivacySettingsModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getPrivacySettings().toDomain()
            }
        }

    override suspend fun updatePrivacySettings(
        analyticsEnabled: Boolean?,
        personalisedOffersEnabled: Boolean?
    ): AppResult<PrivacySettingsModel> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.updatePrivacySettings(
                UpdatePrivacyRequestDto(
                    analyticsEnabled = analyticsEnabled,
                    personalisedOffersEnabled = personalisedOffersEnabled
                )
            ).toDomain()
        }
    }

    override suspend fun exportUserData(): AppResult<String> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.exportUserData().summary
            }
        }

    override suspend fun getLocalePreferences(): AppResult<LocalePreferencesModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getLocalePreferences().toDomain()
            }
        }

    override suspend fun updateLocalePreferences(
        language: String?,
        currency: String?,
        dateFormat: String?,
        timeFormat: String?,
        units: String?
    ): AppResult<LocalePreferencesModel> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.updateLocalePreferences(
                UpdateLocaleRequestDto(
                    language = language,
                    currency = currency,
                    dateFormat = dateFormat,
                    timeFormat = timeFormat,
                    units = units
                )
            ).toDomain()
        }
    }

    override suspend fun getSupportInfo(): AppResult<SupportInfoModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getSupportInfo().toDomain()
            }
        }

    override suspend fun submitSupportTicket(
        subject: String,
        message: String,
        channel: String
    ): AppResult<String> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.submitSupportTicket(
                CreateSupportTicketRequestDto(subject = subject, message = message, channel = channel)
            ).message
        }
    }

    override suspend fun getPrivacySettings(): AppResult<PrivacySettingsModel> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.getPrivacySettings().toDomain()
            }
        }

    override suspend fun updatePrivacySettings(
        analyticsEnabled: Boolean?,
        personalisedOffersEnabled: Boolean?
    ): AppResult<PrivacySettingsModel> = withContext(ioDispatcher) {
        safeApiCall(json) {
            profileApi.updatePrivacySettings(
                UpdatePrivacyRequestDto(
                    analyticsEnabled = analyticsEnabled,
                    personalisedOffersEnabled = personalisedOffersEnabled
                )
            ).toDomain()
        }
    }

    override suspend fun exportUserData(): AppResult<String> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                profileApi.exportUserData().summary
            }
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
