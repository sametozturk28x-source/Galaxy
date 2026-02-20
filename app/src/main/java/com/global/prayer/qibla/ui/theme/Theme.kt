package com.global.prayer.qibla.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldGreen = Color(0xFF00695C)
val Gold = Color(0xFFFFD700)
val OffWhite = Color(0xFAFAFAFA)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldGreen,
    secondary = Gold,
    tertiary = OffWhite
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldGreen,
    secondary = Gold,
    tertiary = OffWhite,
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
)

@Composable
fun GlobalPrayerQiblaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
