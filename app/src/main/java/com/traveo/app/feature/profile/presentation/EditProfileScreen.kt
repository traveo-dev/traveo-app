package com.traveo.app.feature.profile.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveo.app.R
import com.traveo.app.core.designsystem.component.ProfileAvatar
import com.traveo.app.core.designsystem.shimmer.ShimmerDefaults
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.shimmer.shimmerPlaceholder
import com.traveo.app.core.designsystem.theme.SuccessGreen
import com.traveo.app.core.designsystem.theme.TraveoTheme
import com.traveo.app.feature.profile.domain.model.UserProfile
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val GenderOptions = listOf("Male", "Female", "Non-binary", "Prefer not to say")

private data class AirportOption(
    val code: String,
    val name: String,
    val city: String,
    val country: String
) {
    val display: String get() = "$code — $name ($city)"
}

private val PopularAirports = listOf(
    AirportOption("CGK", "Soekarno-Hatta", "Jakarta", "Indonesia"),
    AirportOption("DPS", "Ngurah Rai", "Bali", "Indonesia"),
    AirportOption("SUB", "Juanda", "Surabaya", "Indonesia"),
    AirportOption("KNO", "Kualanamu", "Medan", "Indonesia"),
    AirportOption("YIA", "Yogyakarta Intl", "Yogyakarta", "Indonesia"),
    AirportOption("SIN", "Changi", "Singapore", "Singapore"),
    AirportOption("KUL", "Kuala Lumpur Intl", "Kuala Lumpur", "Malaysia"),
    AirportOption("BKK", "Suvarnabhumi", "Bangkok", "Thailand"),
    AirportOption("HKT", "Phuket Intl", "Phuket", "Thailand"),
    AirportOption("MNL", "Ninoy Aquino", "Manila", "Philippines"),
    AirportOption("SGN", "Tan Son Nhat", "Ho Chi Minh City", "Vietnam"),
    AirportOption("HAN", "Noi Bai", "Hanoi", "Vietnam"),
    AirportOption("NRT", "Narita", "Tokyo", "Japan"),
    AirportOption("HND", "Haneda", "Tokyo", "Japan"),
    AirportOption("KIX", "Kansai", "Osaka", "Japan"),
    AirportOption("ICN", "Incheon", "Seoul", "South Korea"),
    AirportOption("HKG", "Hong Kong Intl", "Hong Kong", "Hong Kong"),
    AirportOption("DXB", "Dubai Intl", "Dubai", "United Arab Emirates"),
    AirportOption("DOH", "Hamad Intl", "Doha", "Qatar"),
    AirportOption("LHR", "Heathrow", "London", "United Kingdom"),
    AirportOption("CDG", "Charles de Gaulle", "Paris", "France"),
    AirportOption("AMS", "Schiphol", "Amsterdam", "Netherlands"),
    AirportOption("FRA", "Frankfurt", "Frankfurt", "Germany"),
    AirportOption("IST", "Istanbul", "Istanbul", "Turkey"),
    AirportOption("KBP", "Kyiv Boryspil", "Kyiv", "Ukraine"),
    AirportOption("JFK", "John F. Kennedy", "New York", "United States"),
    AirportOption("LAX", "Los Angeles Intl", "Los Angeles", "United States"),
    AirportOption("SFO", "San Francisco Intl", "San Francisco", "United States"),
    AirportOption("SYD", "Kingsford Smith", "Sydney", "Australia"),
    AirportOption("MEL", "Melbourne", "Melbourne", "Australia")
)

private val DisplayDateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH)

private fun formatDobForDisplay(isoDate: String): String {
    if (isoDate.isBlank()) return ""
    return runCatching {
        LocalDate.parse(isoDate).format(DisplayDateFormatter)
    }.getOrDefault(isoDate)
}

private fun isoDateToUtcMillis(isoDate: String): Long? {
    if (isoDate.isBlank()) return null
    return runCatching {
        LocalDate.parse(isoDate).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }.getOrNull()
}

