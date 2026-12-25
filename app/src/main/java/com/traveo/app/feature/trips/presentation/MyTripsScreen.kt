package com.traveo.app.feature.trips.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.traveo.app.R
import com.traveo.app.core.designsystem.shimmer.ShimmerDefaults
import com.traveo.app.core.designsystem.shimmer.ShimmerTone
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.shimmer.shimmer
import com.traveo.app.core.designsystem.theme.TraveoTheme
import com.traveo.app.feature.trips.domain.model.LiveTransit
import com.traveo.app.feature.trips.domain.model.TripSummary
import java.text.SimpleDateFormat
import java.util.Locale

private val FilterTabs = TripFilterTabs

private fun formatTripDateBadge(startIso: String, endIso: String): String {
    val iso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dayFmt = SimpleDateFormat("d", Locale.US)
    val dayMonthFmt = SimpleDateFormat("d MMM", Locale.US)
    return runCatching {
        val s = iso.parse(startIso) ?: return "$startIso–$endIso"
        val e = iso.parse(endIso) ?: return "$startIso–$endIso"
        val sMonth = SimpleDateFormat("MMMyyyy", Locale.US).format(s)
        val eMonth = SimpleDateFormat("MMMyyyy", Locale.US).format(e)
        if (sMonth == eMonth) {
            "${dayFmt.format(s)}–${dayMonthFmt.format(e)}"
        } else {
            "${dayMonthFmt.format(s)} – ${dayMonthFmt.format(e)}"
        }
    }.getOrDefault("$startIso–$endIso")
}

