package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AgreementEntity
import com.example.data.Formatters
import com.example.data.LocalAppStrings
import com.example.ui.components.CompactChipAction
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.LabeledField
import com.example.ui.components.PageBannerHeader
import com.example.ui.components.PanelCard
import com.example.ui.components.PillBadge
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InkHeading
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SurfaceIconBg

@Composable
fun BillsScreen(
    agreements: List<AgreementEntity>,
    isGalleryMode: Boolean = false,
    onPreview: (AgreementEntity) -> Unit,
    onPhoto: (AgreementEntity) -> Unit,
    onPdf: (AgreementEntity) -> Unit,
    onWhatsApp: (AgreementEntity) -> Unit,
) {
    val strings = LocalAppStrings.current
    var query by remember { mutableStateOf("") }

    val filtered = remember(agreements, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) agreements
        else agreements.filter {
            it.name.lowercase().contains(q) ||
                it.billNo.lowercase().contains(q) ||
                it.village.lowercase().contains(q)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageBannerHeader(
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            title = if (isGalleryMode) strings.documentGallery else strings.professionalBills,
            subtitle = if (isGalleryMode) strings.documentGalleryDesc else strings.professionalBillsDesc,
        )

        PanelCard {
            LabeledField(
                label = strings.farmerSearch,
                value = query,
                onValueChange = { query = it },
                placeholder = strings.gallerySearchPlaceholder,
                testTag = "bills_search_input",
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = strings.savedAgreementBills,
                style = MaterialTheme.typography.titleMedium,
                color = InkHeading,
            )
            if (filtered.isEmpty()) {
                EmptyStateBox(
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    message = strings.noBillsYet,
                )
            } else {
                filtered.forEachIndexed { idx, a ->
                    if (idx > 0) HorizontalDivider(color = DividerSubtle)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(a.name, style = MaterialTheme.typography.titleSmall, color = InkHeading)
                                Text(
                                    "Bill #${a.billNo} · ${Formatters.formatDate(a.date)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                )
                                Text(
                                    "Total ${Formatters.money(a.total)} · Balance ${Formatters.money(a.balance)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary,
                                )
                            }
                            PillBadge(text = "#${a.billNo}")
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CompactChipAction(
                                label = "Preview",
                                icon = Icons.Filled.Visibility,
                                bg = EmeraldPrimary,
                                fg = Color.White,
                                onClick = { onPreview(a) },
                            )
                            CompactChipAction(
                                label = strings.photo,
                                icon = Icons.Filled.PhotoLibrary,
                                bg = SurfaceIconBg,
                                fg = EmeraldDark,
                                onClick = { onPhoto(a) },
                            )
                            CompactChipAction(
                                label = strings.pdf,
                                icon = Icons.Filled.PictureAsPdf,
                                bg = SurfaceIconBg,
                                fg = EmeraldDark,
                                onClick = { onPdf(a) },
                            )
                            CompactChipAction(
                                label = strings.whatsapp,
                                icon = Icons.Filled.Share,
                                bg = SurfaceIconBg,
                                fg = EmeraldDark,
                                onClick = { onWhatsApp(a) },
                            )
                        }
                    }
                }
            }
        }
    }
}
