package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NivasLightColorScheme = lightColorScheme(
    primary = NivasPrimary,
    onPrimary = NivasOnPrimary,
    primaryContainer = NivasPrimaryContainer,
    onPrimaryContainer = NivasOnPrimaryContainer,
    secondary = NivasSecondary,
    onSecondary = NivasOnSecondary,
    secondaryContainer = NivasSecondaryContainer,
    onSecondaryContainer = NivasOnSecondaryContainer,
    tertiary = NivasSocietySlate,
    onTertiary = NivasOnSocietySlate,
    background = NivasSurface,
    onBackground = NivasOnSurface,
    surface = NivasSurface,
    onSurface = NivasOnSurface,
    surfaceVariant = NivasSurfaceContainerLow,
    onSurfaceVariant = NivasOnSurfaceVariant,
    surfaceContainerLowest = NivasSurface,
    surfaceContainerLow = NivasSurfaceContainerLow,
    surfaceContainer = NivasSurfaceContainer,
    surfaceContainerHigh = NivasSurfaceContainerHigh,
    surfaceContainerHighest = NivasInputSurface,
    outline = NivasOutline,
    outlineVariant = NivasOutlineVariant,
    error = NivasError,
    onError = NivasOnError,
    errorContainer = NivasErrorContainer,
    onErrorContainer = NivasOnErrorContainer
)

val NivasShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun NivasMitraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NivasLightColorScheme,
        typography = NivasMitraTypography,
        shapes = NivasShapes,
        content = content
    )
}
