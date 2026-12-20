package com.deargormint.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deargormint.android.model.ImpactEvent
import com.deargormint.android.model.ImpactSeverity
import com.deargormint.android.model.ProtestRateCard
import com.deargormint.android.model.RideSummary
import com.deargormint.android.ui.theme.DearType
import com.deargormint.android.ui.theme.ImpactMajor
import com.deargormint.android.ui.theme.ImpactMinor
import com.deargormint.android.ui.theme.ImpactSevere
import com.deargormint.android.ui.theme.ReceiptInk
import com.deargormint.android.ui.theme.ReceiptMuted
import com.deargormint.android.ui.theme.ReceiptPaper
import com.deargormint.android.util.DearGormintFormat

val ImpactSeverity.tint: Color
    @Composable
    @ReadOnlyComposable
    get() = when (this) {
        ImpactSeverity.MINOR -> ImpactMinor
        ImpactSeverity.MAJOR -> ImpactMajor
        ImpactSeverity.CATASTROPHIC -> ImpactSevere
    }

@Composable
fun DearGormintCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ReceiptPaper)
            .border(1.dp, ReceiptInk.copy(alpha = 0.14f), shape)
            .padding(16.dp),
        content = { content() },
    )
}

@Composable
fun ImpactCost(
    title: String,
    amount: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = title,
            style = DearType.captionBold,
            color = ReceiptMuted,
        )
        Text(
            text = DearGormintFormat.rupees(amount),
            style = DearType.largeTitle.copy(fontFeatureSettings = "tnum"),
            color = ReceiptInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun RideRow(
    ride: RideSummary,
    modifier: Modifier = Modifier,
) {
    val isAccessibilitySize = LocalDensity.current.fontScale >= 1.3f
    val details = "${DearGormintFormat.distance(ride.distanceMeters)} · " +
        "${DearGormintFormat.duration(ride.duration)} · " +
        DearGormintFormat.quantity(ride.events.size, "impact")

    val textBlock: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = DearGormintFormat.rideDate(ride.startedAt),
                style = DearType.subheadlineMedium,
            )
            Text(
                text = details,
                style = DearType.caption,
                color = ReceiptMuted,
            )
        }
    }

    val rowModifier = modifier.semantics(mergeDescendants = true) {}
    if (isAccessibilitySize) {
        Column(modifier = rowModifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            textBlock()
            Text(
                text = DearGormintFormat.rupees(ride.protestTotal),
                style = DearType.subheadlineMedium.copy(fontFeatureSettings = "tnum"),
            )
        }
    } else {
        Row(
            modifier = rowModifier,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) { textBlock() }
            Spacer(Modifier.width(12.dp))
            Text(
                text = DearGormintFormat.rupees(ride.protestTotal),
                style = DearType.subheadlineMedium.copy(fontFeatureSettings = "tnum"),
            )
        }
    }
}

data class MetricTileData(
    val title: String,
    val value: String,
    val detail: String? = null,
)

@Composable
fun MetricGroup(
    tiles: List<MetricTileData>,
    modifier: Modifier = Modifier,
) {
    val isAccessibilitySize = LocalDensity.current.fontScale >= 1.3f
    if (isAccessibilitySize) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            tiles.forEach { MetricTile(it, Modifier.fillMaxWidth()) }
        }
    } else {
        Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            tiles.forEach { MetricTile(it, Modifier.weight(1f)) }
        }
    }
}

@Composable
fun MetricTile(
    data: MetricTileData,
    modifier: Modifier = Modifier,
) {
    DearGormintCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = data.title,
                style = DearType.caption,
                color = ReceiptMuted,
            )
            Text(
                text = data.value,
                style = DearType.title3.copy(fontFeatureSettings = "tnum"),
            )
            if (data.detail != null) {
                Text(
                    text = data.detail,
                    style = DearType.caption2,
                    color = ReceiptMuted,
                )
            }
        }
    }
}

@Composable
fun ImpactRow(
    event: ImpactEvent,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(event.severity.tint.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = event.severity.glyph,
                style = DearType.captionBold,
                color = event.severity.tint,
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "${event.severity.title} impact",
                style = DearType.subheadlineMedium,
            )
            Text(
                text = "Score ${event.impactScore} · ${DearGormintFormat.duration(event.elapsedTime)}",
                style = DearType.caption,
                color = ReceiptMuted,
            )
        }
        Text(
            text = DearGormintFormat.rupees(ProtestRateCard.amountFor(event.severity)),
            style = DearType.subheadlineMedium,
        )
    }
}

@Composable
fun BrandHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Dear Gormint", style = DearType.headlineBold.copy(fontWeight = FontWeight.SemiBold))
        Text("India", style = DearType.caption.copy(fontWeight = FontWeight.Medium, fontSize = 15.sp), color = ReceiptMuted)
    }
}

@Composable
fun SectionHeading(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = DearType.headline,
    )
}

@Composable
fun ReceiptDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        color = ReceiptInk.copy(alpha = 0.12f),
    )
}
