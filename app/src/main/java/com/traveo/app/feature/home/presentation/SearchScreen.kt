package com.traveo.app.feature.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveo.app.R
import com.traveo.app.core.designsystem.component.CategoryChips
import com.traveo.app.core.designsystem.component.CompactResortCard
import com.traveo.app.core.designsystem.component.ResortItem
import com.traveo.app.core.designsystem.component.SectionHeader
import com.traveo.app.core.designsystem.component.TraveoSearchBar
import com.traveo.app.core.designsystem.shimmer.ShimmerDefaults
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.shimmer.shimmer
import com.traveo.app.core.designsystem.theme.TraveoTheme
import com.traveo.app.feature.home.domain.model.RecentSearchItem
import com.traveo.app.feature.home.domain.model.StayCategory
import com.traveo.app.feature.home.domain.model.StayLocation
import com.traveo.app.feature.home.domain.model.StaySummary

@Composable
fun SearchScreen(
    query: String = "",
    categories: List<StayCategory> = DefaultCategories,
    selectedCategoryIndex: Int = 0,
    locations: List<StayLocation> = emptyList(),
    selectedLocation: String = "Bali",
    recentSearches: List<RecentSearchItem> = emptyList(),
    searchResults: List<StaySummary> = emptyList(),
    trendingStays: List<StaySummary> = emptyList(),
    isLoading: Boolean? = null,
    onRefresh: (() -> Unit)? = null,
    onQueryChange: (String) -> Unit = {},
    onCategorySelected: (Int) -> Unit = {},
    onLocationSelected: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    onRecentSearchClick: (RecentSearchItem) -> Unit = {},
    onBackClick: () -> Unit = {},
    onResortClick: (StaySummary) -> Unit = {}
) {
    var showLocationSheet by remember { mutableStateOf(false) }

    val chipItems = remember(categories) {
        categories.map { it.toCategoryChipItem() }
    }
    val resultItems = remember(searchResults) {
        searchResults.map { it to it.toResortItem() }
    }
    val trendingItems = remember(trendingStays) {
        trendingStays.map { it to it.toResortItem() }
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
                    .padding(bottom = 100.dp),
            ) {
                // Back Button + Search Bar Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable(onClick = onBackClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    TraveoSearchBar(
                        modifier = Modifier.weight(1f),
                        location = if (selectedLocation.equals("All", ignoreCase = true)) "All" else selectedLocation,
                        query = query,
                        onQueryChange = onQueryChange,
                        onLocationClick = { showLocationSheet = true }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Category Chips Row
                CategoryChips(
                    selectedIndex = selectedCategoryIndex,
                    onSelected = onCategorySelected,
                    categories = chipItems,
                    isLoading = false
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Recent Searches Section
                if (recentSearches.isNotEmpty()) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SectionHeader(
                            title = "Recent",
                            actionText = "Clear all",
                            isLoading = refreshing,
                            onActionClick = onClearRecentSearches
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        recentSearches.forEachIndexed { index, item ->
                            val isLast = index == recentSearches.lastIndex

                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !refreshing) { onRecentSearchClick(item) }
                                        .padding(bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .shimmer(visible = refreshing, shape = CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_home),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Normal,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.shimmer(
                                                visible = refreshing,
                                                shape = ShimmerDefaults.TextShape
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                            color = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.shimmer(
                                                visible = refreshing,
                                                shape = ShimmerDefaults.TextShape
                                            )
                                        )
                                    }

                                    if (!refreshing) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_arrow_up_right),
                                            contentDescription = "Open",
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                if (!isLast) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(Color(0x0F000000))
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Search Results
                if (!refreshing && resultItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (query.isNotBlank()) "No matches for \"$query\" in $selectedLocation"
                            else "No results found in $selectedLocation",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                } else {
                    ResortRow(
                        items = resultItems,
                        isLoading = refreshing,
                        onResortClick = onResortClick
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Trending Section
                val trendingTitle = if (selectedLocation.equals("All", ignoreCase = true)) {
                    "Trending worldwide"
                } else {
                    "Trending in $selectedLocation"
                }
                SectionHeader(
                    title = trendingTitle,
                    actionText = "See all",
                    isLoading = refreshing,
                    onActionClick = { onQueryChange("") },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                ResortRow(
                    items = trendingItems,
                    isLoading = refreshing,
                    onResortClick = onResortClick
                )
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

@Composable
private fun ResortRow(
    items: List<Pair<StaySummary, ResortItem>>,
    isLoading: Boolean,
    onResortClick: (StaySummary) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        if (isLoading && items.isEmpty()) {
            items(2) {
                CompactResortCard(
                    resort = ResortItem.Placeholder,
                    isLoading = true
                )
            }
        } else {
            items(items, key = { it.first.id }) { (summary, resort) ->
                CompactResortCard(
                    resort = resort,
                    isLoading = isLoading,
                    onClick = { onResortClick(summary) }
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SearchScreenPreview() {
    TraveoTheme {
        SearchScreen(
            recentSearches = listOf(
                RecentSearchItem("1", "prop_mulia", "The Mulia", "Resort · Bali, Indonesia · 4 guests", "Bali", "stays"),
                RecentSearchItem("2", "prop_kayumanis", "Kayumanis Jimbaran Estate", "Villa · Bali, Indonesia · 4 guests", "Bali", "stays")
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SearchScreenLoadingPreview() {
    TraveoTheme {
        SearchScreen(isLoading = true)
    }
}
