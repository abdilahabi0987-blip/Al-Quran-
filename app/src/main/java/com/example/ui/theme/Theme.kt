package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkOledColorScheme = darkColorScheme(
    primary = EmeraldGlow,
    onPrimary = Color(0xFF032116),
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = DesertGold,
    onSecondary = Color(0xFF231903),
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = Color(0xFF6EE7B7),
    onTertiary = Color(0xFF022C22),
    background = AmoledBackground,
    onBackground = WarmIvory,
    surface = AmoledSurface,
    onSurface = WarmIvory,
    surfaceVariant = AmoledSurfaceVariant,
    onSurfaceVariant = MutedSage,
    surfaceContainerLowest = AmoledBackground,
    surfaceContainerLow = AmoledSurface,
    surfaceContainer = AmoledSurfaceVariant,
    surfaceContainerHigh = AmoledSurfaceHigh,
    outline = AmoledOutline,
    outlineVariant = Color(0xFF1B3025),
    error = CrimsonError,
    onError = Color.White
)

private val LightMushafColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = GoldSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = Color(0xFF047857),
    onTertiary = Color.White,
    background = MushafCream,
    onBackground = CharcoalInk,
    surface = MushafSurface,
    onSurface = CharcoalInk,
    surfaceVariant = MushafSurfaceVariant,
    onSurfaceVariant = SlateSage,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = MushafCream,
    surfaceContainer = MushafSurfaceVariant,
    surfaceContainerHigh = Color(0xFFE3DDD0),
    outline = MushafOutline,
    outlineVariant = Color(0xFFE5DFD2),
    error = CrimsonError,
    onError = Color.White
)

val NurulQolbiShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun NurulQolbiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkOledColorScheme else LightMushafColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NurulQolbiTypography,
        shapes = NurulQolbiShapes,
        content = content
    )
}
