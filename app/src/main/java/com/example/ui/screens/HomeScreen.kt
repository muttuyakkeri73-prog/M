package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Formatters
import com.example.data.LocalAppStrings
import com.example.ui.ActivityEntry
import com.example.ui.ActivityKind
import com.example.ui.AppPage
import com.example.ui.MainUiState
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.PanelCard
import com.example.ui.components.PillBadge
import com.example.ui.theme.BorderSage
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldEyebrow
import com.example.ui.theme.InkHeading
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkOnDarkSub
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceIconBg

@Composable
fun HomeScreen(
    state: MainUiState,
    onNavigate: (AppPage) -> Unit,
) {
    val strings = LocalAppStrings.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Adaptive 2x2 or 4-column KPI stats grid
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 520.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatCard(
                        icon = Icons.Filled.Description,
                        label = strings.statAgreements,
                        value = Formatters.count(state.totalAgreements),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppPage.AGREEMENTS) },
                    )
                    StatCard(
                        icon = Icons.Filled.Group,
                        label = strings.statFarmers,
                        value = Formatters.count(state.uniqueFarmers),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppPage.FARMER_SEARCH) },
                    )
                    StatCard(
                        icon = Icons.Filled.RadioButtonChecked,
                        label = strings.statCoconuts,
                        value = Formatters.count(state.totalCoconuts),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppPage.STOCK) },
                    )
                    StatCard(
                        icon = Icons.Filled.CurrencyRupee,
                        label = strings.statAdvance,
                        value = Formatters.money(state.combinedAdvanceTotal),
                        isHighlighted = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppPage.ADVANCE) },
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatCard(
                            icon = Icons.Filled.Description,
                            label = strings.statAgreements,
                            value = Formatters.count(state.totalAgreements),
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(AppPage.AGREEMENTS) },
                        )
                        StatCard(
                            icon = Icons.Filled.Group,
                            label = strings.statFarmers,
                            value = Formatters.count(state.uniqueFarmers),
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(AppPage.FARMER_SEARCH) },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatCard(
                            icon = Icons.Filled.RadioButtonChecked,
                            label = strings.statCoconuts,
                            value = Formatters.count(state.totalCoconuts),
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(AppPage.STOCK) },
                        )
                        StatCard(
                            icon = Icons.Filled.CurrencyRupee,
                            label = strings.statAdvance,
                            value = Formatters.money(state.combinedAdvanceTotal),
                            isHighlighted = true,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(AppPage.ADVANCE) },
                        )
                    }
                }
            }
        }

        // Quick Actions section heading
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = strings.eyebrowWorkspace,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        color = GoldEyebrow,
                    )
                    Text(
                        text = strings.quickActions,
                        style = MaterialTheme.typography.titleLarge,
                        color = InkHeading,
                    )
                }
                TextButton(onClick = { onNavigate(AppPage.MORE) }) {
                    Text(
                        text = strings.allToolsArrow,
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldPrimary,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            val tiles = listOf(
                Triple(strings.tileAgreements, Icons.Filled.Description, AppPage.AGREEMENTS),
                Triple(strings.tileAdvanceCutting, Icons.Filled.AccountBalanceWallet, AppPage.ADVANCE),
                Triple(strings.tileLabourAdv, Icons.Filled.Engineering, AppPage.LABOUR),
                Triple(strings.tileSearch, Icons.Filled.Search, AppPage.FARMER_SEARCH),
                Triple(strings.tileStock, Icons.Filled.Inventory2, AppPage.STOCK),
                Triple(strings.tileSummary, Icons.Filled.BarChart, AppPage.REPORTS),
            )
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                tiles.chunked(3).forEach { rowTiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        rowTiles.forEach { (label, icon, page) ->
                            QuickActionTile(
                                label = label,
                                icon = icon,
                                modifier = Modifier.weight(1f),
                                testTag = "tile_${page.name.lowercase()}",
                                onClick = { onNavigate(page) },
                            )
                        }
                    }
                }
            }
        }

        // Recent Activity card
        PanelCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = strings.eyebrowUpdates,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        color = GoldEyebrow,
                    )
                    Text(
                        text = strings.recentActivity,
                        style = MaterialTheme.typography.titleLarge,
                        color = InkHeading,
                    )
                }
                TextButton(onClick = { onNavigate(AppPage.RECENT_AGREEMENTS) }) {
                    Text(
                        text = strings.viewAllArrow,
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldPrimary,
                    )
                }
            }
            if (state.recentActivity.isEmpty()) {
                EmptyStateBox(
                    icon = Icons.Filled.History,
                    message = strings.noRecentActivity,
                )
            } else {
                Spacer(Modifier.height(4.dp))
                state.recentActivity.forEachIndexed { idx, entry ->
                    if (idx > 0) HorizontalDivider(color = DividerSubtle)
                    ActivityRow(entry)
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isHighlighted) Color.Transparent else SurfaceCard,
        border = BorderStroke(1.dp, if (isHighlighted) EmeraldDark else BorderSage),
        shadowElevation = 2.dp,
        modifier = modifier.height(98.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .let {
                    if (isHighlighted) {
                        it.background(Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary)))
                    } else {
                        it
                    }
                }
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Column(verticalArrangement = Arrangement.Center) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isHighlighted) Color.White.copy(alpha = 0.14f) else SurfaceIconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isHighlighted) GoldAccent else EmeraldPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isHighlighted) InkOnDarkSub else InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isHighlighted) Color.White else InkHeading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSage),
        shadowElevation = 1.dp,
        modifier = modifier
            .height(94.dp)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFECF7F0), Color(0xFFF9F3E3)),
                        )
                    )
                    .border(1.dp, BorderSage, RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = InkHeading,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ActivityRow(entry: ActivityEntry) {
    val icon = when (entry.kind) {
        ActivityKind.AGREEMENT -> Icons.Filled.Description
        ActivityKind.ADVANCE -> Icons.Filled.AccountBalanceWallet
        ActivityKind.CUTTING -> Icons.Filled.Inventory2
        ActivityKind.LABOUR -> Icons.Filled.Engineering
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(SurfaceIconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(entry.title, style = MaterialTheme.typography.titleSmall, color = InkHeading)
            Text(
                entry.detail,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        PillBadge(text = entry.date)
    }
}
