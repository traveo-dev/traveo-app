package com.traveo.app.feature.trips.data.repository

import com.traveo.app.core.common.di.IoDispatcher
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.core.network.safeApiCall
import com.traveo.app.feature.trips.data.remote.TripsApi
import com.traveo.app.feature.trips.data.remote.dto.CreateTripDestinationRequestDto
import com.traveo.app.feature.trips.data.remote.dto.CreateTripEventRequestDto
import com.traveo.app.feature.trips.data.remote.dto.CreateTripExpenseRequestDto
import com.traveo.app.feature.trips.data.remote.dto.CreateTripRequestDto
import com.traveo.app.feature.trips.data.remote.dto.InviteToTripRequestDto
import com.traveo.app.feature.trips.data.remote.dto.UpdateMemberRoleRequestDto
import com.traveo.app.feature.trips.data.remote.dto.toDomain
import com.traveo.app.feature.trips.domain.model.CreateTripDraftDestination
import com.traveo.app.feature.trips.domain.model.TripBudgetData
import com.traveo.app.feature.trips.domain.model.TripEventModel
import com.traveo.app.feature.trips.domain.model.TripExpenseModel
import com.traveo.app.feature.trips.domain.model.TripMembersData
import com.traveo.app.feature.trips.domain.model.TripSummary
import com.traveo.app.feature.trips.domain.repository.TripsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

class TripsRepositoryImpl @Inject constructor(
    private val tripsApi: TripsApi,
    private val json: Json,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : TripsRepository {

    override suspend fun getTrips(status: String?): AppResult<List<TripSummary>> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                tripsApi.getTrips(status = status).trips.map { it.toDomain() }
            }
        }

    override suspend fun getTripById(id: String): AppResult<TripSummary> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                tripsApi.getTripById(id).toDomain()
            }
        }

    override suspend fun createTrip(
        name: String,
        startDate: String,
        endDate: String,
        destinations: List<CreateTripDraftDestination>,
        invites: List<String>
    ): AppResult<TripSummary> = withContext(ioDispatcher) {
        safeApiCall(json) {
            tripsApi.createTrip(
                CreateTripRequestDto(
                    name = name,
                    startDate = startDate,
                    endDate = endDate,
                    destinations = destinations.map {
                        CreateTripDestinationRequestDto(
                            city = it.city,
                            country = it.country,
                            nights = it.nights
                        )
                    },
                    invites = invites
                )
            ).trip.toDomain()
        }
    }

    override suspend fun getTripMembers(tripId: String): AppResult<TripMembersData> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                tripsApi.getTripMembers(tripId).toDomain()
            }
        }

    override suspend fun inviteToTrip(
        tripId: String,
        invites: List<String>
    ): AppResult<TripMembersData> = withContext(ioDispatcher) {
        safeApiCall(json) {
            tripsApi.inviteToTrip(tripId, InviteToTripRequestDto(invites)).toDomain()
        }
    }

    override suspend fun updateMemberRole(
        tripId: String,
        userId: String,
        role: String
    ): AppResult<TripMembersData> = withContext(ioDispatcher) {
        safeApiCall(json) {
            tripsApi.updateMemberRole(tripId, userId, UpdateMemberRoleRequestDto(role)).toDomain()
        }
    }

    override suspend fun getTripEvents(tripId: String): AppResult<List<TripEventModel>> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                tripsApi.getTripEvents(tripId).events.map { it.toDomain() }
            }
        }

    override suspend fun createTripEvent(
        tripId: String,
        type: String,
        title: String,
        subtitle: String,
        startTime: String,
        cost: Double?
    ): AppResult<TripEventModel> = withContext(ioDispatcher) {
        safeApiCall(json) {
            tripsApi.createTripEvent(
                tripId,
                CreateTripEventRequestDto(
                    type = type,
                    title = title,
                    subtitle = subtitle,
                    startTime = startTime,
                    cost = cost
                )
            ).event.toDomain()
        }
    }

    override suspend fun deleteTripEvent(tripId: String, eventId: String): AppResult<Unit> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                tripsApi.deleteTripEvent(tripId, eventId)
            }
        }

    override suspend fun getTripBudget(tripId: String): AppResult<TripBudgetData> =
        withContext(ioDispatcher) {
            safeApiCall(json) {
                tripsApi.getTripExpenses(tripId).toDomain()
            }
        }

    override suspend fun createTripExpense(
        tripId: String,
        title: String,
        amount: Double,
        category: String
    ): AppResult<TripExpenseModel> = withContext(ioDispatcher) {
        safeApiCall(json) {
            tripsApi.createTripExpense(
                tripId,
                CreateTripExpenseRequestDto(
                    title = title,
                    amount = amount,
                    category = category
                )
            ).expense.toDomain()
        }
    }
}
