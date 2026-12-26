package com.traveo.app.feature.profile.presentation

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.theme.TraveoTheme
import com.traveo.app.feature.profile.domain.model.TravelPreferencesModel

private val SeatOptions = listOf("Window", "Aisle", "Any")
private val CabinOptions = listOf("Economy", "Premium Economy", "Business", "First")
private val MealOptions = listOf("Standard", "Vegetarian", "Vegan", "Halal", "Gluten-free")
private val AirlineOptions = listOf("Any", "Garuda Indonesia", "Singapore Airlines", "LOT Polish", "Qatar Airways")
private val RoomTypeOptions = listOf("Any", "Standard", "Suite", "Villa", "Ocean View")
private val RatingOptions = listOf("Any", "3.5+", "4.0+", "4.5+")

private data class PreferencePickerConfig(
    val title: String,
    val options: List<String>,
    val currentValue: String,
    val onSelect: (String) -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelPreferencesScreen(
    preferences: TravelPreferencesModel? = null,
    isLoading: Boolean? = null,
    onRefresh: (() -> Unit)? = null,
    onBackClick: () -> Unit = {},
    onUpdatePreferences: (
        cabinClass: String?,
        seatPreference: String?,
        mealPreference: String?,
        directFlightsOnly: Boolean?,
        preferredAirlines: String?,
        roomType: String?,
        minimumRating: String?,
        priceDropAlerts: Boolean?,
        gateUpdates: Boolean?
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onResetClick: () -> Unit = {}
) {
    val active = preferences ?: TravelPreferencesModel()
    var activePicker by remember { mutableStateOf<PreferencePickerConfig?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        TraveoRefreshBox(
            isLoading = isLoading,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding()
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
                        text = "Travel Preferences",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W400
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Flights
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionLabel(text = "Flights")

                    SettingsCard {
                        NavigationRow(
                            title = "Cabin class",
                            value = active.cabinClass,
                            onClick = {
                                activePicker = PreferencePickerConfig(
                                    title = "Cabin class",
                                    options = CabinOptions,
                                    currentValue = active.cabinClass,
                                    onSelect = { selected ->
                                        onUpdatePreferences(selected, null, null, null, null, null, null, null, null)
                                    }
                                )
                            }
                        )
                        RowDivider()

                        // Seat selector
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Seat",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SeatOptions.forEach { option ->
                                    val isSelected = active.seatPreference.equals(option, ignoreCase = true)

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f)
                                            )
                                            .clickable {
                                                onUpdatePreferences(null, option, null, null, null, null, null, null, null)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.W500,
                                                fontSize = 13.sp,
                                            ),
                                            color = if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }

                        RowDivider()
                        NavigationRow(
                            title = "Meal",
                            value = active.mealPreference,
                            onClick = {
                                activePicker = PreferencePickerConfig(
                                    title = "Meal preference",
                                    options = MealOptions,
                                    currentValue = active.mealPreference,
                                    onSelect = { selected ->
                                        onUpdatePreferences(null, null, selected, null, null, null, null, null, null)
                                    }
                                )
                            }
                        )
                        RowDivider()
                        ToggleRow(
                            title = "Direct flights only",
                            subtitle = "Hide results with stopovers",
                            checked = active.directFlightsOnly,
                            onCheckedChange = { checked ->
                                onUpdatePreferences(null, null, null, checked, null, null, null, null, null)
                            }
                        )
                        RowDivider()
                        NavigationRow(
                            title = "Preferred airlines",
                            value = active.preferredAirlines,
                            onClick = {
                                activePicker = PreferencePickerConfig(
                                    title = "Preferred airlines",
                                    options = AirlineOptions,
                                    currentValue = active.preferredAirlines,
                                    onSelect = { selected ->
                                        onUpdatePreferences(null, null, null, null, selected, null, null, null, null)
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Stays
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionLabel(text = "Stays")

                    SettingsCard {
                        NavigationRow(
                            title = "Room type",
                            value = active.roomType,
                            onClick = {
                                activePicker = PreferencePickerConfig(
                                    title = "Room type",
                                    options = RoomTypeOptions,
                                    currentValue = active.roomType,
                                    onSelect = { selected ->
                                        onUpdatePreferences(null, null, null, null, null, selected, null, null, null)
                                    }
                                )
                            }
                        )
                        RowDivider()
                        NavigationRow(
                            title = "Minimum rating",
                            value = active.minimumRating,
                            onClick = {
                                activePicker = PreferencePickerConfig(
                                    title = "Minimum rating",
                                    options = RatingOptions,
                                    currentValue = active.minimumRating,
                                    onSelect = { selected ->
                                        onUpdatePreferences(null, null, null, null, null, null, selected, null, null)
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Alerts
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionLabel(text = "Alerts")

                    SettingsCard {
                        ToggleRow(
                            title = "Price drop alerts",
                            checked = active.priceDropAlerts,
                            onCheckedChange = { checked ->
                                onUpdatePreferences(null, null, null, null, null, null, null, checked, null)
                            }
                        )
                        RowDivider()
                        ToggleRow(
                            title = "Gate & delay updates",
                            checked = active.gateUpdates,
                            onCheckedChange = { checked ->
                                onUpdatePreferences(null, null, null, null, null, null, null, null, checked)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                // Reset to defaults
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable(onClick = onResetClick),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Reset to defaults",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }

    activePicker?.let { picker ->
        ModalBottomSheet(
            onDismissRequest = { activePicker = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = picker.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))

                picker.options.forEach { option ->
                    val isSelected = picker.currentValue.equals(option, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                else Color.Transparent
                            )
                            .clickable {
                                picker.onSelect(option)
                                activePicker = null
                            }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                        )
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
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

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.outline
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        content()
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
}

@Composable
private fun NavigationRow(
    title: String,
    value: String? = null,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )

        if (value != null) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.outline,
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_right),
            contentDescription = "Open",
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Fixed 32dp height so Switch's 48dp touch target doesn't inflate the row
        Box(modifier = Modifier.height(32.dp), contentAlignment = Alignment.Center) {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                thumbContent = {}, // keeps the thumb at 24dp in the unchecked state too
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    checkedBorderColor = Color.Transparent,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f),
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TravelPreferencesScreenPreview() {
    TraveoTheme {
        TravelPreferencesScreen()
    }
}
