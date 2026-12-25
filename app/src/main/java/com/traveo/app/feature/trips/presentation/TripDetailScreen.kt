package com.traveo.app.feature.trips.presentation

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.traveo.app.feature.trips.domain.model.TripBudgetData
import com.traveo.app.feature.trips.domain.model.TripEventModel
import com.traveo.app.feature.trips.domain.model.TripSummary
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

private val HeroHeight = 300.dp
private val SheetOverlap = 40.dp
private val TopBarHeight = 74.dp // 50dp button + 12dp vertical padding top and bottom

private val TripTabs = listOf("Overview", "Timeline", "Map", "Budget")

private data class OverviewWidget(
    @DrawableRes val iconRes: Int,
    val title: String,
    val value: String
)

private val OverviewWidgets = listOf(
    OverviewWidget(R.drawable.ic_weather, "Weather in Kraków", "+21°C · Sunny"),
    OverviewWidget(R.drawable.ic_wallet, "Budget left", "$760 of $2 000"),
    OverviewWidget(R.drawable.ic_document, "Documents", "6 tickets & files"),
    OverviewWidget(R.drawable.ic_checklist, "Packing list", "12 of 18 done")
)

private fun formatHeroDateRange(startIso: String, endIso: String): String {
    val iso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dayFmt = SimpleDateFormat("d", Locale.US)
    val dayMonthFmt = SimpleDateFormat("d MMM", Locale.US)
    return runCatching {
        val s = iso.parse(startIso) ?: return "$startIso–$endIso"
        val e = iso.parse(endIso) ?: return "$startIso–$endIso"
        val sMonth = SimpleDateFormat("MMMyyyy", Locale.US).format(s)
        val eMonth = SimpleDateFormat("MMMyyyy", Locale.US).format(e)
        if (sMonth == eMonth) "${dayFmt.format(s)}–${dayMonthFmt.format(e)}"
        else "${dayMonthFmt.format(s)} – ${dayMonthFmt.format(e)}"
    }.getOrDefault("$startIso–$endIso")
}

