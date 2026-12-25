package com.traveo.app.feature.trips.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveo.app.R
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.theme.TraveoTheme
import java.util.Calendar
import java.util.Locale

private data class CalendarDay(
    val year: Int,
    val month: Int, // 0-based Calendar.MONTH
    val day: Int,
    val inMonth: Boolean
) : Comparable<CalendarDay> {
    override fun compareTo(other: CalendarDay): Int =
        compareValuesBy(this, other, { it.year }, { it.month }, { it.day })
}

private val WeekDays = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")

private val MonthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

private val ShortMonthNames = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

private fun buildMonthGrid(year: Int, month: Int): List<CalendarDay> {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    // Convert Sunday=1..Saturday=7 to Monday=0..Sunday=6
    val firstDayOffset = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val prevCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
    val prevYear = prevCal.get(Calendar.YEAR)
    val prevMonth = prevCal.get(Calendar.MONTH)
    val prevDays = prevCal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val nextCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
    val nextYear = nextCal.get(Calendar.YEAR)
    val nextMonth = nextCal.get(Calendar.MONTH)

    return buildList {
        for (i in firstDayOffset downTo 1) {
            add(CalendarDay(prevYear, prevMonth, prevDays - i + 1, inMonth = false))
        }
        for (d in 1..daysInMonth) {
            add(CalendarDay(year, month, d, inMonth = true))
        }
        var nextDay = 1
        while (size % 7 != 0) {
            add(CalendarDay(nextYear, nextMonth, nextDay++, inMonth = false))
        }
    }
}

private fun daysBetweenInclusive(start: CalendarDay, end: CalendarDay): Int {
    val c1 = Calendar.getInstance().apply { set(start.year, start.month, start.day, 0, 0, 0); set(Calendar.MILLISECOND, 0) }
    val c2 = Calendar.getInstance().apply { set(end.year, end.month, end.day, 0, 0, 0); set(Calendar.MILLISECOND, 0) }
    val diffDays = ((c2.timeInMillis - c1.timeInMillis) / (24L * 60L * 60L * 1000L)).toInt()
    return (diffDays + 1).coerceAtLeast(1)
}

private fun formatIsoDate(d: CalendarDay): String =
    String.format(Locale.US, "%04d-%02d-%02d", d.year, d.month + 1, d.day)

private fun formatShortDate(d: CalendarDay): String = "${d.day} ${ShortMonthNames[d.month]}"

