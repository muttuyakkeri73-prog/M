package com.example.ui.components

import android.app.DatePickerDialog
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AgreementEntity
import com.example.data.BusinessProfileEntity
import com.example.data.Formatters
import com.example.data.LocalAppStrings
import com.example.ui.AppPage
import com.example.ui.ExpiringAgreement
import com.example.ui.theme.BorderInput
import com.example.ui.theme.BorderSage
import com.example.ui.theme.DangerBadge
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSoftBg
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldNavActive
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InkHeading
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkOnDarkSub
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSoft
import com.example.ui.theme.NoticeBgEnd
import com.example.ui.theme.NoticeBgStart
import com.example.ui.theme.NoticeBorder
import com.example.ui.theme.PillGreenBg
import com.example.ui.theme.SurfaceAltBtnEnd
import com.example.ui.theme.SurfaceAltBtnStart
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceHeroEnd
import com.example.ui.theme.SurfaceHeroMid
import com.example.ui.theme.SurfaceHeroStart
import com.example.ui.theme.SurfaceIconBg
import java.util.Calendar

@Composable
fun BrandedTopHeader(
    profile: BusinessProfileEntity,
    expiringCount: Int,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onBellClick: () -> Unit,
    onBrandClick: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val shortBrand = remember(profile.businessName) {
        profile.businessName.substringBefore("–").substringBefore("-").trim()
            .ifBlank { "Coconut Traders" }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(EmeraldDeep, EmeraldPrimary, EmeraldDark),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 400f),
                )
            )
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
    ) {
        // Subtle radial glow ornament
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(EmeraldGlow.copy(alpha = 0.32f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.22f),
                    radius = size.width * 0.36f,
                ),
                center = Offset(size.width * 0.88f, size.height * 0.22f),
                radius = size.width * 0.36f,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onBrandClick)
                        .padding(end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Eco,
                            contentDescription = "Coconut Traders logo",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = shortBrand,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = InkOnDarkSub,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = profile.address,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkOnDarkSub,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Header actions: 48dp touch targets
                HeaderIconAction(
                    icon = Icons.Filled.Person,
                    contentDescription = strings.businessProfile,
                    testTag = "header_profile_btn",
                    onClick = onProfileClick,
                )
                HeaderIconAction(
                    icon = Icons.Filled.Settings,
                    contentDescription = strings.settingsBackup,
                    testTag = "header_settings_btn",
                    onClick = onSettingsClick,
                )
                Box {
                    HeaderIconAction(
                        icon = Icons.Filled.Notifications,
                        contentDescription = strings.remindersTitle,
                        testTag = "header_bell_btn",
                        onClick = onBellClick,
                    )
                    if (expiringCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-3).dp, y = 4.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(DangerBadge)
                                .border(1.5.dp, EmeraldDark, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (expiringCount > 9) "9+" else expiringCount.toString(),
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Hero greeting strip inside bottom curve of header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(SurfaceHeroStart, SurfaceHeroMid, SurfaceHeroEnd),
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.welcomeBack,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                        ),
                        color = InkSoft,
                    )
                    Text(
                        text = profile.ownerName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkHeading,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = strings.bizMgmt,
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted,
                    )
                }
                CoconutEmblemCanvas(modifier = Modifier.size(54.dp))
            }
        }
    }
}

@Composable
private fun HeaderIconAction(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .testTag(testTag)
            .semantics { this.contentDescription = contentDescription },
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
fun CoconutEmblemCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h * 0.56f
        val r = w * 0.34f

        // Soft shadow ring
        drawCircle(
            color = EmeraldPrimary.copy(alpha = 0.12f),
            radius = r * 1.15f,
            center = Offset(cx, cy),
        )
        // Outer coconut shell
        drawCircle(
            color = EmeraldPrimary,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.065f),
        )
        // Stem and crown leaves
        drawLine(
            color = EmeraldPrimary,
            start = Offset(cx, cy - r),
            end = Offset(cx, h * 0.08f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = EmeraldPrimary,
            start = Offset(cx, cy - r * 0.92f),
            end = Offset(cx - r * 0.65f, h * 0.16f),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = EmeraldPrimary,
            start = Offset(cx, cy - r * 0.92f),
            end = Offset(cx + r * 0.65f, h * 0.16f),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round,
        )
        // Characteristic 3 coconut eyes
        drawCircle(color = EmeraldPrimary, radius = w * 0.045f, center = Offset(cx - r * 0.28f, cy - r * 0.18f))
        drawCircle(color = EmeraldPrimary, radius = w * 0.045f, center = Offset(cx + r * 0.28f, cy - r * 0.18f))
        drawCircle(color = EmeraldPrimary, radius = w * 0.045f, center = Offset(cx, cy + r * 0.16f))
    }
}

