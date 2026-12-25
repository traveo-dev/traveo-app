package com.traveo.app.core.navigation

sealed interface TraveoDestination {
    // Auth
    data object Welcome : TraveoDestination
    data object LoginPhone : TraveoDestination
    data object LoginEmail : TraveoDestination
    data object OtpPhone : TraveoDestination
    data object OtpEmail : TraveoDestination

    // Main & Notifications
    data object Home : TraveoDestination
    data object Notifications : TraveoDestination

    // Explore / Home
    data object Search : TraveoDestination
    data class ResortDetail(val stayId: String) : TraveoDestination

    // Profile & Settings
    data object SearchProfile : TraveoDestination
    data object EditProfile : TraveoDestination
    data object UpgradePro : TraveoDestination
    data object SettingsSecurity : TraveoDestination
    data object TrustedDevices : TraveoDestination
    data object LoginActivity : TraveoDestination
    data object PlanSubscription : TraveoDestination
    data object PassengersDocs : TraveoDestination
    data object TravelPreferences : TraveoDestination
    data object PaymentMethods : TraveoDestination
    data object LanguageCurrency : TraveoDestination
    data object HelpSupport : TraveoDestination
    data object PrivacyPolicy : TraveoDestination

    // Trips
    data object CreateTripDates : TraveoDestination
    data object CreateTripCities : TraveoDestination
    data class InviteFriends(val tripId: String? = null) : TraveoDestination
    data class TripDetail(val tripId: String) : TraveoDestination
    data class TripMembers(val tripId: String) : TraveoDestination
    data object TripBudget : TraveoDestination
    data class AddExpense(val tripId: String) : TraveoDestination
    data object TripTimeline : TraveoDestination
    data object TripMap : TraveoDestination
    data class AddTransport(val tripId: String) : TraveoDestination
    data object EventDetail : TraveoDestination
    data class Directions(val tripId: String) : TraveoDestination
}