@Composable
fun MyTripsScreen(
    trips: List<TripSummary> = emptyList(),
    selectedFilterIndex: Int = 0,
    isLoading: Boolean? = null,
    errorMessage: String? = null,
    onFilterSelected: (Int) -> Unit = {},
    onRefresh: (() -> Unit)? = null,
    onSearchClick: () -> Unit = {},
    onTripClick: (String) -> Unit = {},
    onAddTripClick: () -> Unit = {}
) {
    val activeTransitTrip = remember(trips) { trips.firstOrNull { it.liveTransit != null } }

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surfaceVariant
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
                        .padding(bottom = 100.dp)
                ) {
                    // Top Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My Trips",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 32.sp,
                                fontWeight = FontWeight.W400
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
                                .clickable(onClick = onSearchClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_search),
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Filter Chips
                    LazyRow(
                        modifier = Modifier.padding(top = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        itemsIndexed(FilterTabs) { index, title ->
                            FilterChip(
                                title = title,
                                isSelected = selectedFilterIndex == index,
                                isLoading = false,
                                onClick = { onFilterSelected(index) }
                            )
                        }
                    }

                    if (refreshing && trips.isEmpty()) {
                        ActiveTripCard(
                            transit = LiveTransit(
                                mode = "train",
                                route = "Poznań → Kraków",
                                subtitle = "On the way now · IC 3812",
                                arrivalTime = "18:40",
                                progress = 0.6f,
                                leftLabel = "Platform",
                                leftValue = "4 · Car 7",
                                rightLabel = "Next stop",
                                rightValue = "Katowice"
                            ),
                            isLoading = true,
                            onClick = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 20.dp, start = 16.dp, end = 16.dp)
                        )

                        Column(
                            modifier = Modifier.padding(top = 20.dp, start = 16.dp, end = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeat(2) {
                                TripCardItem(
                                    imageRes = R.drawable.resort_the_mulia,
                                    imageUrl = null,
                                    title = "Loading trip",
                                    location = "Loading location",
                                    dateBadge = "12–19 Sep",
                                    peopleBadge = "2 people",
                                    isLoading = true,
                                    onClick = {}
                                )
                            }
                        }
                    } else if (!errorMessage.isNullOrBlank() && trips.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 20.dp, start = 16.dp, end = 16.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.surface)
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
                    } else if (trips.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 20.dp, start = 16.dp, end = 16.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "No ${FilterTabs.getOrElse(selectedFilterIndex) { "trips" }.lowercase()} trips yet",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tap + to plan your next trip",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    } else {
                        // Active transit card if any trip has live transit
                        if (activeTransitTrip?.liveTransit != null) {
                            ActiveTripCard(
                                transit = activeTransitTrip.liveTransit,
                                isLoading = refreshing,
                                onClick = { onTripClick(activeTransitTrip.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 20.dp, start = 16.dp, end = 16.dp)
                            )
                        }

                        // Trip list
                        Column(
                            modifier = Modifier.padding(top = 20.dp, start = 16.dp, end = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            trips.forEachIndexed { index, trip ->
                                val fallbackRes = if (index % 2 == 0) R.drawable.resort_the_mulia else R.drawable.resort_kayumanis
                                TripCardItem(
                                    imageRes = fallbackRes,
                                    imageUrl = trip.coverImageUrl,
                                    title = trip.name,
                                    location = trip.primaryLocation,
                                    dateBadge = formatTripDateBadge(trip.startDate, trip.endDate),
                                    peopleBadge = "${trip.memberCount} ${if (trip.memberCount == 1) "person" else "people"}",
                                    isLoading = refreshing,
                                    onClick = { onTripClick(trip.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 150.dp, end = 16.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClick = onAddTripClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_add),
                contentDescription = "Add",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun FilterChip(
    title: String,
    isSelected: Boolean,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    val active = isSelected && !isLoading
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(36.dp))
            .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            .shimmer(visible = isLoading, shape = RoundedCornerShape(36.dp))
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = if (active) Color.White else MaterialTheme.colorScheme.outline,
            maxLines = 1
        )
    }
}

@Composable
private fun ActiveTripCard(
    transit: LiveTransit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.onBackground)
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Route + arrival
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f))
                        .shimmer(visible = isLoading, shape = CircleShape, tone = ShimmerTone.OnDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_train),
                        contentDescription = "Transit",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = transit.route,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.shimmer(
                            visible = isLoading,
                            shape = ShimmerDefaults.TextShape,
                            tone = ShimmerTone.OnDark
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = transit.subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = Color(0xFFA1A2A6),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.shimmer(
                            visible = isLoading,
                            shape = ShimmerDefaults.TextShape,
                            tone = ShimmerTone.OnDark
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = transit.arrivalTime,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 24.sp,
                        lineHeight = 1.24.em,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White,
                    modifier = Modifier.shimmer(
                        visible = isLoading,
                        shape = ShimmerDefaults.TextShape,
                        tone = ShimmerTone.OnDark
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Arrival",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = Color(0xFFA1A2A6),
                    modifier = Modifier.shimmer(
                        visible = isLoading,
                        shape = ShimmerDefaults.TextShape,
                        tone = ShimmerTone.OnDark
                    )
                )
            }
        }

        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.08f))
                .shimmer(visible = isLoading, shape = RoundedCornerShape(50), tone = ShimmerTone.OnDark)
        ) {
            if (!isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(transit.progress.coerceIn(0.1f, 1f))
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }

        // Info tiles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoTile(
                label = transit.leftLabel,
                value = transit.leftValue,
                isLoading = isLoading,
                modifier = Modifier.weight(1f)
            )
            InfoTile(
                label = transit.rightLabel,
                value = transit.rightValue,
                isLoading = isLoading,
                modifier = Modifier.weight(1f)
            )
        }

        // "Open Live map ↗"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary)
                .shimmer(visible = isLoading, shape = RoundedCornerShape(50), tone = ShimmerTone.OnDark)
                .clickable(enabled = !isLoading, onClick = onClick),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Open Live map",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.W400),
                color = Color.White,
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_up_right),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun InfoTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF191919))
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = Color(0xA1A2A666).copy(alpha = 0.4f),
            modifier = Modifier.shimmer(
                visible = isLoading,
                shape = ShimmerDefaults.TextShape,
                tone = ShimmerTone.OnDark
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFFA1A2A6),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.shimmer(
                visible = isLoading,
                shape = ShimmerDefaults.TextShape,
                tone = ShimmerTone.OnDark
            )
        )
    }
}

@Composable
private fun TripCardItem(
    @DrawableRes imageRes: Int,
    imageUrl: String?,
    title: String,
    location: String,
    dateBadge: String,
    peopleBadge: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(18.dp))
                .shimmer(visible = isLoading, shape = RoundedCornerShape(18.dp))
        ) {
            if (!isLoading) {
                if (!imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = title,
                        placeholder = painterResource(id = imageRes),
                        error = painterResource(id = imageRes),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_location_outline),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = location,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.outline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TripBadge(text = dateBadge, isLoading = isLoading)
                TripBadge(text = peopleBadge, isLoading = isLoading)
            }
        }

        if (!isLoading) {
            Spacer(modifier = Modifier.width(12.dp))

            Icon(
                painter = painterResource(id = R.drawable.ic_chevron_right),
                contentDescription = "Details",
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TripBadge(
    text: String,
    isLoading: Boolean = false
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .shimmer(visible = isLoading, shape = RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.outline,
            maxLines = 1
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MyTripsScreenPreview() {
    TraveoTheme {
        MyTripsScreen()
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MyTripsScreenLoadingPreview() {
    TraveoTheme {
        MyTripsScreen(isLoading = true)
    }
}
