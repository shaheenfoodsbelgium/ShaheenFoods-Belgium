package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = SaffronGold,
    onPrimary = Color.White,
    secondary = ForestSage,
    onSecondary = Color.White,
    tertiary = TerracottaBronze,
    background = WarmSand,
    surface = SoftCard,
    onBackground = CharcoalOnyx,
    onSurface = CharcoalOnyx,
    error = RedCrimson,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SaffronGold,
    onPrimary = Color.Black,
    secondary = ForestSage,
    onSecondary = Color.White,
    tertiary = TerracottaBronze,
    background = Color(0xFF141210),
    surface = Color(0xFF1C1916),
    onBackground = Color(0xFFEDE9E6),
    onSurface = Color(0xFFEDE9E6),
    error = Color(0xFFFCA5A5)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
