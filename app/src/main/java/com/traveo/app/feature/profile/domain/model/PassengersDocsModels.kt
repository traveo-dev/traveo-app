package com.traveo.app.feature.profile.domain.model

data class SavedPassenger(
    val id: String,
    val fullName: String,
    val passengerType: String,
    val isSelf: Boolean,
    val passportNumber: String?,
    val passportExpiry: String?,
    val seatPreference: String?
)

data class TravelDocumentItem(
    val id: String,
    val passengerId: String?,
    val docType: String,
    val holderName: String,
    val documentNumber: String,
    val expiryDate: String?
)

data class PassengersDocsData(
    val passengers: List<SavedPassenger>,
    val documents: List<TravelDocumentItem>
)

data class TravelPreferencesModel(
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
