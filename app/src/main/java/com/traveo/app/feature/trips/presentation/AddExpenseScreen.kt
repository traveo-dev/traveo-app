package com.traveo.app.feature.trips.presentation

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveo.app.R
import com.traveo.app.core.designsystem.shimmer.TraveoRefreshBox
import com.traveo.app.core.designsystem.theme.SuccessGreen
import com.traveo.app.core.designsystem.theme.TraveoTheme
import java.util.Locale
import kotlin.math.abs

private data class ExpenseCategory(
    @DrawableRes val iconRes: Int,
    val name: String
)

private data class ExpenseDetail(
    @DrawableRes val iconRes: Int,
    val label: String,
    val value: String
)

private data class SplitMember(
    @DrawableRes val avatarRes: Int,
    val name: String,
    val shares: Int = 1,
    val manualAmount: String = "40.00"
)

private val ExpenseCategories = listOf(
    ExpenseCategory(R.drawable.ic_food, "Food"),
    ExpenseCategory(R.drawable.ic_car, "Transport"),
    ExpenseCategory(R.drawable.ic_bed, "Stay"),
    ExpenseCategory(R.drawable.ic_ticket, "Tickets")
)

private val SplitOptions = listOf("Equally", "Shares", "Manual")

private val DefaultSplitMembers = listOf(
    SplitMember(R.drawable.img_profile_logo, "Andrii", shares = 1, manualAmount = "48.00"),
    SplitMember(R.drawable.img_profile_logo, "Kate", shares = 1, manualAmount = "40.00"),
    SplitMember(R.drawable.img_profile_logo, "Denys", shares = 1, manualAmount = "40.00")
)

private val PayerOptions = listOf("Andrii (you)", "Kate", "Denys", "Olha")
private val TripDateOptions = listOf(
    "12 Sep · Day 1",
    "13 Sep · Day 2",
    "14 Sep · Day 3",
    "15 Sep · Day 4"
)
private val WhatForSuggestions = listOf(
    "Dinner at Szara Gęś",
    "Taxi to Airport",
    "Hotel Stary",
    "Museum tickets"
)

private data class ExpenseCurrency(
    val code: String,
    val symbol: String,
    val name: String,
    val plnRate: Double
)

private val ExpenseCurrencies = listOf(
    ExpenseCurrency("USD", "$", "US Dollar", 4.0031),
    ExpenseCurrency("EUR", "€", "Euro", 4.3250),
    ExpenseCurrency("GBP", "£", "British Pound", 5.0840),
    ExpenseCurrency("PLN", "zł", "Polish Złoty", 1.0000),
    ExpenseCurrency("UAH", "₴", "Ukrainian Hryvnia", 0.0970)
)

private enum class ActiveDetailSheet { WHAT_FOR, WHO_PAID, DATE }

