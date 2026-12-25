package com.traveo.app.core.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.traveo.app.feature.home.presentation.HomeUiState
import com.traveo.app.feature.home.presentation.HomeViewModel
import com.traveo.app.feature.home.presentation.ResortDetailScreen
import com.traveo.app.feature.home.presentation.SearchScreen

@Composable
fun HomeRouteContent(
    destination: TraveoDestination,
    navigator: TraveoNavigator,
    homeViewModel: HomeViewModel,
    homeUiState: HomeUiState,
    onPopBack: () -> Unit
) {
    val context = LocalContext.current

    when (destination) {
        TraveoDestination.Search -> {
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
                        navigator.navigateTo(TraveoDestination.ResortDetail(propId))
                    } else {
                        homeViewModel.onSearchQueryChange(item.title)
                    }
                },
                onBackClick = onPopBack,
                onResortClick = { stay ->
                    homeViewModel.recordRecentSearch(stay)
                    navigator.navigateTo(TraveoDestination.ResortDetail(stay.id))
                }
            )
        }
        is TraveoDestination.ResortDetail -> {
            val stayId = destination.stayId
            LaunchedEffect(stayId) {
                homeViewModel.loadStayDetail(stayId)
            }
            ResortDetailScreen(
                stay = homeUiState.selectedStayDetail,
                isLoading = homeUiState.isDetailLoading,
                isBooking = homeUiState.isBooking,
                errorMessage = homeUiState.detailErrorMessage,
                onRefresh = { homeViewModel.loadStayDetail(stayId, forceRefresh = true) },
                onBackClick = onPopBack,
                onFavoriteClick = { homeViewModel.toggleFavorite(stayId) },
                onCallClick = { phone ->
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                    context.startActivity(intent)
                },
                onBookConfirm = { checkIn, checkOut, guests ->
                    homeViewModel.bookStay(stayId, checkIn, checkOut, guests)
                }
            )
        }
        else -> Unit
    }
}