private data class DatePreset(
    val title: String,
    val subtitle: String,
    val start: CalendarDay,
    val end: CalendarDay
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTripDatesScreen(
    isLoading: Boolean? = null,
    onRefresh: (() -> Unit)? = null,
    onBackClick: () -> Unit = {},
    onContinueClick: (name: String, startDate: String, endDate: String) -> Unit = { _, _, _ -> }
) {
    var tripName by remember { mutableStateOf("Poland Road Trip") }
    var displayYear by remember { mutableIntStateOf(2026) }
    var displayMonth by remember { mutableIntStateOf(Calendar.SEPTEMBER) }
    var rangeStart by remember { mutableStateOf<CalendarDay?>(CalendarDay(2026, Calendar.SEPTEMBER, 12, true)) }
    var rangeEnd by remember { mutableStateOf<CalendarDay?>(CalendarDay(2026, Calendar.SEPTEMBER, 19, true)) }
    var showChangeSheet by remember { mutableStateOf(false) }

    val calendarDays = remember(displayYear, displayMonth) {
        buildMonthGrid(displayYear, displayMonth)
    }

    fun shiftMonth(delta: Int) {
        val cal = Calendar.getInstance().apply {
            set(displayYear, displayMonth, 1)
            add(Calendar.MONTH, delta)
        }
        displayYear = cal.get(Calendar.YEAR)
        displayMonth = cal.get(Calendar.MONTH)
    }

    fun onDayClick(day: CalendarDay) {
        if (!day.inMonth) {
            // Jump to that adjacent month and select the day cleanly
            displayYear = day.year
            displayMonth = day.month
        }
        val tapped = day.copy(inMonth = true)
        val currentStart = rangeStart
        val currentEnd = rangeEnd
        if (currentStart == null || currentEnd != null) {
            rangeStart = tapped
            rangeEnd = null
        } else if (tapped < currentStart) {
            rangeStart = tapped
            rangeEnd = currentStart
        } else {
            rangeEnd = tapped
        }
    }

    val summaryTitle = when {
        rangeStart != null && rangeEnd != null ->
            "${formatShortDate(rangeStart!!)} — ${formatShortDate(rangeEnd!!)} ${rangeEnd!!.year}"
        rangeStart != null ->
            "${formatShortDate(rangeStart!!)} ${rangeStart!!.year} — Pick end date"
        else -> "Select your travel dates"
    }

    val summarySubtitle = when {
        rangeStart != null && rangeEnd != null -> {
            val days = daysBetweenInclusive(rangeStart!!, rangeEnd!!)
            val nights = (days - 1).coerceAtLeast(0)
            "$days ${if (days == 1) "day" else "days"} · $nights ${if (nights == 1) "night" else "nights"}"
        }
        rangeStart != null -> "Tap another date to finish range"
        else -> "Tap start & end dates on calendar"
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            TraveoRefreshBox(
                isLoading = isLoading,
                onRefresh = onRefresh,
                simulateInitialLoad = false,
                indicatorModifier = Modifier,
                modifier = Modifier.weight(1f)
            ) { _ ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                // Header
                Box(modifier = Modifier.fillMaxWidth()) {
                    CircleIconButton(
                        iconRes = R.drawable.ic_arrow_back,
                        contentDescription = "Back",
                        onClick = onBackClick,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )

                    Text(
                        text = "New trip",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W400
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Heading
                Text(
                    text = "When are you\ngoing?",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 36.sp,
                        lineHeight = 42.sp,
                        fontWeight = FontWeight.W400
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Trip name field
                BasicTextField(
                    value = tripName,
                    onValueChange = { tripName = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onBackground
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    decorationBox = { innerTextField ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_edit),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(20.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (tripName.isEmpty()) {
                                    Text(
                                        text = "Trip name",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                innerTextField()
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Calendar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MonthArrow(
                            rotated = true,
                            contentDescription = "Previous month",
                            onClick = { shiftMonth(-1) }
                        )

                        Text(
                            text = String.format(Locale.US, "%s %d", MonthNames[displayMonth], displayYear),
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.W500),
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        MonthArrow(
                            rotated = false,
                            contentDescription = "Next month",
                            onClick = { shiftMonth(1) }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        WeekDays.forEach { day ->
                            Text(
                                text = day,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.outline,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        calendarDays.chunked(7).forEach { week ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                week.forEachIndexed { column, day ->
                                    DayCell(
                                        day = day,
                                        column = column,
                                        rangeStart = rangeStart,
                                        rangeEnd = rangeEnd,
                                        onClick = { onDayClick(day) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Selected range summary
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_calendar),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = summaryTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = summarySubtitle,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
                            .clickable { showChangeSheet = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Change",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
            }

            TripStepFooter(
                activeIndex = 0,
                onContinueClick = {
                    val start = rangeStart ?: CalendarDay(2026, Calendar.SEPTEMBER, 12, true)
                    val end = rangeEnd ?: start
                    onContinueClick(tripName, formatIsoDate(start), formatIsoDate(end))
                }
            )
        }
    }

    if (showChangeSheet) {
        val presets = remember {
            listOf(
                DatePreset(
                    title = "Weekend getaway",
                    subtitle = "12 Sep — 14 Sep 2026 · 3 days",
                    start = CalendarDay(2026, Calendar.SEPTEMBER, 12, true),
                    end = CalendarDay(2026, Calendar.SEPTEMBER, 14, true)
                ),
                DatePreset(
                    title = "One week",
                    subtitle = "12 Sep — 19 Sep 2026 · 8 days",
                    start = CalendarDay(2026, Calendar.SEPTEMBER, 12, true),
                    end = CalendarDay(2026, Calendar.SEPTEMBER, 19, true)
                ),
                DatePreset(
                    title = "Two weeks",
                    subtitle = "10 Sep — 23 Sep 2026 · 14 days",
                    start = CalendarDay(2026, Calendar.SEPTEMBER, 10, true),
                    end = CalendarDay(2026, Calendar.SEPTEMBER, 23, true)
                ),
                DatePreset(
                    title = "October autumn trip",
                    subtitle = "2 Oct — 9 Oct 2026 · 8 days",
                    start = CalendarDay(2026, Calendar.OCTOBER, 2, true),
                    end = CalendarDay(2026, Calendar.OCTOBER, 9, true)
                )
            )
        }

        ModalBottomSheet(
            onDismissRequest = { showChangeSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Quick date range",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                presets.forEach { preset ->
                    val isCurrent = rangeStart == preset.start && rangeEnd == preset.end
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .then(
                                if (isCurrent) Modifier.border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary,
                                    RoundedCornerShape(20.dp)
                                ) else Modifier
                            )
                            .clickable {
                                rangeStart = preset.start
                                rangeEnd = preset.end
                                displayYear = preset.start.year
                                displayMonth = preset.start.month
                                showChangeSheet = false
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = preset.subtitle,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
                        .clickable {
                            rangeStart = null
                            rangeEnd = null
                            showChangeSheet = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Clear dates",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: CalendarDay,
    column: Int,
    rangeStart: CalendarDay?,
    rangeEnd: CalendarDay?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val isSingleStart = rangeStart != null && rangeEnd == null && day == rangeStart
    val inRange = day.inMonth && rangeStart != null && rangeEnd != null && day in rangeStart..rangeEnd
    val isEdge = isSingleStart || (inRange && (day == rangeStart || day == rangeEnd))

    // The band is rounded at the range ends and at the row ends (Mo / Su)
    val roundStart = isSingleStart || (inRange && (day == rangeStart || column == 0))
    val roundEnd = isSingleStart || (inRange && (day == rangeEnd || column == 6))
    val shape = RoundedCornerShape(
        topStart = if (roundStart) 20.dp else 0.dp,
        bottomStart = if (roundStart) 20.dp else 0.dp,
        topEnd = if (roundEnd) 20.dp else 0.dp,
        bottomEnd = if (roundEnd) 20.dp else 0.dp
    )

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(shape)
            .background(
                when {
                    isEdge -> primary
                    inRange -> primary.copy(alpha = 0.1f)
                    else -> Color.Transparent
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.day.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = when {
                isEdge -> Color.White
                inRange -> primary
                day.inMonth -> MaterialTheme.colorScheme.onBackground
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            }
        )
    }
}

@Composable
private fun MonthArrow(
    rotated: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_right),
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .size(20.dp)
                .rotate(if (rotated) 180f else 0f)
        )
    }
}

@Composable
private fun TripStepFooter(
    activeIndex: Int,
    onContinueClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(3) { index ->
                val active = index == activeIndex
                Box(
                    modifier = Modifier
                        .size(width = if (active) 24.dp else 6.dp, height = 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
                        )
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClick = onContinueClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Continue",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
        }
    }
}

@Composable
private fun CircleIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CreateTripDatesScreenPreview() {
    TraveoTheme {
        CreateTripDatesScreen()
    }
}