package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AeroXColorScheme = darkColorScheme(
    primary = CyberCyan,
    secondary = CyberPurple,
    tertiary = ActiveRose,
    background = NavyDark,
    surface = NavyCard,
    onPrimary = WhitePure,
    onSecondary = WhitePure,
    onBackground = WhitePure,
    onSurface = SlateText,
    surfaceContainer = NavyLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force gorgeous pitch-dark mode by default
    dynamicColor: Boolean = false, // Turn off fallback material themes to focus on custom neon values
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AeroXColorScheme,
        typography = Typography,
        content = content
    )
}
