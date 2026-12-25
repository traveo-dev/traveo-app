package com.traveo.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chuckerteam.chucker.api.Chucker
import com.traveo.app.core.designsystem.theme.TraveoTheme
import com.traveo.app.feature.auth.domain.model.OtpChannel
import com.traveo.app.feature.auth.presentation.AuthUiEvent
import com.traveo.app.feature.auth.presentation.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import com.traveo.app.feature.auth.presentation.login.EmailLoginScreen
import com.traveo.app.feature.auth.presentation.login.LoginScreen
import com.traveo.app.feature.auth.presentation.otp.OtpScreen
import com.traveo.app.feature.auth.presentation.otp.OtpType
import com.traveo.app.feature.auth.presentation.welcome.WelcomeScreen
import com.traveo.app.feature.home.presentation.HomeUiEvent
import com.traveo.app.feature.home.presentation.HomeViewModel
import com.traveo.app.feature.home.presentation.ResortDetailScreen
import com.traveo.app.feature.home.presentation.SearchScreen
import com.traveo.app.feature.main.presentation.MainScreen
import com.traveo.app.feature.notifications.presentation.NotificationsScreen
import com.traveo.app.feature.notifications.presentation.NotificationsUiEvent
import com.traveo.app.feature.notifications.presentation.NotificationsViewModel
import com.traveo.app.feature.profile.presentation.EditProfileScreen
import com.traveo.app.feature.profile.presentation.HelpSupportScreen
import com.traveo.app.feature.profile.presentation.LanguageCurrencyScreen
import com.traveo.app.feature.profile.presentation.LoginActivityScreen
import com.traveo.app.feature.profile.presentation.PassengersDocsScreen
import com.traveo.app.feature.profile.presentation.PaymentMethodsScreen
import com.traveo.app.feature.profile.presentation.PlanSubscriptionScreen
import com.traveo.app.feature.profile.presentation.PrivacyPolicyScreen
import com.traveo.app.feature.profile.presentation.ProfileUiEvent
import com.traveo.app.feature.profile.presentation.ProfileViewModel
import com.traveo.app.feature.profile.presentation.SearchProfileScreen
import com.traveo.app.feature.profile.presentation.SettingsSecurityScreen
import com.traveo.app.feature.profile.presentation.TravelPreferencesScreen
import com.traveo.app.feature.profile.presentation.TrustedDevicesScreen
import com.traveo.app.feature.profile.presentation.UpgradeProScreen
import com.traveo.app.feature.trips.presentation.AddExpenseScreen
import com.traveo.app.feature.trips.presentation.AddTransportScreen
import com.traveo.app.feature.trips.presentation.CreateTripCitiesScreen
import com.traveo.app.feature.trips.presentation.CreateTripDatesScreen
import com.traveo.app.feature.trips.presentation.DirectionsScreen
import com.traveo.app.feature.trips.presentation.EventDetailScreen
import com.traveo.app.feature.trips.presentation.InviteFriendsScreen
import com.traveo.app.feature.trips.presentation.TripBudgetScreen
import com.traveo.app.feature.trips.presentation.TripDetailScreen
import com.traveo.app.feature.trips.presentation.TripMapScreen
import com.traveo.app.feature.trips.presentation.TripMembersScreen
import com.traveo.app.feature.trips.presentation.TripTimelineScreen
import com.traveo.app.feature.trips.presentation.TripsUiEvent
import com.traveo.app.feature.trips.presentation.TripsViewModel

