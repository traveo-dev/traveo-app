package com.traveo.app.feature.profile.data.remote.dto

import com.traveo.app.feature.profile.domain.model.PassengersDocsData
import com.traveo.app.feature.profile.domain.model.SavedPassenger
import com.traveo.app.feature.profile.domain.model.TravelDocumentItem
import com.traveo.app.feature.profile.domain.model.TravelPreferencesModel
import kotlinx.serialization.Serializable

@Serializable
data class SavedPassengerDto(
    val id: String,
    val fullName: String,
    val passengerType: String = "Adult",
    val isSelf: Boolean = false,
    val passportNumber: String? = null,
    val passportExpiry: String? = null,
    val seatPreference: String? = null
)

@Serializable
data class TravelDocumentDto(
    val id: String,
    val passengerId: String? = null,
    val docType: String,
    val holderName: String,
    val documentNumber: String,
    val expiryDate: String? = null
)

@Serializable
data class PassengersDocsResponseDto(
    val passengers: List<SavedPassengerDto> = emptyList(),
    val documents: List<TravelDocumentDto> = emptyList()
)

@Serializable
data class CreatePassengerRequestDto(
    val fullName: String,
    val passengerType: String = "Adult",
    val isSelf: Boolean = false,
    val passportNumber: String? = null,
    val passportExpiry: String? = null,
    val seatPreference: String? = null
)

@Serializable
data class CreateDocumentRequestDto(
    val passengerId: String? = null,
    val docType: String,
    val holderName: String,
    val documentNumber: String,
    val expiryDate: String? = null
)

@Serializable
data class TravelPreferencesDto(
    val cabinClass: String = "Economy",
    val seatPreference: String = "Window",
    val mealPreference: String = "Standard",
    val directFlightsOnly: Boolean = false,
    val preferredAirlines: String = "Any",
    val roomType: String = "Any",
    val minimumRating: String = "4.0+",
    val priceDropAlerts: Boolean = true,
    val gateUpdates: Boolean = true
)

@Serializable
data class UpdateTravelPreferencesRequestDto(
    val cabinClass: String? = null,
    val seatPreference: String? = null,
    val mealPreference: String? = null,
    val directFlightsOnly: Boolean? = null,
    val preferredAirlines: String? = null,
    val roomType: String? = null,
    val minimumRating: String? = null,
    val priceDropAlerts: Boolean? = null,
    val gateUpdates: Boolean? = null
)

fun SavedPassengerDto.toDomain() = SavedPassenger(
    id = id,
    fullName = fullName,
    passengerType = passengerType,
    isSelf = isSelf,
    passportNumber = passportNumber,
    passportExpiry = passportExpiry,
    seatPreference = seatPreference
)

fun TravelDocumentDto.toDomain() = TravelDocumentItem(
    id = id,
    passengerId = passengerId,
    docType = docType,
    holderName = holderName,
    documentNumber = documentNumber,
    expiryDate = expiryDate
)

fun PassengersDocsResponseDto.toDomain() = PassengersDocsData(
    passengers = passengers.map { it.toDomain() },
    documents = documents.map { it.toDomain() }
)

fun TravelPreferencesDto.toDomain() = TravelPreferencesModel(
    cabinClass = cabinClass,
    seatPreference = seatPreference,
    mealPreference = mealPreference,
    directFlightsOnly = directFlightsOnly,
    preferredAirlines = preferredAirlines,
    roomType = roomType,
    minimumRating = minimumRating,
    priceDropAlerts = priceDropAlerts,
    gateUpdates = gateUpdates
)
