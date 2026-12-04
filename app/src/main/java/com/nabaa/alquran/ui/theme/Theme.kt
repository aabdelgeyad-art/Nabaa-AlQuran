package com.nabaa.alquran.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RoyalEmerald = Color(0xFF0B4F3A)
val RoyalGold = Color(0xFFD4AF37)
val SoftGold = Color(0xFFE6C86E)
val CreamBackground = Color(0xFFFAF6EE)
val CreamSurface = Color(0xFFF3ECE0)
val DarkBackground = Color(0xFF0E1714)
val DarkSurface = Color(0xFF16241F)

private val LightColors = lightColorScheme(
    primary = RoyalEmerald,
    onPrimary = Color.White,
    secondary = RoyalGold,
    onSecondary = Color(0xFF1A1400),
    background = CreamBackground,
    onBackground = Color(0xFF1A2420),
    surface = CreamSurface,
    onSurface = Color(0xFF1A2420)
)

private val DarkColors = darkColorScheme(
    primary = SoftGold,
    onPrimary = Color(0xFF1A1400),
    secondary = RoyalGold,
    onSecondary = Color.Black,
    background = DarkBackground,
    onBackground = Color(0xFFF2EFE9),
    surface = DarkSurface,
    onSurface = Color(0xFFF2EFE9)
)

@Composable
fun NabaaAlQuranTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}
