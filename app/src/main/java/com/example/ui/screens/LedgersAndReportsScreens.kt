package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AgreementEntity
import com.example.data.CuttingEntity
import com.example.data.FarmerAdvanceEntity
import com.example.data.Formatters
import com.example.data.LabourAdvanceEntity
import com.example.data.LocalAppStrings
import com.example.ui.MainUiState
import com.example.ui.components.AgreementRowCard
import com.example.ui.components.AltButton
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.LabeledField
import com.example.ui.components.PageBannerHeader
import com.example.ui.components.PanelCard
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryButton
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.InkHeading
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary

@Composable
fun LabourAdvanceScreen(
    records: List<LabourAdvanceEntity>,
    onSave: (name: String, amount: Double, date: String, remarks: String) -> Unit,
    onDelete: (LabourAdvanceEntity) -> Unit,
) {
    val strings = LocalAppStrings.current
    AdvanceEntryLedgerScreen(
        title = strings.labourAdvance,
        nameLabel = strings.labourNameReq,
        listTitle = strings.labourRecordsTitle,
        emptyIcon = Icons.Filled.Engineering,
        rows = records.map { Triple(it.id, it.name, "${Formatters.formatDate(it.date)}${if (it.remarks.isNotBlank()) " · ${it.remarks}" else ""}") to it.amount },
        onSave = onSave,
        onDeleteById = { id -> records.firstOrNull { it.id == id }?.let(onDelete) },
    )
}

@Composable
fun FarmerAdvanceScreen(
    records: List<FarmerAdvanceEntity>,
    onSave: (name: String, amount: Double, date: String, remarks: String) -> Unit,
    onDelete: (FarmerAdvanceEntity) -> Unit,
) {
    val strings = LocalAppStrings.current
    AdvanceEntryLedgerScreen(
        title = strings.farmerAdvance,
        nameLabel = strings.farmerNameReq,
        listTitle = strings.farmerRecordsTitle,
        emptyIcon = Icons.Filled.AccountBalanceWallet,
        rows = records.map { Triple(it.id, it.name, "${Formatters.formatDate(it.date)}${if (it.remarks.isNotBlank()) " · ${it.remarks}" else ""}") to it.amount },
        onSave = onSave,
        onDeleteById = { id -> records.firstOrNull { it.id == id }?.let(onDelete) },
    )
}

@Composable
private fun AdvanceEntryLedgerScreen(
    title: String,
    nameLabel: String,
    listTitle: String,
    emptyIcon: androidx.compose.ui.graphics.vector.ImageVector,
    rows: List<Pair<Triple<Long, String, String>, Double>>,
    onSave: (name: String, amount: Double, date: String, remarks: String) -> Unit,
    onDeleteById: (Long) -> Unit,
) {
    val strings = LocalAppStrings.current
    val today = remember { Formatters.todayIso() }
    var name by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(today) }
    var amount by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    PanelCard {
        Text(title, style = MaterialTheme.typography.titleLarge, color = InkHeading)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LabeledField(label = nameLabel, value = name, onValueChange = { name = it; errorMsg = null })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DatePickerField(
                    label = strings.dateReq,
                    isoDate = date,
                    onDateSelected = { date = it },
                    modifier = Modifier.weight(1f),
                )
                LabeledField(
                    label = strings.amountReq,
                    value = amount,
                    onValueChange = { amount = it; errorMsg = null },
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f),
                )
            }
            LabeledField(label = strings.remarks, value = remarks, onValueChange = { remarks = it })
            if (errorMsg != null) {
                Text(errorMsg.orEmpty(), style = MaterialTheme.typography.bodySmall, color = DangerRed)
            }
            PrimaryButton(
                text = strings.saveRecord,
                onClick = {
                    val amt = amount.toDoubleOrNull()
                    when {
                        name.isBlank() -> errorMsg = "Please enter a name."
                        amt == null || amt <= 0.0 -> errorMsg = "Please enter a valid amount."
                        else -> {
                            onSave(name.trim(), amt, date, remarks.trim())
                            name = ""
                            amount = ""
                            remarks = ""
                            errorMsg = null
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(listTitle, style = MaterialTheme.typography.titleMedium, color = InkHeading)
        if (rows.isEmpty()) {
            EmptyStateBox(icon = emptyIcon, message = strings.noRecordsYet)
        } else {
            rows.forEachIndexed { idx, (meta, amt) ->
                if (idx > 0) HorizontalDivider(color = DividerSubtle)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(meta.second, style = MaterialTheme.typography.titleSmall, color = InkHeading)
                        Text(meta.third, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        Text(
                            Formatters.money(amt),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkPrimary,
                        )
                    }
                    IconButton(onClick = { onDeleteById(meta.first) }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = strings.delete, tint = DangerRed)
                    }
                }
            }
        }
    }
}

