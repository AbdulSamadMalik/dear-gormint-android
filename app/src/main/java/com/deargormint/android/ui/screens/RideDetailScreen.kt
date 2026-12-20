package com.deargormint.android.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.deargormint.android.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deargormint.android.model.RideSummary
import com.deargormint.android.ui.components.DearGormintCard
import com.deargormint.android.ui.components.MapCoordinate
import com.deargormint.android.ui.components.MapMarker
import com.deargormint.android.ui.components.OsmRouteMap
import com.deargormint.android.ui.components.ImpactCost
import com.deargormint.android.ui.components.ImpactRow
import com.deargormint.android.ui.components.MetricGroup
import com.deargormint.android.ui.components.MetricTileData
import com.deargormint.android.ui.components.ReceiptDivider
import com.deargormint.android.ui.components.SectionHeading
import com.deargormint.android.ui.components.tint
import com.deargormint.android.ui.theme.DearGormintLayout
import com.deargormint.android.ui.theme.DearType
import com.deargormint.android.ui.theme.ImpactMajor
import com.deargormint.android.ui.theme.ReceiptCanvas
import com.deargormint.android.ui.theme.ReceiptInk
import com.deargormint.android.ui.theme.ReceiptMuted
import com.deargormint.android.ui.theme.ReceiptPaper
import com.deargormint.android.util.DearGormintFormat
import com.deargormint.android.util.ShareUtils
import java.io.File

@Composable
fun RideDetailScreen(
    ride: RideSummary,
    fileFor: (String) -> File,
    onBack: () -> Unit,
    onDelete: (RideSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var isConfirmingDeletion by remember { mutableStateOf(false) }
    val motionFile = remember(ride.id) { fileFor(ride.motionCSVRelativePath) }
    val locationFile = remember(ride.id) { fileFor(ride.locationCSVRelativePath) }
    val shareText = remember(ride) { protestShareText(ride) }

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ReceiptCanvas)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_symbol_arrow_back), contentDescription = "Back")
            }
            Text(
                text = "Ride Details",
                modifier = Modifier.weight(1f),
                style = DearType.headlineBold,
                textAlign = TextAlign.Center,
            )
            TextButton(
                onClick = { isConfirmingDeletion = true },
                colors = ButtonDefaults.textButtonColors(contentColor = ImpactMajor),
            ) {
                Text("Delete", style = DearType.subheadline)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = DearGormintLayout.scrollBottomPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item { ReportCard(ride) }
            item {
                MetricGroup(
                    tiles = listOf(
                        MetricTileData(
                            "Distance",
                            DearGormintFormat.distance(ride.distanceMeters),
                        ),
                        MetricTileData(
                            "Duration",
                            DearGormintFormat.duration(ride.duration),
                        ),
                        MetricTileData("Jhatkas", "${ride.events.size}"),
                    ),
                )
            }
            if (ride.route.isNotEmpty() || ride.events.any { it.hasCoordinate }) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RouteMap(ride)
                        Text(
                            text = "Exact route stays on this phone until you export it.",
                            style = DearType.footnote,
                            color = ReceiptMuted,
                        )
                    }
                }
            }
            item { Breakdown(ride) }
            item { EventList(ride) }
            item {
                ExportSection(
                    motionFile = motionFile,
                    locationFile = locationFile,
                    onShareSummary = {
                        ShareUtils.shareText(
                            context = context,
                            text = shareText,
                            subject = "Dear Gormint Ride Summary",
                            chooserTitle = "Share Ride Summary",
                        )
                    },
                    onShareMotion = {
                        ShareUtils.shareFile(
                            context,
                            motionFile,
                            "text/csv",
                            "Share Motion CSV",
                        )
                    },
                    onShareLocation = {
                        ShareUtils.shareFile(
                            context,
                            locationFile,
                            "text/csv",
                            "Share Location CSV",
                        )
                    },
                )
            }
            item { Methodology(ride) }
        }
    }

    if (isConfirmingDeletion) {
        AlertDialog(
            onDismissRequest = { isConfirmingDeletion = false },
            title = {
                Text("Delete this ride and its raw CSV files?", style = DearType.headline)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isConfirmingDeletion = false
                        onDelete(ride)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ImpactMajor),
                ) {
                    Text("Delete Ride")
                }
            },
            dismissButton = {
                TextButton(onClick = { isConfirmingDeletion = false }) {
                    Text("Cancel")
                }
            },
            containerColor = ReceiptPaper,
        )
    }
}

@Composable
private fun ReportCard(ride: RideSummary) {
    DearGormintCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("The bike’s fine. Thanks for asking.", style = DearType.title2)
            ImpactCost(title = "The bump bill", amount = ride.protestTotal)
            Text(
                text = "Estimated from the bumps your phone recorded.",
                style = DearType.footnote,
                color = ReceiptMuted,
            )
            Text(
                text = "Report ID ${DearGormintFormat.reportId(ride)}",
                style = DearType.caption,
                color = ReceiptMuted,
            )
        }
    }
}

