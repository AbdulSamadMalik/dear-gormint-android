package com.deargormint.android.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.deargormint.android.R

val PlexFamily = FontFamily(
    Font(R.font.ibm_plex_sans_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_bold, FontWeight.Bold),
)

val GoogleSansFlexFamily = FontFamily(
    Font(R.font.google_sans_flex_regular, FontWeight.Normal),
    Font(R.font.google_sans_flex_medium, FontWeight.Medium),
    Font(R.font.google_sans_flex_semibold, FontWeight.SemiBold),
    Font(R.font.google_sans_flex_bold, FontWeight.Bold),
    Font(R.font.google_sans_flex_extrabold, FontWeight.ExtraBold),
)

val LocalDearFontFamily = staticCompositionLocalOf { PlexFamily }

object DearType {
    val largeTitle: TextStyle @Composable get() = style(34, FontWeight.Medium)
    val title: TextStyle @Composable get() = style(28, FontWeight.Medium)
    val title2: TextStyle @Composable get() = style(22, FontWeight.Bold)
    val title3: TextStyle @Composable get() = style(20, FontWeight.Bold)
    val headline: TextStyle @Composable get() = style(17, FontWeight.Medium)
    val headlineSemiBold: TextStyle @Composable get() = style(17, FontWeight.SemiBold)
    val headlineBold: TextStyle @Composable get() = style(17, FontWeight.Bold)
    val body: TextStyle @Composable get() = style(17, FontWeight.Normal)
    val callout: TextStyle @Composable get() = style(16, FontWeight.Normal)
    val subheadline: TextStyle @Composable get() = style(15, FontWeight.Normal)
    val subheadlineMedium: TextStyle @Composable get() = style(15, FontWeight.Medium)
    val footnote: TextStyle @Composable get() = style(13, FontWeight.Normal)
    val caption: TextStyle @Composable get() = style(12, FontWeight.Normal)
    val captionMedium: TextStyle @Composable get() = style(12, FontWeight.Medium)
    val captionBold: TextStyle @Composable get() = style(12, FontWeight.Bold)
    val caption2: TextStyle @Composable get() = style(11, FontWeight.Normal)
    val navLabel: TextStyle @Composable get() = style(13, FontWeight.SemiBold).copy(lineHeight = 22.1.sp)

    @Composable
    private fun style(size: Int, weight: FontWeight) = TextStyle(
        fontFamily = LocalDearFontFamily.current,
        fontSize = size.sp,
        fontWeight = weight,
    )
}

@Composable
fun dearTypography() = Typography(
    bodyLarge = DearType.body,
    bodyMedium = DearType.subheadline,
    titleLarge = DearType.title2,
    headlineSmall = DearType.title3,
    labelLarge = DearType.headline,
    labelMedium = DearType.captionMedium,
)
