package com.rawatsayang.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val RawatLightColorScheme = lightColorScheme(
    primary = RawatPrimary,
    onPrimary = RawatOnPrimary,
    primaryContainer = RawatPrimaryContainer,
    onPrimaryContainer = RawatOnPrimaryContainer,
    secondary = RawatSecondary,
    onSecondary = RawatOnSecondary,
    secondaryContainer = RawatSecondaryContainer,
    onSecondaryContainer = RawatOnSecondaryContainer,
    tertiary = RawatTertiary,
    onTertiary = RawatOnTertiary,
    tertiaryContainer = RawatTertiaryContainer,
    onTertiaryContainer = RawatOnTertiaryContainer,
    background = RawatBackground,
    onBackground = RawatOnBackground,
    surface = RawatSurface,
    onSurface = RawatOnSurface,
    surfaceVariant = RawatSurfaceVariant,
    onSurfaceVariant = RawatOnSurfaceVariant,
    surfaceContainer = RawatSurface,
    surfaceContainerLowest = RawatSurface,
    surfaceContainerLow = RawatSurface,
    surfaceContainerHigh = RawatSurface,
    surfaceContainerHighest = RawatSurface,
    outline = RawatOutline,
    outlineVariant = RawatOutlineVariant,
    error = RawatError,
    onError = RawatOnError,
    errorContainer = RawatErrorContainer,
    onErrorContainer = RawatOnErrorContainer,
)

@Composable
fun RawatSayangTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalRawatExtraColors provides RawatExtraColors()) {
        MaterialTheme(
            colorScheme = RawatLightColorScheme,
            typography = RawatTypography,
            shapes = RawatShapes,
            content = content,
        )
    }
}

val MaterialTheme.rawat: RawatExtraColors
    @Composable @ReadOnlyComposable
    get() = LocalRawatExtraColors.current
