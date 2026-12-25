package com.traveo.app.feature.home.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.traveo.app.R
import com.traveo.app.core.designsystem.component.SectionHeader
import com.traveo.app.core.designsystem.shimmer.ShimmerLines
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.shimmer.shimmer
import com.traveo.app.core.designsystem.theme.TraveoTheme
import com.traveo.app.feature.home.domain.model.StayAmenity
import com.traveo.app.feature.home.domain.model.StayDetail
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private val HeroHeight = 400.dp
private val SheetOverlap = 40.dp
private val PriceColor = Color(0xFFE8FE78)

private val TopBarHeight = 74.dp // 50dp button + 12dp padding top and bottom

private data class IconLabel(
    @DrawableRes val iconRes: Int,
    val text: String
)

private val PreviewStayDetail = StayDetail(
    id = "prop_kayumanis",
    name = "Kayumanis Jimbaran Estate",
    type = "Villa",
    category = "stays",
    description = "This secluded eco-resort is tucked away in the very heart of Ubud’s lush tropical " +
        "rainforests, far from the roar of motorbikes on the main streets. There is no typical " +
        "city noise here—only the singing of tropical birds and the rustle of palm leaves. " +
        "Each villa has its own private pool, open-air living area and garden, so you can " +
        "unwind in total privacy while staying minutes away from Ubud’s cafés, rice terraces " +
        "and art markets.",
    city = "Bali",
    country = "Indonesia",
    address = "Banjar Baung, Ubud",
    phone = "+62361705777",
    pricePerNight = 340.0,
    rating = 4.5f,
    bedrooms = 3,
    bathrooms = 2,
    maxGuests = 4,
    imageUrl = "",
    galleryUrls = emptyList(),
    amenities = listOf(
        StayAmenity("1", "Free Wi-Fi", "wifi"),
        StayAmenity("2", "65\" HDTV", "tv"),
        StayAmenity("3", "Washing Machine", "washing_machine"),
        StayAmenity("4", "Private Jacuzzi", "bath")
    ),
    isFavorite = false
)

@DrawableRes
private fun mapAmenityIcon(iconName: String): Int = when (iconName.lowercase()) {
    "wifi" -> R.drawable.ic_wifi
    "tv" -> R.drawable.ic_tv
    "washing_machine" -> R.drawable.ic_washing_machine
    "bath" -> R.drawable.ic_bath
    "pool", "ocean" -> R.drawable.ic_bath
    else -> R.drawable.ic_star_round
}

