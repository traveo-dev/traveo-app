package com.traveo.app.feature.home.domain.repository

import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.home.domain.model.BookingConfirmation
import com.traveo.app.feature.home.domain.model.RecentSearchItem
import com.traveo.app.feature.home.domain.model.StayCategory
import com.traveo.app.feature.home.domain.model.StayDetail
import com.traveo.app.feature.home.domain.model.StayLocation
import com.traveo.app.feature.home.domain.model.StaySummary

interface HomeRepository {
    suspend fun getCategories(): AppResult<List<StayCategory>>
    suspend fun getLocations(): AppResult<List<StayLocation>>
    suspend fun getStays(
        category: String? = null,
        location: String? = null,
        query: String? = null,
        trending: Boolean? = null,
        favoritesOnly: Boolean? = null
    ): AppResult<List<StaySummary>>
    suspend fun getStayDetail(id: String): AppResult<StayDetail>
    suspend fun toggleFavorite(id: String): AppResult<Boolean>
    suspend fun getRecentSearches(): AppResult<List<RecentSearchItem>>
    suspend fun addRecentSearch(
        propertyId: String?,
        title: String,
        subtitle: String,
        location: String?,
        category: String?
    ): AppResult<List<RecentSearchItem>>
    suspend fun clearRecentSearches(): AppResult<Unit>
    suspend fun createBooking(
        propertyId: String,
        checkInDate: String,
        checkOutDate: String,
        guests: Int
    ): AppResult<BookingConfirmation>
}
