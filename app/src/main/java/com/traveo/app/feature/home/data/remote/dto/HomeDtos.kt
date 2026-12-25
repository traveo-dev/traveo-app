package com.traveo.app.feature.home.data.remote.dto

import com.traveo.app.feature.home.domain.model.BookingConfirmation
import com.traveo.app.feature.home.domain.model.RecentSearchItem
import com.traveo.app.feature.home.domain.model.StayAmenity
import com.traveo.app.feature.home.domain.model.StayCategory
import com.traveo.app.feature.home.domain.model.StayDetail
import com.traveo.app.feature.home.domain.model.StayLocation
import com.traveo.app.feature.home.domain.model.StaySummary
import kotlinx.serialization.Serializable

@Serializable
data class StayCategoryDto(
    val id: String,
    val slug: String,
    val title: String,
    val count: Int = 0
)

@Serializable
data class StayCategoriesResponseDto(
    val categories: List<StayCategoryDto>
)

@Serializable
data class StayLocationDto(
    val id: String,
    val city: String,
    val country: String
)

@Serializable
data class StayLocationsResponseDto(
    val locations: List<StayLocationDto>
)

@Serializable
data class StaySummaryDto(
    val id: String,
    val name: String,
    val type: String,
    val category: String,
    val city: String,
    val country: String,
    val address: String,
    val phone: String = "",
    val pricePerNight: Double,
    val rating: Float,
    val bedrooms: Int,
    val bathrooms: Int,
    val maxGuests: Int,
    val imageUrl: String,
    val galleryUrls: List<String> = emptyList(),
    val features: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val isTrending: Boolean = false
)

@Serializable
data class StaysListResponseDto(
    val items: List<StaySummaryDto>,
    val total: Int = 0
)

@Serializable
data class StayAmenityDto(
    val id: String,
    val name: String,
    val iconName: String = "star"
)

@Serializable
data class StayDetailDto(
    val id: String,
    val name: String,
    val type: String,
    val category: String,
    val description: String,
    val city: String,
    val country: String,
    val address: String,
    val phone: String = "",
    val pricePerNight: Double,
    val rating: Float,
    val bedrooms: Int,
    val bathrooms: Int,
    val maxGuests: Int,
    val imageUrl: String,
    val galleryUrls: List<String> = emptyList(),
    val amenities: List<StayAmenityDto> = emptyList(),
    val isFavorite: Boolean = false
)

@Serializable
data class ToggleFavoriteResponseDto(
    val propertyId: String,
    val isFavorite: Boolean
)

@Serializable
data class RecentSearchDto(
    val id: String,
    val propertyId: String? = null,
    val title: String,
    val subtitle: String,
    val location: String? = null,
    val category: String? = null
)

@Serializable
data class RecentSearchesResponseDto(
    val items: List<RecentSearchDto>
)

@Serializable
data class AddRecentSearchRequestDto(
    val propertyId: String? = null,
    val title: String,
    val subtitle: String,
    val location: String? = null,
    val category: String? = null
)

@Serializable
data class CreateBookingRequestDto(
    val propertyId: String,
    val checkInDate: String,
    val checkOutDate: String,
    val guests: Int
)

@Serializable
data class BookingDto(
    val id: String,
    val propertyId: String,
    val propertyName: String,
    val propertyImageUrl: String = "",
    val city: String = "",
    val country: String = "",
    val checkInDate: String,
    val checkOutDate: String,
    val guests: Int,
    val totalPrice: Double,
    val status: String,
    val createdAt: String = ""
)

@Serializable
data class CreateBookingResponseDto(
    val booking: BookingDto,
    val message: String
)

fun StayCategoryDto.toDomain() = StayCategory(
    id = id,
    slug = slug,
    title = title,
    count = count
)

fun StayLocationDto.toDomain() = StayLocation(
    id = id,
    city = city,
    country = country
)

fun StaySummaryDto.toDomain() = StaySummary(
    id = id,
    name = name,
    type = type,
    category = category,
    city = city,
    country = country,
    address = address,
    phone = phone,
    pricePerNight = pricePerNight,
    rating = rating,
    bedrooms = bedrooms,
    bathrooms = bathrooms,
    maxGuests = maxGuests,
    imageUrl = imageUrl,
    galleryUrls = galleryUrls,
    features = features,
    isFavorite = isFavorite,
    isTrending = isTrending
)

fun StayDetailDto.toDomain() = StayDetail(
    id = id,
    name = name,
    type = type,
    category = category,
    description = description,
    city = city,
    country = country,
    address = address,
    phone = phone,
    pricePerNight = pricePerNight,
    rating = rating,
    bedrooms = bedrooms,
    bathrooms = bathrooms,
    maxGuests = maxGuests,
    imageUrl = imageUrl,
    galleryUrls = galleryUrls,
    amenities = amenities.map { StayAmenity(id = it.id, name = it.name, iconName = it.iconName) },
    isFavorite = isFavorite
)

fun RecentSearchDto.toDomain() = RecentSearchItem(
    id = id,
    propertyId = propertyId,
    title = title,
    subtitle = subtitle,
    location = location,
    category = category
)

fun CreateBookingResponseDto.toDomain() = BookingConfirmation(
    id = booking.id,
    propertyId = booking.propertyId,
    propertyName = booking.propertyName,
    checkInDate = booking.checkInDate,
    checkOutDate = booking.checkOutDate,
    guests = booking.guests,
    totalPrice = booking.totalPrice,
    status = booking.status,
    message = message
)
