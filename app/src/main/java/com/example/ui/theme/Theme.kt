package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CrimsonColorScheme = darkColorScheme(
    primary = ClockWhite,
    onPrimary = CrimsonCore,
    secondary = ClockWhiteMuted,
    onSecondary = CrimsonDeep,
    background = CrimsonCore,
    onBackground = ClockWhite,
    surface = CrimsonCore,
    onSurface = ClockWhite,
    surfaceVariant = ControlPillBg,
    onSurfaceVariant = ClockWhiteMuted,
    outline = ControlActiveBorder
)

@Composable
fun HeureRougeTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CrimsonColorScheme,
        typography = AppTypography,
        content = content
    )
}
