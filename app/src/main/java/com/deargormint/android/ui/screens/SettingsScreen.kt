package com.deargormint.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.deargormint.android.data.FontChoice
import com.deargormint.android.data.ThemeMode
import com.deargormint.android.ui.components.BrandHeader
import com.deargormint.android.ui.components.DearGormintCard
import com.deargormint.android.ui.components.ReceiptDivider
import com.deargormint.android.ui.theme.DearGormintLayout
import com.deargormint.android.ui.theme.DearType
import com.deargormint.android.ui.theme.ReceiptCanvas
import com.deargormint.android.ui.theme.ReceiptInk
import com.deargormint.android.ui.theme.ReceiptMuted
import com.deargormint.android.ui.theme.ReceiptPaper

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    fontChoice: FontChoice,
    onFontChoiceChange: (FontChoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ReceiptCanvas),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 570.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = DearGormintLayout.scrollBottomPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                BrandHeader()
                Text("Settings", style = DearType.largeTitle)
            }
            DearGormintCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Appearance", style = DearType.headline)
                    Text(
                        text = "Pick the receipt you want. Auto follows your device.",
                        style = DearType.caption,
                        color = ReceiptMuted,
                    )
                    OptionSelector(
                        options = ThemeMode.entries,
                        label = ThemeMode::label,
                        selected = themeMode,
                        onSelected = onThemeModeChange,
                    )
                    Text(
                        text = when (themeMode) {
                            ThemeMode.AUTO -> "Matching your device's light or dark mode."
                            ThemeMode.LIGHT -> "Always the light receipt."
                            ThemeMode.DARK -> "Always the dark receipt."
                        },
                        style = DearType.footnote,
                        color = ReceiptMuted,
                    )
                }
            }
            DearGormintCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Typeface", style = DearType.headline)
                    Text(
                        text = "Choose the voice of the receipt.",
                        style = DearType.caption,
                        color = ReceiptMuted,
                    )
                    OptionSelector(
                        options = FontChoice.entries,
                        label = FontChoice::label,
                        selected = fontChoice,
                        onSelected = onFontChoiceChange,
                    )
//                    Text(
//                        text = "Dear Gormint · ₹1,240 · 12 jhatkas",
//                        style = DearType.body,
//                    )
                }
            }
            DearGormintCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("About", style = DearType.headline)
                    Text("Dear Gormint", style = DearType.subheadlineMedium)
                    Text(
                        text = "A bump bill for Indian roads.",
                        style = DearType.caption,
                        color = ReceiptMuted,
                    )
                    ReceiptDivider()
                    Text(
                        text = "Ride data stays on this phone until you share it.",
                        style = DearType.footnote,
                        color = ReceiptMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> OptionSelector(
    options: List<T>,
    label: (T) -> String,
    selected: T,
    onSelected: (T) -> Unit,
) {
    val shape = RoundedCornerShape(6.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, ReceiptInk.copy(alpha = 0.16f), shape)
            .selectableGroup(),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(if (isSelected) ReceiptInk else Color.Transparent)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelected(option) },
                    )
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label(option),
                    style = DearType.subheadlineMedium,
                    color = if (isSelected) ReceiptPaper else ReceiptMuted,
                )
            }
        }
    }
}
