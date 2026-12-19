package com.example.memorizer.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AppColors = darkColorScheme(
    primary = Color(0xFFA78BFA),
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF2E2A6B),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = CyanLight,
    onSecondary = Color(0xFF003640),
    secondaryContainer = Color(0xFF0E3A4A),
    onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = RoseLight,
    onTertiary = Color(0xFF4C0519),
    tertiaryContainer = Color(0xFF4C0519),
    onTertiaryContainer = Color(0xFFFFE4E6),
    background = BgDark,
    onBackground = TextMain,
    surface = Color(0xFF12142A),
    onSurface = TextMain,
    surfaceVariant = Color(0xFF1E1B4B),
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = BgDark,
    surfaceContainerLow = Color(0xFF0F1126),
    surfaceContainer = Color(0xFF14172F),
    surfaceContainerHigh = Color(0xFF1A1D3D),
    surfaceContainerHighest = Color(0xFF212449),
    outline = Color(0xFF6D5BA8),
    outlineVariant = Color(0xFF2E2A52),
    error = RoseLight,
    onError = Color(0xFF4C0519),
    errorContainer = Color(0xFF4C0519),
    onErrorContainer = Color(0xFFFFE4E6)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val base = Typography()

private val AppTypography = Typography(
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    labelMedium = base.labelMedium.copy(fontWeight = FontWeight.SemiBold)
)

@Composable
fun MemorizerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        shapes = AppShapes,
        typography = AppTypography,
        content = content
    )
}
