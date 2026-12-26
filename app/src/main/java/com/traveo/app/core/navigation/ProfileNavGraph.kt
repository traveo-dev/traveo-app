package com.traveo.app.core.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.traveo.app.feature.auth.presentation.AuthViewModel
import com.traveo.app.feature.profile.presentation.EditProfileScreen
import com.traveo.app.feature.profile.presentation.HelpSupportScreen
import com.traveo.app.feature.profile.presentation.LanguageCurrencyScreen
import com.traveo.app.feature.profile.presentation.LoginActivityScreen
import com.traveo.app.feature.profile.presentation.PassengersDocsScreen
import com.traveo.app.feature.profile.presentation.PaymentMethodsScreen
import com.traveo.app.feature.profile.presentation.PlanSubscriptionScreen
import com.traveo.app.feature.profile.presentation.PrivacyPolicyScreen
import com.traveo.app.feature.profile.presentation.ProfileUiState
import com.traveo.app.feature.profile.presentation.ProfileViewModel
import com.traveo.app.feature.profile.presentation.SearchProfileScreen
import com.traveo.app.feature.profile.presentation.SettingsSecurityScreen
import com.traveo.app.feature.profile.presentation.TravelPreferencesScreen
import com.traveo.app.feature.profile.presentation.TrustedDevicesScreen
import com.traveo.app.feature.profile.presentation.UpgradeProScreen

