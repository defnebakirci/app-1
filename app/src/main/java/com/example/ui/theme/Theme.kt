package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GulerLightColorScheme = lightColorScheme(
    primary = GulerNavy,
    onPrimary = Color.White,
    primaryContainer = GulerNavySoft,
    onPrimaryContainer = GulerNavyDeep,
    secondary = GulerGold,
    onSecondary = GulerNavyDeep,
    secondaryContainer = GulerGoldSoft,
    onSecondaryContainer = GulerGoldDark,
    tertiary = GulerEmerald,
    onTertiary = Color.White,
    tertiaryContainer = GulerEmeraldSoft,
    onTertiaryContainer = GulerEmerald,
    background = SurfacePaper,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceWarm,
    onSurfaceVariant = InkSecondary,
    outline = OutlineStone,
    outlineVariant = Color(0xFFECEFF3),
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorCrimson,
)

private val GulerDarkColorScheme = darkColorScheme(
    primary = GulerGoldBright,
    onPrimary = GulerNavyDeep,
    primaryContainer = GulerNavyLight,
    onPrimaryContainer = Color.White,
    secondary = GulerGold,
    onSecondary = GulerNavyDeep,
    secondaryContainer = Color(0xFF3A2D12),
    onSecondaryContainer = GulerGoldBright,
    tertiary = Color(0xFF4CD1A2),
    onTertiary = Color(0xFF06291D),
    tertiaryContainer = Color(0xFF103A2B),
    onTertiaryContainer = Color(0xFF7DE3BF),
    background = DarkBg,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1E2E46),
    error = Color(0xFFFF7A7A),
    onError = Color(0xFF4A0D0D),
    errorContainer = Color(0xFF421919),
    onErrorContainer = Color(0xFFFFB4B4),
)

val GulerShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun GulerYapiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) GulerDarkColorScheme else GulerLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = GulerTypography,
        shapes = GulerShapes,
        content = content,
    )
}
