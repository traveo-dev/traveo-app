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
import com.traveo.app.feature.profile.domain.model.SavedPassenger
import com.traveo.app.feature.profile.domain.model.TravelDocumentItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val PassengerTypes = listOf("Adult", "Child", "Infant")
private val DocumentTypes = listOf("Passport", "Visa", "ID Card")

private fun computeDocumentStatus(expiryDate: String?): Pair<String, Boolean> {
    if (expiryDate.isNullOrBlank()) return "Valid" to false
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return runCatching {
        val exp = fmt.parse(expiryDate) ?: return "Valid" to false
        val now = Calendar.getInstance().time
        val diffDays = ((exp.time - now.time) / (24L * 60L * 60L * 1000L)).toInt()
        when {
            diffDays < 0 -> "Expired" to true
            diffDays <= 180 -> {
                val months = (diffDays / 30).coerceAtLeast(1)
                "Expires in $months mo" to true
            }
            else -> "Valid" to false
        }
    }.getOrDefault("Valid" to false)
}

private fun formatExpiryShort(expiryDate: String?): String {
    if (expiryDate.isNullOrBlank()) return "No expiry"
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val out = SimpleDateFormat("MM/yyyy", Locale.US)
    return runCatching {
        val d = fmt.parse(expiryDate) ?: return expiryDate
        "exp. ${out.format(d)}"
    }.getOrDefault("exp. $expiryDate")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengersDocsScreen(
    passengers: List<SavedPassenger> = emptyList(),
    documents: List<TravelDocumentItem> = emptyList(),
    isLoading: Boolean? = null,
    isSaving: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    onBackClick: () -> Unit = {},
    onAddPassenger: (fullName: String, passengerType: String, passportNumber: String?) -> Unit = { _, _, _ -> },
    onDeletePassenger: (String) -> Unit = {},
    onAddDocument: (docType: String, holderName: String, documentNumber: String, expiryDate: String?) -> Unit = { _, _, _, _ -> },
    onDeleteDocument: (String) -> Unit = {}
) {
    var showAddPassengerSheet by remember { mutableStateOf(false) }
    var showAddDocumentSheet by remember { mutableStateOf(false) }
    var selectedPassenger by remember { mutableStateOf<SavedPassenger?>(null) }
    var selectedDocument by remember { mutableStateOf<TravelDocumentItem?>(null) }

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
                        text = "Passengers & Docs",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W400
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    CircleIconButton(
                        iconRes = R.drawable.ic_add,
                        contentDescription = "Add",
                        onClick = { showAddPassengerSheet = true },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Saved passengers
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionLabel(text = "Saved passengers")

                    SettingsCard {
                        if (passengers.isEmpty() && !refreshing) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No saved passengers yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            RowDivider()
                        } else {
                            passengers.forEach { passenger ->
                                PassengerRow(
                                    passenger = passenger,
                                    isLoading = refreshing,
                                    onClick = { selectedPassenger = passenger }
                                )
                                RowDivider()
                            }
                        }
                        AddPassengerRow(onClick = { showAddPassengerSheet = true })
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Documents
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionLabel(text = "Documents")

                    SettingsCard {
                        if (documents.isEmpty() && !refreshing) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No travel documents saved yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        } else {
                            documents.forEachIndexed { index, document ->
                                DocumentRow(
                                    document = document,
                                    isLoading = refreshing,
                                    onClick = { selectedDocument = document }
                                )
                                if (index != documents.lastIndex) RowDivider()
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Add document (dashed)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .dashedBorder(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            cornerRadius = 24.dp
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { showAddDocumentSheet = true }
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_add),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "Add document",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Add a passport, ID or visa",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }
    }

    // Add Passenger Sheet
    if (showAddPassengerSheet) {
        var fullName by remember { mutableStateOf("") }
        var selectedType by remember { mutableStateOf("Adult") }
        var passportNumber by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { showAddPassengerSheet = false },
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
                    text = "Add passenger",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PassengerTypes.forEach { type ->
                        val isSelected = selectedType == type
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { selectedType = type }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = type,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                SheetTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    placeholder = "Full name"
                )
                SheetTextField(
                    value = passportNumber,
                    onValueChange = { passportNumber = it },
                    placeholder = "Passport number (optional)"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (fullName.isNotBlank()) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        .clickable(enabled = fullName.isNotBlank() && !isSaving) {
                            onAddPassenger(
                                fullName.trim(),
                                selectedType,
                                passportNumber.trim().ifBlank { null }
                            )
                            showAddPassengerSheet = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Text(
                            text = "Save passenger",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Add Document Sheet
    if (showAddDocumentSheet) {
        var docType by remember { mutableStateOf("Passport") }
        var holderName by remember { mutableStateOf("") }
        var documentNumber by remember { mutableStateOf("") }
        var expiryDate by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { showAddDocumentSheet = false },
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
                    text = "Add travel document",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DocumentTypes.forEach { type ->
                        val isSelected = docType == type
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { docType = type }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = type,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                SheetTextField(value = holderName, onValueChange = { holderName = it }, placeholder = "Holder full name")
                SheetTextField(value = documentNumber, onValueChange = { documentNumber = it }, placeholder = "Document number")
                SheetTextField(value = expiryDate, onValueChange = { expiryDate = it }, placeholder = "Expiry date (YYYY-MM-DD, optional)")

                val canSave = holderName.isNotBlank() && documentNumber.isNotBlank()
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
                            onAddDocument(
                                docType,
                                holderName.trim(),
                                documentNumber.trim(),
                                expiryDate.trim().ifBlank { null }
                            )
                            showAddDocumentSheet = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Save document",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Passenger Detail / Delete Sheet
    selectedPassenger?.let { passenger ->
        ModalBottomSheet(
            onDismissRequest = { selectedPassenger = null },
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
                Text(passenger.fullName, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${passenger.passengerType} · ${passenger.passportNumber?.let { "Passport $it" } ?: "No passport"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f))
                        .clickable(enabled = !isSaving) {
                            onDeletePassenger(passenger.id)
                            selectedPassenger = null
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Remove passenger", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Document Detail / Delete Sheet
    selectedDocument?.let { doc ->
        ModalBottomSheet(
            onDismissRequest = { selectedDocument = null },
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
                Text(doc.docType, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${doc.holderName} · ${doc.documentNumber}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
                Text(
                    text = formatExpiryShort(doc.expiryDate),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f))
                        .clickable(enabled = !isSaving) {
                            onDeleteDocument(doc.id)
                            selectedDocument = null
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Remove document", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SheetTextField(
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
private fun PassengerRow(
    passenger: SavedPassenger,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    val details = buildString {
        append(passenger.passengerType)
        if (!passenger.passportNumber.isNullOrBlank()) {
            append(" · Passport ${passenger.passportNumber}")
        } else {
            append(" · No document")
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_profile_logo),
            contentDescription = passenger.fullName,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .shimmer(visible = isLoading, shape = CircleShape),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = passenger.fullName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
                )

                if (passenger.isSelf) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "You",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.W500
                            ),
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = details,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_right),
            contentDescription = "Details",
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun AddPassengerRow(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .dashedBorder(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    cornerRadius = 24.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_add),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = "Add passenger",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun DocumentRow(
    document: TravelDocumentItem,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    val (statusText, isWarning) = computeDocumentStatus(document.expiryDate)
    val badgeColor = if (isWarning) Color(0xFFFFF3E0) else SuccessGreen.copy(alpha = 0.12f)
    val badgeTextColor = if (isWarning) Color(0xFFE65100) else SuccessGreen

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = document.docType,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(badgeColor)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.W500),
                    color = badgeTextColor,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${document.holderName} · ${document.documentNumber}",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
            )
            Text(
                text = formatExpiryShort(document.expiryDate),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.shimmer(visible = isLoading, shape = ShimmerDefaults.TextShape)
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
fun PassengersDocsScreenPreview() {
    TraveoTheme {
        PassengersDocsScreen()
    }
}
