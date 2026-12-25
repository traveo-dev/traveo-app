package com.traveo.app.feature.trips.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.traveo.app.core.common.result.AppResult
import com.traveo.app.feature.trips.domain.model.CreateTripDraftDestination
import com.traveo.app.feature.trips.domain.model.TripEventModel
import com.traveo.app.feature.trips.domain.repository.TripsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TripsViewModel @Inject constructor(
    private val tripsRepository: TripsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripsUiState())
    val uiState: StateFlow<TripsUiState> = _uiState.asStateFlow()

    private val _events = Channel<TripsUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun loadTrips(forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isLoading) return
        if (!forceRefresh && current.trips.isNotEmpty()) return

        fetchTripsForFilter(current.selectedFilterIndex)
    }

    fun selectFilter(index: Int) {
        if (index == _uiState.value.selectedFilterIndex && _uiState.value.trips.isNotEmpty()) return
        _uiState.update { it.copy(selectedFilterIndex = index) }
        fetchTripsForFilter(index)
    }

    private fun fetchTripsForFilter(filterIndex: Int) {
        val statusParam = when (filterIndex) {
            0 -> "active"
            1 -> "upcoming"
            2 -> "drafts"
            3 -> "archive"
            else -> "active"
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = tripsRepository.getTrips(status = statusParam)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            trips = result.data,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun selectTrip(tripId: String) {
        val existing = _uiState.value.trips.find { it.id == tripId }
        if (existing != null) {
            _uiState.update { it.copy(selectedTrip = existing) }
            return
        }
        viewModelScope.launch {
            when (val result = tripsRepository.getTripById(tripId)) {
                is AppResult.Success -> _uiState.update { it.copy(selectedTrip = result.data) }
                is AppResult.Error -> _events.send(TripsUiEvent.ShowMessage(result.message))
            }
        }
    }

    fun setDraftDates(name: String, startDate: String, endDate: String) {
        _uiState.update {
            it.copy(
                draftName = name.ifBlank { "My Trip" },
                draftStartDate = startDate,
                draftEndDate = endDate
            )
        }
    }

    fun setDraftDestinations(destinations: List<CreateTripDraftDestination>) {
        _uiState.update { it.copy(draftDestinations = destinations) }
    }

    fun createTripFromWizard(invites: List<String>) {
        val current = _uiState.value
        if (current.isCreatingTrip) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingTrip = true, draftInvites = invites) }
            val destinations = current.draftDestinations.ifEmpty {
                listOf(CreateTripDraftDestination(city = "Kraków", country = "Poland", nights = 3))
            }
            when (val result = tripsRepository.createTrip(
                name = current.draftName,
                startDate = current.draftStartDate,
                endDate = current.draftEndDate,
                destinations = destinations,
                invites = invites
            )) {
                is AppResult.Success -> {
                    val created = result.data
                    _uiState.update { state ->
                        state.copy(
                            isCreatingTrip = false,
                            selectedTrip = created,
                            selectedFilterIndex = 1,
                            trips = listOf(created) + state.trips.filterNot { it.id == created.id }
                        )
                    }
                    _events.send(TripsUiEvent.TripCreated(created.id))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isCreatingTrip = false) }
                    _events.send(TripsUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun clearSessionState() {
        _uiState.value = TripsUiState()
    }

    fun loadTripMembers(tripId: String, forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isMembersLoading) return
        if (!forceRefresh && current.tripMembers.isNotEmpty() && current.selectedTrip?.id == tripId) return

        viewModelScope.launch {
            _uiState.update { it.copy(isMembersLoading = true) }
            when (val result = tripsRepository.getTripMembers(tripId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            tripMembers = result.data.members,
                            pendingInvites = result.data.pendingInvites,
                            isMembersLoading = false
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isMembersLoading = false) }
                    _events.send(TripsUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun inviteToTrip(tripId: String, invites: List<String>) {
        if (_uiState.value.isCreatingTrip) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingTrip = true) }
            when (val result = tripsRepository.inviteToTrip(tripId, invites)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            tripMembers = result.data.members,
                            pendingInvites = result.data.pendingInvites,
                            isCreatingTrip = false
                        )
                    }
                    _events.send(TripsUiEvent.InvitesSent)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isCreatingTrip = false) }
                    _events.send(TripsUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun updateMemberRole(tripId: String, memberUserId: String, role: String) {
        val normalizedRole = role.lowercase()
        val previous = _uiState.value.tripMembers
        _uiState.update { state ->
            state.copy(
                tripMembers = state.tripMembers.map {
                    if (it.userId == memberUserId) it.copy(role = normalizedRole) else it
                }
            )
        }
        viewModelScope.launch {
            when (val result = tripsRepository.updateMemberRole(tripId, memberUserId, normalizedRole)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            tripMembers = result.data.members,
                            pendingInvites = result.data.pendingInvites
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(tripMembers = previous) }
                    _events.send(TripsUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadTripEvents(tripId: String, forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isEventsLoading) return
        if (!forceRefresh && current.tripEvents.isNotEmpty() && current.selectedTrip?.id == tripId) return

        viewModelScope.launch {
            _uiState.update { it.copy(isEventsLoading = true) }
            when (val result = tripsRepository.getTripEvents(tripId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(tripEvents = result.data, isEventsLoading = false)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isEventsLoading = false) }
                    _events.send(TripsUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun selectEvent(event: TripEventModel) {
        _uiState.update { it.copy(selectedEvent = event) }
    }

    fun addTripEvent(
        tripId: String,
        type: String,
        title: String,
        subtitle: String,
        startTime: String,
        cost: Double? = null
    ) {
        if (_uiState.value.isSavingEvent) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingEvent = true) }
            when (val result = tripsRepository.createTripEvent(tripId, type, title, subtitle, startTime, cost)) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isSavingEvent = false,
                            tripEvents = state.tripEvents + result.data,
                            selectedEvent = result.data
                        )
                    }
                    _events.send(TripsUiEvent.EventAdded)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSavingEvent = false) }
                    _events.send(TripsUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun loadTripBudget(tripId: String, forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isBudgetLoading) return
        if (!forceRefresh && current.tripBudget != null && current.selectedTrip?.id == tripId) return

        viewModelScope.launch {
            _uiState.update { it.copy(isBudgetLoading = true) }
            when (val result = tripsRepository.getTripBudget(tripId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(tripBudget = result.data, isBudgetLoading = false)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isBudgetLoading = false) }
                    _events.send(TripsUiEvent.ShowMessage(result.message))
                }
            }
        }
    }

    fun addTripExpense(
        tripId: String,
        title: String,
        amount: Double,
        category: String
    ) {
        if (_uiState.value.isSavingExpense) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingExpense = true) }
            when (val result = tripsRepository.createTripExpense(tripId, title, amount, category)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSavingExpense = false) }
                    loadTripBudget(tripId, forceRefresh = true)
                    _events.send(TripsUiEvent.ExpenseAdded)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSavingExpense = false) }
                    _events.send(TripsUiEvent.ShowMessage(result.message))
                }
            }
        }
    }
}
