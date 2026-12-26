package com.traveo.app.feature.profile.presentation

import com.traveo.app.feature.profile.domain.model.LinkedProvider
import com.traveo.app.feature.profile.domain.model.LocalePreferencesModel
import com.traveo.app.feature.profile.domain.model.LoginActivityItem
import com.traveo.app.feature.profile.domain.model.PassengersDocsData
import com.traveo.app.feature.profile.domain.model.PaymentMethodsData
import com.traveo.app.feature.profile.domain.model.PrivacySettingsModel
import com.traveo.app.feature.profile.domain.model.SubscriptionSummary
import com.traveo.app.feature.profile.domain.model.SupportInfoModel
import com.traveo.app.feature.profile.domain.model.TravelPreferencesModel
import com.traveo.app.feature.profile.domain.model.TrustedDevice
import com.traveo.app.feature.profile.domain.model.UserProfile
import com.traveo.app.feature.profile.domain.model.UserSettings

data class ProfileUiState(
    val profile: UserProfile? = null,
    val settings: UserSettings? = null,
    val providers: List<LinkedProvider> = emptyList(),
    val loginActivities: List<LoginActivityItem> = emptyList(),
    val trustedDevices: List<TrustedDevice> = emptyList(),
    val subscription: SubscriptionSummary? = null,
    val passengersDocs: PassengersDocsData? = null,
    val travelPreferences: TravelPreferencesModel? = null,
    val paymentMethods: PaymentMethodsData? = null,
    val localePreferences: LocalePreferencesModel? = null,
    val supportInfo: SupportInfoModel? = null,
    val privacySettings: PrivacySettingsModel? = null,
    val isLoading: Boolean = false,
    val isSettingsLoading: Boolean = false,
    val isSecurityLoading: Boolean = false,
    val isSubscriptionLoading: Boolean = false,
    val isPassengersDocsLoading: Boolean = false,
    val isTravelPreferencesLoading: Boolean = false,
    val isPaymentMethodsLoading: Boolean = false,
    val isLocaleLoading: Boolean = false,
    val isSupportLoading: Boolean = false,
    val isPrivacyLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

sealed interface ProfileUiEvent {
    data object ProfileSaved : ProfileUiEvent
    data object SubscriptionUpdated : ProfileUiEvent
    data object AccountDeleted : ProfileUiEvent
    data class ExportReady(val summaryJson: String) : ProfileUiEvent
    data class ShowMessage(val message: String) : ProfileUiEvent
}