private fun utcMillisToIsoDate(millis: Long): String {
    return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    profile: UserProfile? = null,
    isLoading: Boolean? = null,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    onRefresh: (() -> Unit)? = null,
    onBackClick: () -> Unit = {},
    onUploadAvatar: (Uri) -> Unit = {},
    onRemoveAvatar: () -> Unit = {},
    onSaveClick: (
        fullName: String,
        dateOfBirth: String,
        gender: String,
        countryOfResidence: String,
        homeAirport: String
    ) -> Unit = { _, _, _, _, _ -> }
) {
    var fullName by remember(profile) { mutableStateOf(profile?.fullName.orEmpty()) }
    var email by remember(profile) { mutableStateOf(profile?.email.orEmpty()) }
    var phone by remember(profile) { mutableStateOf(profile?.phoneNumber.orEmpty()) }
    var dob by remember(profile) { mutableStateOf(profile?.dateOfBirth.orEmpty()) }
    var gender by remember(profile) { mutableStateOf(profile?.gender.orEmpty()) }
    var country by remember(profile) { mutableStateOf(profile?.countryOfResidence.orEmpty()) }
    var homeAirport by remember(profile) { mutableStateOf(profile?.homeAirport.orEmpty()) }

    var showDobPicker by remember { mutableStateOf(false) }
    var showGenderSheet by remember { mutableStateOf(false) }
    var showCountrySheet by remember { mutableStateOf(false) }
    var showAirportSheet by remember { mutableStateOf(false) }

    val allCountries = remember {
        Locale.getISOCountries()
            .map { code -> Locale("", code).getDisplayCountry(Locale.ENGLISH) }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUploadAvatar(uri)
        }
    }

    fun launchPhotoPicker() {
        if (isSaving) return
        pickPhotoLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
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
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                // Header
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
                            .clickable(onClick = onBackClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = "Edit Profile",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W400
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                Spacer(modifier = Modifier.height(44.dp))

                // Avatar
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.clickable(enabled = !isSaving) { launchPhotoPicker() },
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        ProfileAvatar(
                            avatarUrl = profile?.avatarUrl,
                            isLoading = isLoading == true,
                            contentDescription = "Profile photo",
                            modifier = Modifier.size(104.dp)
                        )

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .border(2.dp, MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_camera),
                                contentDescription = "Change photo",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isSaving) "Updating..." else "Change photo",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.W500),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable(enabled = !isSaving) { launchPhotoPicker() }
                        )

                        if (!profile?.avatarUrl.isNullOrBlank()) {
                            Text(
                                text = "Remove photo",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.W500),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.clickable(enabled = !isSaving) { onRemoveAvatar() }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Personal info
                InfoCard {
                    EditableProfileField(
                        label = "Full name",
                        value = fullName,
                        placeholder = "Enter your full name",
                        onValueChange = { fullName = it }
                    )
                    FieldDivider()
                    ReadOnlyProfileField(
                        label = "Email",
                        value = email.ifBlank { "Not set" },
                        badge = if (email.isNotBlank()) "Verified" else null,
                        badgeColor = SuccessGreen.copy(alpha = 0.12f),
                        badgeTextColor = SuccessGreen
                    )
                    FieldDivider()
                    ReadOnlyProfileField(
                        label = "Phone",
                        value = phone.ifBlank { "Not set" },
                        badge = if (phone.isNotBlank()) "Verified" else "Optional",
                        badgeColor = if (phone.isNotBlank()) SuccessGreen.copy(alpha = 0.12f) else Color(0xFFFFF3E0),
                        badgeTextColor = if (phone.isNotBlank()) SuccessGreen else Color(0xFFE65100)
                    )
                    FieldDivider()
                    PickerProfileField(
                        label = "Date of birth",
                        value = formatDobForDisplay(dob),
                        placeholder = "Select date of birth",
                        onClick = { showDobPicker = true }
                    )
                    FieldDivider()
                    PickerProfileField(
                        label = "Gender",
                        value = gender,
                        placeholder = "Select gender",
                        onClick = { showGenderSheet = true }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Location info
                InfoCard {
                    PickerProfileField(
                        label = "Country of residence",
                        value = country,
                        placeholder = "Select country",
                        onClick = { showCountrySheet = true }
                    )
                    FieldDivider()
                    PickerProfileField(
                        label = "Home airport",
                        value = homeAirport,
                        placeholder = "Select home airport",
                        onClick = { showAirportSheet = true }
                    )
                }
            }
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // Pinned save button
            GradientButton(
                text = if (isSaving) "Saving..." else "Save changes",
                enabled = !isSaving && isLoading != true,
                onClick = { onSaveClick(fullName, dob, gender, country, homeAirport) },
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            )
        }
    }

    if (showDobPicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = isoDateToUtcMillis(dob)
        )
        DatePickerDialog(
            onDismissRequest = { showDobPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dob = utcMillisToIsoDate(millis)
                        }
                        showDobPicker = false
                    }
                ) {
                    Text("Confirm", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDobPicker = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.outline)
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    selectedDayContainerColor = MaterialTheme.colorScheme.primary,
                    todayDateBorderColor = MaterialTheme.colorScheme.primary,
                    todayContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }

    if (showGenderSheet) {
        OptionPickerSheet(
            title = "Select Gender",
            options = GenderOptions,
            selectedOption = gender,
            searchable = false,
            onDismiss = { showGenderSheet = false },
            onSelect = { selected ->
                gender = selected
                showGenderSheet = false
            }
        )
    }

    if (showCountrySheet) {
        OptionPickerSheet(
            title = "Country of Residence",
            options = allCountries,
            selectedOption = country,
            searchable = true,
            searchPlaceholder = "Search country...",
            onDismiss = { showCountrySheet = false },
            onSelect = { selected ->
                country = selected
                showCountrySheet = false
            }
        )
    }

    if (showAirportSheet) {
        val prioritizedAirports = remember(country) {
            val sorted = if (country.isNotBlank()) {
                PopularAirports.sortedByDescending {
                    it.country.equals(country, ignoreCase = true)
                }
            } else {
                PopularAirports
            }
            sorted.map { it.display }
        }
        OptionPickerSheet(
            title = "Home Airport",
            options = prioritizedAirports,
            selectedOption = homeAirport,
            searchable = true,
            allowCustom = true,
            searchPlaceholder = "Search code, city, or airport...",
            onDismiss = { showAirportSheet = false },
            onSelect = { selected ->
                homeAirport = selected
                showAirportSheet = false
            }
        )
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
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
private fun FieldDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
}

