package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = MadrasahBlue,
    onPrimary = PureWhite,
    primaryContainer = MadrasahBlueContainer,
    onPrimaryContainer = MadrasahOnBlueContainer,
    secondary = MadrasahGold,
    onSecondary = PureWhite,
    secondaryContainer = MadrasahGoldContainer,
    onSecondaryContainer = MadrasahOnGoldContainer,
    tertiary = MadrasahBlueMid,
    onTertiary = PureWhite,
    tertiaryContainer = SoftBlueTint,
    onTertiaryContainer = MadrasahBlueDark,
    background = PorcelainBackground,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftBlueTint,
    onSurfaceVariant = InkSecondary,
    outline = BorderBlueTint,
    error = StatusAlert,
    onError = PureWhite,
    errorContainer = StatusAlertContainer,
    onErrorContainer = StatusAlert
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7BC4F0),
    onPrimary = MadrasahBlueDark,
    primaryContainer = MadrasahBlue,
    onPrimaryContainer = PureWhite,
    secondary = MadrasahGoldLight,
    onSecondary = MadrasahOnGoldContainer,
    secondaryContainer = Color(0xFF5D4400),
    onSecondaryContainer = MadrasahGoldContainer,
    tertiary = Color(0xFF90D2FA),
    onTertiary = MadrasahBlueDark,
    background = Color(0xFF0A1926),
    onBackground = PureWhite,
    surface = Color(0xFF102436),
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF183249),
    onSurfaceVariant = Color(0xFFBBD0E0),
    outline = Color(0xFF2B4D6B),
    error = Color(0xFFFCA5A5),
    onError = StatusAlert
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun InsanAlMukaromahTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
