package com.deargormint.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

private val DearGormintLightColorScheme = lightColorScheme(
    primary = LightDearColors.ink,
    onPrimary = LightDearColors.paper,
    primaryContainer = LightDearColors.ink,
    onPrimaryContainer = LightDearColors.paper,
    secondary = LightDearColors.muted,
    onSecondary = LightDearColors.paper,
    background = LightDearColors.canvas,
    onBackground = LightDearColors.ink,
    surface = LightDearColors.paper,
    onSurface = LightDearColors.ink,
    surfaceVariant = LightDearColors.canvas,
    onSurfaceVariant = LightDearColors.muted,
    outline = LightDearColors.muted,
    error = LightDearColors.impactMajor,
)

private val DearGormintDarkColorScheme = darkColorScheme(
    primary = DarkDearColors.ink,
    onPrimary = DarkDearColors.paper,
    primaryContainer = DarkDearColors.ink,
    onPrimaryContainer = DarkDearColors.paper,
    secondary = DarkDearColors.muted,
    onSecondary = DarkDearColors.paper,
    background = DarkDearColors.canvas,
    onBackground = DarkDearColors.ink,
    surface = DarkDearColors.paper,
    onSurface = DarkDearColors.ink,
    surfaceVariant = DarkDearColors.canvas,
    onSurfaceVariant = DarkDearColors.muted,
    outline = DarkDearColors.muted,
    error = DarkDearColors.impactMajor,
)

private val DearGormintShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

@Composable
fun DearGormintTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontFamily: FontFamily = PlexFamily,
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkDearColors else LightDearColors
    CompositionLocalProvider(
        LocalDearColors provides colors,
        LocalDearFontFamily provides fontFamily,
        LocalContentColor provides colors.ink,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DearGormintDarkColorScheme else DearGormintLightColorScheme,
            typography = dearTypography(),
            shapes = DearGormintShapes,
            content = content,
        )
    }
}