private enum class Screen {
    WELCOME,
    LOGIN_PHONE,
    LOGIN_EMAIL,
    OTP_PHONE,
    OTP_EMAIL,
    HOME,
    NOTIFICATIONS,
    SEARCH,
    RESORT_DETAIL,
    SEARCH_PROFILE,
    EDIT_PROFILE,
    UPGRADE_PRO,
    SETTINGS_SECURITY,
    TRUSTED_DEVICES,
    LOGIN_ACTIVITY,
    PLAN_SUBSCRIPTION,
    PASSENGERS_DOCS,
    TRAVEL_PREFERENCES,
    PAYMENT_METHODS,
    LANGUAGE_CURRENCY,
    HELP_SUPPORT,
    PRIVACY_POLICY,
    CREATE_TRIP_DATES,
    CREATE_TRIP_CITIES,
    INVITE_FRIENDS,
    TRIP_DETAIL,
    TRIP_MEMBERS,
    TRIP_BUDGET,
    ADD_EXPENSE,
    TRIP_TIMELINE,
    TRIP_MAP,
    ADD_TRANSPORT,
    EVENT_DETAIL,
    DIRECTIONS
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TraveoTheme {
                TraveoAppNavigation()
            }
        }
    }
}

@Composable
fun TraveoAppNavigation(
    authViewModel: AuthViewModel = hiltViewModel(),
    profileViewModel: ProfileViewModel = hiltViewModel(),
    notificationsViewModel: NotificationsViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel(),
    tripsViewModel: TripsViewModel = hiltViewModel()
) {
    var mainSelectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedStayId by rememberSaveable { mutableStateOf("prop_kayumanis") }
    var isInvitingForExistingTrip by rememberSaveable { mutableStateOf(false) }
    var hasResolvedInitialSession by rememberSaveable { mutableStateOf(false) }
    val screenStack = remember { mutableStateListOf(Screen.WELCOME) }
    val currentScreen = screenStack.last()
    val context = LocalContext.current
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val profileUiState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val notificationsUiState by notificationsViewModel.uiState.collectAsStateWithLifecycle()
    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val tripsUiState by tripsViewModel.uiState.collectAsStateWithLifecycle()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Permission result handled silently */ }

    fun syncNotificationsAndPermissions() {
        notificationsViewModel.syncFcmToken()
        notificationsViewModel.loadNotifications()
        homeViewModel.loadHome()
        tripsViewModel.loadTrips()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(isLoggedIn) {
        val loggedIn = isLoggedIn ?: return@LaunchedEffect
        if (!hasResolvedInitialSession) {
            hasResolvedInitialSession = true
            if (loggedIn) {
                screenStack.clear()
                screenStack.add(Screen.HOME)
                profileViewModel.loadProfile()
                syncNotificationsAndPermissions()
            }
        } else if (loggedIn) {
            profileViewModel.loadProfile()
            syncNotificationsAndPermissions()
        }
    }

    fun navigateTo(screen: Screen) {
        screenStack.add(screen)
    }

    fun popBack() {
        authViewModel.clearError()
        if (screenStack.size > 1) {
            screenStack.removeAt(screenStack.lastIndex)
        }
    }

    LaunchedEffect(authViewModel) {
        authViewModel.events.collect { event ->
            when (event) {
                is AuthUiEvent.NavigateToOtp -> {
                    navigateTo(
                        if (event.channel == OtpChannel.EMAIL) Screen.OTP_EMAIL else Screen.OTP_PHONE
                    )
                }
                AuthUiEvent.NavigateToHome -> {
                    screenStack.clear()
                    screenStack.add(Screen.HOME)
                    profileViewModel.loadProfile(forceRefresh = true)
                    syncNotificationsAndPermissions()
                }
                AuthUiEvent.NavigateToWelcome -> {
                    mainSelectedTab = 0
                    profileViewModel.clearSessionState()
                    notificationsViewModel.clearSessionState()
                    homeViewModel.clearSessionState()
                    tripsViewModel.clearSessionState()
                    screenStack.clear()
                    screenStack.add(Screen.WELCOME)
                }
                is AuthUiEvent.ShowMessage -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(profileViewModel) {
        profileViewModel.events.collect { event ->
            when (event) {
                ProfileUiEvent.ProfileSaved -> popBack()
                ProfileUiEvent.AccountDeleted -> {
                    mainSelectedTab = 0
                    notificationsViewModel.clearSessionState()
                    screenStack.clear()
                    screenStack.add(Screen.WELCOME)
                }
                is ProfileUiEvent.ShowMessage -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(notificationsViewModel) {
        notificationsViewModel.events.collect { event ->
            when (event) {
                is NotificationsUiEvent.ShowMessage -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(tripsViewModel) {
        tripsViewModel.events.collect { event ->
            when (event) {
                is TripsUiEvent.ShowMessage -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is TripsUiEvent.TripCreated -> {
                    Toast.makeText(context, "Trip created!", Toast.LENGTH_SHORT).show()
                    navigateTo(Screen.TRIP_DETAIL)
                }
                TripsUiEvent.InvitesSent -> {
                    Toast.makeText(context, "Invites sent!", Toast.LENGTH_SHORT).show()
                    popBack()
                }
                TripsUiEvent.EventAdded -> {
                    Toast.makeText(context, "Added to trip!", Toast.LENGTH_SHORT).show()
                    popBack()
                }
                TripsUiEvent.ExpenseAdded -> {
                    Toast.makeText(context, "Expense added!", Toast.LENGTH_SHORT).show()
                    popBack()
                }
            }
        }
    }

    LaunchedEffect(homeViewModel) {
        homeViewModel.events.collect { event ->
            when (event) {
                is HomeUiEvent.ShowMessage -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is HomeUiEvent.BookingConfirmed -> {
                    Toast.makeText(
                        context,
                        "${event.confirmation.message} (${event.confirmation.propertyName})",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // Intercept System Hardware / Gesture Back Press
    BackHandler(enabled = screenStack.size > 1) {
        popBack()
    }

    if (!hasResolvedInitialSession) {
        Box(modifier = Modifier.fillMaxSize())
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                when {
                    targetState == Screen.ADD_EXPENSE -> {
                        (slideInVertically(
                            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
                        ) { fullHeight -> fullHeight } + fadeIn(tween(220))) togetherWith
                            fadeOut(tween(220))
                    }
                    initialState == Screen.ADD_EXPENSE -> {
                        fadeIn(tween(220)) togetherWith
                            (slideOutVertically(
                                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                            ) { fullHeight -> fullHeight } + fadeOut(tween(240)))
                    }
                    else -> fadeIn(tween(180)) togetherWith fadeOut(tween(180))
                }
            },
            label = "traveo_screen_transition"
        ) { screen ->
            when (screen) {
            Screen.WELCOME -> {
                WelcomeScreen(
                    isLoading = authUiState.isLoading,
                    onSignInClick = {
                        authViewModel.clearError()
                        navigateTo(Screen.LOGIN_PHONE)
                    },
                    onEmailSignInClick = {
                        authViewModel.clearError()
                        navigateTo(Screen.LOGIN_EMAIL)
                    },
                    onGoogleSignInClick = { authViewModel.signInWithGoogle() },
                    onGoogleTokenReceived = { idToken ->
                        authViewModel.signInWithGoogle(idToken)
                    }
                )
            }
            Screen.LOGIN_PHONE -> {
                LoginScreen(
                    isLoading = authUiState.isLoading,
                    errorMessage = authUiState.errorMessage,
                    onBackClick = { popBack() },
                    onInfoClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://traveo.com"))
                        context.startActivity(intent)
                    },
                    onContinueClick = { dialCode, phoneNumber ->
                        authViewModel.requestPhoneOtp(dialCode, phoneNumber)
                    },
                    onGoogleSignInClick = { authViewModel.signInWithGoogle() },
                    onGoogleTokenReceived = { idToken ->
                        authViewModel.signInWithGoogle(idToken)
                    },
                    onEmailSignInClick = {
                        authViewModel.clearError()
                        navigateTo(Screen.LOGIN_EMAIL)
                    }
                )
            }
            Screen.LOGIN_EMAIL -> {
                EmailLoginScreen(
                    isLoading = authUiState.isLoading,
                    errorMessage = authUiState.errorMessage,
                    onBackClick = { popBack() },
                    onInfoClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://traveo.com"))
                        context.startActivity(intent)
                    },
                    onContinueClick = { email ->
                        authViewModel.requestEmailOtp(email)
                    },
                    onGoogleSignInClick = { authViewModel.signInWithGoogle() },
                    onGoogleTokenReceived = { idToken ->
                        authViewModel.signInWithGoogle(idToken)
                    },
                    onPhoneSignInClick = {
                        authViewModel.clearError()
                        navigateTo(Screen.LOGIN_PHONE)
                    }
                )
            }
            Screen.OTP_PHONE -> {
                OtpScreen(
                    otpType = OtpType.PHONE,
                    destination = authUiState.pendingChallenge?.destination,
                    isLoading = authUiState.isLoading,
                    errorMessage = authUiState.errorMessage,
                    onBackClick = { popBack() },
                    onInfoClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://traveo.com"))
                        context.startActivity(intent)
                    },
                    onResendClick = { authViewModel.resendOtp() },
                    onContinueClick = { otpCode ->
                        authViewModel.verifyOtp(otpCode)
                    }
                )
            }
            Screen.OTP_EMAIL -> {
                OtpScreen(
                    otpType = OtpType.EMAIL,
                    destination = authUiState.pendingChallenge?.destination,
                    isLoading = authUiState.isLoading,
                    errorMessage = authUiState.errorMessage,
                    onBackClick = { popBack() },
                    onInfoClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://traveo.com"))
                        context.startActivity(intent)
                    },
                    onResendClick = { authViewModel.resendOtp() },
                    onContinueClick = { otpCode ->
                        authViewModel.verifyOtp(otpCode)
                    }
                )
            }
            Screen.HOME -> {
                MainScreen(
                    selectedTab = mainSelectedTab,
                    onTabSelected = { mainSelectedTab = it },
                    onSearchClick = { navigateTo(Screen.SEARCH) },
                    onNotificationClick = { navigateTo(Screen.NOTIFICATIONS) },
                    onResortClick = { stayId ->
                        selectedStayId = stayId
                        navigateTo(Screen.RESORT_DETAIL)
                    },
                    onAddTripClick = {
                        isInvitingForExistingTrip = false
                        navigateTo(Screen.CREATE_TRIP_DATES)
                    },
                    onTripDetailClick = { tripId ->
                        tripsViewModel.selectTrip(tripId)
                        navigateTo(Screen.TRIP_DETAIL)
                    },
                    onProfileSearchClick = { navigateTo(Screen.SEARCH_PROFILE) },
                    onProfileUpgradeClick = { navigateTo(Screen.UPGRADE_PRO) },
                    homeUiState = homeUiState,
                    onHomeRefresh = { homeViewModel.loadHome(forceRefresh = true) },
                    onHomeCategorySelected = { index -> homeViewModel.selectCategory(index) },
                    onHomeLocationSelected = { location -> homeViewModel.selectLocation(location) },
                    onHomeFavoriteClick = { stayId -> homeViewModel.toggleFavorite(stayId) },
                    tripsUiState = tripsUiState,
                    onTripsRefresh = { tripsViewModel.loadTrips(forceRefresh = true) },
                    onTripFilterSelected = { index -> tripsViewModel.selectFilter(index) },
                    userProfile = profileUiState.profile,
                    isProfileLoading = profileUiState.isLoading,
                    profileErrorMessage = profileUiState.errorMessage,
                    unreadNotificationCount = notificationsUiState.unreadCount,
                    onProfileRefresh = { profileViewModel.loadProfile(forceRefresh = true) },
                    onProfileSettingClick = { settingName ->
                        val targetScreen = when (settingName) {
                            "Profile Details" -> Screen.EDIT_PROFILE
                            "Settings & Security" -> Screen.SETTINGS_SECURITY
                            "Plan & Subscription" -> Screen.PLAN_SUBSCRIPTION
                            "Passengers & Documents" -> Screen.PASSENGERS_DOCS
                            "Travel Preferences" -> Screen.TRAVEL_PREFERENCES
                            "Payment Methods" -> Screen.PAYMENT_METHODS
                            "Language & Currency" -> Screen.LANGUAGE_CURRENCY
                            "Help & Support" -> Screen.HELP_SUPPORT
                            "Privacy Policy" -> Screen.PRIVACY_POLICY
                            else -> null
                        }
                        if (targetScreen != null) {
                            navigateTo(targetScreen)
                        }
                    }
                )
            }
            Screen.NOTIFICATIONS -> {
                LaunchedEffect(Unit) {
                    notificationsViewModel.loadNotifications(forceRefresh = true)
                }
                NotificationsScreen(
                    notifications = notificationsUiState.notifications,
                    unreadCount = notificationsUiState.unreadCount,
                    isLoading = notificationsUiState.isLoading,
                    isSendingTest = notificationsUiState.isSendingTest,
                    errorMessage = notificationsUiState.errorMessage,
                    onRefresh = { notificationsViewModel.loadNotifications(forceRefresh = true) },
                    onNotificationClick = { id -> notificationsViewModel.markAsRead(id) },
                    onMarkAllRead = { notificationsViewModel.markAllAsRead() },
                    onSendTestClick = { notificationsViewModel.sendTestNotification() },
                    onBackClick = { popBack() }
                )
            }
            Screen.SEARCH -> {
                LaunchedEffect(Unit) {
                    homeViewModel.loadSearchScreen()
                }
                SearchScreen(
                    query = homeUiState.searchQuery,
                    categories = homeUiState.categories,
                    selectedCategoryIndex = homeUiState.searchCategoryIndex,
                    locations = homeUiState.locations,
                    selectedLocation = homeUiState.selectedLocation,
                    recentSearches = homeUiState.recentSearches,
                    searchResults = homeUiState.searchResults,
                    trendingStays = homeUiState.trendingStays,
                    isLoading = homeUiState.isSearchLoading,
                    onRefresh = { homeViewModel.loadSearchScreen(forceRefresh = true) },
                    onQueryChange = { homeViewModel.onSearchQueryChange(it) },
                    onCategorySelected = { homeViewModel.selectSearchCategory(it) },
                    onLocationSelected = { homeViewModel.selectLocation(it) },
                    onClearRecentSearches = { homeViewModel.clearRecentSearches() },
                    onRecentSearchClick = { item ->
                        val propId = item.propertyId
                        if (!propId.isNullOrBlank()) {
                            selectedStayId = propId
                            navigateTo(Screen.RESORT_DETAIL)
                        } else {
                            homeViewModel.onSearchQueryChange(item.title)
                        }
                    },
                    onBackClick = { popBack() },
                    onResortClick = { stay ->
                        homeViewModel.recordRecentSearch(stay)
                        selectedStayId = stay.id
                        navigateTo(Screen.RESORT_DETAIL)
                    }
                )
            }
            Screen.RESORT_DETAIL -> {
                LaunchedEffect(selectedStayId) {
                    homeViewModel.loadStayDetail(selectedStayId)
                }
                ResortDetailScreen(
                    stay = homeUiState.selectedStayDetail,
                    isLoading = homeUiState.isDetailLoading,
                    isBooking = homeUiState.isBooking,
                    errorMessage = homeUiState.detailErrorMessage,
                    onRefresh = { homeViewModel.loadStayDetail(selectedStayId, forceRefresh = true) },
                    onBackClick = { popBack() },
                    onFavoriteClick = { homeViewModel.toggleFavorite(selectedStayId) },
                    onCallClick = { phone ->
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                        context.startActivity(intent)
                    },
                    onBookConfirm = { checkIn, checkOut, guests ->
                        homeViewModel.bookStay(selectedStayId, checkIn, checkOut, guests)
                    }
                )
            }
            Screen.SEARCH_PROFILE -> {
                SearchProfileScreen(
                    onBackClick = { popBack() },
                    onResultClick = { result ->
                        when (result) {
                            "Payment Methods" -> navigateTo(Screen.PAYMENT_METHODS)
                            "Plan & Subscription" -> navigateTo(Screen.PLAN_SUBSCRIPTION)
                        }
                    }
                )
            }
            Screen.EDIT_PROFILE -> {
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
                    onBackClick = { popBack() },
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
            Screen.UPGRADE_PRO -> {
                UpgradeProScreen(
                    onBackClick = { popBack() },
                    onStartTrialClick = { popBack() }
                )
            }
            Screen.SETTINGS_SECURITY -> {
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
                    onBackClick = { popBack() },
                    onFaceIdToggle = { enabled ->
                        profileViewModel.updateSettings(faceIdEnabled = enabled)
                    },
                    onTwoFactorToggle = { enabled ->
                        profileViewModel.updateSettings(twoFactorEnabled = enabled)
                    },
                    onPushNotificationsToggle = { enabled ->
                        profileViewModel.updateSettings(pushNotifications = enabled)
                    },
                    onEmailOffersToggle = { enabled ->
                        profileViewModel.updateSettings(emailOffers = enabled)
                    },
                    onLinkGoogle = { idToken ->
                        profileViewModel.linkGoogle(idToken)
                    },
                    onLinkEmail = {
                        profileViewModel.linkEmail()
                    },
                    onUnlinkProvider = { provider ->
                        profileViewModel.unlinkProvider(provider)
                    },
                    onDeleteAccount = {
                        profileViewModel.deleteAccount()
                    },
                    onShowMessage = { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    },
                    onItemClick = { item ->
                        when (item) {
                            "Log out" -> authViewModel.signOut()
                            "Trusted devices" -> navigateTo(Screen.TRUSTED_DEVICES)
                            "Login activity" -> navigateTo(Screen.LOGIN_ACTIVITY)
                        }
                    }
                )
            }
            Screen.TRUSTED_DEVICES -> {
                LaunchedEffect(Unit) {
                    profileViewModel.loadTrustedDevices(forceRefresh = true)
                }
                TrustedDevicesScreen(
                    devices = profileUiState.trustedDevices,
                    isLoading = profileUiState.isSecurityLoading,
                    isSaving = profileUiState.isSaving,
                    onRefresh = { profileViewModel.loadTrustedDevices(forceRefresh = true) },
                    onRevokeDevice = { id -> profileViewModel.revokeTrustedDevice(id) },
                    onBackClick = { popBack() }
                )
            }
            Screen.LOGIN_ACTIVITY -> {
                LaunchedEffect(Unit) {
                    profileViewModel.loadLoginActivity(forceRefresh = true)
                }
                LoginActivityScreen(
                    activities = profileUiState.loginActivities,
                    isLoading = profileUiState.isSecurityLoading,
                    onRefresh = { profileViewModel.loadLoginActivity(forceRefresh = true) },
                    onBackClick = { popBack() }
                )
            }
            Screen.PLAN_SUBSCRIPTION -> {
                PlanSubscriptionScreen(
                    onBackClick = { popBack() },
                    onUpgradeClick = { navigateTo(Screen.UPGRADE_PRO) },
                    onBillingClick = { item ->
                        if (item == "Payment method") navigateTo(Screen.PAYMENT_METHODS)
                    }
                )
            }
            Screen.PASSENGERS_DOCS -> {
                PassengersDocsScreen(
                    onBackClick = { popBack() }
                )
            }
            Screen.TRAVEL_PREFERENCES -> {
                TravelPreferencesScreen(
                    onBackClick = { popBack() }
                )
            }
            Screen.PAYMENT_METHODS -> {
                PaymentMethodsScreen(
                    onBackClick = { popBack() }
                )
            }
            Screen.LANGUAGE_CURRENCY -> {
                LanguageCurrencyScreen(
                    onBackClick = { popBack() }
                )
            }
            Screen.HELP_SUPPORT -> {
                HelpSupportScreen(
                    onBackClick = { popBack() },
                    onPrivacyPolicyClick = { navigateTo(Screen.PRIVACY_POLICY) }
                )
            }
            Screen.PRIVACY_POLICY -> {
                PrivacyPolicyScreen(
                    onBackClick = { popBack() }
                )
            }
            Screen.CREATE_TRIP_DATES -> {
                CreateTripDatesScreen(
                    onBackClick = { popBack() },
                    onContinueClick = { name, startDate, endDate ->
                        tripsViewModel.setDraftDates(name, startDate, endDate)
                        navigateTo(Screen.CREATE_TRIP_CITIES)
                    }
                )
            }
            Screen.CREATE_TRIP_CITIES -> {
                CreateTripCitiesScreen(
                    onBackClick = { popBack() },
                    onContinueClick = { destinations ->
                        tripsViewModel.setDraftDestinations(destinations)
                        isInvitingForExistingTrip = false
                        navigateTo(Screen.INVITE_FRIENDS)
                    }
                )
            }
            Screen.INVITE_FRIENDS -> {
                InviteFriendsScreen(
                    isLoading = tripsUiState.isCreatingTrip,
                    onBackClick = { popBack() },
                    onDoneClick = { invites ->
                        val activeTripId = tripsUiState.selectedTrip?.id
                        if (isInvitingForExistingTrip && !activeTripId.isNullOrBlank()) {
                            tripsViewModel.inviteToTrip(activeTripId, invites)
                        } else {
                            tripsViewModel.createTripFromWizard(invites)
                        }
                    }
                )
            }
            Screen.TRIP_DETAIL -> {
                val activeTrip = tripsUiState.selectedTrip
                LaunchedEffect(activeTrip?.id) {
                    if (activeTrip != null) {
                        tripsViewModel.loadTripEvents(activeTrip.id)
                        tripsViewModel.loadTripBudget(activeTrip.id)
                    }
                }
                TripDetailScreen(
                    trip = activeTrip,
                    events = tripsUiState.tripEvents,
                    budgetData = tripsUiState.tripBudget,
                    isLoading = tripsUiState.isEventsLoading || tripsUiState.isBudgetLoading,
                    onRefresh = {
                        if (activeTrip != null) {
                            tripsViewModel.loadTripEvents(activeTrip.id, forceRefresh = true)
                            tripsViewModel.loadTripBudget(activeTrip.id, forceRefresh = true)
                        }
                    },
                    onBackClick = { popBack() },
                    onMembersClick = { navigateTo(Screen.TRIP_MEMBERS) },
                    onAddExpenseClick = { navigateTo(Screen.ADD_EXPENSE) },
                    onAddEventClick = { navigateTo(Screen.ADD_TRANSPORT) },
                    onEventClick = { event ->
                        if (event != null) {
                            tripsViewModel.selectEvent(event)
                        }
                        navigateTo(Screen.EVENT_DETAIL)
                    }
                )
            }
            Screen.TRIP_MEMBERS -> {
                val activeTrip = tripsUiState.selectedTrip
                LaunchedEffect(activeTrip?.id) {
                    if (activeTrip != null) {
                        tripsViewModel.loadTripMembers(activeTrip.id)
                    }
                }
                TripMembersScreen(
                    tripName = activeTrip?.name ?: "Trip",
                    members = tripsUiState.tripMembers,
                    pendingInvites = tripsUiState.pendingInvites,
                    isLoading = tripsUiState.isMembersLoading,
                    onRefresh = {
                        if (activeTrip != null) {
                            tripsViewModel.loadTripMembers(activeTrip.id, forceRefresh = true)
                        }
                    },
                    onBackClick = { popBack() },
                    onInviteMoreClick = {
                        isInvitingForExistingTrip = true
                        navigateTo(Screen.INVITE_FRIENDS)
                    },
                    onRoleSelected = { targetUserId, role ->
                        if (activeTrip != null) {
                            tripsViewModel.updateMemberRole(activeTrip.id, targetUserId, role)
                        }
                    }
                )
            }
            Screen.TRIP_BUDGET -> {
                TripBudgetScreen(
                    onBackClick = { popBack() },
                    onAddExpenseClick = { navigateTo(Screen.ADD_EXPENSE) }
                )
            }
            Screen.ADD_EXPENSE -> {
                val activeTrip = tripsUiState.selectedTrip
                AddExpenseScreen(
                    isLoading = tripsUiState.isSavingExpense,
                    onBackClick = { popBack() },
                    onAddExpenseClick = { title, amount, category ->
                        if (activeTrip != null) {
                            tripsViewModel.addTripExpense(activeTrip.id, title, amount, category)
                        } else {
                            popBack()
                        }
                    }
                )
            }
            Screen.TRIP_TIMELINE -> {
                TripTimelineScreen(
                    onBackClick = { popBack() },
                    onAddEventClick = { navigateTo(Screen.ADD_TRANSPORT) },
                    onEventClick = { navigateTo(Screen.EVENT_DETAIL) }
                )
            }
            Screen.TRIP_MAP -> {
                TripMapScreen(
                    onBackClick = { popBack() },
                    onBuildRouteClick = { navigateTo(Screen.EVENT_DETAIL) }
                )
            }
            Screen.ADD_TRANSPORT -> {
                val activeTrip = tripsUiState.selectedTrip
                AddTransportScreen(
                    isLoading = tripsUiState.isSavingEvent,
                    onBackClick = { popBack() },
                    onAddClick = { type, title, subtitle ->
                        if (activeTrip != null) {
                            tripsViewModel.addTripEvent(
                                tripId = activeTrip.id,
                                type = type,
                                title = title,
                                subtitle = subtitle,
                                startTime = "${activeTrip.startDate}T09:15:00Z"
                            )
                        } else {
                            popBack()
                        }
                    }
                )
            }
            Screen.EVENT_DETAIL -> {
                EventDetailScreen(
                    event = tripsUiState.selectedEvent,
                    onBackClick = { popBack() },
                    onHowToGetThereClick = { navigateTo(Screen.DIRECTIONS) },
                    onEditEventClick = { navigateTo(Screen.ADD_TRANSPORT) }
                )
            }
            Screen.DIRECTIONS -> {
                val activeTrip = tripsUiState.selectedTrip
                DirectionsScreen(
                    isLoading = tripsUiState.isSavingEvent,
                    onBackClick = { popBack() },
                    onSaveToTripClick = { modeName ->
                        if (activeTrip != null) {
                            tripsViewModel.addTripEvent(
                                tripId = activeTrip.id,
                                type = "transport",
                                title = "$modeName transfer",
                                subtitle = "Saved from Directions",
                                startTime = "${activeTrip.startDate}T08:30:00Z"
                            )
                        } else {
                            popBack()
                        }
                    }
                )
            }
        }
        }

        // Global Debug Chucker Floating Button (Visible everywhere in DEBUG builds)
        if (BuildConfig.DEBUG) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 32.dp, end = 20.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E1E1E))
                    .clickable {
                        val intent = Chucker.getLaunchIntent(context)
                        context.startActivity(intent)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🐛", fontSize = 20.sp)
            }
        }
    }
}
