package com.traveo.app.feature.trips.presentation

import com.traveo.app.feature.trips.domain.model.CreateTripDraftDestination
import com.traveo.app.feature.trips.domain.model.TripBudgetData
import com.traveo.app.feature.trips.domain.model.TripEventModel
import com.traveo.app.feature.trips.domain.model.TripMemberModel
import com.traveo.app.feature.trips.domain.model.TripPendingInviteModel
import com.traveo.app.feature.trips.domain.model.TripSummary

val TripFilterTabs = listOf("Active", "Upcoming", "Drafts", "Archive")

data class TripsUiState(
    val selectedFilterIndex: Int = 0,
    val trips: List<TripSummary> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    // Create trip wizard draft
    val draftName: String = "Poland Road Trip",
    val draftStartDate: String = "2026-09-12",
    val draftEndDate: String = "2026-09-19",
    val draftDestinations: List<CreateTripDraftDestination> = emptyList(),
    val draftInvites: List<String> = emptyList(),
    val isCreatingTrip: Boolean = false,

    // Selected trip detail
    val selectedTrip: TripSummary? = null,
    val tripMembers: List<TripMemberModel> = emptyList(),
    val pendingInvites: List<TripPendingInviteModel> = emptyList(),
    val isMembersLoading: Boolean = false,
    val tripEvents: List<TripEventModel> = emptyList(),
    val selectedEvent: TripEventModel? = null,
    val isEventsLoading: Boolean = false,
    val isSavingEvent: Boolean = false,
    val tripBudget: TripBudgetData? = null,
    val isBudgetLoading: Boolean = false,
    val isSavingExpense: Boolean = false
)

sealed interface TripsUiEvent {
    data class ShowMessage(val message: String) : TripsUiEvent
    data class TripCreated(val tripId: String) : TripsUiEvent
    data object InvitesSent : TripsUiEvent
    data object EventAdded : TripsUiEvent
    data object ExpenseAdded : TripsUiEvent
}
