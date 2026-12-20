package com.deargormint.android.ui.theme

import androidx.compose.material3.Typography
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

object DearType {
    val largeTitle = plex(34, FontWeight.Medium)
    val title = plex(28, FontWeight.Medium)
    val title2 = plex(22, FontWeight.Bold)
    val title3 = plex(20, FontWeight.Bold)
    val headline = plex(17, FontWeight.Medium)
    val headlineBold = plex(17, FontWeight.Bold)
    val body = plex(17, FontWeight.Normal)
    val callout = plex(16, FontWeight.Normal)
    val subheadline = plex(15, FontWeight.Normal)
    val subheadlineMedium = plex(15, FontWeight.Medium)
    val footnote = plex(13, FontWeight.Normal)
    val caption = plex(12, FontWeight.Normal)
    val captionMedium = plex(12, FontWeight.Medium)
    val captionBold = plex(12, FontWeight.Bold)
    val caption2 = plex(11, FontWeight.Normal)
    val navLabel = plex(13, FontWeight.Bold).copy(lineHeight = 22.1.sp)

    private fun plex(size: Int, weight: FontWeight) = TextStyle(
        fontFamily = PlexFamily,
        fontSize = size.sp,
        fontWeight = weight,
    )
}

val Typography = Typography(
    bodyLarge = DearType.body,
    bodyMedium = DearType.subheadline,
    titleLarge = DearType.title2,
    headlineSmall = DearType.title3,
    labelLarge = DearType.headline,
    labelMedium = DearType.captionMedium,
)