@Composable
fun CoconutBottomNav(
    currentPage: AppPage,
    onSelect: (AppPage) -> Unit,
) {
    val strings = LocalAppStrings.current
    val items = listOf(
        Triple(AppPage.HOME, strings.navHome, Icons.Filled.Home to Icons.Outlined.Home),
        Triple(AppPage.AGREEMENTS, strings.navAgreements, Icons.Filled.Description to Icons.Outlined.Description),
        Triple(AppPage.ADVANCE, strings.navAdvance, Icons.Filled.AccountBalanceWallet to Icons.Outlined.AccountBalanceWallet),
        Triple(AppPage.BILLS, strings.navBills, Icons.AutoMirrored.Filled.ReceiptLong to Icons.AutoMirrored.Outlined.ReceiptLong),
        Triple(AppPage.MORE, strings.navMore, Icons.Filled.Menu to Icons.Outlined.Menu),
    )

    val activeTab = when {
        currentPage.isBottomTab -> currentPage
        else -> AppPage.MORE
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(EmeraldDeep, EmeraldDark, EmeraldPrimary),
                )
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column {
            HorizontalDivider(color = Color.White.copy(alpha = 0.14f), thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items.forEach { (page, label, icons) ->
                    val isActive = activeTab == page
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isActive) {
                                    Brush.linearGradient(listOf(EmeraldNavActive, EmeraldPrimary))
                                } else {
                                    Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable(
                                onClick = { onSelect(page) },
                            )
                            .testTag("nav_${page.name.lowercase()}")
                            .padding(vertical = 8.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                imageVector = if (isActive) icons.first else icons.second,
                                contentDescription = label,
                                tint = if (isActive) Color.White else InkOnDarkSub,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isActive) Color.White else InkOnDarkSub,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PanelCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSage),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun PageBannerHeader(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldMid)))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkOnDarkSub,
                )
            }
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(48.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = EmeraldPrimary,
            contentColor = Color.White,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun AltButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String? = null,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderSage),
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(SurfaceAltBtnStart, SurfaceAltBtnEnd)))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = EmeraldDark, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun DangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DangerRed,
            contentColor = Color.White,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun NoticeBanner(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(NoticeBgStart, NoticeBgEnd)))
            .border(1.dp, NoticeBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = InkPrimary,
        )
    }
}

@Composable
fun EmptyStateBox(
    icon: ImageVector,
    message: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceIconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
        )
    }
}

@Composable
fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
    testTag: String? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = InkPrimary,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { if (placeholder.isNotBlank()) Text(placeholder, color = InkMuted) },
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(11.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = BorderInput,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = InkPrimary,
                unfocusedTextColor = InkPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .let { if (testTag != null) it.testTag(testTag) else it },
        )
    }
}

@Composable
fun DatePickerField(
    label: String,
    isoDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    val context = LocalContext.current
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = InkPrimary,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Surface(
            onClick = {
                val cal = Formatters.parseIsoDate(isoDate) ?: Calendar.getInstance()
                DatePickerDialog(
                    context,
                    { _, y, m, d -> onDateSelected(Formatters.dateToIso(y, m, d)) },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH),
                ).show()
            },
            shape = RoundedCornerShape(11.dp),
            color = Color.White,
            border = BorderStroke(1.dp, BorderInput),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .let { if (testTag != null) it.testTag(testTag) else it },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = Formatters.formatDate(isoDate),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkPrimary,
                )
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = label,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun PillBadge(
    text: String,
    bg: Color = PillGreenBg,
    fg: Color = EmeraldPrimary,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = fg,
        )
    }
}