private fun filterDecimalInput(input: String): String {
    val cleaned = buildString {
        var dotSeen = false
        var decimals = 0
        for (ch in input) {
            when {
                ch.isDigit() -> {
                    if (!dotSeen || decimals < 2) {
                        append(ch)
                        if (dotSeen) decimals++
                    }
                }
                ch == '.' && !dotSeen -> {
                    dotSeen = true
                    if (isEmpty()) append('0')
                    append('.')
                }
            }
        }
    }
    return cleaned.take(9)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    isLoading: Boolean? = null,
    onRefresh: (() -> Unit)? = null,
    onBackClick: () -> Unit = {},
    onAddExpenseClick: (title: String, amount: Double, category: String) -> Unit = { _, _, _ -> }
) {
    var amountText by remember { mutableStateOf("128.00") }
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    var selectedSplitIndex by remember { mutableIntStateOf(0) }
    var selectedCurrency by remember { mutableStateOf(ExpenseCurrencies.first()) }
    var showCurrencyMenu by remember { mutableStateOf(false) }

    var whatFor by remember { mutableStateOf("Dinner at Szara Gęś") }
    var whoPaid by remember { mutableStateOf("Andrii (you)") }
    var expenseDate by remember { mutableStateOf("12 Sep · Day 1") }
    var activeDetailSheet by remember { mutableStateOf<ActiveDetailSheet?>(null) }
    var receiptAttached by remember { mutableStateOf(false) }

    val splitMembers = remember { mutableStateListOf(*DefaultSplitMembers.toTypedArray()) }

    val totalAmount = amountText.toDoubleOrNull() ?: 0.0
    val convertedText = if (selectedCurrency.code == "PLN") {
        "Local currency"
    } else {
        String.format(Locale.US, "≈ %.2f PLN", totalAmount * selectedCurrency.plnRate)
    }

    val chevronRotation by animateFloatAsState(
        targetValue = if (showCurrencyMenu) -90f else 90f,
        label = "currency_chevron"
    )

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
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                ) {
                    CircleIconButton(
                        iconRes = R.drawable.ic_arrow_back,
                        contentDescription = "Back",
                        onClick = onBackClick,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )

                    Text(
                        text = "Add expense",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W400
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    CircleIconButton(
                        iconRes = R.drawable.ic_close,
                        contentDescription = "Close",
                        onClick = onBackClick,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }

                // Amount
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicTextField(
                            value = amountText,
                            onValueChange = { amountText = filterDecimalInput(it) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 44.sp,
                                lineHeight = 44.sp,
                                fontWeight = FontWeight.W500,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.wrapContentWidth(),
                            decorationBox = { innerTextField ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.wrapContentWidth()
                                ) {
                                    Text(
                                        text = selectedCurrency.symbol,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.W500
                                        ),
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.wrapContentWidth()
                                    ) {
                                        if (amountText.isEmpty()) {
                                            Text(
                                                text = "0.00",
                                                style = MaterialTheme.typography.headlineLarge.copy(
                                                    fontSize = 44.sp,
                                                    lineHeight = 44.sp,
                                                    fontWeight = FontWeight.W500
                                                ),
                                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
                                    .clickable { showCurrencyMenu = true }
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedCurrency.code,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = MaterialTheme.colorScheme.outline
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_chevron_right),
                                    contentDescription = "Select currency",
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .rotate(chevronRotation)
                                )
                            }

                            DropdownMenu(
                                expanded = showCurrencyMenu,
                                onDismissRequest = { showCurrencyMenu = false },
                                containerColor = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                ExpenseCurrencies.forEach { currency ->
                                    val isSelected = currency.code == selectedCurrency.code
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${currency.code} · ${currency.name}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.onBackground
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(
                                                    text = currency.symbol,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outline
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedCurrency = currency
                                            showCurrencyMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = convertedText,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }

                // Category
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(ExpenseCategories) { index, category ->
                            val isSelected = selectedCategoryIndex == index
                            val contentColor =
                                if (isSelected) Color.White else MaterialTheme.colorScheme.outline

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { selectedCategoryIndex = index }
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(id = category.iconRes),
                                    contentDescription = null,
                                    tint = contentColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = contentColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Details
                val details = listOf(
                    ExpenseDetail(R.drawable.ic_note, "What for", whatFor),
                    ExpenseDetail(R.drawable.ic_guests, "Who paid", whoPaid),
                    ExpenseDetail(R.drawable.ic_calendar, "Date", expenseDate)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    details.forEachIndexed { index, detail ->
                        ExpenseDetailRow(
                            detail = detail,
                            onClick = {
                                activeDetailSheet = when (index) {
                                    0 -> ActiveDetailSheet.WHAT_FOR
                                    1 -> ActiveDetailSheet.WHO_PAID
                                    else -> ActiveDetailSheet.DATE
                                }
                            }
                        )

                        if (index != details.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f)
                            )
                        }
                    }
                }

                // Split
                val totalShares = splitMembers.sumOf { it.shares }.coerceAtLeast(1)
                val manualSum = splitMembers.sumOf { it.manualAmount.toDoubleOrNull() ?: 0.0 }
                val manualDiff = totalAmount - manualSum

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Split between ${splitMembers.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SplitOptions.forEachIndexed { index, option ->
                                val isSelected = selectedSplitIndex == index
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f)
                                        )
                                        .clickable { selectedSplitIndex = index }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.outline,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        splitMembers.forEachIndexed { index, member ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = member.avatarRes),
                                    contentDescription = member.name,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Text(
                                    text = member.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f)
                                )

                                when (selectedSplitIndex) {
                                    0 -> {
                                        val shareAmt = totalAmount / splitMembers.size
                                        Text(
                                            text = String.format(
                                                Locale.US,
                                                "%s%.2f",
                                                selectedCurrency.symbol,
                                                shareAmt
                                            ),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.W500
                                            ),
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                    1 -> {
                                        val shareAmt = totalAmount * member.shares / totalShares
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            ShareStepButton(label = "−") {
                                                if (member.shares > 1) {
                                                    splitMembers[index] = member.copy(shares = member.shares - 1)
                                                }
                                            }
                                            Text(
                                                text = "${member.shares}×",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                            ShareStepButton(label = "+") {
                                                splitMembers[index] = member.copy(shares = member.shares + 1)
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = String.format(
                                                    Locale.US,
                                                    "%s%.2f",
                                                    selectedCurrency.symbol,
                                                    shareAmt
                                                ),
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.W500
                                                ),
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                    }
                                    else -> {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = selectedCurrency.symbol,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            BasicTextField(
                                                value = member.manualAmount,
                                                onValueChange = { updated ->
                                                    splitMembers[index] = member.copy(
                                                        manualAmount = filterDecimalInput(updated)
                                                    )
                                                },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.W500,
                                                    color = MaterialTheme.colorScheme.onBackground
                                                ),
                                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                                modifier = Modifier.width(58.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (selectedSplitIndex == 2) {
                        val balanced = abs(manualDiff) < 0.01
                        Text(
                            text = if (balanced) {
                                "Split matches total"
                            } else if (manualDiff > 0) {
                                String.format(
                                    Locale.US,
                                    "%s%.2f remaining to assign",
                                    selectedCurrency.symbol,
                                    manualDiff
                                )
                            } else {
                                String.format(
                                    Locale.US,
                                    "%s%.2f over total",
                                    selectedCurrency.symbol,
                                    abs(manualDiff)
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = if (balanced) SuccessGreen else MaterialTheme.colorScheme.error
                        )
                    }
                }

                // Receipt photo
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { receiptAttached = !receiptAttached }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (receiptAttached) SuccessGreen.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (receiptAttached) R.drawable.ic_check else R.drawable.ic_camera
                            ),
                            contentDescription = null,
                            tint = if (receiptAttached) SuccessGreen else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (receiptAttached) "receipt_szara_ges.jpg" else "Add a receipt photo",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (receiptAttached) "Attached · tap to remove" else "Optional · helps when settling up",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = if (receiptAttached) SuccessGreen else MaterialTheme.colorScheme.outline
                        )
                    }

                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = "Attach",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            }

            // Pinned button
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(enabled = isLoading != true && totalAmount > 0.0) {
                        val cat = when (ExpenseCategories[selectedCategoryIndex].name.lowercase()) {
                            "food" -> "food"
                            "transport" -> "transport"
                            "stay" -> "stay"
                            else -> "tickets"
                        }
                        val note = ExpenseCategories[selectedCategoryIndex].name + " expense"
                        onAddExpenseClick(note, totalAmount, cat)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Add expense",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )
            }
        }
    }

    activeDetailSheet?.let { sheet ->
        ModalBottomSheet(
            onDismissRequest = { activeDetailSheet = null },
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
                when (sheet) {
                    ActiveDetailSheet.WHAT_FOR -> {
                        var draft by remember(whatFor) { mutableStateOf(whatFor) }
                        Text(
                            text = "What is this expense for?",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        BasicTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onBackground
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 16.dp),
                            decorationBox = { inner ->
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (draft.isEmpty()) {
                                        Text(
                                            text = "e.g. Dinner, taxi, tickets",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    inner()
                                }
                            }
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(WhatForSuggestions) { _, suggestion ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { draft = suggestion }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable {
                                    if (draft.isNotBlank()) whatFor = draft.trim()
                                    activeDetailSheet = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Save",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }
                    }
                    ActiveDetailSheet.WHO_PAID -> {
                        Text(
                            text = "Who paid?",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        PayerOptions.forEach { option ->
                            DetailPickerOption(
                                label = option,
                                selected = option == whoPaid,
                                onClick = {
                                    whoPaid = option
                                    activeDetailSheet = null
                                }
                            )
                        }
                    }
                    ActiveDetailSheet.DATE -> {
                        Text(
                            text = "Expense date",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TripDateOptions.forEach { option ->
                            DetailPickerOption(
                                label = option,
                                selected = option == expenseDate,
                                onClick = {
                                    expenseDate = option
                                    activeDetailSheet = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareStepButton(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun DetailPickerOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
        )
        if (selected) {
            Icon(
                painter = painterResource(id = R.drawable.ic_check),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun ExpenseDetailRow(
    detail: ExpenseDetail,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = detail.iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = detail.label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = detail.value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )

        Spacer(modifier = Modifier.width(12.dp))

        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_right),
            contentDescription = "Open",
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(18.dp)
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

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddExpenseScreenPreview() {
    TraveoTheme {
        AddExpenseScreen()
    }
}