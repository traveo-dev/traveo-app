package com.traveo.app.feature.profile.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.profile.domain.model.UserSettings
import com.traveo.app.feature.profile.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _events = Channel<ProfileUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun loadProfile(forceRefresh: Boolean = false) {
        if (_uiState.value.isLoading) return
        if (!forceRefresh && _uiState.value.profile != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = profileRepository.getProfile()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(profile = result.data, isLoading = false, errorMessage = null)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun updateProfile(
        fullName: String,
        dateOfBirth: String,
        gender: String,
        countryOfResidence: String,
        homeAirport: String
    ) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (
                val result = profileRepository.updateProfile(
                    fullName = fullName,
                    dateOfBirth = dateOfBirth,
                    gender = gender,
                    countryOfResidence = countryOfResidence,
                    homeAirport = homeAirport
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(profile = result.data, isSaving = false, errorMessage = null)
                    }
                    _events.send(ProfileUiEvent.ShowMessage("Profile updated"))
                    _events.send(ProfileUiEvent.ProfileSaved)
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun uploadAvatar(imageUri: Uri) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.uploadAvatar(imageUri)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(profile = result.data, isSaving = false, errorMessage = null)
                    }
                    _events.send(ProfileUiEvent.ShowMessage("Profile photo updated"))
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun removeAvatar() {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.removeAvatar()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(profile = result.data, isSaving = false, errorMessage = null)
                    }
                    _events.send(ProfileUiEvent.ShowMessage("Profile photo removed"))
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun loadSettings(forceRefresh: Boolean = false) {
        if (_uiState.value.isSettingsLoading) return
        if (!forceRefresh && _uiState.value.settings != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSettingsLoading = true, errorMessage = null) }
            when (val result = profileRepository.getSettings()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(settings = result.data, isSettingsLoading = false, errorMessage = null)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isSettingsLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun updateSettings(
        faceIdEnabled: Boolean? = null,
        twoFactorEnabled: Boolean? = null,
        pushNotifications: Boolean? = null,
        emailOffers: Boolean? = null
    ) {
        val previous = _uiState.value.settings ?: UserSettings()
        val optimistic = previous.copy(
            faceIdEnabled = faceIdEnabled ?: previous.faceIdEnabled,
            twoFactorEnabled = twoFactorEnabled ?: previous.twoFactorEnabled,
            pushNotifications = pushNotifications ?: previous.pushNotifications,
            emailOffers = emailOffers ?: previous.emailOffers
        )
        _uiState.update { it.copy(settings = optimistic, errorMessage = null) }

        viewModelScope.launch {
            when (
                val result = profileRepository.updateSettings(
                    faceIdEnabled = faceIdEnabled,
                    twoFactorEnabled = twoFactorEnabled,
                    pushNotifications = pushNotifications,
                    emailOffers = emailOffers
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(settings = result.data) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(settings = previous, errorMessage = result.message) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadProviders(forceRefresh: Boolean = false) {
        if (!forceRefresh && _uiState.value.providers.isNotEmpty()) return
        viewModelScope.launch {
            when (val result = profileRepository.getProviders()) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(providers = result.data) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun linkGoogle(idToken: String) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.linkGoogleProvider(idToken)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(providers = result.data, isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage("Google Sign-In linked"))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun linkEmail() {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.linkEmailProvider()) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(providers = result.data, isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage("Email OTP linked"))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun unlinkProvider(provider: String) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.unlinkProvider(provider)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(providers = result.data, isSaving = false) }
                    val label = if (provider == "google") "Google Sign-In" else "Email OTP"
                    _events.send(ProfileUiEvent.ShowMessage("$label unlinked"))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadLoginActivity(forceRefresh: Boolean = false) {
        if (!forceRefresh && _uiState.value.loginActivities.isNotEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSecurityLoading = true) }
            when (val result = profileRepository.getLoginActivity()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(loginActivities = result.data, isSecurityLoading = false)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSecurityLoading = false) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadTrustedDevices(forceRefresh: Boolean = false) {
        if (!forceRefresh && _uiState.value.trustedDevices.isNotEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSecurityLoading = true) }
            when (val result = profileRepository.getTrustedDevices()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(trustedDevices = result.data, isSecurityLoading = false)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSecurityLoading = false) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun revokeTrustedDevice(id: String) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = profileRepository.revokeTrustedDevice(id)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(trustedDevices = result.data, isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage("Device removed"))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun deleteAccount() {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.deleteAccount()) {
                is AppResult.Success -> {
                    _uiState.value = ProfileUiState()
                    _events.send(ProfileUiEvent.ShowMessage("Account deleted"))
                    _events.send(ProfileUiEvent.AccountDeleted)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun clearSessionState() {
        _uiState.value = ProfileUiState()
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun loadSubscription(forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isSubscriptionLoading) return
        if (!forceRefresh && current.subscription != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubscriptionLoading = true, errorMessage = null) }
            when (val result = profileRepository.getSubscription()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(subscription = result.data, isSubscriptionLoading = false)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isSubscriptionLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun subscribeToPlan(plan: String) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.subscribeToPlan(plan)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(subscription = result.data, isSaving = false)
                    }
                    _events.send(ProfileUiEvent.ShowMessage("Traveo Pro trial activated!"))
                    _events.send(ProfileUiEvent.SubscriptionUpdated)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun cancelSubscription() {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.cancelSubscription()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(subscription = result.data, isSaving = false)
                    }
                    _events.send(ProfileUiEvent.ShowMessage("Subscription canceled"))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun redeemPromo(code: String) {
        if (_uiState.value.isSaving || code.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.redeemPromo(code)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(subscription = result.data.subscription, isSaving = false)
                    }
                    _events.send(ProfileUiEvent.ShowMessage(result.data.message))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadPassengersDocs(forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isPassengersDocsLoading) return
        if (!forceRefresh && current.passengersDocs != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isPassengersDocsLoading = true, errorMessage = null) }
            when (val result = profileRepository.getPassengersDocs()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(passengersDocs = result.data, isPassengersDocsLoading = false)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isPassengersDocsLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun addPassenger(fullName: String, passengerType: String, passportNumber: String?) {
        if (_uiState.value.isSaving || fullName.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.addPassenger(fullName, passengerType, passportNumber)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(passengersDocs = result.data, isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage("Passenger saved"))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun deletePassenger(id: String) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = profileRepository.deletePassenger(id)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(passengersDocs = result.data, isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage("Passenger removed"))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun addDocument(docType: String, holderName: String, documentNumber: String, expiryDate: String?) {
        if (_uiState.value.isSaving || holderName.isBlank() || documentNumber.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = profileRepository.addDocument(docType, holderName, documentNumber, expiryDate)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(passengersDocs = result.data, isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage("Document saved"))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun deleteDocument(id: String) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = profileRepository.deleteDocument(id)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(passengersDocs = result.data, isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage("Document removed"))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadTravelPreferences(forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isTravelPreferencesLoading) return
        if (!forceRefresh && current.travelPreferences != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isTravelPreferencesLoading = true, errorMessage = null) }
            when (val result = profileRepository.getTravelPreferences()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(travelPreferences = result.data, isTravelPreferencesLoading = false)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isTravelPreferencesLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun updateTravelPreferences(
        cabinClass: String? = null,
        seatPreference: String? = null,
        mealPreference: String? = null,
        directFlightsOnly: Boolean? = null,
        preferredAirlines: String? = null,
        roomType: String? = null,
        minimumRating: String? = null,
        priceDropAlerts: Boolean? = null,
        gateUpdates: Boolean? = null
    ) {
        val previous = _uiState.value.travelPreferences
        if (previous != null) {
            _uiState.update {
                it.copy(
                    travelPreferences = previous.copy(
                        cabinClass = cabinClass ?: previous.cabinClass,
                        seatPreference = seatPreference ?: previous.seatPreference,
                        mealPreference = mealPreference ?: previous.mealPreference,
                        directFlightsOnly = directFlightsOnly ?: previous.directFlightsOnly,
                        preferredAirlines = preferredAirlines ?: previous.preferredAirlines,
                        roomType = roomType ?: previous.roomType,
                        minimumRating = minimumRating ?: previous.minimumRating,
                        priceDropAlerts = priceDropAlerts ?: previous.priceDropAlerts,
                        gateUpdates = gateUpdates ?: previous.gateUpdates
                    )
                )
            }
        }

        viewModelScope.launch {
            when (
                val result = profileRepository.updateTravelPreferences(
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
            ) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(travelPreferences = result.data) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(travelPreferences = previous) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun resetTravelPreferences() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = profileRepository.resetTravelPreferences()) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(travelPreferences = result.data, isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage("Preferences reset to defaults"))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadPaymentMethods(forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isPaymentMethodsLoading) return
        if (!forceRefresh && current.paymentMethods != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isPaymentMethodsLoading = true, errorMessage = null) }
            when (val result = profileRepository.getPaymentMethods()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(paymentMethods = result.data, isPaymentMethodsLoading = false)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isPaymentMethodsLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun addPaymentCard(provider: String, lastFour: String, expiryDate: String, isDefault: Boolean) {
        if (_uiState.value.isSaving || lastFour.length < 4) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (
                val result = profileRepository.addPaymentMethod(
                    provider = provider,
                    lastFour = lastFour,
                    expiryDate = expiryDate.ifBlank { null },
                    isDefault = isDefault
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(paymentMethods = result.data, isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage("Card saved"))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun toggleWalletConnection(provider: String, currentlyConnected: Boolean, existingId: String?) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = if (currentlyConnected && !existingId.isNullOrBlank()) {
                profileRepository.deletePaymentMethod(existingId)
            } else {
                profileRepository.addPaymentMethod(provider = provider)
            }
            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(paymentMethods = result.data, isSaving = false) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun setDefaultPaymentMethod(id: String) {
        viewModelScope.launch {
            when (val result = profileRepository.setDefaultPaymentMethod(id)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(paymentMethods = result.data) }
                    _events.send(ProfileUiEvent.ShowMessage("Default card updated"))
                }
                is AppResult.Error -> {
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun deletePaymentMethod(id: String) {
        viewModelScope.launch {
            when (val result = profileRepository.deletePaymentMethod(id)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(paymentMethods = result.data) }
                    _events.send(ProfileUiEvent.ShowMessage("Card removed"))
                }
                is AppResult.Error -> {
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun updateBillingSettings(billingAddress: String? = null, saveCardsForCheckout: Boolean? = null) {
        viewModelScope.launch {
            when (val result = profileRepository.updateBillingSettings(billingAddress, saveCardsForCheckout)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(paymentMethods = result.data) }
                }
                is AppResult.Error -> {
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadLocalePreferences(forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isLocaleLoading) return
        if (!forceRefresh && current.localePreferences != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLocaleLoading = true, errorMessage = null) }
            when (val result = profileRepository.getLocalePreferences()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(localePreferences = result.data, isLocaleLoading = false)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLocaleLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun updateLocalePreferences(
        language: String? = null,
        currency: String? = null,
        dateFormat: String? = null,
        timeFormat: String? = null,
        units: String? = null
    ) {
        val previous = _uiState.value.localePreferences
        if (previous != null) {
            _uiState.update {
                it.copy(
                    localePreferences = previous.copy(
                        language = language ?: previous.language,
                        currency = currency ?: previous.currency,
                        dateFormat = dateFormat ?: previous.dateFormat,
                        timeFormat = timeFormat ?: previous.timeFormat,
                        units = units ?: previous.units
                    )
                )
            }
        }

        viewModelScope.launch {
            when (
                val result = profileRepository.updateLocalePreferences(
                    language = language,
                    currency = currency,
                    dateFormat = dateFormat,
                    timeFormat = timeFormat,
                    units = units
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(localePreferences = result.data) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(localePreferences = previous) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadSupportInfo(forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isSupportLoading) return
        if (!forceRefresh && current.supportInfo != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSupportLoading = true, errorMessage = null) }
            when (val result = profileRepository.getSupportInfo()) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(supportInfo = result.data, isSupportLoading = false) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSupportLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun submitSupportTicket(subject: String, message: String, channel: String) {
        if (_uiState.value.isSaving || subject.isBlank() || message.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = profileRepository.submitSupportTicket(subject, message, channel)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage(result.data))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadPrivacySettings(forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isPrivacyLoading) return
        if (!forceRefresh && current.privacySettings != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isPrivacyLoading = true, errorMessage = null) }
            when (val result = profileRepository.getPrivacySettings()) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(privacySettings = result.data, isPrivacyLoading = false) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isPrivacyLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun updatePrivacySettings(analyticsEnabled: Boolean? = null, personalisedOffersEnabled: Boolean? = null) {
        val previous = _uiState.value.privacySettings
        if (previous != null) {
            _uiState.update {
                it.copy(
                    privacySettings = previous.copy(
                        analyticsEnabled = analyticsEnabled ?: previous.analyticsEnabled,
                        personalisedOffersEnabled = personalisedOffersEnabled ?: previous.personalisedOffersEnabled
                    )
                )
            }
        }
        viewModelScope.launch {
            when (val result = profileRepository.updatePrivacySettings(analyticsEnabled, personalisedOffersEnabled)) {
                is AppResult.Success -> _uiState.update { it.copy(privacySettings = result.data) }
                is AppResult.Error -> {
                    _uiState.update { it.copy(privacySettings = previous) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun exportUserData() {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = profileRepository.exportUserData()) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(ProfileUiEvent.ExportReady(result.data))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(ProfileUiEvent.ShowMessage(result.message))
                }
            }
        }
    }
}
