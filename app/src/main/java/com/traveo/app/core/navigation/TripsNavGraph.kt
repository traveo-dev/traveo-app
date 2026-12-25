package com.traveo.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.traveo.app.feature.trips.presentation.AddExpenseScreen
import com.traveo.app.feature.trips.presentation.AddTransportScreen
import com.traveo.app.feature.trips.presentation.CreateTripCitiesScreen
import com.traveo.app.feature.trips.presentation.CreateTripDatesScreen
import com.traveo.app.feature.trips.presentation.DirectionsScreen
import com.traveo.app.feature.trips.presentation.EventDetailScreen
import com.traveo.app.feature.trips.presentation.InviteFriendsScreen
import com.traveo.app.feature.trips.presentation.TripBudgetScreen
import com.traveo.app.feature.trips.presentation.TripDetailScreen
import com.traveo.app.feature.trips.presentation.TripMapScreen
import com.traveo.app.feature.trips.presentation.TripMembersScreen
import com.traveo.app.feature.trips.presentation.TripTimelineScreen
import com.traveo.app.feature.trips.presentation.TripsUiState
import com.traveo.app.feature.trips.presentation.TripsViewModel

@Composable
fun TripsRouteContent(
    destination: TraveoDestination,
    navigator: TraveoNavigator,
    tripsViewModel: TripsViewModel,
    tripsUiState: TripsUiState,
    onPopBack: () -> Unit
) {
    when (destination) {
        TraveoDestination.CreateTripDates -> {
            CreateTripDatesScreen(
                onBackClick = onPopBack,
                onContinueClick = { name, startDate, endDate ->
                    tripsViewModel.setDraftDates(name, startDate, endDate)
                    navigator.navigateTo(TraveoDestination.CreateTripCities)
                }
            )
        }
        TraveoDestination.CreateTripCities -> {
            CreateTripCitiesScreen(
                onBackClick = onPopBack,
                onContinueClick = { destinations ->
                    tripsViewModel.setDraftDestinations(destinations)
                    navigator.navigateTo(TraveoDestination.InviteFriends(tripId = null))
                }
            )
        }
        is TraveoDestination.InviteFriends -> {
            val existingTripId = destination.tripId
            InviteFriendsScreen(
                isLoading = tripsUiState.isCreatingTrip,
                onBackClick = onPopBack,
                onDoneClick = { invites ->
                    if (!existingTripId.isNullOrBlank()) {
                        tripsViewModel.inviteToTrip(existingTripId, invites)
                    } else {
                        tripsViewModel.createTripFromWizard(invites)
                    }
                }
            )
        }
        is TraveoDestination.TripDetail -> {
            val tripId = destination.tripId
            LaunchedEffect(tripId) {
                tripsViewModel.selectTrip(tripId)
                tripsViewModel.loadTripEvents(tripId)
                tripsViewModel.loadTripBudget(tripId)
            }
            TripDetailScreen(
                trip = tripsUiState.selectedTrip,
                events = tripsUiState.tripEvents,
                budgetData = tripsUiState.tripBudget,
                isLoading = tripsUiState.isEventsLoading || tripsUiState.isBudgetLoading,
                onRefresh = {
                    tripsViewModel.loadTripEvents(tripId, forceRefresh = true)
                    tripsViewModel.loadTripBudget(tripId, forceRefresh = true)
                },
                onBackClick = onPopBack,
                onMembersClick = { navigator.navigateTo(TraveoDestination.TripMembers(tripId)) },
                onAddExpenseClick = { navigator.navigateTo(TraveoDestination.AddExpense(tripId)) },
                onAddEventClick = { navigator.navigateTo(TraveoDestination.AddTransport(tripId)) },
                onEventClick = { event ->
                    if (event != null) {
                        tripsViewModel.selectEvent(event)
                    }
                    navigator.navigateTo(TraveoDestination.EventDetail)
                }
            )
        }
        is TraveoDestination.TripMembers -> {
            val tripId = destination.tripId
            LaunchedEffect(tripId) {
                tripsViewModel.loadTripMembers(tripId)
            }
            TripMembersScreen(
                tripName = tripsUiState.selectedTrip?.name ?: "Trip",
                members = tripsUiState.tripMembers,
                pendingInvites = tripsUiState.pendingInvites,
                isLoading = tripsUiState.isMembersLoading,
                onRefresh = { tripsViewModel.loadTripMembers(tripId, forceRefresh = true) },
                onBackClick = onPopBack,
                onInviteMoreClick = {
                    navigator.navigateTo(TraveoDestination.InviteFriends(tripId = tripId))
                },
                onRoleSelected = { targetUserId, role ->
                    tripsViewModel.updateMemberRole(tripId, targetUserId, role)
                }
            )
        }
        TraveoDestination.TripBudget -> {
            val tripId = tripsUiState.selectedTrip?.id.orEmpty()
            TripBudgetScreen(
                onBackClick = onPopBack,
                onAddExpenseClick = {
                    if (tripId.isNotBlank()) {
                        navigator.navigateTo(TraveoDestination.AddExpense(tripId))
                    }
                }
            )
        }
        is TraveoDestination.AddExpense -> {
            val tripId = destination.tripId
            AddExpenseScreen(
                isLoading = tripsUiState.isSavingExpense,
                onBackClick = onPopBack,
                onAddExpenseClick = { title, amount, category ->
                    tripsViewModel.addTripExpense(tripId, title, amount, category)
                }
            )
        }
        TraveoDestination.TripTimeline -> {
            val tripId = tripsUiState.selectedTrip?.id.orEmpty()
            TripTimelineScreen(
                onBackClick = onPopBack,
                onAddEventClick = {
                    if (tripId.isNotBlank()) {
                        navigator.navigateTo(TraveoDestination.AddTransport(tripId))
                    }
                },
                onEventClick = { navigator.navigateTo(TraveoDestination.EventDetail) }
            )
        }
        TraveoDestination.TripMap -> {
            TripMapScreen(
                onBackClick = onPopBack,
                onBuildRouteClick = { navigator.navigateTo(TraveoDestination.EventDetail) }
            )
        }
        is TraveoDestination.AddTransport -> {
            val tripId = destination.tripId
            val startDate = tripsUiState.selectedTrip?.startDate ?: "2026-09-12"
            AddTransportScreen(
                isLoading = tripsUiState.isSavingEvent,
                onBackClick = onPopBack,
                onAddClick = { type, title, subtitle ->
                    tripsViewModel.addTripEvent(
                        tripId = tripId,
                        type = type,
                        title = title,
                        subtitle = subtitle,
                        startTime = "${startDate}T09:15:00Z"
                    )
                }
            )
        }
        TraveoDestination.EventDetail -> {
            val tripId = tripsUiState.selectedTrip?.id.orEmpty()
            EventDetailScreen(
                event = tripsUiState.selectedEvent,
                onBackClick = onPopBack,
                onHowToGetThereClick = {
                    if (tripId.isNotBlank()) {
                        navigator.navigateTo(TraveoDestination.Directions(tripId))
                    }
                },
                onEditEventClick = {
                    if (tripId.isNotBlank()) {
                        navigator.navigateTo(TraveoDestination.AddTransport(tripId))
                    }
                }
            )
        }
        is TraveoDestination.Directions -> {
            val tripId = destination.tripId
            val startDate = tripsUiState.selectedTrip?.startDate ?: "2026-09-12"
            DirectionsScreen(
                isLoading = tripsUiState.isSavingEvent,
                onBackClick = onPopBack,
                onSaveToTripClick = { modeName ->
                    tripsViewModel.addTripEvent(
                        tripId = tripId,
                        type = "transport",
                        title = "$modeName transfer",
                        subtitle = "Saved from Directions",
                        startTime = "${startDate}T08:30:00Z"
                    )
                }
            )
        }
        else -> Unit
    }
}
