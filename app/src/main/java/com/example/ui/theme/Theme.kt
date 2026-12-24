package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CoconutLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = SurfaceIconBg,
    onPrimaryContainer = EmeraldDark,
    secondary = GoldEyebrow,
    onSecondary = Color.White,
    secondaryContainer = NoticeBgStart,
    onSecondaryContainer = InkHeading,
    tertiary = EmeraldMid,
    onTertiary = Color.White,
    background = SurfacePage,
    onBackground = InkPrimary,
    surface = SurfaceCard,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMint,
    onSurfaceVariant = InkMuted,
    outline = BorderInput,
    outlineVariant = BorderSage,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerSoftBg,
    onErrorContainer = DangerRed,
)

val CoconutShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun CoconutTradersTheme(
    isKannada: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CoconutLightColorScheme,
        typography = appTypography(isKannada),
        shapes = CoconutShapes,
        content = content,
    )
}
