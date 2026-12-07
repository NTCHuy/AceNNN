package org.acennn.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object AceColors {
    val LightCanvas = Color(0xFFFAF6EF)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurface2 = Color(0xFFF1EADF)
    val LightText = Color(0xFF1C1917)
    val LightTextMuted = Color(0xFF575049)
    val LightAccent = Color(0xFF1F6F4D)
    val LightAccentInk = Color(0xFFFFFFFF)
    val LightSoft = Color(0xFFE0F0E8)
    val LightPeach = Color(0xFFB84F2F)
    val LightOutline = Color(0x331C1917)

    val DarkCanvas = Color(0xFF131110)
    val DarkSurface = Color(0xFF1E1B18)
    val DarkSurface2 = Color(0xFF2A2622)
    val DarkText = Color(0xFFF6F1E9)
    val DarkTextMuted = Color(0xFFC2B9AE)
    val DarkAccent = Color(0xFF5CC995)
    val DarkAccentInk = Color(0xFF0C2016)
    val DarkSoft = Color(0xFF1A3227)
    val DarkPeach = Color(0xFFF09A7D)
    val DarkSpark = Color(0xFFF5C37E)
    val DarkOutline = Color(0x38F6F1E9)
    val RoseError = Color(0xFFF58697)
}

private val LightScheme = lightColorScheme(
    primary = AceColors.LightAccent,
    onPrimary = AceColors.LightAccentInk,
    primaryContainer = AceColors.LightSoft,
    onPrimaryContainer = Color(0xFF164A33),
    secondary = AceColors.LightPeach,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBE7DF),
    onSecondaryContainer = Color(0xFF5C2818),
    background = AceColors.LightCanvas,
    onBackground = AceColors.LightText,
    surface = AceColors.LightSurface,
    onSurface = AceColors.LightText,
    surfaceVariant = AceColors.LightSurface2,
    onSurfaceVariant = AceColors.LightTextMuted,
    outline = AceColors.LightOutline,
    error = Color(0xFFD9485F),
    onError = Color.White,
)

private val DarkScheme = darkColorScheme(
    primary = AceColors.DarkAccent,
    onPrimary = AceColors.DarkAccentInk,
    primaryContainer = AceColors.DarkSoft,
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = AceColors.DarkPeach,
    onSecondary = Color(0xFF2B1209),
    secondaryContainer = Color(0xFF3B241C),
    onSecondaryContainer = Color(0xFFFFD8C8),
    background = AceColors.DarkCanvas,
    onBackground = AceColors.DarkText,
    surface = AceColors.DarkSurface,
    onSurface = AceColors.DarkText,
    surfaceVariant = AceColors.DarkSurface2,
    onSurfaceVariant = AceColors.DarkTextMuted,
    outline = AceColors.DarkOutline,
    error = AceColors.RoseError,
    onError = Color(0xFF2D0A11),
)

private val AceShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun AceNNNTheme(
    themeMode: String = "auto",
    forceCinemaDark: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isDark = when {
        forceCinemaDark -> true
        themeMode == "dark" -> true
        themeMode == "light" -> false
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (isDark) DarkScheme else LightScheme,
        shapes = AceShapes,
        content = content,
    )
}