@Composable
fun TripDetailScreen(
    trip: TripSummary? = null,
    events: List<TripEventModel> = emptyList(),
    budgetData: TripBudgetData? = null,
    isLoading: Boolean? = null,
    onRefresh: (() -> Unit)? = null,
    onBackClick: () -> Unit = {},
    onMembersClick: () -> Unit = {},
    onAddExpenseClick: () -> Unit = {},
    onAddEventClick: () -> Unit = {},
    onEventClick: (TripEventModel?) -> Unit = {}
) {
    val tripTitle = trip?.name ?: "Poland Road Trip"
    val tripLocation = trip?.primaryLocation?.ifBlank { null } ?: "Kraków, Poland"
    val tripDateText = if (trip != null) formatHeroDateRange(trip.startDate, trip.endDate) else "12–19 Sep"
    val cityCount = (trip?.destinations?.size ?: 3).coerceAtLeast(1)
    val citiesText = "$cityCount ${if (cityCount == 1) "city" else "cities"}"
    val memberCount = (trip?.memberCount ?: 4).coerceAtLeast(1)
    val primaryCity = trip?.destinations?.firstOrNull()?.city ?: "Kraków"
    val budgetTotal = trip?.totalBudget?.roundToInt() ?: 2000
    val dynamicWidgets = remember(primaryCity, budgetTotal) {
        listOf(
            OverviewWidget(R.drawable.ic_weather, "Weather in $primaryCity", "+21°C · Sunny"),
            OverviewWidget(R.drawable.ic_wallet, "Budget", "$$budgetTotal total"),
            OverviewWidget(R.drawable.ic_document, "Documents", "6 tickets & files"),
            OverviewWidget(R.drawable.ic_checklist, "Packing list", "12 of 18 done")
        )
    }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedDayIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedBudgetFilterIndex by rememberSaveable { mutableIntStateOf(0) }
    var showAddEventSheet by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val statusBarPx = WindowInsets.statusBars.getTop(density)
    val collapseRangePx = with(density) {
        (HeroHeight - SheetOverlap - TopBarHeight).toPx()
    } - statusBarPx

    // 0f = hero expanded, 1f = sheet collapsed to top bar
    val progress by remember {
        derivedStateOf { (scrollState.value / collapseRangePx).coerceIn(0f, 1f) }
    }

    val primary = MaterialTheme.colorScheme.primary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = surfaceVariant
    ) {
        TraveoRefreshBox(
            isLoading = isLoading,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) { refreshing ->
            Box(modifier = Modifier.fillMaxSize()) {
                // Parallax Hero (behind the sheet)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(HeroHeight)
                        .graphicsLayer { translationY = -scrollState.value * 0.5f }
                        .shimmer(visible = refreshing, shape = RectangleShape)
                ) {
                    if (!refreshing) {
                        val coverUrl = trip?.coverImageUrl
                        if (!coverUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = coverUrl,
                                contentDescription = tripTitle,
                                placeholder = painterResource(id = R.drawable.resort_the_mulia),
                                error = painterResource(id = R.drawable.resort_the_mulia),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.resort_the_mulia),
                                contentDescription = tripTitle,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.5f to Color.Transparent,
                                        1f to Color.Black.copy(alpha = 0.45f)
                                    )
                                )
                        )

                        // Location, title, chips
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .graphicsLayer {
                                    alpha = (1f - scrollState.value / (collapseRangePx * 0.6f))
                                        .coerceIn(0f, 1f)
                                }
                                .padding(start = 16.dp, end = 16.dp, bottom = SheetOverlap + 20.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_location_outline),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = tripLocation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = tripTitle,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.W500
                                ),
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                HeroPill(text = tripDateText)
                                Spacer(modifier = Modifier.width(6.dp))
                                HeroPill(text = citiesText)
                                Spacer(modifier = Modifier.width(6.dp))

                                Row(
                                    modifier = Modifier.clickable(onClick = onMembersClick),
                                    horizontalArrangement = Arrangement.spacedBy((-8).dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MemberAvatar(avatarRes = R.drawable.img_profile_logo)
                                    if (memberCount > 1) {
                                        MemberAvatar(avatarRes = R.drawable.img_profile_logo)
                                    }
                                    if (memberCount > 2) {
                                        MemberAvatar(avatarRes = R.drawable.img_profile_logo)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.onBackground)
                                            .border(2.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (memberCount > 3) "+${memberCount - 3}" else "$memberCount",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Scrollable Sheet with persistent tab chips + switched tab content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    Spacer(modifier = Modifier.height(HeroHeight - SheetOverlap))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                        color = surfaceVariant
                    ) {
                        Column(
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 20.dp,
                                    bottom = if (selectedTab == 1 || selectedTab == 3) 108.dp else 24.dp
                                ),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Tabs
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TripTabs.forEachIndexed { index, title ->
                                    val isSelected = selectedTab == index

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (isSelected) primary else MaterialTheme.colorScheme.surface)
                                            .clickable { selectedTab = index }
                                            .padding(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.outline,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            Crossfade(
                                targetState = selectedTab,
                                animationSpec = tween(durationMillis = 200),
                                label = "trip_tab_crossfade"
                            ) { tab ->
                                when (tab) {
                                    0 -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        val nextEvent = events.firstOrNull {
                                            it.type == "flight" || it.type == "transport"
                                        } ?: events.firstOrNull()
                                        NextFlightCard(
                                            event = nextEvent,
                                            isLoading = refreshing,
                                            onClick = { onEventClick(nextEvent) }
                                        )

                                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            dynamicWidgets.chunked(2).forEach { rowItems ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    rowItems.forEach { widget ->
                                                        WidgetCard(
                                                            widget = widget,
                                                            isLoading = refreshing,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    1 -> TripTimelineTabContent(
                                        isLoading = refreshing,
                                        selectedDayIndex = selectedDayIndex,
                                        onDaySelected = { selectedDayIndex = it },
                                        tripEvents = events,
                                        onEventClick = onEventClick
                                    )
                                    2 -> TripMapTabContent(
                                        isLoading = refreshing,
                                        onBuildRouteClick = { onEventClick(events.firstOrNull()) }
                                    )
                                    3 -> TripBudgetTabContent(
                                        isLoading = refreshing,
                                        selectedFilterIndex = selectedBudgetFilterIndex,
                                        onFilterSelected = { selectedBudgetFilterIndex = it },
                                        budgetData = budgetData
                                    )
                                }
                            }
                        }
                    }
                }

                // Pinned collapsing top bar (back button + header title appear smoothly on scroll up)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(surfaceVariant.copy(alpha = progress))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    lerp(
                                        Color.White.copy(alpha = 0.25f),
                                        MaterialTheme.colorScheme.surface,
                                        progress
                                    )
                                )
                                .clickable(onClick = onBackClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_back),
                                contentDescription = "Back",
                                tint = lerp(Color.White, MaterialTheme.colorScheme.onBackground, progress),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    lerp(
                                        Color.White.copy(alpha = 0.25f),
                                        MaterialTheme.colorScheme.surface,
                                        progress
                                    )
                                )
                                .clickable { },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_more),
                                contentDescription = "More",
                                tint = lerp(Color.White, MaterialTheme.colorScheme.onBackground, progress),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Text(
                        text = tripTitle,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W400
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 62.dp)
                            .graphicsLayer { alpha = progress }
                    )
                }

                // Contextual bottom actions for Timeline (FAB) and Budget ("Add expense")
                if (selectedTab == 1) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(bottom = 24.dp, end = 16.dp)
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(primary)
                            .clickable { showAddEventSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_add),
                            contentDescription = "Add event",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else if (selectedTab == 3) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(50))
                            .background(primary)
                            .clickable(onClick = onAddExpenseClick),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_add),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Add expense",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                    }
                }

                if (showAddEventSheet) {
                    AddEventBottomSheet(
                        onDismiss = { showAddEventSheet = false },
                        onSelectTransport = {
                            showAddEventSheet = false
                            onAddEventClick()
                        },
                        onSelectStay = {
                            showAddEventSheet = false
                            onAddEventClick()
                        },
                        onSelectActivity = {
                            showAddEventSheet = false
                            onAddEventClick()
                        },
                        onSelectFood = {
                            showAddEventSheet = false
                            onAddEventClick()
                        },
                        onScanTicket = {
                            showAddEventSheet = false
                            onAddEventClick()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun NextFlightCard(
    event: TripEventModel? = null,
    onClick: () -> Unit,
    isLoading: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.onBackground)
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                    painter = painterResource(id = R.drawable.ic_plane),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event?.title ?: "Warsaw → Kraków",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier.shimmer(
                        visible = isLoading,
                        shape = ShimmerDefaults.TextShape,
                        tone = ShimmerTone.OnDark
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = event?.subtitle ?: "Next up · flight LO 3823",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.outline,
                    maxLines = 1,
                    modifier = Modifier.shimmer(
                        visible = isLoading,
                        shape = ShimmerDefaults.TextShape,
                        tone = ShimmerTone.OnDark
                    )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "3d 4h",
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
                    text = "To departure",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.shimmer(
                        visible = isLoading,
                        shape = ShimmerDefaults.TextShape,
                        tone = ShimmerTone.OnDark
                    )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlightTile(label = "Departure", value = "09:15 · T2", isLoading = isLoading, modifier = Modifier.weight(1f))
            FlightTile(label = "Gate", value = "A12", isLoading = isLoading, modifier = Modifier.weight(1f))
            FlightTile(label = "In the air", value = "1h 05m", isLoading = isLoading, modifier = Modifier.weight(1f))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .shimmer(visible = isLoading, shape = RoundedCornerShape(20.dp), tone = ShimmerTone.OnDark)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_train),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "Then: train to Zakopane · 2h 10m after landing",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )

            Icon(
                painter = painterResource(id = R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun FlightTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
            maxLines = 1,
            modifier = Modifier.shimmer(
                visible = isLoading,
                shape = ShimmerDefaults.TextShape,
                tone = ShimmerTone.OnDark
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.shimmer(
                visible = isLoading,
                shape = ShimmerDefaults.TextShape,
                tone = ShimmerTone.OnDark
            )
        )
    }
}

@Composable
private fun WidgetCard(
    widget: OverviewWidget,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(enabled = !isLoading) { }
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
                .shimmer(visible = isLoading, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = widget.iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = widget.title,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.outline,
            maxLines = 1,
            modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = widget.value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
        )
    }
}

@Composable
private fun HeroIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.25f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun HeroPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(36.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun MemberAvatar(@DrawableRes avatarRes: Int) {
    Image(
        painter = painterResource(id = avatarRes),
        contentDescription = null,
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .border(2.dp, Color.White, CircleShape),
        contentScale = ContentScale.Crop
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TripDetailScreenPreview() {
    TraveoTheme {
        TripDetailScreen()
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TripDetailScreenLoadingPreview() {
    TraveoTheme {
        TripDetailScreen(isLoading = true)
    }
}