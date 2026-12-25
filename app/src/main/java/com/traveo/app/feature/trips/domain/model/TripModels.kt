package com.traveo.app.feature.trips.domain.model

data class TripDestination(
    val id: String = "",
    val city: String,
    val country: String,
    val order: Int = 1,
    val nights: Int = 2
)

data class LiveTransit(
    val mode: String,
    val route: String,
    val subtitle: String,
    val arrivalTime: String,
    val progress: Float,
    val leftLabel: String,
    val leftValue: String,
    val rightLabel: String,
    val rightValue: String
)

data class TripSummary(
    val id: String,
    val name: String,
    val startDate: String,
    val endDate: String,
    val coverImageUrl: String,
    val status: String,
    val primaryLocation: String,
    val memberCount: Int,
    val totalBudget: Double?,
    val destinations: List<TripDestination>,
    val liveTransit: LiveTransit?
)

data class CreateTripDraftDestination(
    val city: String,
    val country: String,
    val nights: Int
)

data class TripMemberModel(
    val userId: String,
    val name: String,
    val subtitle: String,
    val role: String,
    val avatarUrl: String?,
    val isCurrentUser: Boolean
)

data class TripPendingInviteModel(
    val id: String,
    val emailOrPhone: String,
    val inviteCode: String,
    val status: String,
    val createdAt: String
)

data class TripMembersData(
    val members: List<TripMemberModel>,
    val pendingInvites: List<TripPendingInviteModel>
)

data class TripEventModel(
    val id: String,
    val tripId: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val duration: String,
    val startTime: String,
    val endTime: String?,
    val cost: Double?,
    val tags: List<String>
)

data class TripBudgetCategoryModel(
    val category: String,
    val count: Int,
    val totalAmount: Double
)

data class TripExpenseModel(
    val id: String,
    val tripId: String,
    val title: String,
    val amount: Double,
    val currency: String,
    val category: String,
    val paidBy: String,
    val paidByName: String,
    val date: String
)

data class TripBudgetData(
    val totalBudget: Double,
    val totalSpent: Double,
    val remaining: Double,
    val usedPercent: Int,
    val perPerson: Double,
    val categories: List<TripBudgetCategoryModel>,
    val expenses: List<TripExpenseModel>
)
