package com.traveo.app.core.navigation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chuckerteam.chucker.api.Chucker
import com.traveo.app.BuildConfig
import com.traveo.app.feature.auth.domain.model.OtpChannel
import com.traveo.app.feature.auth.presentation.AuthUiEvent
import com.traveo.app.feature.auth.presentation.AuthViewModel
import com.traveo.app.feature.home.presentation.HomeUiEvent
import com.traveo.app.feature.home.presentation.HomeViewModel
import com.traveo.app.feature.main.presentation.MainScreen
import com.traveo.app.feature.notifications.presentation.NotificationsScreen
import com.traveo.app.feature.notifications.presentation.NotificationsUiEvent
import com.traveo.app.feature.notifications.presentation.NotificationsViewModel
import com.traveo.app.feature.profile.presentation.ProfileUiEvent
import com.traveo.app.feature.profile.presentation.ProfileViewModel
import com.traveo.app.feature.trips.presentation.TripsUiEvent
import com.traveo.app.feature.trips.presentation.TripsViewModel

@Composable
fun TraveoAppRoot(
    authViewModel: AuthViewModel = hiltViewModel(),
    profileViewModel: ProfileViewModel = hiltViewModel(),
    notificationsViewModel: NotificationsViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel(),
    tripsViewModel: TripsViewModel = hiltViewModel()
) {
    val navigator = rememberTraveoNavigator()
    var mainSelectedTab by rememberSaveable { mutableIntStateOf(0) }
    var hasResolvedInitialSession by rememberSaveable { mutableStateOf(false) }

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

    fun syncSessionData() {
        notificationsViewModel.syncFcmToken()
        notificationsViewModel.loadNotifications()
        profileViewModel.loadSubscription()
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

    fun popBack() {
        authViewModel.clearError()
        navigator.popBack()
    }

    LaunchedEffect(isLoggedIn) {
        val loggedIn = isLoggedIn ?: return@LaunchedEffect
        if (!hasResolvedInitialSession) {
            hasResolvedInitialSession = true
            if (loggedIn) {
                navigator.resetTo(TraveoDestination.Home)
                profileViewModel.loadProfile()
                syncSessionData()
            }
        } else if (loggedIn) {
            profileViewModel.loadProfile()
            syncSessionData()
        }
    }

    LaunchedEffect(authViewModel) {
        authViewModel.events.collect { event ->
            when (event) {
                is AuthUiEvent.NavigateToOtp -> {
                    navigator.navigateTo(
                        if (event.channel == OtpChannel.EMAIL) TraveoDestination.OtpEmail
                        else TraveoDestination.OtpPhone
                    )
                }
                AuthUiEvent.NavigateToHome -> {
                    navigator.resetTo(TraveoDestination.Home)
                    profileViewModel.loadProfile(forceRefresh = true)
                    syncSessionData()
                }
                AuthUiEvent.NavigateToWelcome -> {
                    mainSelectedTab = 0
                    profileViewModel.clearSessionState()
                    notificationsViewModel.clearSessionState()
                    homeViewModel.clearSessionState()
                    tripsViewModel.clearSessionState()
                    navigator.resetTo(TraveoDestination.Welcome)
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
                ProfileUiEvent.SubscriptionUpdated -> popBack()
                ProfileUiEvent.AccountDeleted -> {
                    mainSelectedTab = 0
                    notificationsViewModel.clearSessionState()
                    homeViewModel.clearSessionState()
                    tripsViewModel.clearSessionState()
                    navigator.resetTo(TraveoDestination.Welcome)
                }
                is ProfileUiEvent.ExportReady -> {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Traveo Account Data Export")
                        putExtra(Intent.EXTRA_TEXT, event.summaryJson)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Export my data"))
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
                    navigator.navigateTo(TraveoDestination.TripDetail(event.tripId))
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

    BackHandler(enabled = navigator.canNavigateBack) {
        popBack()
    }

    if (!hasResolvedInitialSession) {
        Box(modifier = Modifier.fillMaxSize())
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = navigator.currentDestination,
            transitionSpec = {
                when {
                    targetState is TraveoDestination.AddExpense -> {
                        (slideInVertically(
                            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
                        ) { fullHeight -> fullHeight } + fadeIn(tween(220))) togetherWith
                            fadeOut(tween(220))
                    }
                    initialState is TraveoDestination.AddExpense -> {
                        fadeIn(tween(220)) togetherWith
                            (slideOutVertically(
                                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                            ) { fullHeight -> fullHeight } + fadeOut(tween(240)))
                    }
                    else -> fadeIn(tween(180)) togetherWith fadeOut(tween(180))
                }
            },
            label = "traveo_screen_transition"
        ) { destination ->
            when (destination) {
                TraveoDestination.Welcome,
                TraveoDestination.LoginPhone,
                TraveoDestination.LoginEmail,
                TraveoDestination.OtpPhone,
                TraveoDestination.OtpEmail -> {
                    AuthRouteContent(
                        destination = destination,
                        navigator = navigator,
                        authViewModel = authViewModel,
                        authUiState = authUiState,
                        onPopBack = ::popBack
                    )
                }

                TraveoDestination.Home -> {
                    MainScreen(
                        selectedTab = mainSelectedTab,
                        onTabSelected = { mainSelectedTab = it },
                        onSearchClick = { navigator.navigateTo(TraveoDestination.Search) },
                        onNotificationClick = { navigator.navigateTo(TraveoDestination.Notifications) },
                        onResortClick = { stayId ->
                            navigator.navigateTo(TraveoDestination.ResortDetail(stayId))
                        },
                        onAddTripClick = { navigator.navigateTo(TraveoDestination.CreateTripDates) },
                        onTripDetailClick = { tripId ->
                            navigator.navigateTo(TraveoDestination.TripDetail(tripId))
                        },
                        onProfileSearchClick = { navigator.navigateTo(TraveoDestination.SearchProfile) },
                        onProfileUpgradeClick = { navigator.navigateTo(TraveoDestination.UpgradePro) },
                        homeUiState = homeUiState,
                        onHomeRefresh = { homeViewModel.loadHome(forceRefresh = true) },
                        onHomeCategorySelected = { index -> homeViewModel.selectCategory(index) },
                        onHomeLocationSelected = { location -> homeViewModel.selectLocation(location) },
                        onHomeFavoriteClick = { stayId -> homeViewModel.toggleFavorite(stayId) },
                        tripsUiState = tripsUiState,
                        onTripsRefresh = { tripsViewModel.loadTrips(forceRefresh = true) },
                        onTripFilterSelected = { index -> tripsViewModel.selectFilter(index) },
                        userProfile = profileUiState.profile,
                        userSubscription = profileUiState.subscription,
                        isProfileLoading = profileUiState.isLoading,
                        profileErrorMessage = profileUiState.errorMessage,
                        unreadNotificationCount = notificationsUiState.unreadCount,
                        onProfileRefresh = { profileViewModel.loadProfile(forceRefresh = true) },
                        onProfileSettingClick = { settingName ->
                            val target = when (settingName) {
                                "Profile Details" -> TraveoDestination.EditProfile
                                "Settings & Security" -> TraveoDestination.SettingsSecurity
                                "Plan & Subscription" -> TraveoDestination.PlanSubscription
                                "Passengers & Documents" -> TraveoDestination.PassengersDocs
                                "Travel Preferences" -> TraveoDestination.TravelPreferences
                                "Payment Methods" -> TraveoDestination.PaymentMethods
                                "Language & Currency" -> TraveoDestination.LanguageCurrency
                                "Help & Support" -> TraveoDestination.HelpSupport
                                "Privacy Policy" -> TraveoDestination.PrivacyPolicy
                                else -> null
                            }
                            if (target != null) {
                                navigator.navigateTo(target)
                            }
                        }
                    )
                }

                TraveoDestination.Notifications -> {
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
                        onBackClick = ::popBack
                    )
                }

                TraveoDestination.Search,
                is TraveoDestination.ResortDetail -> {
                    HomeRouteContent(
                        destination = destination,
                        navigator = navigator,
                        homeViewModel = homeViewModel,
                        homeUiState = homeUiState,
                        onPopBack = ::popBack
                    )
                }

                TraveoDestination.SearchProfile,
                TraveoDestination.EditProfile,
                TraveoDestination.UpgradePro,
                TraveoDestination.SettingsSecurity,
                TraveoDestination.TrustedDevices,
                TraveoDestination.LoginActivity,
                TraveoDestination.PlanSubscription,
                TraveoDestination.PassengersDocs,
                TraveoDestination.TravelPreferences,
                TraveoDestination.PaymentMethods,
                TraveoDestination.LanguageCurrency,
                TraveoDestination.HelpSupport,
                TraveoDestination.PrivacyPolicy -> {
                    ProfileRouteContent(
                        destination = destination,
                        navigator = navigator,
                        authViewModel = authViewModel,
                        profileViewModel = profileViewModel,
                        profileUiState = profileUiState,
                        onPopBack = ::popBack
                    )
                }

                TraveoDestination.CreateTripDates,
                TraveoDestination.CreateTripCities,
                is TraveoDestination.InviteFriends,
                is TraveoDestination.TripDetail,
                is TraveoDestination.TripMembers,
                TraveoDestination.TripBudget,
                is TraveoDestination.AddExpense,
                TraveoDestination.TripTimeline,
                TraveoDestination.TripMap,
                is TraveoDestination.AddTransport,
                TraveoDestination.EventDetail,
                is TraveoDestination.Directions -> {
                    TripsRouteContent(
                        destination = destination,
                        navigator = navigator,
                        tripsViewModel = tripsViewModel,
                        tripsUiState = tripsUiState,
                        onPopBack = ::popBack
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
