package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AfrinaDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = StudioBlack,
    primaryContainer = ChampagneGoldDark,
    onPrimaryContainer = IvoryWhite,
    secondary = ChampagneGoldLight,
    onSecondary = StudioBlack,
    secondaryContainer = StudioSurfaceVariant,
    onSecondaryContainer = ChampagneGoldLight,
    tertiary = CineEmerald,
    onTertiary = StudioBlack,
    background = StudioBlack,
    onBackground = IvoryWhite,
    surface = StudioDarkBg,
    onSurface = IvoryWhite,
    surfaceVariant = StudioCardBg,
    onSurfaceVariant = IvoryMuted,
    surfaceContainer = StudioSurfaceVariant,
    outline = StudioCardBorder,
    outlineVariant = ChampagneGoldMuted,
    error = CineRed,
    onError = IvoryWhite
)

private val AfrinaLightColorScheme = lightColorScheme(
    primary = ChampagneGoldDark,
    onPrimary = IvoryWhite,
    primaryContainer = ChampagneGoldLight,
    onPrimaryContainer = StudioBlack,
    secondary = ChampagneGold,
    onSecondary = StudioBlack,
    background = Color(0xFFF9F7F2),
    onBackground = StudioBlack,
    surface = Color(0xFFFFFFFF),
    onSurface = StudioBlack,
    surfaceVariant = Color(0xFFEFECE5),
    onSurfaceVariant = Color(0xFF2C2F3B),
    outline = Color(0xFFD6D1C4)
)

@Composable
fun AfrinaStudioTheme(
    darkTheme: Boolean = true, // Luxury studio interface defaults to dark aesthetic
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AfrinaDarkColorScheme else AfrinaLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Backwards-compatibility alias
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) = AfrinaStudioTheme(darkTheme = darkTheme, content = content)
