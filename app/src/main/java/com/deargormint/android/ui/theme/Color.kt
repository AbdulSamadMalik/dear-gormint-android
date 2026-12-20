package com.deargormint.android.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightCanvas = Color(0xFFF2F3F5)
private val LightPaper = Color(0xFFFFFEFA)
private val LightInk = Color(0xFF202124)
private val LightMuted = Color(0xFF565B66)

private val DarkCanvas = Color(0xFF101114)
private val DarkPaper = Color(0xFF1B1C20)
private val DarkInk = Color(0xFFF3F3F5)
private val DarkMuted = Color(0xFFA3A7B1)

private val MinorTint = Color(0xFFFF9500)
private val MajorTint = Color(0xFFFF3B30)
private val SevereTint = Color(0xFFAF52DE)

data class DearColors(
    val canvas: Color,
    val paper: Color,
    val ink: Color,
    val muted: Color,
    val impactMinor: Color,
    val impactMajor: Color,
    val impactSevere: Color,
)

internal val LightDearColors = DearColors(
    canvas = LightCanvas,
    paper = LightPaper,
    ink = LightInk,
    muted = LightMuted,
    impactMinor = MinorTint,
    impactMajor = MajorTint,
    impactSevere = SevereTint,
)

internal val DarkDearColors = DearColors(
    canvas = DarkCanvas,
    paper = DarkPaper,
    ink = DarkInk,
    muted = DarkMuted,
    impactMinor = MinorTint,
    impactMajor = MajorTint,
    impactSevere = SevereTint,
)

internal val LocalDearColors = staticCompositionLocalOf { LightDearColors }

val ReceiptCanvas: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalDearColors.current.canvas

val ReceiptPaper: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalDearColors.current.paper

val ReceiptInk: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalDearColors.current.ink

val ReceiptMuted: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalDearColors.current.muted

val ImpactMinor: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalDearColors.current.impactMinor

val ImpactMajor: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalDearColors.current.impactMajor

val ImpactSevere: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalDearColors.current.impactSevere
