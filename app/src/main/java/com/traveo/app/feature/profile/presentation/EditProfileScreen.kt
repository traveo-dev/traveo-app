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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import coil.compose.AsyncImage
import com.traveo.app.R
import com.traveo.app.core.designsystem.shimmer.ShimmerDefaults
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.shimmer.shimmerPlaceholder
import com.traveo.app.core.designsystem.theme.SuccessGreen
import com.traveo.app.core.designsystem.theme.TraveoTheme
import com.traveo.app.feature.profile.domain.model.UserProfile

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
                        val avatarUrl = profile?.avatarUrl
                        if (!avatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = avatarUrl,
                                contentDescription = "Profile photo",
                                placeholder = painterResource(id = R.drawable.img_profile_logo),
                                error = painterResource(id = R.drawable.img_profile_logo),
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_profile_logo),
                                contentDescription = "Profile photo",
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }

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
                    EditableProfileField(
                        label = "Date of birth",
                        value = dob,
                        placeholder = "YYYY-MM-DD",
                        onValueChange = { dob = it }
                    )
                    FieldDivider()
                    EditableProfileField(
                        label = "Gender",
                        value = gender,
                        placeholder = "e.g. Male, Female, Other",
                        onValueChange = { gender = it }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Location info
                InfoCard {
                    EditableProfileField(
                        label = "Country of residence",
                        value = country,
                        placeholder = "Enter country",
                        onValueChange = { country = it }
                    )
                    FieldDivider()
                    EditableProfileField(
                        label = "Home airport",
                        value = homeAirport,
                        placeholder = "e.g. CGK — Soekarno-Hatta",
                        onValueChange = { homeAirport = it }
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