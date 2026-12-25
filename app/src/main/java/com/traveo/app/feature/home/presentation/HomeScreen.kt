package com.traveo.app.feature.home.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveo.app.R
import com.traveo.app.core.designsystem.component.CategoryChips
import com.traveo.app.core.designsystem.component.DefaultSearchPlaceholders
import com.traveo.app.core.designsystem.component.FeaturedResortCard
import com.traveo.app.core.designsystem.component.ProfileAvatar
import com.traveo.app.core.designsystem.component.ResortItem
import com.traveo.app.core.designsystem.component.SampleResorts
import com.traveo.app.core.designsystem.component.TraveoSearchBar
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.theme.TraveoTheme
import com.traveo.app.feature.home.domain.model.StayCategory
import com.traveo.app.feature.home.domain.model.StayLocation
import com.traveo.app.feature.home.domain.model.StaySummary

@Composable
fun HomeScreen(
    avatarUrl: String? = null,
    isAvatarLoading: Boolean = false,
    unreadNotificationCount: Int = 0,
    categories: List<StayCategory> = DefaultCategories,
    selectedCategoryIndex: Int = 0,
    locations: List<StayLocation> = emptyList(),
    selectedLocation: String = "Bali",
    stays: List<StaySummary> = emptyList(),
    isLoading: Boolean? = null,
    errorMessage: String? = null,
    onRefresh: (() -> Unit)? = null,
    onCategorySelected: (Int) -> Unit = {},
    onLocationSelected: (String) -> Unit = {},
    onFavoriteClick: (String) -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onResortClick: (String) -> Unit = {}
) {
    var showLocationSheet by remember { mutableStateOf(false) }

    val chipItems = remember(categories) {
        categories.map { it.toCategoryChipItem() }
    }
    val resortItems = remember(stays) {
        stays.map { it.toResortItem() }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        TraveoRefreshBox(
            isLoading = isLoading,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) { refreshing ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(bottom = 150.dp)
            ) {
                // Top Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileAvatar(
                        avatarUrl = avatarUrl,
                        isLoading = isAvatarLoading || refreshing,
                        contentDescription = "Profile Logo",
                        modifier = Modifier.size(50.dp)
                    )

                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "Traveo Logo",
                        modifier = Modifier.size(32.dp),
                        contentScale = ContentScale.Fit
                    )

                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable(onClick = onNotificationClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_notification),
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                        if (unreadNotificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 12.dp, end = 12.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }

                // Greeting & Title
                Column(
                    modifier = Modifier.padding(top = 30.dp, start = 16.dp, end = 16.dp)
                ) {
                    Text(
                        text = "Welcome in TraveO",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Ready To Find\nYour Perfect Next Trip?",
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Search Bar Capsule
                TraveoSearchBar(
                    modifier = Modifier.padding(top = 24.dp, start = 16.dp, end = 16.dp),
                    location = if (selectedLocation.equals("All", ignoreCase = true)) "All" else selectedLocation,
                    placeholders = DefaultSearchPlaceholders,
                    onLocationClick = { showLocationSheet = true },
                    onClick = onSearchClick
                )

                // "Explore nearby" Title & Category Chips
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "Explore ",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (selectedLocation.equals("All", ignoreCase = true)) "everywhere" else selectedLocation,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal),
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    CategoryChips(
                        selectedIndex = selectedCategoryIndex,
                        onSelected = onCategorySelected,
                        categories = chipItems,
                        isLoading = false
                    )
                }

                // Featured Resort Cards
                if (refreshing && resortItems.isEmpty()) {
                    repeat(2) {
                        FeaturedResortCard(
                            resort = ResortItem.Placeholder,
                            isLoading = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                } else if (!errorMessage.isNullOrBlank() && resortItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 24.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                            if (onRefresh != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Tap to retry",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clickable(onClick = onRefresh)
                                )
                            }
                        }
                    }
                } else if (resortItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 24.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No results in this category for $selectedLocation yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                } else {
                    resortItems.forEachIndexed { index, resort ->
                        FeaturedResortCard(
                            resort = resort,
                            isLoading = refreshing,
                            onFavoriteClick = { onFavoriteClick(resort.id) },
                            onClick = { onResortClick(resort.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                        )
                        if (index < resortItems.lastIndex) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }

    if (showLocationSheet) {
        LocationPickerSheet(
            locations = locations,
            selectedLocation = selectedLocation,
            onSelectLocation = onLocationSelected,
            onDismiss = { showLocationSheet = false }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    TraveoTheme {
        HomeScreen(
            stays = SampleResorts.mapIndexed { i, r ->
                StaySummary(
                    id = "preview_$i",
                    name = r.name,
                    type = "Resort",
                    category = "stays",
                    city = r.city,
                    country = r.country,
                    address = r.address,
                    phone = "+62361701888",
                    pricePerNight = 420.0,
                    rating = r.rating,
                    bedrooms = 2,
                    bathrooms = 2,
                    maxGuests = 4,
                    imageUrl = "",
                    galleryUrls = emptyList(),
                    features = r.features,
                    isFavorite = i == 0,
                    isTrending = true
                )
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenLoadingPreview() {
    TraveoTheme {
        HomeScreen(isLoading = true)
    }
}
