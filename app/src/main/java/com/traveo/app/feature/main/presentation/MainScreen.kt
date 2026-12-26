package com.traveo.app.feature.main.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.traveo.app.R
import com.traveo.app.core.designsystem.component.FloatingNavBar
import com.traveo.app.core.designsystem.component.floatingNavItem
import com.traveo.app.core.designsystem.theme.TraveoTheme
import com.traveo.app.feature.finance.presentation.FinanceScreen
import com.traveo.app.feature.home.presentation.HomeScreen
import com.traveo.app.feature.home.presentation.HomeUiState
import com.traveo.app.feature.profile.domain.model.SubscriptionSummary
import com.traveo.app.feature.profile.domain.model.UserProfile
import com.traveo.app.feature.profile.presentation.ProfileScreen
import com.traveo.app.feature.trips.presentation.MyTripsScreen
import com.traveo.app.feature.trips.presentation.TripsUiState

private val MainNavItems = listOf(
    floatingNavItem("Home", R.drawable.ic_nav_home, iconSize = 24.dp),
    floatingNavItem("Finance", R.drawable.ic_nav_finance, iconSize = 24.dp),
    floatingNavItem("My Trips", R.drawable.ic_nav_trips, iconSize = 24.dp),
    floatingNavItem("Profile", R.drawable.ic_nav_profile, iconSize = 24.dp)
)

@Composable
fun MainScreen(
    selectedTab: Int = 0,
    onTabSelected: (Int) -> Unit = {},
    onSearchClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onResortClick: (String) -> Unit = {},
    onAddTripClick: () -> Unit = {},
    onTripDetailClick: (String) -> Unit = {},
    onProfileSearchClick: () -> Unit = {},
    onProfileUpgradeClick: () -> Unit = {},
    onProfileSettingClick: (String) -> Unit = {},
    homeUiState: HomeUiState = HomeUiState(),
    onHomeRefresh: (() -> Unit)? = null,
    onHomeCategorySelected: (Int) -> Unit = {},
    onHomeLocationSelected: (String) -> Unit = {},
    onHomeFavoriteClick: (String) -> Unit = {},
    tripsUiState: TripsUiState = TripsUiState(),
    onTripsRefresh: (() -> Unit)? = null,
    onTripFilterSelected: (Int) -> Unit = {},
    userProfile: UserProfile? = null,
    userSubscription: SubscriptionSummary? = null,
    isProfileLoading: Boolean? = null,
    profileErrorMessage: String? = null,
    unreadNotificationCount: Int = 0,
    onProfileRefresh: (() -> Unit)? = null
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Active Screen Content
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                0 -> HomeScreen(
                    avatarUrl = userProfile?.avatarUrl,
                    isAvatarLoading = isProfileLoading == true,
                    unreadNotificationCount = unreadNotificationCount,
                    categories = homeUiState.categories,
                    selectedCategoryIndex = homeUiState.selectedCategoryIndex,
                    locations = homeUiState.locations,
                    selectedLocation = homeUiState.selectedLocation,
                    stays = homeUiState.exploreStays,
                    isLoading = homeUiState.isHomeLoading,
                    errorMessage = homeUiState.homeErrorMessage,
                    onRefresh = onHomeRefresh,
                    onCategorySelected = onHomeCategorySelected,
                    onLocationSelected = onHomeLocationSelected,
                    onFavoriteClick = onHomeFavoriteClick,
                    onNotificationClick = onNotificationClick,
                    onSearchClick = onSearchClick,
                    onResortClick = onResortClick
                )
                1 -> FinanceScreen()
                2 -> MyTripsScreen(
                    trips = tripsUiState.trips,
                    selectedFilterIndex = tripsUiState.selectedFilterIndex,
                    isLoading = tripsUiState.isLoading,
                    errorMessage = tripsUiState.errorMessage,
                    onFilterSelected = onTripFilterSelected,
                    onRefresh = onTripsRefresh,
                    onSearchClick = onSearchClick,
                    onTripClick = onTripDetailClick,
                    onAddTripClick = onAddTripClick
                )
                3 -> ProfileScreen(
                    profile = userProfile,
                    subscription = userSubscription,
                    isLoading = isProfileLoading,
                    errorMessage = profileErrorMessage,
                    onRefresh = onProfileRefresh,
                    onSearchClick = onProfileSearchClick,
                    onUpgradeClick = onProfileUpgradeClick,
                    onSettingClick = onProfileSettingClick
                )
            }
        }

        // Floating Bottom Navigation Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0f),
                            Color.White.copy(alpha = 0.85f),
                            Color.White
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 16.dp)
        ) {
            FloatingNavBar(
                items = MainNavItems,
                selectedIndex = selectedTab,
                onItemSelected = onTabSelected
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainScreenPreview() {
    TraveoTheme {
        MainScreen()
    }
}
