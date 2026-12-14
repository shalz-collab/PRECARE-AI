package com.example.precarepregrancyai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PreCarePink,
    onPrimary = SurfaceCard,
    primaryContainer = PreCarePinkLight,
    onPrimaryContainer = PreCarePink,
    secondary = PreCarePurple,
    onSecondary = SurfaceCard,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = BackgroundLight,
    onSurfaceVariant = TextSecondary,
    outline = BorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PreCarePink,
    onPrimary = SurfaceCard,
    primaryContainer = PreCarePinkLight,
    onPrimaryContainer = PreCarePink,
    secondary = PreCarePurple,
    onSecondary = SurfaceCard,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary
)

@Composable
fun PRECAREPREGRANCYAITheme(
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
