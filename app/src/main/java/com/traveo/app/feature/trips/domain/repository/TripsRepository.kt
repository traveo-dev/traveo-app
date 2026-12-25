package com.traveo.app.feature.trips.domain.repository

import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.trips.domain.model.CreateTripDraftDestination
import com.traveo.app.feature.trips.domain.model.TripBudgetData
import com.traveo.app.feature.trips.domain.model.TripEventModel
import com.traveo.app.feature.trips.domain.model.TripExpenseModel
import com.traveo.app.feature.trips.domain.model.TripMembersData
import com.traveo.app.feature.trips.domain.model.TripSummary

interface TripsRepository {
    suspend fun getTrips(status: String? = null): AppResult<List<TripSummary>>
    suspend fun getTripById(id: String): AppResult<TripSummary>
    suspend fun createTrip(
        name: String,
        startDate: String,
        endDate: String,
        destinations: List<CreateTripDraftDestination>,
        invites: List<String>
    ): AppResult<TripSummary>
    suspend fun getTripMembers(tripId: String): AppResult<TripMembersData>
    suspend fun inviteToTrip(tripId: String, invites: List<String>): AppResult<TripMembersData>
    suspend fun updateMemberRole(tripId: String, userId: String, role: String): AppResult<TripMembersData>
    suspend fun getTripEvents(tripId: String): AppResult<List<TripEventModel>>
    suspend fun createTripEvent(
        tripId: String,
        type: String,
        title: String,
        subtitle: String,
        startTime: String,
        cost: Double? = null
    ): AppResult<TripEventModel>
    suspend fun deleteTripEvent(tripId: String, eventId: String): AppResult<Unit>
    suspend fun getTripBudget(tripId: String): AppResult<TripBudgetData>
    suspend fun createTripExpense(
        tripId: String,
        title: String,
        amount: Double,
        category: String
    ): AppResult<TripExpenseModel>
}
