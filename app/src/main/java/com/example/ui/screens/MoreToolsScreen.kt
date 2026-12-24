package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LocalAppStrings
import com.example.ui.AppPage
import com.example.ui.components.PageBannerHeader
import com.example.ui.components.PanelCard
import com.example.ui.theme.BorderSage
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InkHeading
import com.example.ui.theme.SurfaceIconBg

private data class ToolShortcut(
    val page: AppPage,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun MoreToolsScreen(
    onNavigate: (AppPage) -> Unit,
) {
    val strings = LocalAppStrings.current
    val tools = listOf(
        ToolShortcut(AppPage.FARMER_ADVANCE, strings.farmerAdvance, Icons.Filled.AccountBalanceWallet),
        ToolShortcut(AppPage.LABOUR, strings.labourAdvance, Icons.Filled.Engineering),
        ToolShortcut(AppPage.FARMER_SEARCH, strings.farmerSearch, Icons.Filled.Search),
        ToolShortcut(AppPage.PAYMENT_HISTORY, strings.paymentHistory, Icons.AutoMirrored.Filled.ReceiptLong),
        ToolShortcut(AppPage.BUSINESS_PROFILE, strings.businessProfile, Icons.Filled.Person),
        ToolShortcut(AppPage.SEPARATE_LISTS, strings.separateLists, Icons.Filled.ViewList),
        ToolShortcut(AppPage.RECENT_AGREEMENTS, strings.recentAgreements, Icons.Filled.Description),
        ToolShortcut(AppPage.DOCUMENT_GALLERY, strings.documentGallery, Icons.Filled.PhotoLibrary),
        ToolShortcut(AppPage.DATA_EXPORT, strings.dataExport, Icons.Filled.FileUpload),
        ToolShortcut(AppPage.BACKUP, strings.automaticBackup, Icons.Filled.Backup),
        ToolShortcut(AppPage.DELETED, strings.deletedRecords, Icons.Filled.DeleteOutline),
        ToolShortcut(AppPage.LANGUAGE, strings.languageSettings, Icons.Filled.Language),
        ToolShortcut(AppPage.APP_LOCK, strings.appLockTitle, Icons.Filled.Fingerprint),
        ToolShortcut(AppPage.HELP, strings.helpSupport, Icons.AutoMirrored.Filled.HelpOutline),
        ToolShortcut(AppPage.UPDATE_INFO, strings.appUpdateInfo, Icons.Filled.Info),
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageBannerHeader(
            icon = Icons.Filled.BusinessCenter,
            title = strings.allToolsTitle,
            subtitle = strings.allToolsDesc,
        )

        PanelCard {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val cols = if (maxWidth >= 500.dp) 3 else 2
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    tools.chunked(cols).forEach { rowTools ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            rowTools.forEach { item ->
                                Surface(
                                    onClick = { onNavigate(item.page) },
                                    shape = RoundedCornerShape(15.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.dp, BorderSage),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(88.dp)
                                        .testTag("tool_${item.page.name.lowercase()}"),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color.White, Color(0xFFEFF9F1)),
                                                )
                                            )
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(SurfaceIconBg),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = null,
                                                tint = EmeraldPrimary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = InkHeading,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            repeat(cols - rowTools.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