@Composable
private fun EditableProfileField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.outline
        )

        Spacer(modifier = Modifier.height(5.dp))

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onBackground
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .shimmerPlaceholder(shape = ShimmerDefaults.TextShape),
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                    )
                }
                innerTextField()
            }
        )
    }
}

@Composable
private fun PickerProfileField(
    label: String,
    value: String,
    placeholder: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = value.ifBlank { placeholder },
                style = MaterialTheme.typography.bodyMedium,
                color = if (value.isBlank()) {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.onBackground
                },
                modifier = Modifier.shimmerPlaceholder(shape = ShimmerDefaults.TextShape)
            )
        }

        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(18.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OptionPickerSheet(
    title: String,
    options: List<String>,
    selectedOption: String,
    searchable: Boolean,
    allowCustom: Boolean = false,
    searchPlaceholder: String = "Search...",
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filtered = remember(options, query) {
        if (query.isBlank()) options
        else options.filter { it.contains(query.trim(), ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground
            )

            if (searchable) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onBackground
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { innerTextField ->
                            if (query.isEmpty()) {
                                Text(
                                    text = searchPlaceholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            innerTextField()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (searchable) 340.dp else 220.dp)
            ) {
                if (allowCustom && query.isNotBlank() && filtered.none { it.equals(query.trim(), ignoreCase = true) }) {
                    val customValue = query.trim()
                    item(key = "custom_$customValue") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelect(customValue) }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Use \"$customValue\"",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                items(filtered, key = { it }) { option ->
                    val isSelected = option.equals(selectedOption, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                else Color.Transparent
                            )
                            .clickable { onSelect(option) }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadOnlyProfileField(
    label: String,
    value: String,
    badge: String? = null,
    badgeColor: Color = Color.Transparent,
    badgeTextColor: Color = Color.Unspecified
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.outline
        )

        Spacer(modifier = Modifier.height(5.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.shimmerPlaceholder(shape = ShimmerDefaults.TextShape)
            )

            if (badge != null) {
                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(badgeColor)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = badgeTextColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun GradientButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val alpha = if (enabled) 1f else 0.5f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(primary.copy(alpha = alpha), primary.copy(alpha = 0.7f * alpha))
                )
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = Color.White
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EditProfileScreenPreview() {
    TraveoTheme {
        EditProfileScreen()
    }
}