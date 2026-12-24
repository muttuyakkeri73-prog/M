package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BackupSnapshotEntity
import com.example.data.BusinessProfileEntity
import com.example.data.DeletedRecordEntity
import com.example.data.Formatters
import com.example.data.LocalAppStrings
import com.example.ui.components.AltButton
import com.example.ui.components.DangerButton
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.LabeledField
import com.example.ui.components.NoticeBanner
import com.example.ui.components.PageBannerHeader
import com.example.ui.components.PanelCard
import com.example.ui.components.PrimaryButton
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InkHeading
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SurfaceIconBg

@Composable
fun BusinessProfileScreen(
    profile: BusinessProfileEntity,
    onSave: (businessName: String, ownerName: String, mobile: String, address: String) -> Unit,
) {
    val strings = LocalAppStrings.current
    var businessName by remember { mutableStateOf(profile.businessName) }
    var ownerName by remember { mutableStateOf(profile.ownerName) }
    var mobile by remember { mutableStateOf(profile.mobile) }
    var address by remember { mutableStateOf(profile.address) }

    LaunchedEffect(profile) {
        businessName = profile.businessName
        ownerName = profile.ownerName
        mobile = profile.mobile
        address = profile.address
    }

    PanelCard {
        Text(strings.businessProfile, style = MaterialTheme.typography.titleLarge, color = InkHeading)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LabeledField(label = strings.businessName, value = businessName, onValueChange = { businessName = it })
            LabeledField(label = strings.ownerName, value = ownerName, onValueChange = { ownerName = it })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LabeledField(
                    label = strings.mobileNumber,
                    value = mobile,
                    onValueChange = { mobile = it.filter { ch -> ch.isDigit() || ch == '+' } },
                    keyboardType = KeyboardType.Phone,
                    modifier = Modifier.weight(1f),
                )
                LabeledField(
                    label = strings.villageAddress,
                    value = address,
                    onValueChange = { address = it },
                    modifier = Modifier.weight(1f),
                )
            }
            PrimaryButton(
                text = strings.saveProfile,
                onClick = { onSave(businessName, ownerName, mobile, address) },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(strings.profileSyncNote, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        }
    }
}

