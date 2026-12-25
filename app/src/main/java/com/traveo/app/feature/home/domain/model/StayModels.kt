package com.traveo.app.feature.home.domain.model

data class StayCategory(
    val id: String,
    val slug: String,
    val title: String,
    val count: Int = 0
)

data class StayLocation(
    val id: String,
    val city: String,
    val country: String
)

data class StaySummary(
    val id: String,
    val name: String,
    val type: String,
    val category: String,
    val city: String,
    val country: String,
    val address: String,
    val phone: String,
    val pricePerNight: Double,
    val rating: Float,
    val bedrooms: Int,
    val bathrooms: Int,
    val maxGuests: Int,
    val imageUrl: String,
    val galleryUrls: List<String>,
    val features: List<String>,
    val isFavorite: Boolean,
    val isTrending: Boolean
)

data class StayAmenity(
    val id: String,
    val name: String,
    val iconName: String
)

data class StayDetail(
    val id: String,
    val name: String,
    val type: String,
    val category: String,
    val description: String,
    val city: String,
    val country: String,
    val address: String,
    val phone: String,
    val pricePerNight: Double,
    val rating: Float,
    val bedrooms: Int,
    val bathrooms: Int,
    val maxGuests: Int,
    val imageUrl: String,
    val galleryUrls: List<String>,
    val amenities: List<StayAmenity>,
    val isFavorite: Boolean
)

data class RecentSearchItem(
    val id: String,
    val propertyId: String?,
    val title: String,
    val subtitle: String,
    val location: String?,
    val category: String?
)

data class BookingConfirmation(
    val id: String,
    val propertyId: String,
    val propertyName: String,
    val checkInDate: String,
    val checkOutDate: String,
    val guests: Int,
    val totalPrice: Double,
    val status: String,
    val message: String
)
