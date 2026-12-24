package com.traveo.app.feature.profile.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveo.app.R
import com.traveo.app.core.designsystem.shimmer.ShimmerDefaults
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.shimmer.shimmerPlaceholder
import com.traveo.app.core.designsystem.theme.TraveoTheme
import com.traveo.app.feature.auth.data.remote.firebase.GoogleAuthHelper
import com.traveo.app.feature.profile.domain.model.LinkedProvider
import com.traveo.app.feature.profile.domain.model.UserProfile
import com.traveo.app.feature.profile.domain.model.UserSettings
import kotlinx.coroutines.launch

@Composable
fun SettingsSecurityScreen(
    profile: UserProfile? = null,
    settings: UserSettings? = null,
    providers: List<LinkedProvider> = emptyList(),
    trustedDeviceCount: Int? = null,
    isLoading: Boolean? = null,
    isSaving: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    onBackClick: () -> Unit = {},
    onFaceIdToggle: (Boolean) -> Unit = {},
    onTwoFactorToggle: (Boolean) -> Unit = {},
    onPushNotificationsToggle: (Boolean) -> Unit = {},
    onEmailOffersToggle: (Boolean) -> Unit = {},
    onLinkGoogle: (String) -> Unit = {},
    onLinkEmail: () -> Unit = {},
    onUnlinkProvider: (String) -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onItemClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val googleAuthHelper = remember(context) { GoogleAuthHelper(context) }

    var pendingUnlinkProvider by remember { mutableStateOf<String?>(null) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val googleLink = providers.firstOrNull { it.provider == "google" }
    val emailLink = providers.firstOrNull { it.provider == "email" }

    val faceIdEnabled = settings?.faceIdEnabled ?: false
    val twoFactorEnabled = settings?.twoFactorEnabled ?: false
    val pushNotificationsEnabled = settings?.pushNotifications ?: true
    val emailOffersEnabled = settings?.emailOffers ?: false

    fun handleGoogleProviderClick() {
        if (isSaving) return
        if (googleLink != null) {
            if (providers.size <= 1) {
                onShowMessage("Link Email OTP first before unlinking Google Sign-In.")
            } else {
                pendingUnlinkProvider = "google"
            }
        } else {
            coroutineScope.launch {
                googleAuthHelper.signInWithGoogle()
                    .onSuccess { idToken -> onLinkGoogle(idToken) }
                    .onFailure { err ->
                        onShowMessage(err.localizedMessage ?: "Google Sign-In cancelled")
                    }
            }
        }
    }

    fun handleEmailProviderClick() {
        if (isSaving) return
        if (emailLink != null) {
            if (providers.size <= 1) {
                onShowMessage("Link Google Sign-In first before unlinking Email OTP.")
            } else {
                pendingUnlinkProvider = "email"
            }
        } else {
            onLinkEmail()
        }
    }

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
                    text = "Settings & Security",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.W400
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Account
            SectionLabel(text = "Account")
            Spacer(modifier = Modifier.height(14.dp))
            SettingsCard {
                NavigationRow(
                    title = "Google Sign-In",
                    value = if (googleLink != null) "Connected" else "Tap to link",
                    onClick = { handleGoogleProviderClick() }
                )
                RowDivider()
                NavigationRow(
                    title = "Email OTP",
                    value = if (emailLink != null) "Connected" else "Tap to link",
                    onClick = { handleEmailProviderClick() }
                )
                RowDivider()
                NavigationRow(
                    title = "Email address",
                    value = profile?.email?.ifBlank { null } ?: "Not set",
                    onClick = { onItemClick("Email address") }
                )
                RowDivider()
                NavigationRow(
                    title = "Phone number",
                    value = profile?.phoneNumber?.ifBlank { null } ?: "Not set",
                    onClick = { onItemClick("Phone number") }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Security
            SectionLabel(text = "Security")
            Spacer(modifier = Modifier.height(14.dp))
            SettingsCard {
                ToggleRow(
                    title = "Face ID sign-in",
                    subtitle = "Unlock the app with biometrics",
                    checked = faceIdEnabled,
                    onCheckedChange = onFaceIdToggle
                )
                RowDivider()
                ToggleRow(
                    title = "Two-factor authentication",
                    subtitle = "Extra verification on new devices",
                    checked = twoFactorEnabled,
                    onCheckedChange = onTwoFactorToggle
                )
                RowDivider()
                NavigationRow(
                    title = "Trusted devices",
                    value = trustedDeviceCount?.let { "$it active" },
                    onClick = { onItemClick("Trusted devices") }
                )
                RowDivider()
                NavigationRow(
                    title = "Login activity",
                    onClick = { onItemClick("Login activity") }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Notifications
            SectionLabel(text = "Notifications")
            Spacer(modifier = Modifier.height(14.dp))
            SettingsCard {
                ToggleRow(
                    title = "Push notifications",
                    checked = pushNotificationsEnabled,
                    onCheckedChange = onPushNotificationsToggle
                )
                RowDivider()
                ToggleRow(
                    title = "Email offers",
                    checked = emailOffersEnabled,
                    onCheckedChange = onEmailOffersToggle
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Account actions
            SettingsCard {
                ActionRow(
                    title = "Log out",
                    color = MaterialTheme.colorScheme.onBackground,
                    onClick = { onItemClick("Log out") }
                )
                RowDivider()
                ActionRow(
                    title = "Delete account",
                    color = MaterialTheme.colorScheme.error,
                    onClick = { showDeleteAccountDialog = true }
                )
            }
        }
        }
    }

    pendingUnlinkProvider?.let { provider ->
        val label = if (provider == "google") "Google Sign-In" else "Email OTP"
        AlertDialog(
            onDismissRequest = { pendingUnlinkProvider = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Unlink $label?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            },
            text = {
                Text(
                    text = "You will no longer be able to sign in with $label until you link it again.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingUnlinkProvider = null
                        onUnlinkProvider(provider)
                    }
                ) {
                    Text("Unlink", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingUnlinkProvider = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.outline)
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Delete account?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            },
            text = {
                Text(
                    text = "Your account will be permanently deactivated, your sign-in methods removed, and your profile photo deleted. This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isSaving,
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount()
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.outline)
                }
            }
        )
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
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 17.dp),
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
                maxLines = 1,
                modifier = Modifier.shimmerPlaceholder(shape = ShimmerDefaults.TextShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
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
                style = MaterialTheme.typography.bodyLarge,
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

@Composable
private fun ActionRow(
    title: String,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = color
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SettingsSecurityScreenPreview() {
    TraveoTheme {
        SettingsSecurityScreen()
    }
}