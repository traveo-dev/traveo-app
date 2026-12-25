package com.traveo.app.feature.home.data.repository

import com.traveo.app.core.common.di.IoDispatcher
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.core.network.safeApiCall
import com.traveo.app.feature.home.data.remote.HomeApi
import com.traveo.app.feature.home.data.remote.dto.AddRecentSearchRequestDto
import com.traveo.app.feature.home.data.remote.dto.CreateBookingRequestDto
import com.traveo.app.feature.home.data.remote.dto.toDomain
import com.traveo.app.feature.home.domain.model.BookingConfirmation
import com.traveo.app.feature.home.domain.model.RecentSearchItem
import com.traveo.app.feature.home.domain.model.StayCategory
import com.traveo.app.feature.home.domain.model.StayDetail
import com.traveo.app.feature.home.domain.model.StayLocation
import com.traveo.app.feature.home.domain.model.StaySummary
import com.traveo.app.feature.home.domain.repository.HomeRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

class HomeRepositoryImpl @Inject constructor(
    private val homeApi: HomeApi,
    private val json: Json,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : HomeRepository {

    override suspend fun getCategories(): AppResult<List<StayCategory>> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                homeApi.getCategories().categories.map { it.toDomain() }
            }
        }

    override suspend fun getLocations(): AppResult<List<StayLocation>> =
        withContext(ioDispatcher) {
            safeApiCall(ioDispatcherJson()) {
                homeApi.getLocations().locations.map { it.toDomain() }
            }
        }

    private fun ioDispatcherJson(): Json = json

    override suspend fun getStays(
        category: String?,
        location: String?,
        query: String?,
        trending: Boolean?,
        favoritesOnly: Boolean?
    ): AppResult<List<StaySummary>> = withContext(ioDispatcher) {
        safeApiCall(json) {
            homeApi.getStays(
                category = category?.takeIf { it.isNotBlank() && it != "all" },
                location = location?.takeIf { it.isNotBlank() && it != "All" },
                query = query?.takeIf { it.isNotBlank() },
                trending = trending,
                favoritesOnly = favoritesOnly
            ).items.map { it.toDomain() }
        }
    }

    override suspend fun getStayDetail(id: String): AppResult<StayDetail> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                homeApi.getStayDetail(id).toDomain()
            }
        }

    override suspend fun toggleFavorite(id: String): AppResult<Boolean> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                homeApi.toggleFavorite(id).isFavorite
            }
        }

    override suspend fun getRecentSearches(): AppResult<List<RecentSearchItem>> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                homeApi.getRecentSearches().items.map { it.toDomain() }
            }
        }

    override suspend fun addRecentSearch(
        propertyId: String?,
        title: String,
        subtitle: String,
        location: String?,
        category: String?
    ): AppResult<List<RecentSearchItem>> = withContext(ioDispatcher) {
        safeApiCall(json) {
            homeApi.addRecentSearch(
                AddRecentSearchRequestDto(
                    propertyId = propertyId,
                    title = title,
                    subtitle = subtitle,
                    location = location,
                    category = category
                )
            ).items.map { it.toDomain() }
        }
    }

    override suspend fun clearRecentSearches(): AppResult<Unit> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                homeApi.clearRecentSearches()
            }
        }

    override suspend fun createBooking(
        propertyId: String,
        checkInDate: String,
        checkOutDate: String,
        guests: Int
    ): AppResult<BookingConfirmation> = withContext(ioDispatcher) {
        safeApiCall(json) {
            homeApi.createBooking(
                CreateBookingRequestDto(
                    propertyId = propertyId,
                    checkInDate = checkInDate,
                    checkOutDate = checkOutDate,
                    guests = guests
                )
            ).toDomain()
        }
    }
}
