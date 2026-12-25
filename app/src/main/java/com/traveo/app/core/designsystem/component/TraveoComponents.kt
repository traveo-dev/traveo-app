package com.traveo.app.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveo.app.R
import com.traveo.app.core.designsystem.shimmer.shimmer
import kotlinx.coroutines.delay

data class CategoryItem(
    val title: String,
    @DrawableRes val iconRes: Int
)

val categoryList = listOf(
    CategoryItem("Stays", R.drawable.ic_tab_stays),
    CategoryItem("Flights", R.drawable.ic_tab_flights),
    CategoryItem("Rentals", R.drawable.ic_tab_rentals),
    CategoryItem("Tours", R.drawable.ic_tab_tours)
)

@Composable
fun CategoryChips(
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    categories: List<CategoryItem> = categoryList,
    isLoading: Boolean = false
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        items(categories.size) { index ->
            val category = categories[index]
            val isSelected = selectedIndex == index && !isLoading
            val contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.outline

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(36.dp))
                    .then(
                        if (isLoading) Modifier.shimmer(visible = true, shape = RoundedCornerShape(36.dp))
                        else Modifier
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null // No ripple effect
                            ) { onSelected(index) }
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        painter = painterResource(id = category.iconRes),
                        contentDescription = category.title,
                        modifier = Modifier.size(18.dp),
                        tint = contentColor
                    )
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.W400
                        ),
                        color = contentColor
                    )
                }
            }
        }
    }
}

val DefaultSearchPlaceholders = listOf(
    "Where are you going?",
    "Beachfront villas in Uluwatu",
    "Jungle retreats in Ubud",
    "Private pool stays in Seminyak",
    "Boutique resorts in Canggu"
)

/**
 * Same capsule as the Home screen.
 *  - Pass [onClick] for a tappable, non-editable bar (Home).
 *  - Leave [onClick] null and use [query]/[onQueryChange] for an editable bar (Search).
 *  - Pass multiple [placeholders] (e.g. [DefaultSearchPlaceholders]) for a flip-up ticker animation.
 */
@Composable
fun TraveoSearchBar(
    modifier: Modifier = Modifier,
    location: String = "Bali",
    placeholder: String = "Where are you going?",
    placeholders: List<String> = emptyList(),
    query: String = "",
    onQueryChange: (String) -> Unit = {},
    onLocationClick: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val activePlaceholders = remember(placeholder, placeholders) {
        placeholders.ifEmpty { listOf(placeholder) }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(36.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                ) else Modifier
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .then(
                    if (onLocationClick != null) Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onLocationClick
                    ) else Modifier
                )
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_location),
                contentDescription = "Location",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = location,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(Color(0x0F000000))
        )

        if (onClick != null) {
            FlipUpPlaceholderText(
                placeholders = activePlaceholders,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 18.dp, end = 8.dp)
            )
        } else {
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 18.dp, end = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            FlipUpPlaceholderText(
                                placeholders = activePlaceholders,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        Icon(
            painter = painterResource(id = R.drawable.ic_search),
            contentDescription = "Search",
            tint = Color(0xFF9EA5B3),
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))
    }
}

@Composable
private fun FlipUpPlaceholderText(
    placeholders: List<String>,
    style: TextStyle,
    modifier: Modifier = Modifier,
    intervalMillis: Long = 2600L
) {
    val isInspection = LocalInspectionMode.current
    var currentIndex by remember(placeholders) { mutableIntStateOf(0) }

    LaunchedEffect(placeholders, isInspection) {
        if (placeholders.size > 1 && !isInspection) {
            while (true) {
                delay(intervalMillis)
                currentIndex = (currentIndex + 1) % placeholders.size
            }
        }
    }

    Box(
        modifier = modifier.clipToBounds(),
        contentAlignment = Alignment.CenterStart
    ) {
        AnimatedContent(
            targetState = currentIndex,
            transitionSpec = {
                val enter = slideInVertically(
                    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                ) { fullHeight -> fullHeight } + fadeIn(
                    animationSpec = tween(durationMillis = 320, delayMillis = 60)
                )
                val exit = slideOutVertically(
                    animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
                ) { fullHeight -> -fullHeight } + fadeOut(
                    animationSpec = tween(durationMillis = 220)
                )
                (enter togetherWith exit).using(SizeTransform(clip = true))
            },
            label = "search_placeholder_flip"
        ) { index ->
            Text(
                text = placeholders[index.coerceIn(0, placeholders.lastIndex)],
                style = style,
                color = MaterialTheme.colorScheme.outline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
