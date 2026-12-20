package com.deargormint.android.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.deargormint.android.service.RideSessionState
import com.deargormint.android.service.RideSessionUiState
import com.deargormint.android.ui.components.DearGormintCard
import com.deargormint.android.ui.components.ImpactCost
import com.deargormint.android.ui.components.ImpactRow
import com.deargormint.android.ui.components.MetricGroup
import com.deargormint.android.ui.components.MetricTileData
import com.deargormint.android.ui.components.SectionHeading
import com.deargormint.android.ui.theme.DearType
import com.deargormint.android.ui.theme.ImpactMajor
import com.deargormint.android.ui.theme.ReceiptCanvas
import com.deargormint.android.ui.theme.ReceiptInk
import com.deargormint.android.ui.theme.ReceiptMuted
import com.deargormint.android.ui.theme.ReceiptPaper
import com.deargormint.android.util.DearGormintFormat
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun RecordingScreen(
    session: RideSessionUiState,
    onStopRide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isShowingStopConfirmation by remember { mutableStateOf(false) }
    val view = LocalView.current
    val activity = LocalContext.current as? Activity

    DisposableEffect(Unit) {
        view.keepScreenOn = true
        val controller = activity?.window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.hide(WindowInsetsCompat.Type.statusBars())
        onDispose {
            view.keepScreenOn = false
            controller?.show(WindowInsetsCompat.Type.statusBars())
        }
    }

    BackHandler {
        if (session.state == RideSessionState.RECORDING) {
            isShowingStopConfirmation = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ReceiptCanvas)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                RecordingHeader(session)
                TotalCard(session)
                MetricGroup(
                    tiles = listOf(
                        MetricTileData(
                            title = "Distance",
                            value = DearGormintFormat.distance(session.distanceMeters),
                        ),
                        MetricTileData(
                            title = "Jhatkas",
                            value = "${session.events.size}",
                        ),
                    ),
                )
                SensorHealth(session)
                RecentImpacts(session)
            }
            RecordingFooter(
                enabled = session.state == RideSessionState.RECORDING,
                onStop = { isShowingStopConfirmation = true },
            )
        }

        if (session.state == RideSessionState.STOPPING) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center,
            ) {
                DearGormintCard(modifier = Modifier.padding(32.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = ReceiptInk,
                            strokeWidth = 2.dp,
                        )
                        Text("Saving ride…", style = DearType.headline)
                    }
                }
            }
        }
    }

    if (isShowingStopConfirmation) {
        AlertDialog(
            onDismissRequest = { isShowingStopConfirmation = false },
            title = { Text("Stop and save this ride?", style = DearType.headline) },
            confirmButton = {
                TextButton(
                    onClick = {
                        isShowingStopConfirmation = false
                        onStopRide()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ImpactMajor),
                ) {
                    Text("Stop Ride")
                }
            },
            dismissButton = {
                TextButton(onClick = { isShowingStopConfirmation = false }) {
                    Text("Keep Recording")
                }
            },
            containerColor = ReceiptPaper,
            titleContentColor = ReceiptInk,
            textContentColor = ReceiptMuted,
        )
    }
}

@Composable
private fun RecordingHeader(session: RideSessionUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(ImpactMajor),
            )
            Text(
                text = if (session.isCalibrating) "CALIBRATING" else "RECORDING",
                style = DearType.captionBold.copy(letterSpacing = 1.2.sp),
            )
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = DearGormintFormat.duration(session.elapsedTime),
            style = DearType.headline.copy(fontFeatureSettings = "tnum"),
        )
    }
}

@Composable
private fun TotalCard(session: RideSessionUiState) {
    DearGormintCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ImpactCost(title = "The bump bill", amount = session.protestTotal)
            Text(
                text = "My lower back is also keeping count.",
                style = DearType.footnote,
                color = ReceiptMuted,
            )
        }
    }
}

@Composable
private fun SensorHealth(session: RideSessionUiState) {
    DearGormintCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Sensor health", style = DearType.subheadlineMedium)
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${session.estimatedSampleRate.roundToInt()} Hz",
                    style = DearType.subheadline.copy(fontFeatureSettings = "tnum"),
                    color = sampleRateColor(session.estimatedSampleRate),
                )
            }
            LinearProgressIndicator(
                progress = {
                    (abs(session.latestVerticalAcceleration) / 15.0)
                        .coerceIn(0.0, 1.0)
                        .toFloat()
                },
                modifier = Modifier.fillMaxWidth(),
                color = ReceiptInk,
                trackColor = ReceiptInk.copy(alpha = 0.12f),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = session.locationStatusText,
                    style = DearType.caption,
                    color = ReceiptMuted,
                )
                Spacer(Modifier.weight(1f))
                session.locationAccuracy?.let {
                    Text(
                        text = "±${it.roundToInt()} m",
                        style = DearType.caption,
                        color = ReceiptMuted,
                    )
                }
            }

            if (session.isCalibrating) {
                Text(
                    text = "Stay still for 3 seconds. Idling is fine.",
                    style = DearType.caption,
                    color = ReceiptInk,
                )
            }
        }
    }
}

@Composable
private fun RecentImpacts(session: RideSessionUiState) {
    if (session.events.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading("Recent jhatkas")
        session.events.takeLast(3).reversed().forEach { event ->
            DearGormintCard {
                ImpactRow(event = event)
            }
        }
    }
}

@Composable
private fun RecordingFooter(
    enabled: Boolean,
    onStop: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ReceiptPaper)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onStop,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            enabled = enabled,
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ReceiptInk,
                contentColor = Color.White,
                disabledContainerColor = ReceiptInk.copy(alpha = 0.5f),
                disabledContentColor = Color.White,
            ),
        ) {
            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(8.dp))
            Text("Stop Ride", style = DearType.headline)
        }
        Text(
            text = "Use the phone only when stopped.",
            modifier = Modifier.fillMaxWidth(),
            style = DearType.footnote,
            color = ReceiptMuted,
            textAlign = TextAlign.Center,
        )
    }
}

private fun sampleRateColor(rate: Double): Color = when (rate) {
    in 90.0..110.0 -> ReceiptInk
    in 70.0..<90.0, in 110.0..<130.0 -> ReceiptMuted
    else -> ImpactMajor
}
