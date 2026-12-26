package com.traveo.app.feature.profile.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveo.app.R
import com.traveo.app.core.designsystem.shimmer.ShimmerDefaults
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.shimmer.shimmer
import com.traveo.app.core.designsystem.theme.SuccessGreen
import com.traveo.app.core.designsystem.theme.TraveoTheme
import com.traveo.app.feature.profile.domain.model.PaymentCardModel
import com.traveo.app.feature.profile.domain.model.PaymentMethodsData
import com.traveo.app.feature.profile.domain.model.PaymentWalletModel

private val CardProviders = listOf("Visa", "Mastercard")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodsScreen(
    data: PaymentMethodsData? = null,
    isLoading: Boolean? = null,
    isSaving: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    onBackClick: () -> Unit = {},
    onAddCard: (provider: String, lastFour: String, expiryDate: String, isDefault: Boolean) -> Unit = { _, _, _, _ -> },
    onSetDefaultCard: (id: String) -> Unit = {},
    onDeleteCard: (id: String) -> Unit = {},
    onToggleWallet: (provider: String, connected: Boolean, id: String?) -> Unit = { _, _, _ -> },
    onUpdateBilling: (billingAddress: String?, saveCardsForCheckout: Boolean?) -> Unit = { _, _ -> }
) {
    var showAddCardSheet by remember { mutableStateOf(false) }
    var showBillingAddressSheet by remember { mutableStateOf(false) }
    var selectedCard by remember { mutableStateOf<PaymentCardModel?>(null) }

    val cards = data?.cards.orEmpty()
    val wallets = data?.wallets?.ifEmpty {
        listOf(
            PaymentWalletModel(null, "Apple Pay", false),
            PaymentWalletModel(null, "Google Pay", false)
        )
    } ?: listOf(
        PaymentWalletModel(null, "Apple Pay", false),
        PaymentWalletModel(null, "Google Pay", false)
    )
    val saveCardsForCheckout = data?.saveCardsForCheckout ?: true
    val billingAddress = data?.billingAddress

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
                        text = "Payment Methods",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W400
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Cards
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionLabel(text = "Cards")

                    SettingsCard {
                        if (cards.isEmpty() && !refreshing) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No cards saved yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            RowDivider()
                        } else {
                            cards.forEach { card ->
                                val logoRes = if (card.provider.equals("Mastercard", ignoreCase = true)) {
                                    R.drawable.ic_mastercard
                                } else {
                                    R.drawable.ic_visa
                                }
                                CardRow(
                                    logoRes = logoRes,
                                    title = "${card.provider}${card.lastFour?.let { " ··$it" }.orEmpty()}",
                                    subtitle = card.expiryDate?.let { "Expires $it" } ?: "Saved card",
                                    isDefault = card.isDefault,
                                    isLoading = refreshing,
                                    onClick = { selectedCard = card }
                                )
                                RowDivider()
                            }
                        }
                        AddCardRow(onClick = { showAddCardSheet = true })
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Wallets
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionLabel(text = "Wallets")

                    SettingsCard {
                        wallets.forEachIndexed { index, wallet ->
                            val isApple = wallet.provider.equals("Apple Pay", ignoreCase = true)
                            WalletRow(
                                iconRes = if (isApple) R.drawable.ic_apple else R.drawable.ic_google,
                                iconTint = if (isApple) MaterialTheme.colorScheme.onBackground else Color.Unspecified,
                                title = wallet.provider,
                                actionText = if (wallet.connected) "Connected" else "Connect",
                                actionColor = if (wallet.connected) SuccessGreen else MaterialTheme.colorScheme.primary,
                                onClick = {
                                    onToggleWallet(wallet.provider, wallet.connected, wallet.id)
                                }
                            )
                            if (index != wallets.lastIndex) RowDivider()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Billing
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionLabel(text = "Billing")

                    SettingsCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showBillingAddressSheet = true }
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Billing address",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = billingAddress?.ifBlank { null } ?: "Not set",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chevron_right),
                                contentDescription = "Open",
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        RowDivider()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Save cards for faster checkout",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Encrypted, PCI DSS compliant",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Box(modifier = Modifier.height(32.dp), contentAlignment = Alignment.Center) {
                                Switch(
                                    checked = saveCardsForCheckout,
                                    onCheckedChange = { checked ->
                                        onUpdateBilling(null, checked)
                                    },
                                    thumbContent = {},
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
                }
            }
        }
    }

    // Add Card Sheet
    if (showAddCardSheet) {
        var selectedProvider by remember { mutableStateOf("Visa") }
        var lastFour by remember { mutableStateOf("") }
        var expiry by remember { mutableStateOf("") }
        var setAsDefault by remember { mutableStateOf(cards.isEmpty()) }

        ModalBottomSheet(
            onDismissRequest = { showAddCardSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add new card", style = MaterialTheme.typography.titleLarge)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardProviders.forEach { provider ->
                        val isSelected = selectedProvider == provider
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { selectedProvider = provider }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = provider,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                SheetInputField(
                    value = lastFour,
                    onValueChange = { input -> lastFour = input.filter { it.isDigit() }.take(4) },
                    placeholder = "Last 4 digits (e.g. 4821)"
                )
                SheetInputField(
                    value = expiry,
                    onValueChange = { expiry = it.take(5) },
                    placeholder = "Expiry MM/YY (e.g. 08/29)"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Set as default card", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = setAsDefault, onCheckedChange = { setAsDefault = it })
                }

                val canSave = lastFour.length == 4
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (canSave) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        .clickable(enabled = canSave && !isSaving) {
                            onAddCard(selectedProvider, lastFour, expiry, setAsDefault)
                            showAddCardSheet = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Text(
                            text = "Save card",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Manage Card Sheet
    selectedCard?.let { card ->
        ModalBottomSheet(
            onDismissRequest = { selectedCard = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${card.provider}${card.lastFour?.let { " ··$it" }.orEmpty()}",
                    style = MaterialTheme.typography.titleLarge
                )
                if (!card.isDefault) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable {
                                onSetDefaultCard(card.id)
                                selectedCard = null
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Set as default", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f))
                        .clickable {
                            onDeleteCard(card.id)
                            selectedCard = null
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Remove card", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Billing Address Sheet
    if (showBillingAddressSheet) {
        var addressInput by remember(billingAddress) { mutableStateOf(billingAddress.orEmpty()) }
        ModalBottomSheet(
            onDismissRequest = { showBillingAddressSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Billing address", style = MaterialTheme.typography.titleLarge)
                SheetInputField(
                    value = addressInput,
                    onValueChange = { addressInput = it },
                    placeholder = "City, Country (e.g. Bali, ID)"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable {
                            onUpdateBilling(addressInput.trim().ifBlank { null }, null)
                            showBillingAddressSheet = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Save billing address", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SheetInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CardRow(
    @DrawableRes logoRes: Int,
    title: String,
    subtitle: String,
    isDefault: Boolean = false,
    isLoading: Boolean = false,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = logoRes),
            contentDescription = null,
            modifier = Modifier
                .size(width = 40.dp, height = 28.dp)
                .clip(RoundedCornerShape(6.dp))
                .shimmer(visible = isLoading, shape = RoundedCornerShape(6.dp)),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
            )
        }

        if (isDefault) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Default",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.W500),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        } else {
            Icon(
                painter = painterResource(id = R.drawable.ic_chevron_right),
                contentDescription = "Details",
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AddCardRow(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 28.dp)
                .dashedBorder(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    cornerRadius = 6.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_add),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = "Add new card",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

@Composable
private fun WalletRow(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    title: String,
    actionText: String,
    actionColor: Color,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = actionText,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = actionColor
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

private fun Modifier.dashedBorder(
    color: Color,
    cornerRadius: Dp,
    strokeWidth: Dp = 1.dp,
    dashLength: Dp = 4.dp,
    gapLength: Dp = 4.dp
): Modifier = drawBehind {
    val stroke = strokeWidth.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(cornerRadius.toPx()),
        style = Stroke(
            width = stroke,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLength.toPx(), gapLength.toPx()))
        )
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PaymentMethodsScreenPreview() {
    TraveoTheme {
        PaymentMethodsScreen()
    }
}
