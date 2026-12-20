package com.deargormint.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.deargormint.android.model.RideSummary
import com.deargormint.android.service.RideSessionState
import com.deargormint.android.service.RideSessionUiState
import com.deargormint.android.ui.components.BrandHeader
import com.deargormint.android.ui.components.DearGormintCard
import com.deargormint.android.ui.components.ImpactCost
import com.deargormint.android.ui.components.ReceiptDivider
import com.deargormint.android.ui.components.RideRow
import com.deargormint.android.ui.theme.DearGormintLayout
import com.deargormint.android.ui.theme.DearType
import com.deargormint.android.ui.theme.ReceiptCanvas
import com.deargormint.android.ui.theme.ReceiptInk
import com.deargormint.android.ui.theme.ReceiptMuted
import com.deargormint.android.util.DearGormintFormat

@Composable
fun HomeScreen(
    rides: List<RideSummary>,
    session: RideSessionUiState,
    onStartRide: () -> Unit,
    onRideSelected: (String) -> Unit,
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
            Header()
            Receipt(rides = rides, onRideSelected = onRideSelected)
            StartButton(
                enabled = session.state == RideSessionState.IDLE,
                onClick = onStartRide,
            )
            SafetyNote()
        }
    }
}

@Composable
private fun Header() {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        BrandHeader()
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "The bump bill",
                style = DearType.largeTitle,
            )
            Text(
                text = "Bengaluru roads. My lower back says thanks.",
                style = DearType.subheadline,
                color = ReceiptMuted,
            )
        }
    }
}

@Composable
private fun Receipt(
    rides: List<RideSummary>,
    onRideSelected: (String) -> Unit,
) {
    DearGormintCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ImpactCost(
                title = "ESTIMATED TOTAL",
                amount = rides.sumOf { it.protestTotal },
            )
            Text(
                text = "${DearGormintFormat.quantity(rides.size, "ride")} · " +
                    DearGormintFormat.quantity(rides.sumOf { it.events.size }, "jhatka"),
                style = DearType.caption,
            )
            ReceiptDivider()
            RecentRides(rides = rides, onRideSelected = onRideSelected)
            Text(
                text = "Estimated from the bumps your phone recorded.",
                style = DearType.footnote,
                color = ReceiptMuted,
            )
        }
    }
}

@Composable
private fun RecentRides(
    rides: List<RideSummary>,
    onRideSelected: (String) -> Unit,
) {
    Column {
        if (rides.isEmpty()) {
            Text("No rides yet", style = DearType.subheadlineMedium)
            Text(
                text = "Take the road you usually warn people about.",
                modifier = Modifier.padding(top = 4.dp),
                style = DearType.caption,
                color = ReceiptMuted,
            )
        } else {
            val recentRides = rides.take(3)
            recentRides.forEachIndexed { index, ride ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRideSelected(ride.id) }
                        .heightIn(min = 44.dp)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RideRow(ride = ride, modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ReceiptMuted.copy(alpha = 0.65f),
                        modifier = Modifier.size(20.dp),
                    )
                }
                if (index != recentRides.lastIndex) {
                    ReceiptDivider()
                }
            }
        }
    }
}

@Composable
private fun StartButton(
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        enabled = enabled,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ReceiptInk,
            contentColor = Color.White,
            disabledContainerColor = ReceiptInk.copy(alpha = 0.5f),
            disabledContentColor = Color.White,
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 16.dp,
            vertical = 14.dp,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(8.dp))
            Text("Start Ride", style = DearType.headline)
            Spacer(Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SafetyNote() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = null,
            tint = ReceiptMuted,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = "Use a vibration-dampening mount. Mount before moving and use the phone only when stopped.",
            style = DearType.caption,
            color = ReceiptMuted,
        )
    }
}