@Composable
fun ResortDetailScreen(
    stay: StayDetail? = null,
    isLoading: Boolean? = null,
    isBooking: Boolean = false,
    errorMessage: String? = null,
    onRefresh: (() -> Unit)? = null,
    onBackClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onCallClick: (String) -> Unit = {},
    onBookConfirm: (checkInDate: String, checkOutDate: String, guests: Int) -> Unit = { _, _, _ -> }
) {
    val activeStay = stay ?: PreviewStayDetail
    val isRefreshing = isLoading == true || (stay == null && isLoading != false)

    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    var showAllGallery by remember { mutableStateOf(false) }
    var zoomViewerStartIndex by remember { mutableStateOf<Int?>(null) }
    var showBookingSheet by remember { mutableStateOf(false) }

    // Scroll distance until the sheet reaches the top bar
    val statusBarPx = WindowInsets.statusBars.getTop(density)
    val collapseRangePx = with(density) {
        (HeroHeight - SheetOverlap - TopBarHeight).toPx()
    } - statusBarPx

    // 0f = expanded, 1f = sheet is at the top
    val progress by remember {
        derivedStateOf { (scrollState.value / collapseRangePx).coerceIn(0f, 1f) }
    }

    val amenityBadges = remember(activeStay) {
        listOf(
            IconLabel(R.drawable.ic_star_half, String.format(Locale.US, "%.1f", activeStay.rating)),
            IconLabel(R.drawable.ic_bath, "${activeStay.bathrooms} Bath"),
            IconLabel(R.drawable.ic_bed, "${activeStay.bedrooms} Bedrooms"),
            IconLabel(R.drawable.ic_guests, "${activeStay.maxGuests} Guest")
        )
    }

    val facilities = remember(activeStay) {
        activeStay.amenities.map { IconLabel(mapAmenityIcon(it.iconName), it.name) }
    }

    val galleryUrls = remember(activeStay) {
        activeStay.galleryUrls.ifEmpty {
            listOfNotNull(activeStay.imageUrl.takeIf { it.isNotBlank() })
        }
    }

    val fallbackDrawables = remember {
        listOf(
            R.drawable.resort_kayumanis,
            R.drawable.resort_the_mulia,
            R.drawable.resort_alila
        )
    }

    TraveoRefreshBox(
        isLoading = isLoading,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) { refreshing ->
        val showShimmer = refreshing || (stay == null && errorMessage == null)
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Hero (behind everything, parallax)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(HeroHeight)
                    .graphicsLayer { translationY = -scrollState.value * 0.5f }
                    .shimmer(visible = showShimmer, shape = RectangleShape)
                    .clickable(enabled = !showShimmer && galleryUrls.isNotEmpty()) {
                        zoomViewerStartIndex = 0
                    }
            ) {
                if (!showShimmer) {
                    if (activeStay.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = activeStay.imageUrl,
                            contentDescription = activeStay.name,
                            placeholder = painterResource(id = R.drawable.resort_kayumanis),
                            error = painterResource(id = R.drawable.resort_kayumanis),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.resort_kayumanis),
                            contentDescription = activeStay.name,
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

                    // Location, title, price, amenities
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
                                text = activeStay.address,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_up_right),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = activeStay.name,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 24.sp,
                                    lineHeight = 28.sp,
                                    fontWeight = FontWeight.W400
                                ),
                                color = Color.White,
                                maxLines = 2,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp)
                            )

                            Row {
                                Text(
                                    text = "$${activeStay.pricePerNight.roundToInt()}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.W400
                                    ),
                                    color = PriceColor,
                                    modifier = Modifier.alignByBaseline()
                                )
                                Text(
                                    text = " / night",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PriceColor,
                                    modifier = Modifier.alignByBaseline()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            amenityBadges.forEach { AmenityBadge(it) }
                        }
                    }
                }
            }

            // White sheet
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                Spacer(modifier = Modifier.height(HeroHeight - SheetOverlap))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = Color.White
                ) {
                    Column(modifier = Modifier.padding(top = 16.dp, bottom = 140.dp)) {
                        if (!errorMessage.isNullOrBlank() && stay == null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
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
                        } else {
                            // Description
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                SectionHeader(title = "Description", isLoading = showShimmer)
                                Spacer(modifier = Modifier.height(24.dp))
                                if (showShimmer) {
                                    ShimmerLines(lines = 4)
                                } else {
                                    ExpandableText(text = activeStay.description)
                                }
                            }

                            if (facilities.isNotEmpty() || showShimmer) {
                                Spacer(modifier = Modifier.height(24.dp))

                                FacilitiesGrid(
                                    facilities = facilities,
                                    isLoading = showShimmer,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            SectionHeader(
                                title = "Gallery",
                                actionText = "See all",
                                isLoading = showShimmer,
                                onActionClick = { showAllGallery = true },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            val displayCount = if (galleryUrls.isNotEmpty()) galleryUrls.size else fallbackDrawables.size
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                items(displayCount) { index ->
                                    Box(
                                        modifier = Modifier
                                            .size(width = 164.dp, height = 170.dp)
                                            .clip(RoundedCornerShape(24.dp))
                                            .shimmer(visible = showShimmer, shape = RoundedCornerShape(24.dp))
                                            .clickable(enabled = !showShimmer) {
                                                zoomViewerStartIndex = index
                                            }
                                    ) {
                                        if (!showShimmer) {
                                            val url = galleryUrls.getOrNull(index)
                                            if (!url.isNullOrBlank()) {
                                                AsyncImage(
                                                    model = url,
                                                    contentDescription = "Gallery image ${index + 1}",
                                                    placeholder = painterResource(id = fallbackDrawables[index % fallbackDrawables.size]),
                                                    error = painterResource(id = fallbackDrawables[index % fallbackDrawables.size]),
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Image(
                                                    painter = painterResource(id = fallbackDrawables[index % fallbackDrawables.size]),
                                                    contentDescription = "Gallery image ${index + 1}",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Top bar (pinned)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = progress))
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
                                lerp(Color.White.copy(alpha = 0.25f), Color(0xFFF3F3F3), progress)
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
                            .background(lerp(Color.White, Color(0xFFF3F3F3), progress))
                            .clickable(enabled = !showShimmer, onClick = onFavoriteClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_heart),
                            contentDescription = "Favorite",
                            tint = if (activeStay.isFavorite) Color(0xFFFF3E3E) else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Text(
                    text = activeStay.name,
                    style = MaterialTheme.typography.bodyMedium,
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

            // Floating action bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0f), Color.White)
                        )
                    )
                    .navigationBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(36.dp),
                    color = Color(0xCCFFFFFF)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActionButton(
                            text = "Call the hotel",
                            iconRes = R.drawable.ic_phone_call,
                            containerColor = Color.White,
                            contentColor = MaterialTheme.colorScheme.outline,
                            onClick = { onCallClick(activeStay.phone.ifBlank { "+62361701888" }) },
                            modifier = Modifier.weight(1f)
                        )
                        ActionButton(
                            text = "Book Now",
                            iconRes = R.drawable.ic_bag_check,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                            onClick = { showBookingSheet = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    // See all gallery dialog
    if (showAllGallery) {
        AllGalleryDialog(
            title = activeStay.name,
            galleryUrls = galleryUrls,
            fallbackDrawables = fallbackDrawables,
            onImageClick = { index -> zoomViewerStartIndex = index },
            onDismiss = { showAllGallery = false }
        )
    }

    // Full-screen zoomable gallery viewer
    val startIndex = zoomViewerStartIndex
    if (startIndex != null) {
        ZoomableGalleryDialog(
            galleryUrls = galleryUrls,
            fallbackDrawables = fallbackDrawables,
            initialIndex = startIndex,
            onDismiss = { zoomViewerStartIndex = null }
        )
    }

    // Booking bottom sheet
    if (showBookingSheet) {
        BookingBottomSheet(
            stay = activeStay,
            isBooking = isBooking,
            onConfirm = { checkIn, checkOut, guests ->
                onBookConfirm(checkIn, checkOut, guests)
                showBookingSheet = false
            },
            onDismiss = { showBookingSheet = false }
        )
    }
}

@Composable
private fun AllGalleryDialog(
    title: String,
    galleryUrls: List<String>,
    fallbackDrawables: List<Int>,
    onImageClick: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val count = if (galleryUrls.isNotEmpty()) galleryUrls.size else fallbackDrawables.size
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF3F3F3))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Gallery",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$title · $count photos",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(List(count) { it }) { index, _ ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onImageClick(index) }
                        ) {
                            val url = galleryUrls.getOrNull(index)
                            if (!url.isNullOrBlank()) {
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Gallery photo ${index + 1}",
                                    placeholder = painterResource(id = fallbackDrawables[index % fallbackDrawables.size]),
                                    error = painterResource(id = fallbackDrawables[index % fallbackDrawables.size]),
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = fallbackDrawables[index % fallbackDrawables.size]),
                                    contentDescription = "Gallery photo ${index + 1}",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoomableGalleryDialog(
    galleryUrls: List<String>,
    fallbackDrawables: List<Int>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    val count = if (galleryUrls.isNotEmpty()) galleryUrls.size else fallbackDrawables.size
    val safeInitial = initialIndex.coerceIn(0, (count - 1).coerceAtLeast(0))
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { count })

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                var scale by remember(page) { mutableFloatStateOf(1f) }
                var offset by remember(page) { mutableStateOf(Offset.Zero) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(page) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > 1f) {
                                        scale = 1f
                                        offset = Offset.Zero
                                    } else {
                                        scale = 2.5f
                                    }
                                }
                            )
                        }
                        .pointerInput(page) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 4f)
                                scale = newScale
                                if (newScale > 1f) {
                                    val maxOffset = 600f * (newScale - 1f)
                                    offset = Offset(
                                        x = (offset.x + pan.x).coerceIn(-maxOffset, maxOffset),
                                        y = (offset.y + pan.y).coerceIn(-maxOffset, maxOffset)
                                    )
                                } else {
                                    offset = Offset.Zero
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val imageModifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }

                    val url = galleryUrls.getOrNull(page)
                    if (!url.isNullOrBlank()) {
                        AsyncImage(
                            model = url,
                            contentDescription = "Zoomable gallery image ${page + 1}",
                            placeholder = painterResource(id = fallbackDrawables[page % fallbackDrawables.size]),
                            error = painterResource(id = fallbackDrawables[page % fallbackDrawables.size]),
                            modifier = imageModifier,
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Image(
                            painter = painterResource(id = fallbackDrawables[page % fallbackDrawables.size]),
                            contentDescription = "Zoomable gallery image ${page + 1}",
                            modifier = imageModifier,
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            // Top overlay controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / $count",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.size(44.dp))
            }

            Text(
                text = "Pinch or double-tap to zoom",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookingBottomSheet(
    stay: StayDetail,
    isBooking: Boolean,
    onConfirm: (checkInDate: String, checkOutDate: String, guests: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var checkInOffsetDays by remember { mutableIntStateOf(1) }
    var nights by remember { mutableIntStateOf(3) }
    var guests by remember { mutableIntStateOf(2.coerceAtMost(stay.maxGuests)) }

    val displayFormatter = remember { SimpleDateFormat("MMM d, yyyy", Locale.US) }
    val isoFormatter = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }

    val checkInCalendar = remember(checkInOffsetDays) {
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, checkInOffsetDays) }
    }
    val checkOutCalendar = remember(checkInOffsetDays, nights) {
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, checkInOffsetDays + nights) }
    }
    val totalPrice = (stay.pricePerNight * nights).roundToInt()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Book ${stay.name}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${stay.city}, ${stay.country} · $${stay.pricePerNight.roundToInt()} / night",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Check-in stepper
            BookingStepperRow(
                label = "Check-in",
                valueText = displayFormatter.format(checkInCalendar.time),
                canDecrement = checkInOffsetDays > 1,
                canIncrement = checkInOffsetDays < 90,
                onDecrement = { checkInOffsetDays-- },
                onIncrement = { checkInOffsetDays++ }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Nights stepper
            BookingStepperRow(
                label = "Nights (until ${displayFormatter.format(checkOutCalendar.time)})",
                valueText = "$nights night${if (nights > 1) "s" else ""}",
                canDecrement = nights > 1,
                canIncrement = nights < 30,
                onDecrement = { nights-- },
                onIncrement = { nights++ }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Guests stepper
            BookingStepperRow(
                label = "Guests (max ${stay.maxGuests})",
                valueText = "$guests guest${if (guests > 1) "s" else ""}",
                canDecrement = guests > 1,
                canIncrement = guests < stay.maxGuests,
                onDecrement = { guests-- },
                onIncrement = { guests++ }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total ($nights night${if (nights > 1) "s" else ""})",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "$$totalPrice",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(36.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(enabled = !isBooking) {
                        onConfirm(
                            isoFormatter.format(checkInCalendar.time),
                            isoFormatter.format(checkOutCalendar.time),
                            guests
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (isBooking) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = "Confirm Booking · $$totalPrice",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun BookingStepperRow(
    label: String,
    valueText: String,
    canDecrement: Boolean,
    canIncrement: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF7F7F7))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.outline
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (canDecrement) Color.White else Color(0xFFEAEAEA))
                    .clickable(enabled = canDecrement, onClick = onDecrement),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "−",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (canDecrement) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outline
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (canIncrement) Color.White else Color(0xFFEAEAEA))
                    .clickable(enabled = canIncrement, onClick = onIncrement),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (canIncrement) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
private fun AmenityBadge(item: IconLabel) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.3f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = item.iconRes),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = item.text,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun FacilitiesGrid(
    facilities: List<IconLabel>,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFEFEFEF))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        facilities.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rowItems.forEach { FacilityPill(it, Modifier.weight(1f), isLoading = isLoading) }
                if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FacilityPill(
    item: IconLabel,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    Row(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .shimmer(visible = isLoading, shape = RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = item.iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = item.text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActionButton(
    text: String,
    @DrawableRes iconRes: Int,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(36.dp))
            .background(containerColor)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.W500),
            color = contentColor,
            maxLines = 1
        )
    }
}

/**
 * Collapsed: cuts the text at [collapsedMaxLines] and appends "… See more" inline.
 * Tap to expand.
 */
@Composable
private fun ExpandableText(
    text: String,
    modifier: Modifier = Modifier,
    collapsedMaxLines: Int = 4
) {
    var expanded by remember { mutableStateOf(false) }
    var clipped by remember(text) { mutableStateOf<String?>(null) }
    val seeMoreColor = MaterialTheme.colorScheme.onBackground

    Text(
        text = buildAnnotatedString {
            val cut = clipped
            if (!expanded && cut != null) {
                append(cut)
                append("… ")
                withStyle(SpanStyle(color = seeMoreColor)) { append("See more") }
            } else {
                append(text)
            }
        },
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 18.sp),
        color = MaterialTheme.colorScheme.outline,
        maxLines = if (expanded) Int.MAX_VALUE else collapsedMaxLines,
        onTextLayout = { result ->
            if (!expanded && clipped == null && result.hasVisualOverflow) {
                val end = result.getLineEnd(collapsedMaxLines - 1, visibleEnd = true)
                // leave room for "… See more" (10 chars) plus a small margin
                clipped = text.substring(0, (end - 12).coerceAtLeast(0)).trimEnd()
            }
        },
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            enabled = !expanded
        ) { expanded = true }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ResortDetailScreenPreview() {
    TraveoTheme {
        ResortDetailScreen(stay = PreviewStayDetail, isLoading = false)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ResortDetailScreenLoadingPreview() {
    TraveoTheme {
        ResortDetailScreen(isLoading = true)
    }
}
