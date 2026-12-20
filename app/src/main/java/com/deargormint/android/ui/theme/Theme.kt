package com.deargormint.android.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DearGormintColors = lightColorScheme(
    primary = ReceiptInk,
    onPrimary = ReceiptPaper,
    primaryContainer = ReceiptInk,
    onPrimaryContainer = ReceiptPaper,
    secondary = ReceiptMuted,
    onSecondary = ReceiptPaper,
    background = ReceiptCanvas,
    onBackground = ReceiptInk,
    surface = ReceiptPaper,
    onSurface = ReceiptInk,
    surfaceVariant = ReceiptCanvas,
    onSurfaceVariant = ReceiptMuted,
    outline = ReceiptMuted,
    error = ImpactMajor,
)

private val DearGormintShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

@Composable
fun DearGormintTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DearGormintColors,
        typography = Typography,
        shapes = DearGormintShapes,
        content = content,
    )
}
