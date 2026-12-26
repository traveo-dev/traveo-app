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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveo.app.R
import com.traveo.app.core.designsystem.shimmer.ShimmerDefaults
import com.traveo.app.core.designsystem.shimmer.ShimmerTone
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.shimmer.shimmer
import com.traveo.app.core.designsystem.theme.TraveoTheme
import com.traveo.app.feature.profile.domain.model.SubscriptionReceipt
import com.traveo.app.feature.profile.domain.model.SubscriptionSummary
import java.text.SimpleDateFormat
import java.util.Locale

private fun formatIsoDateLabel(isoString: String?): String {
    if (isoString.isNullOrBlank()) return ""
    val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
    val out = SimpleDateFormat("d MMM yyyy", Locale.US)
    return runCatching {
        val cleaned = isoString.substringBefore(".").substringBefore("Z")
        val d = parser.parse(cleaned) ?: return isoString.take(10)
        out.format(d)
    }.getOrDefault(isoString.take(10))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanSubscriptionScreen(
    subscription: SubscriptionSummary? = null,
    isLoading: Boolean? = null,
    isSaving: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    onBackClick: () -> Unit = {},
    onUpgradeClick: () -> Unit = {},
    onCancelSubscription: () -> Unit = {},
    onRedeemPromo: (String) -> Unit = {},
    onBillingClick: (String) -> Unit = {}
) {
    var showPromoSheet by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showCancelSheet by remember { mutableStateOf(false) }
    var selectedReceipt by remember { mutableStateOf<SubscriptionReceipt?>(null) }

    val plan = subscription?.plan ?: "free"
    val status = subscription?.status ?: "active"
    val isPro = plan != "free"
    val isProActive = isPro && status == "active"

    val planTitle = when (plan) {
        "pro_yearly" -> "Pro Yearly"
        "pro_monthly" -> "Pro Monthly"
        else -> "Free plan"
    }
    val statusBadge = when {
        !isPro -> "Current"
        status == "canceled" -> "Canceled"
        else -> "Active"
    }
    val endDateLabel = formatIsoDateLabel(subscription?.currentPeriodEnd)
    val planDescription = when {
        !isPro -> "Standard fares, paid cancellation, support within 24 hours. Tap to upgrade."
        status == "canceled" && endDateLabel.isNotBlank() ->
            "Pro benefits remain active until $endDateLabel. Tap to renew anytime."
        endDateLabel.isNotBlank() ->
            "Member fares up to 20% off, free cancellation, 24/7 priority support. Renews $endDateLabel."
        else ->
            "Member fares up to 20% off, free cancellation, and priority 24/7 support."
    }

    val defaultPmLabel = subscription?.defaultPaymentMethod?.let { pm ->
        if (!pm.lastFour.isNullOrBlank()) "${pm.provider} ··${pm.lastFour}" else pm.provider
    } ?: "Not set"

    val receipts = subscription?.receipts.orEmpty()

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
                        text = "Plan & Subscription",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W400
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Current plan banner
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(enabled = !refreshing) {
                            if (isProActive) showCancelSheet = true else onUpgradeClick()
                        }
                        .padding(22.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = planTitle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.W500
                            ),
                            color = Color.White,
                            modifier = Modifier.shimmer(
                                visible = refreshing,
                                shape = ShimmerDefaults.TextShape,
                                tone = ShimmerTone.OnBrand
                            )
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.2f))
                                .shimmer(
                                    visible = refreshing,
                                    shape = RoundedCornerShape(50),
                                    tone = ShimmerTone.OnBrand
                                )
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = statusBadge,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = planDescription,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        ),
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.shimmer(
                            visible = refreshing,
                            shape = ShimmerDefaults.TextShape,
                            tone = ShimmerTone.OnBrand
                        )
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // This year
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionLabel(text = "This year")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        StatCard(
                            value = "${subscription?.tripsBooked ?: 0}",
                            label = "Trips booked",
                            isLoading = refreshing,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            value = "$${subscription?.estimatedSavings ?: 0}",
                            label = if (isProActive) "Saved with Pro" else "You could have saved",
                            isLoading = refreshing,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Billing
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionLabel(text = "Billing")

                    SettingsCard {
                        NavigationRow(
                            title = "Payment method",
                            value = defaultPmLabel,
                            onClick = { onBillingClick("Payment method") }
                        )
                        RowDivider()
                        NavigationRow(
                            title = "Payment history",
                            value = if (receipts.isNotEmpty()) "${receipts.size}" else null,
                            onClick = { showHistorySheet = true }
                        )
                        RowDivider()
                        NavigationRow(
                            title = "Redeem a promo code",
                            onClick = { showPromoSheet = true }
                        )
                        if (isProActive) {
                            RowDivider()
                            NavigationRow(
                                title = "Switch or cancel plan",
                                onClick = { showCancelSheet = true }
                            )
                        } else {
                            RowDivider()
                            NavigationRow(
                                title = if (status == "canceled") "Renew Pro" else "Upgrade to Pro",
                                onClick = onUpgradeClick
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Receipts
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionLabel(text = "Receipts")

                    SettingsCard {
                        if (receipts.isEmpty() && !refreshing) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No receipts yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        } else {
                            val topReceipts = receipts.take(3)
                            topReceipts.forEachIndexed { index, receipt ->
                                ReceiptRow(
                                    title = receipt.description,
                                    date = formatIsoDateLabel(receipt.createdAt),
                                    price = "$${String.format(Locale.US, "%.2f", receipt.amount)}",
                                    isLoading = refreshing,
                                    onClick = { selectedReceipt = receipt }
                                )
                                if (index != topReceipts.lastIndex) RowDivider()
                            }
                        }
                    }
                }
            }
        }
    }

    // Redeem Promo Sheet
    if (showPromoSheet) {
        var promoCode by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showPromoSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Redeem promo code",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Enter a Traveo promo code (e.g. TRAVEOPRO) to unlock Pro benefits or booking discounts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (promoCode.isEmpty()) {
                        Text(
                            text = "Enter code",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    BasicTextField(
                        value = promoCode,
                        onValueChange = { promoCode = it.uppercase() },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onBackground
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (promoCode.isNotBlank()) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        .clickable(enabled = promoCode.isNotBlank() && !isSaving) {
                            onRedeemPromo(promoCode.trim())
                            showPromoSheet = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = "Apply promo code",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Payment History Sheet
    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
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
                    text = "Payment history",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (receipts.isEmpty()) {
                    Text(
                        text = "You have no transactions yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        receipts.forEachIndexed { index, receipt ->
                            ReceiptRow(
                                title = receipt.description,
                                date = formatIsoDateLabel(receipt.createdAt),
                                price = "$${String.format(Locale.US, "%.2f", receipt.amount)}",
                                onClick = {
                                    showHistorySheet = false
                                    selectedReceipt = receipt
                                }
                            )
                            if (index != receipts.lastIndex) RowDivider()
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Cancel / Switch Subscription Sheet
    if (showCancelSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCancelSheet = false },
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
                    text = "Manage $planTitle",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (endDateLabel.isNotBlank()) {
                        "If you cancel, your Pro benefits remain active until $endDateLabel."
                    } else {
                        "You can switch plans or cancel anytime."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable {
                            showCancelSheet = false
                            onUpgradeClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Switch plan",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f))
                        .clickable(enabled = !isSaving) {
                            showCancelSheet = false
                            onCancelSubscription()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cancel subscription",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Receipt Detail Sheet
    selectedReceipt?.let { receipt ->
        ModalBottomSheet(
            onDismissRequest = { selectedReceipt = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Receipt",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = receipt.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Date", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                    Text(formatIsoDateLabel(receipt.createdAt), style = MaterialTheme.typography.bodyMedium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Amount", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                    Text(
                        text = "${receipt.currency} ${String.format(Locale.US, "%.2f", receipt.amount)}",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Reference", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                    Text(
                        text = receipt.id,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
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
private fun StatCard(
    value: String,
    label: String,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(18.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 24.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.W500
            ),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.outline,
            maxLines = 1,
            modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
        )
    }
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
private fun ReceiptRow(
    title: String,
    date: String,
    price: String,
    isLoading: Boolean = false,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = date,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = price,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.W500),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PlanSubscriptionScreenPreview() {
    TraveoTheme {
        PlanSubscriptionScreen()
    }
}