@Composable
fun ProfileRouteContent(
    destination: TraveoDestination,
    navigator: TraveoNavigator,
    authViewModel: AuthViewModel,
    profileViewModel: ProfileViewModel,
    profileUiState: ProfileUiState,
    onPopBack: () -> Unit
) {
    val context = LocalContext.current

    when (destination) {
        TraveoDestination.SearchProfile -> {
            SearchProfileScreen(
                onBackClick = onPopBack,
                onResultClick = { result ->
                    when (result) {
                        "Payment Methods" -> navigator.navigateTo(TraveoDestination.PaymentMethods)
                        "Plan & Subscription" -> navigator.navigateTo(TraveoDestination.PlanSubscription)
                    }
                }
            )
        }
        TraveoDestination.EditProfile -> {
            LaunchedEffect(Unit) {
                profileViewModel.clearError()
                if (profileUiState.profile == null) {
                    profileViewModel.loadProfile()
                }
            }
            EditProfileScreen(
                profile = profileUiState.profile,
                isLoading = profileUiState.isLoading,
                isSaving = profileUiState.isSaving,
                errorMessage = profileUiState.errorMessage,
                onRefresh = { profileViewModel.loadProfile(forceRefresh = true) },
                onBackClick = onPopBack,
                onUploadAvatar = { uri -> profileViewModel.uploadAvatar(uri) },
                onRemoveAvatar = { profileViewModel.removeAvatar() },
                onSaveClick = { fullName, dob, gender, country, homeAirport ->
                    profileViewModel.updateProfile(
                        fullName = fullName,
                        dateOfBirth = dob,
                        gender = gender,
                        countryOfResidence = country,
                        homeAirport = homeAirport
                    )
                }
            )
        }
        TraveoDestination.UpgradePro -> {
            UpgradeProScreen(
                isSaving = profileUiState.isSaving,
                onBackClick = onPopBack,
                onStartTrialClick = { planSlug ->
                    profileViewModel.subscribeToPlan(planSlug)
                }
            )
        }
        TraveoDestination.SettingsSecurity -> {
            LaunchedEffect(Unit) {
                if (profileUiState.profile == null) profileViewModel.loadProfile()
                if (profileUiState.settings == null) profileViewModel.loadSettings()
                if (profileUiState.providers.isEmpty()) profileViewModel.loadProviders()
                if (profileUiState.trustedDevices.isEmpty()) profileViewModel.loadTrustedDevices()
            }
            SettingsSecurityScreen(
                profile = profileUiState.profile,
                settings = profileUiState.settings,
                providers = profileUiState.providers,
                trustedDeviceCount = profileUiState.trustedDevices.size.takeIf { it > 0 },
                isLoading = profileUiState.isSettingsLoading,
                isSaving = profileUiState.isSaving,
                onRefresh = {
                    profileViewModel.loadProfile(forceRefresh = true)
                    profileViewModel.loadSettings(forceRefresh = true)
                    profileViewModel.loadProviders(forceRefresh = true)
                    profileViewModel.loadTrustedDevices(forceRefresh = true)
                },
                onBackClick = onPopBack,
                onFaceIdToggle = { enabled -> profileViewModel.updateSettings(faceIdEnabled = enabled) },
                onTwoFactorToggle = { enabled -> profileViewModel.updateSettings(twoFactorEnabled = enabled) },
                onPushNotificationsToggle = { enabled -> profileViewModel.updateSettings(pushNotifications = enabled) },
                onEmailOffersToggle = { enabled -> profileViewModel.updateSettings(emailOffers = enabled) },
                onLinkGoogle = { idToken -> profileViewModel.linkGoogle(idToken) },
                onLinkEmail = { profileViewModel.linkEmail() },
                onUnlinkProvider = { provider -> profileViewModel.unlinkProvider(provider) },
                onDeleteAccount = { profileViewModel.deleteAccount() },
                onShowMessage = { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() },
                onItemClick = { item ->
                    when (item) {
                        "Log out" -> authViewModel.signOut()
                        "Trusted devices" -> navigator.navigateTo(TraveoDestination.TrustedDevices)
                        "Login activity" -> navigator.navigateTo(TraveoDestination.LoginActivity)
                    }
                }
            )
        }
        TraveoDestination.TrustedDevices -> {
            LaunchedEffect(Unit) {
                profileViewModel.loadTrustedDevices(forceRefresh = true)
            }
            TrustedDevicesScreen(
                devices = profileUiState.trustedDevices,
                isLoading = profileUiState.isSecurityLoading,
                isSaving = profileUiState.isSaving,
                onRefresh = { profileViewModel.loadTrustedDevices(forceRefresh = true) },
                onRevokeDevice = { id -> profileViewModel.revokeTrustedDevice(id) },
                onBackClick = onPopBack
            )
        }
        TraveoDestination.LoginActivity -> {
            LaunchedEffect(Unit) {
                profileViewModel.loadLoginActivity(forceRefresh = true)
            }
            LoginActivityScreen(
                activities = profileUiState.loginActivities,
                isLoading = profileUiState.isSecurityLoading,
                onRefresh = { profileViewModel.loadLoginActivity(forceRefresh = true) },
                onBackClick = onPopBack
            )
        }
        TraveoDestination.PlanSubscription -> {
            LaunchedEffect(Unit) {
                profileViewModel.loadSubscription(forceRefresh = true)
            }
            PlanSubscriptionScreen(
                subscription = profileUiState.subscription,
                isLoading = profileUiState.isSubscriptionLoading,
                isSaving = profileUiState.isSaving,
                onRefresh = { profileViewModel.loadSubscription(forceRefresh = true) },
                onBackClick = onPopBack,
                onUpgradeClick = { navigator.navigateTo(TraveoDestination.UpgradePro) },
                onCancelSubscription = { profileViewModel.cancelSubscription() },
                onRedeemPromo = { code -> profileViewModel.redeemPromo(code) },
                onBillingClick = { item ->
                    if (item == "Payment method") navigator.navigateTo(TraveoDestination.PaymentMethods)
                }
            )
        }
        TraveoDestination.PassengersDocs -> {
            LaunchedEffect(Unit) {
                profileViewModel.loadPassengersDocs(forceRefresh = true)
            }
            PassengersDocsScreen(
                passengers = profileUiState.passengersDocs?.passengers.orEmpty(),
                documents = profileUiState.passengersDocs?.documents.orEmpty(),
                isLoading = profileUiState.isPassengersDocsLoading,
                isSaving = profileUiState.isSaving,
                onRefresh = { profileViewModel.loadPassengersDocs(forceRefresh = true) },
                onBackClick = onPopBack,
                onAddPassenger = { name, type, passport ->
                    profileViewModel.addPassenger(name, type, passport)
                },
                onDeletePassenger = { id -> profileViewModel.deletePassenger(id) },
                onAddDocument = { docType, holderName, docNumber, expiry ->
                    profileViewModel.addDocument(docType, holderName, docNumber, expiry)
                },
                onDeleteDocument = { id -> profileViewModel.deleteDocument(id) }
            )
        }
        TraveoDestination.TravelPreferences -> {
            LaunchedEffect(Unit) {
                profileViewModel.loadTravelPreferences(forceRefresh = true)
            }
            TravelPreferencesScreen(
                preferences = profileUiState.travelPreferences,
                isLoading = profileUiState.isTravelPreferencesLoading,
                onRefresh = { profileViewModel.loadTravelPreferences(forceRefresh = true) },
                onBackClick = onPopBack,
                onUpdatePreferences = { cabin, seat, meal, direct, airlines, room, rating, priceAlerts, gate ->
                    profileViewModel.updateTravelPreferences(
                        cabinClass = cabin,
                        seatPreference = seat,
                        mealPreference = meal,
                        directFlightsOnly = direct,
                        preferredAirlines = airlines,
                        roomType = room,
                        minimumRating = rating,
                        priceDropAlerts = priceAlerts,
                        gateUpdates = gate
                    )
                },
                onResetClick = { profileViewModel.resetTravelPreferences() }
            )
        }
        TraveoDestination.PaymentMethods -> {
            LaunchedEffect(Unit) {
                profileViewModel.loadPaymentMethods(forceRefresh = true)
            }
            PaymentMethodsScreen(
                data = profileUiState.paymentMethods,
                isLoading = profileUiState.isPaymentMethodsLoading,
                isSaving = profileUiState.isSaving,
                onRefresh = { profileViewModel.loadPaymentMethods(forceRefresh = true) },
                onBackClick = onPopBack,
                onAddCard = { provider, lastFour, expiryDate, isDefault ->
                    profileViewModel.addPaymentCard(provider, lastFour, expiryDate, isDefault)
                },
                onSetDefaultCard = { id -> profileViewModel.setDefaultPaymentMethod(id) },
                onDeleteCard = { id -> profileViewModel.deletePaymentMethod(id) },
                onToggleWallet = { provider, connected, id ->
                    profileViewModel.toggleWalletConnection(provider, connected, id)
                },
                onUpdateBilling = { billingAddress, saveCards ->
                    profileViewModel.updateBillingSettings(billingAddress, saveCards)
                }
            )
        }
        TraveoDestination.LanguageCurrency -> {
            LaunchedEffect(Unit) {
                profileViewModel.loadLocalePreferences(forceRefresh = true)
            }
            LanguageCurrencyScreen(
                preferences = profileUiState.localePreferences,
                isLoading = profileUiState.isLocaleLoading,
                onRefresh = { profileViewModel.loadLocalePreferences(forceRefresh = true) },
                onBackClick = onPopBack,
                onUpdateLocale = { language, currency, dateFormat, timeFormat, units ->
                    profileViewModel.updateLocalePreferences(
                        language = language,
                        currency = currency,
                        dateFormat = dateFormat,
                        timeFormat = timeFormat,
                        units = units
                    )
                }
            )
        }
        TraveoDestination.HelpSupport -> {
            LaunchedEffect(Unit) {
                profileViewModel.loadSupportInfo(forceRefresh = true)
            }
            HelpSupportScreen(
                supportInfo = profileUiState.supportInfo,
                isLoading = profileUiState.isSupportLoading,
                isSaving = profileUiState.isSaving,
                onRefresh = { profileViewModel.loadSupportInfo(forceRefresh = true) },
                onBackClick = onPopBack,
                onSubmitTicket = { subject, message, channel ->
                    profileViewModel.submitSupportTicket(subject, message, channel)
                },
                onPrivacyPolicyClick = { navigator.navigateTo(TraveoDestination.PrivacyPolicy) }
            )
        }
        TraveoDestination.PrivacyPolicy -> {
            LaunchedEffect(Unit) {
                profileViewModel.loadPrivacySettings(forceRefresh = true)
            }
            PrivacyPolicyScreen(
                privacySettings = profileUiState.privacySettings,
                isLoading = profileUiState.isPrivacyLoading,
                onRefresh = { profileViewModel.loadPrivacySettings(forceRefresh = true) },
                onBackClick = onPopBack,
                onUpdatePrivacy = { analytics, offers ->
                    profileViewModel.updatePrivacySettings(analytics, offers)
                },
                onDownloadDataClick = { profileViewModel.exportUserData() },
                onDeleteAccountClick = { profileViewModel.deleteAccount() }
            )
        }
        else -> Unit
    }
}
