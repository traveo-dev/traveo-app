package com.traveo.app.feature.trips.domain.repository

import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.trips.domain.model.CreateTripDraftDestination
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
}
