package com.deargormint.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import com.deargormint.android.R
import androidx.compose.ui.unit.dp
import com.deargormint.android.model.RideSummary
import com.deargormint.android.ui.components.BrandHeader
import com.deargormint.android.ui.components.DearGormintCard
import com.deargormint.android.ui.components.ImpactCost
import com.deargormint.android.ui.components.ReceiptDivider
import com.deargormint.android.ui.components.RideRow
import com.deargormint.android.ui.components.SectionHeading
import com.deargormint.android.ui.theme.DearGormintLayout
import com.deargormint.android.ui.theme.DearType
import com.deargormint.android.ui.theme.ImpactMajor
import com.deargormint.android.ui.theme.ReceiptCanvas
import com.deargormint.android.ui.theme.ReceiptInk
import com.deargormint.android.ui.theme.ReceiptMuted
import com.deargormint.android.ui.theme.ReceiptPaper
import com.deargormint.android.util.DearGormintFormat

@Composable
fun HistoryScreen(
    rides: List<RideSummary>,
    onRideSelected: (String) -> Unit,
    onDeleteRide: (RideSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    var rideToDelete by remember { mutableStateOf<RideSummary?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ReceiptCanvas),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 570.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = DearGormintLayout.scrollBottomPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    BrandHeader()
                    Text("History", style = DearType.largeTitle)
                }
            }
            item {
                HistoryReceipt(rides)
            }
            if (rides.isNotEmpty()) {
                item {
                    SectionHeading("Saved rides")
                }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(ReceiptPaper),
                    ) {
                        rides.forEachIndexed { index, ride ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onRideSelected(ride.id) }
                                    .heightIn(min = 44.dp)
                                    .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RideRow(ride = ride, modifier = Modifier.weight(1f))
                                IconButton(onClick = { rideToDelete = ride }) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_symbol_delete),
                                        contentDescription = "Delete ride",
                                        tint = ReceiptMuted,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            if (index != rides.lastIndex) {
                                ReceiptDivider(Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    val pendingDelete = rideToDelete
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { rideToDelete = null },
            title = { Text("Delete this ride?", style = DearType.headline) },
            text = {
                Text(
                    "This removes the ride summary and its raw CSV files.",
                    style = DearType.subheadline,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteRide(pendingDelete)
                        rideToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ImpactMajor),
                ) {
                    Text("Delete Ride")
                }
            },
            dismissButton = {
                TextButton(onClick = { rideToDelete = null }) {
                    Text("Cancel")
                }
            },
            containerColor = ReceiptPaper,
            titleContentColor = ReceiptInk,
            textContentColor = ReceiptMuted,
        )
    }
}

@Composable
private fun HistoryReceipt(rides: List<RideSummary>) {
    DearGormintCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ImpactCost(
                title = "ALL-TIME BUMP BILL",
                amount = rides.sumOf { it.protestTotal },
            )
            Text(
                text = "${DearGormintFormat.quantity(rides.size, "ride")} · " +
                    DearGormintFormat.quantity(rides.sumOf { it.events.size }, "jhatka"),
                style = DearType.caption,
            )
            if (rides.isEmpty()) {
                ReceiptDivider()
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("No saved rides", style = DearType.subheadlineMedium)
                    Text(
                        text = "Maybe the roads are fine. We haven’t checked.",
                        style = DearType.caption,
                        color = ReceiptMuted,
                    )
                }
            }
        }
    }
}
