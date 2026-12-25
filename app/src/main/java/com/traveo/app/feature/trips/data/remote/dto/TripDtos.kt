package com.traveo.app.feature.trips.data.remote.dto

import com.traveo.app.feature.trips.domain.model.LiveTransit
import com.traveo.app.feature.trips.domain.model.TripBudgetCategoryModel
import com.traveo.app.feature.trips.domain.model.TripBudgetData
import com.traveo.app.feature.trips.domain.model.TripDestination
import com.traveo.app.feature.trips.domain.model.TripEventModel
import com.traveo.app.feature.trips.domain.model.TripExpenseModel
import com.traveo.app.feature.trips.domain.model.TripMemberModel
import com.traveo.app.feature.trips.domain.model.TripMembersData
import com.traveo.app.feature.trips.domain.model.TripPendingInviteModel
import com.traveo.app.feature.trips.domain.model.TripSummary
import kotlinx.serialization.Serializable

@Serializable
data class TripDestinationDto(
    val id: String = "",
    val city: String,
    val country: String,
    val order: Int = 1,
    val nights: Int = 2
)

@Serializable
data class LiveTransitDto(
    val mode: String = "train",
    val route: String,
    val subtitle: String,
    val arrivalTime: String,
    val progress: Float = 0.6f,
    val leftLabel: String,
    val leftValue: String,
    val rightLabel: String,
    val rightValue: String
)

@Serializable
data class TripSummaryDto(
    val id: String,
    val name: String,
    val startDate: String,
    val endDate: String,
    val coverImageUrl: String = "",
    val status: String = "upcoming",
    val primaryLocation: String = "",
    val memberCount: Int = 1,
    val totalBudget: Double? = null,
    val destinations: List<TripDestinationDto> = emptyList(),
    val liveTransit: LiveTransitDto? = null
)

@Serializable
data class TripsListResponseDto(
    val trips: List<TripSummaryDto>
)

@Serializable
data class CreateTripDestinationRequestDto(
    val city: String,
    val country: String,
    val nights: Int
)

@Serializable
data class CreateTripRequestDto(
    val name: String,
    val startDate: String,
    val endDate: String,
    val status: String = "upcoming",
    val destinations: List<CreateTripDestinationRequestDto>,
    val invites: List<String> = emptyList()
)

@Serializable
data class CreateTripResponseDto(
    val trip: TripSummaryDto,
    val message: String = "Trip created!"
)

@Serializable
data class TripMemberDto(
    val userId: String,
    val name: String,
    val subtitle: String,
    val role: String,
    val avatarUrl: String? = null,
    val isCurrentUser: Boolean = false
)

@Serializable
data class TripInviteDto(
    val id: String,
    val emailOrPhone: String,
    val inviteCode: String,
    val status: String,
    val createdAt: String
)

@Serializable
data class TripMembersResponseDto(
    val members: List<TripMemberDto>,
    val pendingInvites: List<TripInviteDto>
)

@Serializable
data class InviteToTripRequestDto(
    val invites: List<String>
)

@Serializable
data class UpdateMemberRoleRequestDto(
    val role: String
)

@Serializable
data class TripEventDto(
    val id: String,
    val tripId: String,
    val type: String,
    val title: String,
    val subtitle: String = "",
    val duration: String = "1h",
    val startTime: String,
    val endTime: String? = null,
    val cost: Double? = null,
    val tags: List<String> = emptyList()
)

@Serializable
data class TripEventsResponseDto(
    val events: List<TripEventDto>
)

@Serializable
data class CreateTripEventRequestDto(
    val type: String,
    val title: String,
    val subtitle: String? = null,
    val duration: String? = null,
    val startTime: String,
    val cost: Double? = null
)

@Serializable
data class CreateTripEventResponseDto(
    val event: TripEventDto,
    val message: String = "Event added!"
)

@Serializable
data class TripBudgetCategoryDto(
    val category: String,
    val count: Int = 0,
    val totalAmount: Double = 0.0
)

@Serializable
data class TripExpenseDto(
    val id: String,
    val tripId: String,
    val title: String,
    val amount: Double,
    val currency: String = "USD",
    val category: String,
    val paidBy: String,
    val paidByName: String = "You",
    val date: String
)

@Serializable
data class TripExpensesResponseDto(
    val totalBudget: Double,
    val totalSpent: Double,
    val remaining: Double,
    val usedPercent: Int,
    val perPerson: Double,
    val categories: List<TripBudgetCategoryDto> = emptyList(),
    val expenses: List<TripExpenseDto> = emptyList()
)

@Serializable
data class CreateTripExpenseRequestDto(
    val title: String,
    val amount: Double,
    val category: String
)

@Serializable
data class CreateTripExpenseResponseDto(
    val expense: TripExpenseDto,
    val message: String = "Expense added!"
)

fun TripDestinationDto.toDomain() = TripDestination(
    id = id,
    city = city,
    country = country,
    order = order,
    nights = nights
)

fun LiveTransitDto.toDomain() = LiveTransit(
    mode = mode,
    route = route,
    subtitle = subtitle,
    arrivalTime = arrivalTime,
    progress = progress,
    leftLabel = leftLabel,
    leftValue = leftValue,
    rightLabel = rightLabel,
    rightValue = rightValue
)

fun TripSummaryDto.toDomain() = TripSummary(
    id = id,
    name = name,
    startDate = startDate,
    endDate = endDate,
    coverImageUrl = coverImageUrl,
    status = status,
    primaryLocation = primaryLocation,
    memberCount = memberCount,
    totalBudget = totalBudget,
    destinations = destinations.map { it.toDomain() },
    liveTransit = liveTransit?.toDomain()
)

fun TripMemberDto.toDomain() = TripMemberModel(
    userId = userId,
    name = name,
    subtitle = subtitle,
    role = role,
    avatarUrl = avatarUrl,
    isCurrentUser = isCurrentUser
)

fun TripInviteDto.toDomain() = TripPendingInviteModel(
    id = id,
    emailOrPhone = emailOrPhone,
    inviteCode = inviteCode,
    status = status,
    createdAt = createdAt
)

fun TripMembersResponseDto.toDomain() = TripMembersData(
    members = members.map { it.toDomain() },
    pendingInvites = pendingInvites.map { it.toDomain() }
)

fun TripEventDto.toDomain() = TripEventModel(
    id = id,
    tripId = tripId,
    type = type,
    title = title,
    subtitle = subtitle,
    duration = duration,
    startTime = startTime,
    endTime = endTime,
    cost = cost,
    tags = tags
)

fun TripBudgetCategoryDto.toDomain() = TripBudgetCategoryModel(
    category = category,
    count = count,
    totalAmount = totalAmount
)

fun TripExpenseDto.toDomain() = TripExpenseModel(
    id = id,
    tripId = tripId,
    title = title,
    amount = amount,
    currency = currency,
    category = category,
    paidBy = paidBy,
    paidByName = paidByName,
    date = date
)

fun TripExpensesResponseDto.toDomain() = TripBudgetData(
    totalBudget = totalBudget,
    totalSpent = totalSpent,
    remaining = remaining,
    usedPercent = usedPercent,
    perPerson = perPerson,
    categories = categories.map { it.toDomain() },
    expenses = expenses.map { it.toDomain() }
)
