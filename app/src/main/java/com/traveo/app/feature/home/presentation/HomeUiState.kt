package com.traveo.app.feature.home.presentation

import com.traveo.app.feature.home.domain.model.BookingConfirmation
import com.traveo.app.feature.home.domain.model.RecentSearchItem
import com.traveo.app.feature.home.domain.model.StayCategory
import com.traveo.app.feature.home.domain.model.StayDetail
import com.traveo.app.feature.home.domain.model.StayLocation
import com.traveo.app.feature.home.domain.model.StaySummary

val DefaultCategories = listOf(
    StayCategory(id = "cat_stays", slug = "stays", title = "Stays"),
    StayCategory(id = "cat_flights", slug = "flights", title = "Flights"),
    StayCategory(id = "cat_rentals", slug = "rentals", title = "Rentals"),
    StayCategory(id = "cat_tours", slug = "tours", title = "Tours")
)

data class HomeUiState(
    val categories: List<StayCategory> = DefaultCategories,
    val selectedCategoryIndex: Int = 0,
    val locations: List<StayLocation> = emptyList(),
    val selectedLocation: String = "Bali",
    val exploreStays: List<StaySummary> = emptyList(),
    val isHomeLoading: Boolean = false,
    val homeErrorMessage: String? = null,

    // Search screen
    val searchQuery: String = "",
    val searchCategoryIndex: Int = 0,
    val searchResults: List<StaySummary> = emptyList(),
    val trendingStays: List<StaySummary> = emptyList(),
    val recentSearches: List<RecentSearchItem> = emptyList(),
    val isSearchLoading: Boolean = false,
    val searchErrorMessage: String? = null,

    // Resort detail screen
    val selectedStayDetail: StayDetail? = null,
    val isDetailLoading: Boolean = false,
    val detailErrorMessage: String? = null,
    val isBooking: Boolean = false,
    val lastBooking: BookingConfirmation? = null
)

sealed interface HomeUiEvent {
    data class ShowMessage(val message: String) : HomeUiEvent
    data class BookingConfirmed(val confirmation: BookingConfirmation) : HomeUiEvent
}