@Composable
private fun Breakdown(ride: RideSummary) {
    DearGormintCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeading("Where that number came from")
            InvoiceLine(
                title = "Minor impacts × ${ride.minorCount}",
                amount = ride.minorCount * com.deargormint.android.model.ProtestRateCard.MINOR_AMOUNT,
            )
            InvoiceLine(
                title = "Major impacts × ${ride.majorCount}",
                amount = ride.majorCount * com.deargormint.android.model.ProtestRateCard.MAJOR_AMOUNT,
            )
            InvoiceLine(
                title = "Severe impacts × ${ride.catastrophicCount}",
                amount = ride.catastrophicCount *
                    com.deargormint.android.model.ProtestRateCard.CATASTROPHIC_AMOUNT,
            )
            if (ride.majorCount + ride.catastrophicCount > 0) {
                InvoiceLine(
                    title = "Bad stretch surcharge",
                    amount = com.deargormint.android.model.ProtestRateCard.RIDER_DISCOMFORT_SURCHARGE,
                )
            }
            ReceiptDivider()
            InvoiceLine(title = "Estimated total", amount = ride.protestTotal, isBold = true)
        }
    }
}

@Composable
private fun InvoiceLine(title: String, amount: Int, isBold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = if (isBold) DearType.headlineBold else DearType.subheadline,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = DearGormintFormat.rupees(amount),
            style = if (isBold) DearType.headlineBold else DearType.subheadline,
        )
    }
}

@Composable
private fun EventList(ride: RideSummary) {
    DearGormintCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeading("Recorded jhatkas")
            if (ride.events.isEmpty()) {
                Text(
                    text = "No jhatkas recorded. Same route tomorrow?",
                    style = DearType.subheadline,
                    color = ReceiptMuted,
                )
            } else {
                ride.events.forEachIndexed { index, event ->
                    ImpactRow(event)
                    if (index != ride.events.lastIndex) ReceiptDivider()
                }
            }
        }
    }
}

@Composable
private fun ExportSection(
    motionFile: File,
    locationFile: File,
    onShareSummary: () -> Unit,
    onShareMotion: () -> Unit,
    onShareLocation: () -> Unit,
) {
    DearGormintCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeading("Share & Export")
            Button(
                onClick = onShareSummary,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ReceiptInk,
                    contentColor = ReceiptPaper,
                ),
            ) {
                ExportButtonContent("Share Ride Summary")
            }
            if (motionFile.exists()) {
                OutlinedButton(
                    onClick = onShareMotion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, ReceiptInk.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ReceiptInk),
                ) {
                    ExportButtonContent("Share Motion CSV")
                }
            }
            if (locationFile.exists()) {
                OutlinedButton(
                    onClick = onShareLocation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, ReceiptInk.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ReceiptInk),
                ) {
                    ExportButtonContent("Share Location CSV")
                }
            }
        }
    }
}

@Composable
private fun ExportButtonContent(label: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Icon(painterResource(R.drawable.ic_symbol_share), contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(14.dp))
        Text(label, style = DearType.subheadlineMedium)
    }
}

@Composable
private fun Methodology(ride: RideSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("How impacts are measured", style = DearType.subheadlineMedium)
        Text(
            text = "Phone sensors detect road impacts. Confirming a pothole requires a visual check. " +
                "Detector ${ride.detectorVersion} recorded " +
                "${DearGormintFormat.quantity(ride.motionSampleCount, "motion sample")} and " +
                "${DearGormintFormat.quantity(ride.locationSampleCount, "GPS sample")}.",
            style = DearType.caption,
            color = ReceiptMuted,
        )
    }
}

@Composable
private fun RouteMap(ride: RideSummary) {
    val route = ride.route.map { MapCoordinate(it.latitude, it.longitude) }
    val markers = ride.events.mapNotNull { event ->
        val latitude = event.latitude
        val longitude = event.longitude
        if (latitude != null && longitude != null) {
            MapMarker(MapCoordinate(latitude, longitude), event.severity)
        } else {
            null
        }
    }
    if (route.isEmpty() && markers.isEmpty()) return

    OsmRouteMap(
        route = route,
        markers = markers,
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .border(
                1.dp,
                ReceiptInk.copy(alpha = 0.14f),
                RoundedCornerShape(6.dp),
            ),
    )
}

private fun protestShareText(ride: RideSummary): String = """
    Dear Gormint · Ride Summary
    Report ID ${DearGormintFormat.reportId(ride)}

    ${DearGormintFormat.distance(ride.distanceMeters)} ridden · ${DearGormintFormat.quantity(ride.events.size, "sensor-detected road impact")}
    Estimated impact cost: ${DearGormintFormat.rupees(ride.protestTotal)}

    The estimate uses Dear Gormint’s impact rates. Phone sensors detect road impacts. Confirming a pothole requires a visual check.
""".trimIndent()