@Composable
fun FarmerSearchScreen(
    state: MainUiState,
) {
    val strings = LocalAppStrings.current
    var query by remember { mutableStateOf("") }

    val results = remember(state.agreements, state.farmerAdvances, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) return@remember emptyList()
        buildList {
            state.agreements.filter {
                it.name.lowercase().contains(q) ||
                    it.phone.lowercase().contains(q) ||
                    it.village.lowercase().contains(q)
            }.forEach {
                add(Triple("Agreement", it.name, "${Formatters.formatDate(it.date)} · Bill #${it.billNo}") to it.total)
            }
            state.farmerAdvances.filter {
                it.name.lowercase().contains(q) || it.remarks.lowercase().contains(q)
            }.forEach {
                add(Triple("Advance", it.name, "${Formatters.formatDate(it.date)}${if (it.remarks.isNotBlank()) " · ${it.remarks}" else ""}") to it.amount)
            }
        }
    }

    PanelCard {
        Text(strings.farmerSearch, style = MaterialTheme.typography.titleLarge, color = InkHeading)
        Spacer(Modifier.height(10.dp))
        LabeledField(
            label = strings.searchHint,
            value = query,
            onValueChange = { query = it },
            placeholder = strings.searchPlaceholder,
            testTag = "farmer_search_input",
        )
        Spacer(Modifier.height(10.dp))
        when {
            query.isBlank() -> EmptyStateBox(icon = Icons.Filled.Search, message = strings.searchHint)
            results.isEmpty() -> EmptyStateBox(icon = Icons.Filled.Search, message = strings.noMatches)
            else -> results.forEachIndexed { idx, (meta, amt) ->
                if (idx > 0) HorizontalDivider(color = DividerSubtle)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(meta.second, style = MaterialTheme.typography.titleSmall, color = InkHeading)
                        Text("${meta.first} · ${meta.third}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                    Text(
                        Formatters.money(amt),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkHeading,
                    )
                }
            }
        }
    }
}

