package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AgreementEntity
import com.example.data.Formatters
import com.example.data.LocalAppStrings
import com.example.ui.components.AgreementRowCard
import com.example.ui.components.AltButton
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.LabeledField
import com.example.ui.components.NoticeBanner
import com.example.ui.components.PanelCard
import com.example.ui.components.PrimaryButton
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InkHeading
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SurfaceIconBg

@Composable
fun AgreementsScreen(
    agreements: List<AgreementEntity>,
    editing: AgreementEntity?,
    onSave: (AgreementEntity) -> Unit,
    onCancelEdit: () -> Unit,
    onStartEdit: (AgreementEntity) -> Unit,
    onDelete: (AgreementEntity) -> Unit,
    onWhatsApp: (AgreementEntity) -> Unit,
    onPhoto: (AgreementEntity) -> Unit,
    onPdf: (AgreementEntity) -> Unit,
    onPreview: (AgreementEntity) -> Unit,
) {
    val strings = LocalAppStrings.current
    val today = remember { Formatters.todayIso() }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var witness by remember { mutableStateOf("") }
    var trees by remember { mutableStateOf("") }
    var years by remember { mutableStateOf("1") }
    var paymentMode by remember { mutableStateOf("Cash") }
    var date by remember { mutableStateOf(today) }
    var expiry by remember { mutableStateOf(Formatters.plusYearsIso(today, 1)) }
    var total by remember { mutableStateOf("") }
    var advance by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun resetForm() {
        name = ""
        phone = ""
        village = ""
        witness = ""
        trees = ""
        years = "1"
        paymentMode = "Cash"
        date = today
        expiry = Formatters.plusYearsIso(today, 1)
        total = ""
        advance = ""
        notes = ""
        errorMsg = null
    }

    LaunchedEffect(editing) {
        if (editing != null) {
            name = editing.name
            phone = editing.phone
            village = editing.village
            witness = editing.witness
            trees = if (editing.trees > 0) editing.trees.toString() else ""
            years = editing.years.toString()
            paymentMode = editing.paymentMode
            date = editing.date
            expiry = editing.expiry
            total = editing.total.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }
            advance = if (editing.advance > 0) {
                editing.advance.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }
            } else {
                ""
            }
            notes = editing.notes
            errorMsg = null
        }
    }

    val previewBalance = ((total.toDoubleOrNull() ?: 0.0) - (advance.toDoubleOrNull() ?: 0.0)).coerceAtLeast(0.0)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PanelCard {
            Text(
                text = if (editing != null) "${strings.editAgreement} (#${editing.billNo})" else strings.newAgreement,
                style = MaterialTheme.typography.titleLarge,
                color = InkHeading,
            )
            Spacer(Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LabeledField(
                    label = strings.farmerNameReq,
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    testTag = "agreement_name_input",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabeledField(
                        label = strings.mobileNumber,
                        value = phone,
                        onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' } },
                        keyboardType = KeyboardType.Phone,
                        modifier = Modifier.weight(1f),
                        testTag = "agreement_phone_input",
                    )
                    LabeledField(
                        label = strings.villageAddress,
                        value = village,
                        onValueChange = { village = it },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabeledField(
                        label = strings.witnessName,
                        value = witness,
                        onValueChange = { witness = it },
                        modifier = Modifier.weight(1f),
                    )
                    LabeledField(
                        label = strings.numTrees,
                        value = trees,
                        onValueChange = { trees = it.filter(Char::isDigit) },
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabeledField(
                        label = strings.periodYears,
                        value = years,
                        onValueChange = {
                            val cleaned = it.filter(Char::isDigit)
                            years = cleaned
                            cleaned.toIntOrNull()?.let { yr ->
                                if (yr in 1..30) expiry = Formatters.plusYearsIso(date, yr)
                            }
                        },
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.paymentMode,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Cash", "PhonePe").forEach { mode ->
                                FilterChip(
                                    selected = paymentMode == mode,
                                    onClick = { paymentMode = mode },
                                    label = { Text(mode, style = MaterialTheme.typography.labelMedium) },
                                    leadingIcon = if (paymentMode == mode) {
                                        { Icon(Icons.Filled.Check, contentDescription = null, tint = EmeraldDark) }
                                    } else null,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SurfaceIconBg,
                                        selectedLabelColor = EmeraldDark,
                                    ),
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DatePickerField(
                        label = strings.agreementDateReq,
                        isoDate = date,
                        onDateSelected = { picked ->
                            date = picked
                            years.toIntOrNull()?.let { yr ->
                                if (yr in 1..30) expiry = Formatters.plusYearsIso(picked, yr)
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    DatePickerField(
                        label = strings.expiryDateReq,
                        isoDate = expiry,
                        onDateSelected = { expiry = it },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabeledField(
                        label = strings.totalAmountReq,
                        value = total,
                        onValueChange = { total = it; errorMsg = null },
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f),
                        testTag = "agreement_total_input",
                    )
                    LabeledField(
                        label = strings.advanceAmount,
                        value = advance,
                        onValueChange = { advance = it },
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f),
                        testTag = "agreement_advance_input",
                    )
                }
                LabeledField(
                    label = strings.notesTerms,
                    value = notes,
                    onValueChange = { notes = it },
                    singleLine = false,
                    minLines = 2,
                )

                NoticeBanner(text = "${strings.remainingBalance}: ${Formatters.money(previewBalance)}")

                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(
                        text = if (editing != null) strings.updateAgreement else strings.saveAgreement,
                        testTag = "save_agreement_btn",
                        onClick = {
                            val totalNum = total.toDoubleOrNull()
                            when {
                                name.isBlank() -> errorMsg = "Please enter farmer name."
                                totalNum == null || totalNum < 0.0 -> errorMsg = "Please enter a valid total amount."
                                else -> {
                                    val entity = AgreementEntity(
                                        id = editing?.id ?: 0L,
                                        billNo = editing?.billNo ?: "",
                                        name = name.trim(),
                                        phone = phone.trim(),
                                        village = village.trim(),
                                        witness = witness.trim(),
                                        trees = trees.toIntOrNull() ?: 0,
                                        years = years.toIntOrNull() ?: 1,
                                        paymentMode = paymentMode,
                                        date = date,
                                        expiry = expiry,
                                        total = totalNum,
                                        advance = (advance.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                        notes = notes.trim(),
                                        createdAt = editing?.createdAt ?: System.currentTimeMillis(),
                                    )
                                    onSave(entity)
                                    resetForm()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    AltButton(
                        text = if (editing != null) strings.cancel else strings.clear,
                        onClick = {
                            if (editing != null) onCancelEdit()
                            resetForm()
                        },
                    )
                }
            }
        }

        PanelCard {
            Text(
                text = "${strings.savedAgreements} (${agreements.size})",
                style = MaterialTheme.typography.titleLarge,
                color = InkHeading,
            )
            if (agreements.isEmpty()) {
                EmptyStateBox(
                    icon = Icons.Filled.Description,
                    message = strings.noAgreementsYet,
                )
            } else {
                agreements.forEachIndexed { idx, item ->
                    if (idx > 0) HorizontalDivider(color = DividerSubtle)
                    AgreementRowCard(
                        agreement = item,
                        onWhatsApp = { onWhatsApp(item) },
                        onPhoto = { onPhoto(item) },
                        onPdf = { onPdf(item) },
                        onPreview = { onPreview(item) },
                        onEdit = { onStartEdit(item) },
                        onDelete = { onDelete(item) },
                    )
                }
            }
        }
    }
}
