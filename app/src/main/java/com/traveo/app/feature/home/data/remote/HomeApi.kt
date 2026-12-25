package com.traveo.app.feature.home.data.remote

import com.traveo.app.feature.home.data.remote.dto.AddRecentSearchRequestDto
import com.traveo.app.feature.home.data.remote.dto.CreateBookingRequestDto
import com.traveo.app.feature.home.data.remote.dto.CreateBookingResponseDto
import com.traveo.app.feature.home.data.remote.dto.RecentSearchesResponseDto
import com.traveo.app.feature.home.data.remote.dto.StayCategoriesResponseDto
import com.traveo.app.feature.home.data.remote.dto.StayDetailDto
import com.traveo.app.feature.home.data.remote.dto.StayLocationsResponseDto
import com.traveo.app.feature.home.data.remote.dto.StaysListResponseDto
import com.traveo.app.feature.home.data.remote.dto.ToggleFavoriteResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface HomeApi {
    @GET("stays/categories")
    suspend fun getCategories(): StayCategoriesResponseDto

    @GET("stays/locations")
    suspend fun getLocations(): StayLocationsResponseDto

    @GET("stays")
    suspend fun getStays(
        @Query("category") category: String? = null,
        @Query("location") location: String? = null,
        @Query("q") query: String? = null,
        @Query("trending") trending: Boolean? = null,
        @Query("favoritesOnly") favoritesOnly: Boolean? = null
    ): StaysListResponseDto

    @GET("stays/{id}")
    suspend fun getStayDetail(@Path("id") id: String): StayDetailDto

    @POST("stays/{id}/favorite")
    suspend fun toggleFavorite(@Path("id") id: String): ToggleFavoriteResponseDto

    @GET("stays/recent-searches")
    suspend fun getRecentSearches(): RecentSearchesResponseDto

    @POST("stays/recent-searches")
    suspend fun addRecentSearch(@Body request: AddRecentSearchRequestDto): RecentSearchesResponseDto

    @DELETE("stays/recent-searches")
    suspend fun clearRecentSearches()

    @POST("bookings")
    suspend fun createBooking(@Body request: CreateBookingRequestDto): CreateBookingResponseDto
}
