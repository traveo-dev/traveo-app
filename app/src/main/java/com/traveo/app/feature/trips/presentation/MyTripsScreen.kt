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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.traveo.app.R
import com.traveo.app.core.designsystem.shimmer.ShimmerDefaults
import com.traveo.app.core.designsystem.shimmer.ShimmerTone
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.shimmer.shimmer
import com.traveo.app.core.designsystem.theme.TraveoTheme

private val FilterTabs = listOf("Active", "Upcoming", "Drafts", "Archive")

@Composable
fun MyTripsScreen(
    isLoading: Boolean? = null,
    onRefresh: (() -> Unit)? = null,
    onSearchClick: () -> Unit = {},
    onTripClick: () -> Unit = {},
    onAddTripClick: () -> Unit = {}
) {
    var selectedFilterIndex by remember { mutableIntStateOf(0) }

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
                                isLoading = refreshing,
                                onClick = { selectedFilterIndex = index }
                            )
                        }
                    }

                    // Active trip
                    ActiveTripCard(
                        isLoading = refreshing,
                        onClick = onTripClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp, start = 16.dp, end = 16.dp)
                    )

                    // Trip list
                    Column(
                        modifier = Modifier.padding(top = 20.dp, start = 16.dp, end = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TripCardItem(
                            imageRes = R.drawable.resort_the_mulia,
                            title = "Poland Road Trip",
                            location = "Kraków, Poland",
                            dateBadge = "12–19 Sep",
                            peopleBadge = "4 people",
                            isLoading = refreshing,
                            onClick = onTripClick
                        )

                        TripCardItem(
                            imageRes = R.drawable.resort_kayumanis,
                            title = "Bali Escape",
                            location = "Ubud, Indonesia",
                            dateBadge = "2–14 Oct",
                            peopleBadge = "2 people",
                            isLoading = refreshing,
                            onClick = onTripClick
                        )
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
                        contentDescription = "Train",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Poznań → Kraków",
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
                        text = "On the way now · IC 3812",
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
                    text = "18:40",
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
                        .fillMaxWidth(0.6f)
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
                label = "Platform",
                value = "4 · Car 7",
                isLoading = isLoading,
                modifier = Modifier.weight(1f)
            )
            InfoTile(
                label = "Next stop",
                value = "Katowice",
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
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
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