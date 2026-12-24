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
import androidx.compose.material.icons.filled.Inventory2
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
import com.example.data.CuttingEntity
import com.example.data.FarmerAdvanceEntity
import com.example.data.Formatters
import com.example.data.LocalAppStrings
import com.example.ui.components.AltButton
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.LabeledField
import com.example.ui.components.NoticeBanner
import com.example.ui.components.PanelCard
import com.example.ui.components.PrimaryButton
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.InkHeading
import com.example.ui.theme.InkMuted

@Composable
fun AdvanceScreen(
    advances: List<FarmerAdvanceEntity>,
    cuttingEntries: List<CuttingEntity>,
    selectedFarmer: String?,
    onSaveAdvance: (name: String, amount: Double, date: String, remarks: String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onCloseProfile: () -> Unit,
    onSaveCutting: (farmer: String, count: Int, date: String) -> Unit,
    onDeleteAdvance: (FarmerAdvanceEntity) -> Unit,
    onDeleteCutting: (CuttingEntity) -> Unit,
) {
    val strings = LocalAppStrings.current
    val today = remember { Formatters.todayIso() }

    var advName by remember { mutableStateOf("") }
    var advAmount by remember { mutableStateOf("") }
    var advDate by remember { mutableStateOf(today) }
    var advRemarks by remember { mutableStateOf("") }
    var advError by remember { mutableStateOf<String?>(null) }

    var cutCount by remember { mutableStateOf("") }
    var cutDate by remember { mutableStateOf(today) }
    var cutError by remember { mutableStateOf<String?>(null) }

    val farmerProfiles = remember(advances, cuttingEntries) {
        advances.groupBy { it.name.trim() }
            .filterKeys { it.isNotBlank() }
            .entries
            .map { (farmer, list) ->
                val cuts = cuttingEntries.filter { it.farmer.equals(farmer, ignoreCase = true) }
                Triple(farmer, list.sumOf { it.amount }, cuts.size to cuts.sumOf { it.count })
            }
            .sortedBy { it.first.lowercase() }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (selectedFarmer == null) {
            PanelCard {
                Text(strings.advanceGiven, style = MaterialTheme.typography.titleLarge, color = InkHeading)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabeledField(
                        label = strings.farmerNameReq,
                        value = advName,
                        onValueChange = { advName = it; advError = null },
                        testTag = "advance_name_input",
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LabeledField(
                            label = strings.amountReq,
                            value = advAmount,
                            onValueChange = { advAmount = it; advError = null },
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f),
                            testTag = "advance_amount_input",
                        )
                        DatePickerField(
                            label = strings.dateReq,
                            isoDate = advDate,
                            onDateSelected = { advDate = it },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    LabeledField(
                        label = strings.remarks,
                        value = advRemarks,
                        onValueChange = { advRemarks = it },
                    )
                    if (advError != null) {
                        Text(
                            advError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = DangerRed,
                        )
                    }
                    PrimaryButton(
                        text = strings.saveRecord,
                        testTag = "save_advance_btn",
                        onClick = {
                            val amt = advAmount.toDoubleOrNull()
                            when {
                                advName.isBlank() -> advError = "Please enter farmer name."
                                amt == null || amt <= 0.0 -> advError = "Please enter a valid amount."
                                else -> {
                                    onSaveAdvance(advName.trim(), amt, advDate, advRemarks.trim())
                                    advName = ""
                                    advAmount = ""
                                    advRemarks = ""
                                    advError = null
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            PanelCard {
                Text(strings.farmerProfiles, style = MaterialTheme.typography.titleLarge, color = InkHeading)
                Text(strings.farmerProfilesDesc, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                Spacer(Modifier.height(6.dp))
                if (farmerProfiles.isEmpty()) {
                    EmptyStateBox(
                        icon = Icons.Filled.AccountBalanceWallet,
                        message = strings.noRecordsYet,
                    )
                } else {
                    farmerProfiles.forEachIndexed { idx, (farmer, sum, cutPair) ->
                        if (idx > 0) HorizontalDivider(color = DividerSubtle)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(farmer, style = MaterialTheme.typography.titleSmall, color = InkHeading)
                                Text(
                                    "${strings.totalAdvanceLabel}: ${Formatters.money(sum)} · ${strings.cuttingEntries}: ${cutPair.first} (${Formatters.count(cutPair.second)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                )
                            }
                            PrimaryButton(
                                text = strings.openProfile,
                                onClick = { onOpenProfile(farmer) },
                            )
                        }
                    }
                }
            }
        } else {
            val farmerAdvances = advances.filter { it.name.equals(selectedFarmer, ignoreCase = true) }
            val farmerCuts = cuttingEntries.filter { it.farmer.equals(selectedFarmer, ignoreCase = true) }
            val totalAdv = farmerAdvances.sumOf { it.amount }
            val totalCut = farmerCuts.sumOf { it.count }

            PanelCard {
                AltButton(text = strings.backToFarmers, onClick = onCloseProfile)
                Spacer(Modifier.height(10.dp))
                Text("$selectedFarmer – Profile", style = MaterialTheme.typography.titleLarge, color = InkHeading)
                Spacer(Modifier.height(8.dp))
                NoticeBanner(
                    text = "${strings.totalAdvanceLabel}: ${Formatters.money(totalAdv)}\n${strings.totalCoconutsCut}: ${Formatters.count(totalCut)}",
                )
                Spacer(Modifier.height(14.dp))
                Text(strings.coconutCuttingEntry, style = MaterialTheme.typography.titleMedium, color = InkHeading)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabeledField(
                        label = strings.coconutCountReq,
                        value = cutCount,
                        onValueChange = { cutCount = it.filter(Char::isDigit); cutError = null },
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                        testTag = "cutting_count_input",
                    )
                    DatePickerField(
                        label = strings.cuttingDateReq,
                        isoDate = cutDate,
                        onDateSelected = { cutDate = it },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (cutError != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        cutError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = DangerRed,
                    )
                }
                Spacer(Modifier.height(10.dp))
                PrimaryButton(
                    text = strings.saveCuttingEntry,
                    testTag = "save_cutting_btn",
                    onClick = {
                        val cnt = cutCount.toIntOrNull()
                        if (cnt == null || cnt <= 0) {
                            cutError = "Enter a valid coconut count."
                        } else {
                            onSaveCutting(selectedFarmer, cnt, cutDate)
                            cutCount = ""
                            cutError = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            PanelCard {
                Text(strings.coconutCuttingHistory, style = MaterialTheme.typography.titleMedium, color = InkHeading)
                if (farmerCuts.isEmpty()) {
                    EmptyStateBox(icon = Icons.Filled.Inventory2, message = strings.noCuttingYet)
                } else {
                    farmerCuts.forEachIndexed { idx, cut ->
                        if (idx > 0) HorizontalDivider(color = DividerSubtle)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(
                                    "${Formatters.count(cut.count)} ${strings.coconutsUnit}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkHeading,
                                )
                                Text(Formatters.formatDate(cut.date), style = MaterialTheme.typography.bodySmall, color = InkMuted)
                            }
                            IconButton(onClick = { onDeleteCutting(cut) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = strings.delete, tint = DangerRed)
                            }
                        }
                    }
                }
            }

            PanelCard {
                Text(strings.farmerRecordsTitle, style = MaterialTheme.typography.titleMedium, color = InkHeading)
                farmerAdvances.forEachIndexed { idx, adv ->
                    if (idx > 0) HorizontalDivider(color = DividerSubtle)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(Formatters.money(adv.amount), style = MaterialTheme.typography.titleSmall, color = InkHeading)
                            val rem = if (adv.remarks.isNotBlank()) " · ${adv.remarks}" else ""
                            Text("${Formatters.formatDate(adv.date)}$rem", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                        IconButton(onClick = { onDeleteAdvance(adv) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = strings.delete, tint = DangerRed)
                        }
                    }
                }
            }
        }
    }
}