@Composable
fun AgreementRowCard(
    agreement: AgreementEntity,
    onWhatsApp: () -> Unit,
    onPhoto: () -> Unit,
    onPdf: () -> Unit,
    onPreview: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = LocalAppStrings.current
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
                Text(
                    text = agreement.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkHeading,
                )
                val villagePart = if (agreement.village.isNotBlank()) " · ${agreement.village}" else ""
                Text(
                    text = "Expiry: ${Formatters.formatDate(agreement.expiry)} · ${agreement.trees} ${strings.treesUnit}$villagePart",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Total ${Formatters.money(agreement.total)} · Adv ${Formatters.money(agreement.advance)} · Bal ${Formatters.money(agreement.balance)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = InkPrimary,
                )
            }
            Spacer(Modifier.width(8.dp))
            PillBadge(text = "#${agreement.billNo}")
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompactChipAction(
                label = strings.whatsapp,
                icon = Icons.Filled.Share,
                bg = EmeraldPrimary,
                fg = Color.White,
                onClick = onWhatsApp,
            )
            CompactChipAction(
                label = strings.photo,
                icon = Icons.Filled.PhotoLibrary,
                bg = SurfaceIconBg,
                fg = EmeraldDark,
                onClick = onPhoto,
            )
            CompactChipAction(
                label = strings.pdf,
                icon = Icons.Filled.PictureAsPdf,
                bg = SurfaceIconBg,
                fg = EmeraldDark,
                onClick = onPdf,
            )
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = onPreview,
                modifier = Modifier.testTag("preview_bill_${agreement.id}"),
            ) {
                Icon(Icons.Filled.Visibility, contentDescription = "Preview bill", tint = EmeraldPrimary, modifier = Modifier.size(19.dp))
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("edit_agreement_${agreement.id}"),
            ) {
                Icon(Icons.Filled.Edit, contentDescription = strings.edit, tint = InkSoft, modifier = Modifier.size(19.dp))
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_agreement_${agreement.id}"),
            ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = strings.delete, tint = DangerRed, modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
fun CompactChipAction(
    label: String,
    icon: ImageVector,
    bg: Color,
    fg: Color,
    onClick: () -> Unit,
    height: Dp = 36.dp,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(height),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = fg)
        }
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmText: String,
    cancelText: String,
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleMedium, color = InkHeading) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = InkPrimary) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) DangerRed else EmeraldPrimary,
                    contentColor = Color.White,
                ),
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(cancelText, color = InkMuted)
            }
        },
        containerColor = SurfaceCard,
        shape = RoundedCornerShape(18.dp),
    )
}

@Composable
fun NotificationsDialog(
    expiringSoon: List<ExpiringAgreement>,
    hasNotificationPerm: Boolean,
    onEnableNotifications: () -> Unit,
    onViewAgreement: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSage),
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.remindersTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkHeading,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = InkMuted)
                    }
                }
                HorizontalDivider(color = DividerSubtle)
                Spacer(Modifier.height(8.dp))
                if (expiringSoon.isEmpty()) {
                    Text(
                        text = strings.noExpiringSoon,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        expiringSoon.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onDismiss()
                                        onViewAgreement()
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.agreement.name, style = MaterialTheme.typography.titleSmall, color = InkHeading)
                                    val daysLabel = if (entry.daysLeft == 0) {
                                        strings.expiresToday
                                    } else {
                                        "${entry.daysLeft} ${strings.daysLeftSuffix}"
                                    }
                                    Text(
                                        "Expiry: ${Formatters.formatDate(entry.agreement.expiry)} · $daysLabel",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (entry.daysLeft <= 3) DangerRed else InkMuted,
                                    )
                                }
                                PillBadge(
                                    text = "#${entry.agreement.billNo}",
                                    bg = if (entry.daysLeft <= 3) DangerSoftBg else PillGreenBg,
                                    fg = if (entry.daysLeft <= 3) DangerRed else EmeraldPrimary,
                                )
                            }
                            HorizontalDivider(color = DividerSubtle)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                AltButton(
                    text = if (hasNotificationPerm) strings.notificationsEnabled else strings.enablePhoneNotifications,
                    onClick = onEnableNotifications,
                    icon = Icons.Filled.Notifications,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun BillPreviewDialog(
    agreement: AgreementEntity,
    bitmap: Bitmap,
    onSharePhoto: () -> Unit,
    onSharePdf: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            color = SurfaceCard,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldDark)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${agreement.name} · #${agreement.billNo}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFFEAF0EC))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Bill preview for ${agreement.name}",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, BorderSage, RoundedCornerShape(8.dp)),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PrimaryButton(
                        text = strings.whatsapp,
                        icon = Icons.Filled.Share,
                        onClick = onShareWhatsApp,
                        modifier = Modifier.weight(1f),
                    )
                    AltButton(
                        text = strings.photo,
                        icon = Icons.Filled.PhotoLibrary,
                        onClick = onSharePhoto,
                        modifier = Modifier.weight(1f),
                    )
                    AltButton(
                        text = strings.pdf,
                        icon = Icons.Filled.PictureAsPdf,
                        onClick = onSharePdf,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
