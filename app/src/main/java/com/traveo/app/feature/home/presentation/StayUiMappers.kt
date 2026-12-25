package com.traveo.app.feature.home.presentation

import com.traveo.app.R
import com.traveo.app.core.designsystem.component.CategoryItem
import com.traveo.app.core.designsystem.component.ResortItem
import com.traveo.app.feature.home.domain.model.StayCategory
import com.traveo.app.feature.home.domain.model.StaySummary
import kotlin.math.roundToInt

fun StayCategory.toCategoryChipItem(): CategoryItem {
    val iconRes = when (slug.lowercase()) {
        "stays" -> R.drawable.ic_tab_stays
        "flights" -> R.drawable.ic_tab_flights
        "rentals" -> R.drawable.ic_tab_rentals
        "tours" -> R.drawable.ic_tab_tours
        else -> R.drawable.ic_tab_stays
    }
    return CategoryItem(title = title, iconRes = iconRes)
}

fun StaySummary.toResortItem(): ResortItem {
    val formattedPrice = "$${pricePerNight.roundToInt()}"
    return ResortItem(
        id = id,
        imageRes = R.drawable.resort_the_mulia,
        imageUrl = imageUrl,
        city = city,
        country = country,
        name = name,
        address = address,
        rating = rating,
        price = formattedPrice,
        features = features.take(4),
        isFavorite = isFavorite,
        galleryCount = galleryUrls.size.coerceAtLeast(1)
    )
}
