package com.mansibit.hafezi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Emerald / cream / gold palette (remixed from the original look)
val Emerald = Color(0xFF0D5C3A)
val EmeraldDeep = Color(0xFF063320)
val EmeraldSoft = Color(0xFFDDEFE4)
val Gold = Color(0xFFD4AF37)
val GoldDeep = Color(0xFF9C7A1A)
val GoldSoft = Color(0xFFF4E3A1)
val Cream = Color(0xFFFAF8F3)
val CreamDeep = Color(0xFFF1EBDD)
val InkGreen = Color(0xFF09301F)
val MutedGreen = Color(0xFF527363)

private val LightColors = lightColorScheme(
    primary = Emerald,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldDeep,
    onSecondary = Color.White,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = InkGreen,
    background = Cream,
    onBackground = InkGreen,
    surface = Color.White,
    onSurface = InkGreen,
    surfaceVariant = CreamDeep,
    onSurfaceVariant = MutedGreen,
    outline = Gold,
    outlineVariant = Color(0xFFE8DCB2)
)

private val DarkColors = darkColorScheme(
    primary = Gold,
    onPrimary = EmeraldDeep,
    primaryContainer = Emerald,
    onPrimaryContainer = GoldSoft,
    secondary = GoldSoft,
    onSecondary = EmeraldDeep,
    secondaryContainer = Color(0xFF3B3217),
    onSecondaryContainer = GoldSoft,
    background = Color(0xFF0B1F16),
    onBackground = Color(0xFFEAF5EE),
    surface = Color(0xFF10291E),
    onSurface = Color(0xFFEAF5EE),
    surfaceVariant = Color(0xFF173528),
    onSurfaceVariant = Color(0xFFA9C7B6),
    outline = GoldDeep,
    outlineVariant = Color(0xFF3A4D2A)
)

@Composable
fun HafeziTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
