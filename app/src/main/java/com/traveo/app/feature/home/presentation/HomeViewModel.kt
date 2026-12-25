package com.traveo.app.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.home.domain.model.StaySummary
import com.traveo.app.feature.home.domain.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = Channel<HomeUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var searchJob: Job? = null
    private var exploreJob: Job? = null

    fun loadHome(forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isHomeLoading) return
        if (!forceRefresh && current.exploreStays.isNotEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isHomeLoading = true, homeErrorMessage = null) }

            val categoriesDeferred = async { homeRepository.getCategories() }
            val locationsDeferred = async { homeRepository.getLocations() }
            val categorySlug = current.categories.getOrNull(current.selectedCategoryIndex)?.slug ?: "stays"
            val staysDeferred = async {
                homeRepository.getStays(
                    category = categorySlug,
                    location = current.selectedLocation
                )
            }

            val categoriesResult = categoriesDeferred.await()
            val locationsResult = locationsDeferred.await()
            val staysResult = staysDeferred.await()

            _uiState.update { state ->
                val updatedCategories = if (categoriesResult is AppResult.Success && categoriesResult.data.isNotEmpty()) {
                    categoriesResult.data
                } else {
                    state.categories
                }
                val updatedLocations = if (locationsResult is AppResult.Success) {
                    locationsResult.data
                } else {
                    state.locations
                }
                when (staysResult) {
                    is AppResult.Success -> state.copy(
                        categories = updatedCategories,
                        locations = updatedLocations,
                        exploreStays = staysResult.data,
                        isHomeLoading = false,
                        homeErrorMessage = null
                    )
                    is AppResult.Error -> state.copy(
                        categories = updatedCategories,
                        locations = updatedLocations,
                        isHomeLoading = false,
                        homeErrorMessage = staysResult.message
                    )
                }
            }
        }
    }

    fun selectCategory(index: Int) {
        val current = _uiState.value
        if (index == current.selectedCategoryIndex && current.exploreStays.isNotEmpty()) return
        _uiState.update { it.copy(selectedCategoryIndex = index) }
        fetchExploreStays()
    }

    fun selectLocation(location: String) {
        _uiState.update { it.copy(selectedLocation = location) }
        fetchExploreStays()
        refreshSearchAndTrending()
    }

    private fun fetchExploreStays() {
        exploreJob?.cancel()
        exploreJob = viewModelScope.launch {
            val state = _uiState.value
            val categorySlug = state.categories.getOrNull(state.selectedCategoryIndex)?.slug ?: "stays"
            _uiState.update { it.copy(isHomeLoading = true, homeErrorMessage = null) }
            when (val result = homeRepository.getStays(
                category = categorySlug,
                location = state.selectedLocation
            )) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            exploreStays = result.data,
                            isHomeLoading = false,
                            homeErrorMessage = null
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isHomeLoading = false, homeErrorMessage = result.message)
                    }
                }
            }
        }
    }

    fun loadSearchScreen(forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isSearchLoading && !forceRefresh) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSearchLoading = true, searchErrorMessage = null) }
            val categorySlug = current.categories.getOrNull(current.searchCategoryIndex)?.slug ?: "stays"
            val locationsDeferred = async {
                if (current.locations.isEmpty()) homeRepository.getLocations() else AppResult.Success(current.locations)
            }
            val recentDeferred = async { homeRepository.getRecentSearches() }
            val resultsDeferred = async {
                homeRepository.getStays(
                    category = categorySlug,
                    location = current.selectedLocation,
                    query = current.searchQuery
                )
            }
            val trendingDeferred = async {
                homeRepository.getStays(
                    location = current.selectedLocation,
                    trending = true
                )
            }

            val locationsResult = locationsDeferred.await()
            val recentResult = recentDeferred.await()
            val resultsResult = resultsDeferred.await()
            val trendingResult = trendingDeferred.await()

            _uiState.update { state ->
                state.copy(
                    locations = if (locationsResult is AppResult.Success) locationsResult.data else state.locations,
                    recentSearches = if (recentResult is AppResult.Success) recentResult.data else state.recentSearches,
                    searchResults = if (resultsResult is AppResult.Success) resultsResult.data else state.searchResults,
                    trendingStays = if (trendingResult is AppResult.Success) trendingResult.data else state.trendingStays,
                    isSearchLoading = false,
                    searchErrorMessage = (resultsResult as? AppResult.Error)?.message
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300L)
            fetchSearchResults()
        }
    }

    fun selectSearchCategory(index: Int) {
        _uiState.update { it.copy(searchCategoryIndex = index) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            fetchSearchResults()
        }
    }

    private suspend fun fetchSearchResults() {
        val state = _uiState.value
        val categorySlug = state.categories.getOrNull(state.searchCategoryIndex)?.slug ?: "stays"
        _uiState.update { it.copy(isSearchLoading = true, searchErrorMessage = null) }
        when (val result = homeRepository.getStays(
            category = categorySlug,
            location = state.selectedLocation,
            query = state.searchQuery
        )) {
            is AppResult.Success -> {
                _uiState.update {
                    it.copy(
                        searchResults = result.data,
                        isSearchLoading = false,
                        searchErrorMessage = null
                    )
                }
            }
            is AppResult.Error -> {
                _uiState.update {
                    it.copy(isSearchLoading = false, searchErrorMessage = result.message)
                }
            }
        }
    }

    private fun refreshSearchAndTrending() {
        viewModelScope.launch {
            val state = _uiState.value
            val categorySlug = state.categories.getOrNull(state.searchCategoryIndex)?.slug ?: "stays"
            val resultsDeferred = async {
                homeRepository.getStays(
                    category = categorySlug,
                    location = state.selectedLocation,
                    query = state.searchQuery
                )
            }
            val trendingDeferred = async {
                homeRepository.getStays(
                    location = state.selectedLocation,
                    trending = true
                )
            }
            val results = resultsDeferred.await()
            val trending = trendingDeferred.await()
            _uiState.update { current ->
                current.copy(
                    searchResults = if (results is AppResult.Success) results.data else current.searchResults,
                    trendingStays = if (trending is AppResult.Success) trending.data else current.trendingStays
                )
            }
        }
    }

    fun recordRecentSearch(stay: StaySummary) {
        viewModelScope.launch {
            val subtitle = "${stay.type} · ${stay.city}, ${stay.country} · ${stay.maxGuests} guests"
            when (val result = homeRepository.addRecentSearch(
                propertyId = stay.id,
                title = stay.name,
                subtitle = subtitle,
                location = stay.city,
                category = stay.category
            )) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(recentSearches = result.data) }
                }
                is AppResult.Error -> Unit
            }
        }
    }

    fun clearRecentSearches() {
        val previous = _uiState.value.recentSearches
        _uiState.update { it.copy(recentSearches = emptyList()) }
        viewModelScope.launch {
            when (val result = homeRepository.clearRecentSearches()) {
                is AppResult.Success -> Unit
                is AppResult.Error -> {
                    _uiState.update { it.copy(recentSearches = previous) }
                    _events.send(HomeUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadStayDetail(stayId: String, forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isDetailLoading && current.selectedStayDetail?.id == stayId) return
        if (!forceRefresh && current.selectedStayDetail?.id == stayId) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDetailLoading = true,
                    detailErrorMessage = null,
                    selectedStayDetail = if (it.selectedStayDetail?.id == stayId) it.selectedStayDetail else null
                )
            }
            when (val result = homeRepository.getStayDetail(stayId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            selectedStayDetail = result.data,
                            isDetailLoading = false,
                            detailErrorMessage = null
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isDetailLoading = false, detailErrorMessage = result.message)
                    }
                }
            }
        }
    }

    fun toggleFavorite(stayId: String) {
        // Optimistic update across all lists + detail
        val previousExplore = _uiState.value.exploreStays
        val previousSearch = _uiState.value.searchResults
        val previousTrending = _uiState.value.trendingStays
        val previousDetail = _uiState.value.selectedStayDetail

        fun flipList(list: List<StaySummary>): List<StaySummary> =
            list.map { if (it.id == stayId) it.copy(isFavorite = !it.isFavorite) else it }

        _uiState.update { state ->
            state.copy(
                exploreStays = flipList(state.exploreStays),
                searchResults = flipList(state.searchResults),
                trendingStays = flipList(state.trendingStays),
                selectedStayDetail = if (state.selectedStayDetail?.id == stayId) {
                    state.selectedStayDetail.copy(isFavorite = !state.selectedStayDetail.isFavorite)
                } else {
                    state.selectedStayDetail
                }
            )
        }

        viewModelScope.launch {
            when (val result = homeRepository.toggleFavorite(stayId)) {
                is AppResult.Success -> {
                    val serverFav = result.data
                    fun syncList(list: List<StaySummary>): List<StaySummary> =
                        list.map { if (it.id == stayId) it.copy(isFavorite = serverFav) else it }

                    _uiState.update { state ->
                        state.copy(
                            exploreStays = syncList(state.exploreStays),
                            searchResults = syncList(state.searchResults),
                            trendingStays = syncList(state.trendingStays),
                            selectedStayDetail = if (state.selectedStayDetail?.id == stayId) {
                                state.selectedStayDetail.copy(isFavorite = serverFav)
                            } else {
                                state.selectedStayDetail
                            }
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            exploreStays = previousExplore,
                            searchResults = previousSearch,
                            trendingStays = previousTrending,
                            selectedStayDetail = previousDetail
                        )
                    }
                    _events.send(HomeUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun bookStay(
        propertyId: String,
        checkInDate: String,
        checkOutDate: String,
        guests: Int
    ) {
        if (_uiState.value.isBooking) return

        viewModelScope.launch {
            _uiState.update { it.copy(isBooking = true) }
            when (val result = homeRepository.createBooking(propertyId, checkInDate, checkOutDate, guests)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(isBooking = false, lastBooking = result.data)
                    }
                    _events.send(HomeUiEvent.BookingConfirmed(result.data))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isBooking = false) }
                    _events.send(HomeUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun clearSessionState() {
        searchJob?.cancel()
        exploreJob?.cancel()
        _uiState.value = HomeUiState()
    }
}