@Composable
fun CoconutStockScreen(
    cuttingEntries: List<CuttingEntity>,
    onAddCuttingClick: () -> Unit,
    onDeleteCutting: (CuttingEntity) -> Unit,
) {
    val strings = LocalAppStrings.current
    val totalCoconuts = cuttingEntries.sumOf { it.count }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageBannerHeader(
            icon = Icons.Filled.Inventory2,
            title = strings.coconutStock,
            subtitle = strings.coconutStockDesc,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PanelCard(modifier = Modifier.weight(1f)) {
                Text(strings.totalRecordedCoconuts, style = MaterialTheme.typography.labelMedium, color = InkMuted)
                Spacer(Modifier.height(4.dp))
                Text(
                    Formatters.count(totalCoconuts),
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkHeading,
                )
            }
            PanelCard(modifier = Modifier.weight(1f)) {
                Text(strings.cuttingEntries, style = MaterialTheme.typography.labelMedium, color = InkMuted)
                Spacer(Modifier.height(4.dp))
                Text(
                    Formatters.count(cuttingEntries.size),
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkHeading,
                )
            }
        }

        PanelCard {
            Text(strings.stockHistory, style = MaterialTheme.typography.titleLarge, color = InkHeading)
            if (cuttingEntries.isEmpty()) {
                EmptyStateBox(icon = Icons.Filled.Inventory2, message = strings.noCuttingYet)
            } else {
                cuttingEntries.forEachIndexed { idx, item ->
                    if (idx > 0) HorizontalDivider(color = DividerSubtle)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.farmer, style = MaterialTheme.typography.titleSmall, color = InkHeading)
                            Text(Formatters.formatDate(item.date), style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PillBadge(text = "${Formatters.count(item.count)} ${strings.coconutsUnit}")
                            IconButton(onClick = { onDeleteCutting(item) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = strings.delete, tint = DangerRed)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            PrimaryButton(
                text = strings.addCuttingEntry,
                onClick = onAddCuttingClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun AccountSummaryScreen(
    state: MainUiState,
    onExportJson: () -> Unit,
    onRestoreJson: () -> Unit,
    onExportPdf: () -> Unit,
) {
    val strings = LocalAppStrings.current
    PanelCard {
        Text(strings.accountSummary, style = MaterialTheme.typography.titleLarge, color = InkHeading)
        Spacer(Modifier.height(8.dp))
        SummaryRow(strings.agreementTotal, Formatters.money(state.agreementTotalAmount))
        SummaryRow(strings.agreementAdvance, Formatters.money(state.agreementAdvanceAmount))
        SummaryRow(strings.agreementBalance, Formatters.money(state.agreementBalanceAmount))
        SummaryRow(strings.farmerAdvances, Formatters.money(state.farmerAdvanceTotal))
        SummaryRow(strings.labourAdvances, Formatters.money(state.labourAdvanceTotal), showDivider = false)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AltButton(text = strings.exportJson, onClick = onExportJson, modifier = Modifier.weight(1f))
            AltButton(text = strings.restoreBackup, onClick = onRestoreJson, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        PrimaryButton(text = strings.printPdfReport, onClick = onExportPdf, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun SummaryRow(label: String, value: String, showDivider: Boolean = true) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
        Text(value, style = MaterialTheme.typography.titleMedium, color = InkHeading)
    }
    if (showDivider) HorizontalDivider(color = DividerSubtle)
}

@Composable
fun PaymentHistoryScreen(
    state: MainUiState,
) {
    val strings = LocalAppStrings.current
    val items = remember(state.agreements, state.farmerAdvances) {
        buildList {
            state.agreements.filter { it.advance > 0.0 }.forEach {
                add(Triple(it.name, "Agreement advance · ${it.paymentMode} · ${Formatters.formatDate(it.date)}", it.date) to it.advance)
            }
            state.farmerAdvances.forEach {
                val rem = if (it.remarks.isNotBlank()) " (${it.remarks})" else ""
                add(Triple(it.name, "Farmer advance$rem · ${Formatters.formatDate(it.date)}", it.date) to it.amount)
            }
        }.sortedByDescending { it.first.third }
    }

    PanelCard {
        Text(strings.paymentHistory, style = MaterialTheme.typography.titleLarge, color = InkHeading)
        Text(strings.paymentHistoryDesc, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        Spacer(Modifier.height(8.dp))
        if (items.isEmpty()) {
            EmptyStateBox(icon = Icons.Filled.AccountBalanceWallet, message = strings.noRecordsYet)
        } else {
            items.forEachIndexed { idx, (meta, amt) ->
                if (idx > 0) HorizontalDivider(color = DividerSubtle)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(meta.first, style = MaterialTheme.typography.titleSmall, color = InkHeading)
                        Text(meta.second, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                    Text(Formatters.money(amt), style = MaterialTheme.typography.titleSmall, color = InkHeading)
                }
            }
        }
    }
}

@Composable
fun RecentAgreementsScreen(
    agreements: List<AgreementEntity>,
    onWhatsApp: (AgreementEntity) -> Unit,
    onPhoto: (AgreementEntity) -> Unit,
    onPdf: (AgreementEntity) -> Unit,
    onPreview: (AgreementEntity) -> Unit,
    onEdit: (AgreementEntity) -> Unit,
    onDelete: (AgreementEntity) -> Unit,
) {
    val strings = LocalAppStrings.current
    PanelCard {
        Text(strings.recentAgreements, style = MaterialTheme.typography.titleLarge, color = InkHeading)
        Text(strings.recentAgreementsDesc, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        if (agreements.isEmpty()) {
            EmptyStateBox(icon = Icons.Filled.Description, message = strings.noAgreementsYet)
        } else {
            agreements.take(15).forEachIndexed { idx, item ->
                if (idx > 0) HorizontalDivider(color = DividerSubtle)
                AgreementRowCard(
                    agreement = item,
                    onWhatsApp = { onWhatsApp(item) },
                    onPhoto = { onPhoto(item) },
                    onPdf = { onPdf(item) },
                    onPreview = { onPreview(item) },
                    onEdit = { onEdit(item) },
                    onDelete = { onDelete(item) },
                )
            }
        }
    }
}

@Composable
fun SeparateListsScreen(
    state: MainUiState,
    onWhatsApp: (AgreementEntity) -> Unit,
    onPhoto: (AgreementEntity) -> Unit,
    onPdf: (AgreementEntity) -> Unit,
    onPreview: (AgreementEntity) -> Unit,
    onEditAgreement: (AgreementEntity) -> Unit,
    onDeleteAgreement: (AgreementEntity) -> Unit,
    onDeleteFarmerAdv: (FarmerAdvanceEntity) -> Unit,
    onDeleteLabourAdv: (LabourAdvanceEntity) -> Unit,
) {
    val strings = LocalAppStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PanelCard {
            Text(strings.separateLists, style = MaterialTheme.typography.titleLarge, color = InkHeading)
            Text(strings.separateListsDesc, style = MaterialTheme.typography.bodySmall, color = InkMuted)
            Spacer(Modifier.height(10.dp))
            Text(strings.savedAgreements, style = MaterialTheme.typography.titleMedium, color = InkHeading)
            if (state.agreements.isEmpty()) {
                EmptyStateBox(icon = Icons.Filled.Description, message = strings.noAgreementsYet)
            } else {
                state.agreements.forEachIndexed { idx, item ->
                    if (idx > 0) HorizontalDivider(color = DividerSubtle)
                    AgreementRowCard(
                        agreement = item,
                        onWhatsApp = { onWhatsApp(item) },
                        onPhoto = { onPhoto(item) },
                        onPdf = { onPdf(item) },
                        onPreview = { onPreview(item) },
                        onEdit = { onEditAgreement(item) },
                        onDelete = { onDeleteAgreement(item) },
                    )
                }
            }
        }

        PanelCard {
            Text(strings.farmerRecordsTitle, style = MaterialTheme.typography.titleMedium, color = InkHeading)
            if (state.farmerAdvances.isEmpty()) {
                EmptyStateBox(icon = Icons.Filled.AccountBalanceWallet, message = strings.noRecordsYet)
            } else {
                state.farmerAdvances.forEachIndexed { idx, item ->
                    if (idx > 0) HorizontalDivider(color = DividerSubtle)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall, color = InkHeading)
                            Text("${Formatters.formatDate(item.date)} · ${Formatters.money(item.amount)}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                        IconButton(onClick = { onDeleteFarmerAdv(item) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = strings.delete, tint = DangerRed)
                        }
                    }
                }
            }
        }

        PanelCard {
            Text(strings.labourRecordsTitle, style = MaterialTheme.typography.titleMedium, color = InkHeading)
            if (state.labourAdvances.isEmpty()) {
                EmptyStateBox(icon = Icons.Filled.Engineering, message = strings.noRecordsYet)
            } else {
                state.labourAdvances.forEachIndexed { idx, item ->
                    if (idx > 0) HorizontalDivider(color = DividerSubtle)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall, color = InkHeading)
                            Text("${Formatters.formatDate(item.date)} · ${Formatters.money(item.amount)}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                        IconButton(onClick = { onDeleteLabourAdv(item) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = strings.delete, tint = DangerRed)
                        }
                    }
                }
            }
        }
    }
}
