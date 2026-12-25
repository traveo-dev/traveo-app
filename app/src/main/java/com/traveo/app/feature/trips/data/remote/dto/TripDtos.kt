package com.traveo.app.feature.trips.data.remote.dto

import com.traveo.app.feature.trips.domain.model.LiveTransit
import com.traveo.app.feature.trips.domain.model.TripDestination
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
