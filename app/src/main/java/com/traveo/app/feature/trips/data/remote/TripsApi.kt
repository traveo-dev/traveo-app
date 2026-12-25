package com.traveo.app.feature.trips.data.remote

import com.traveo.app.feature.trips.data.remote.dto.CreateTripRequestDto
import com.traveo.app.feature.trips.data.remote.dto.CreateTripResponseDto
import com.traveo.app.feature.trips.data.remote.dto.InviteToTripRequestDto
import com.traveo.app.feature.trips.data.remote.dto.TripMembersResponseDto
import com.traveo.app.feature.trips.data.remote.dto.TripSummaryDto
import com.traveo.app.feature.trips.data.remote.dto.TripsListResponseDto
import com.traveo.app.feature.trips.data.remote.dto.UpdateMemberRoleRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TripsApi {
    @GET("trips")
    suspend fun getTrips(@Query("status") status: String? = null): TripsListResponseDto

    @GET("trips/{id}")
    suspend fun getTripById(@Path("id") id: String): TripSummaryDto

    @POST("trips")
    suspend fun createTrip(@Body request: CreateTripRequestDto): CreateTripResponseDto

    @GET("trips/{id}/members")
    suspend fun getTripMembers(@Path("id") tripId: String): TripMembersResponseDto

    @POST("trips/{id}/invites")
    suspend fun inviteToTrip(
        @Path("id") tripId: String,
        @Body request: InviteToTripRequestDto
    ): TripMembersResponseDto

    @PATCH("trips/{id}/members/{userId}")
    suspend fun updateMemberRole(
        @Path("id") tripId: String,
        @Path("userId") userId: String,
        @Body request: UpdateMemberRoleRequestDto
    ): TripMembersResponseDto
}