@Composable
fun DataExportScreen(
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onExportPdf: () -> Unit,
    onRestoreJson: () -> Unit,
) {
    val strings = LocalAppStrings.current
    PanelCard {
        Text(strings.dataExport, style = MaterialTheme.typography.titleLarge, color = InkHeading)
        Text(strings.dataExportDesc, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = strings.exportCsv,
            icon = Icons.Filled.FileUpload,
            onClick = onExportCsv,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        AltButton(
            text = strings.exportJson,
            icon = Icons.Filled.Backup,
            onClick = onExportJson,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        AltButton(
            text = strings.printPdfReport,
            onClick = onExportPdf,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        AltButton(
            text = strings.restoreBackup,
            icon = Icons.Filled.Restore,
            onClick = onRestoreJson,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun BackupScreen(
    backups: List<BackupSnapshotEntity>,
    onExportJson: () -> Unit,
    onRestoreJson: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageBannerHeader(
            icon = Icons.Filled.Backup,
            title = strings.automaticBackup,
            subtitle = strings.automaticBackupDesc,
        )
        PanelCard {
            NoticeBanner(
                text = "Automatic local backup enabled · ${backups.size} of 7 recent snapshots saved.",
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(strings.savedBackupCopies, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
                Text("${backups.size}", style = MaterialTheme.typography.titleMedium, color = InkHeading)
            }
            if (backups.isNotEmpty()) {
                Text(
                    "Latest: ${Formatters.timestampDisplay(backups.first().savedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(strings.backupNote, style = MaterialTheme.typography.bodySmall, color = InkMuted)
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = strings.downloadBackupNow,
                onClick = onExportJson,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            AltButton(
                text = strings.restoreBackup,
                onClick = onRestoreJson,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun DeletedRecordsScreen(
    deletedRecords: List<DeletedRecordEntity>,
    onRestore: (DeletedRecordEntity) -> Unit,
    onPurge: (DeletedRecordEntity) -> Unit,
) {
    val strings = LocalAppStrings.current
    val agreements = deletedRecords.filter { it.deletedType == "agreements" }
    val farmerAdvs = deletedRecords.filter { it.deletedType == "farmer" }
    val others = deletedRecords.filter { it.deletedType != "agreements" && it.deletedType != "farmer" }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PanelCard {
            Text(strings.deletedRecords, style = MaterialTheme.typography.titleLarge, color = InkHeading)
            Text(strings.deletedRecordsDesc, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        }
        DeletedSectionCard(strings.deletedAgreements, agreements, onRestore, onPurge)
        DeletedSectionCard(strings.deletedFarmerAdvances, farmerAdvs, onRestore, onPurge)
        DeletedSectionCard(strings.deletedOtherRecords, others, onRestore, onPurge)
    }
}

@Composable
private fun DeletedSectionCard(
    title: String,
    items: List<DeletedRecordEntity>,
    onRestore: (DeletedRecordEntity) -> Unit,
    onPurge: (DeletedRecordEntity) -> Unit,
) {
    val strings = LocalAppStrings.current
    PanelCard {
        Text(title, style = MaterialTheme.typography.titleMedium, color = InkHeading)
        if (items.isEmpty()) {
            EmptyStateBox(icon = Icons.Filled.DeleteOutline, message = strings.noDeletedYet)
        } else {
            items.forEachIndexed { idx, rec ->
                if (idx > 0) HorizontalDivider(color = DividerSubtle)
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                ) {
                    Text(rec.displayName, style = MaterialTheme.typography.titleSmall, color = InkHeading)
                    Text(
                        "${rec.subtitle} · ${Formatters.timestampDisplay(rec.deletedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryButton(text = strings.restore, onClick = { onRestore(rec) })
                        DangerButton(text = strings.delete, onClick = { onPurge(rec) })
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    onExportJson: () -> Unit,
    onRestoreJson: () -> Unit,
    onClearAll: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenAppLock: () -> Unit,
) {
    val strings = LocalAppStrings.current
    PanelCard {
        Text(strings.settingsBackup, style = MaterialTheme.typography.titleLarge, color = InkHeading)
        Text(strings.settingsDesc, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AltButton(text = strings.languageSettings, onClick = onOpenLanguage, modifier = Modifier.weight(1f))
            AltButton(text = strings.appLockTitle, onClick = onOpenAppLock, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AltButton(text = strings.exportJson, onClick = onExportJson, modifier = Modifier.weight(1f))
            AltButton(text = strings.restoreBackup, onClick = onRestoreJson, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        DangerButton(
            text = strings.deleteAllData,
            onClick = onClearAll,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun LanguageSettingsScreen(
    currentLang: String,
    onSelectLanguage: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    PanelCard {
        Text(strings.languageSettings, style = MaterialTheme.typography.titleLarge, color = InkHeading)
        Text(strings.languageDesc, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("en" to "English", "kn" to "ಕನ್ನಡ (Kannada)").forEach { (code, label) ->
                val selected = currentLang == code
                FilterChip(
                    selected = selected,
                    onClick = { onSelectLanguage(code) },
                    label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Filled.Check, contentDescription = null, tint = EmeraldDark) }
                    } else null,
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SurfaceIconBg,
                        selectedLabelColor = EmeraldDark,
                    ),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        NoticeBanner(
            text = if (currentLang == "kn") {
                "ಕನ್ನಡ ಆಯ್ಕೆ ಮಾಡಲಾಗಿದೆ. ಆ್ಯಪ್ ಲೇಬಲ್‌ಗಳು ಕನ್ನಡಕ್ಕೆ ಬದಲಾಗಿವೆ."
            } else {
                "English selected."
            }
        )
    }
}

@Composable
fun AppLockScreen(
    isEnabled: Boolean,
    isDeviceSecure: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val strings = LocalAppStrings.current
    PanelCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Filled.Fingerprint, contentDescription = null, tint = EmeraldPrimary)
            Text(strings.appLockTitle, style = MaterialTheme.typography.titleLarge, color = InkHeading)
        }
        Spacer(Modifier.height(8.dp))
        Text(strings.appLockDesc, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        Spacer(Modifier.height(12.dp))
        NoticeBanner(
            text = when {
                !isDeviceSecure -> "Set a screen lock (PIN, Pattern, or Fingerprint) in Android Settings first to enable App Lock."
                isEnabled -> strings.appLockActive
                else -> strings.appLockOff
            }
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                strings.enableAppLock,
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = isEnabled && isDeviceSecure,
                enabled = isDeviceSecure,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary),
            )
        }
    }
}

@Composable
fun HelpSupportScreen() {
    val strings = LocalAppStrings.current
    PanelCard {
        Text(strings.helpSupport, style = MaterialTheme.typography.titleLarge, color = InkHeading)
        Spacer(Modifier.height(10.dp))
        val steps = listOf(
            "1. Add a farmer agreement in the Agreements tab and save it. Bill numbers are assigned automatically.",
            "2. Open Saved Agreements or Bills to preview and share bill photos (PNG), PDFs, or WhatsApp messages.",
            "3. Use the Advance tab to record advances and open a farmer's profile to log coconut cutting batches.",
            "4. Check the Bell icon in the header to view agreements expiring in the next 15 days.",
            "5. Export a JSON backup or Excel CSV regularly from Data Export before changing phones.",
        )
        steps.forEach { line ->
            Text(
                text = line,
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary,
                modifier = Modifier.padding(vertical = 5.dp),
            )
        }
    }
}

@Composable
fun UpdateInfoScreen(
    businessName: String,
) {
    val strings = LocalAppStrings.current
    PanelCard {
        Text(strings.appUpdateInfo, style = MaterialTheme.typography.titleLarge, color = InkHeading)
        Spacer(Modifier.height(8.dp))
        InfoRow("App", businessName)
        InfoRow("Version", "1.2.0")
        InfoRow("Storage", "On-device Room SQLite + 7 Auto Snapshots", showDivider = false)
    }
}

@Composable
private fun InfoRow(label: String, value: String, showDivider: Boolean = true) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = InkHeading)
    }
    if (showDivider) HorizontalDivider(color = DividerSubtle)
}
