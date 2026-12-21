package com.deargormint.android.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.deargormint.android.R
import com.deargormint.android.ui.components.BrandHeader
import com.deargormint.android.ui.components.DearGormintCard
import com.deargormint.android.ui.components.ReceiptDivider
import com.deargormint.android.ui.theme.DearType
import com.deargormint.android.ui.theme.ReceiptCanvas
import com.deargormint.android.ui.theme.ReceiptInk
import com.deargormint.android.ui.theme.ReceiptMuted
import com.deargormint.android.ui.theme.ReceiptPaper

/**
 * First-launch setup screen. Asks for the two runtime permissions a ride needs
 * (location and notifications) once, instead of interrupting every ride start.
 * Both are optional: the rider can skip and record motion-only.
 */
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { onFinished() }

    val requestPermissions = {
        val missingPermissions = buildList {
            if (!hasLocationPermission(context)) {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
                add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
            if (!hasNotificationPermission(context)) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (missingPermissions.isEmpty()) {
            onFinished()
        } else {
            permissionLauncher.launch(missingPermissions.toTypedArray())
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ReceiptCanvas)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 570.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    BrandHeader()
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Before your first ride",
                            style = DearType.largeTitle,
                        )
                        Text(
                            text = "Two permissions keep the receipt honest.",
                            style = DearType.subheadline,
                            color = ReceiptMuted,
                        )
                    }
                }

                DearGormintCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        PermissionRow(
                            index = "01",
                            title = "Location",
                            description = "Pins where each jhatka happened and fills in the distance on your ride.",
                        )
                        ReceiptDivider()
                        PermissionRow(
                            index = "02",
                            title = "Notifications",
                            description = "Shows the ongoing recording notice Android needs to keep a ride alive in the background.",
                        )
                        ReceiptDivider()
                        Text(
                            text = "Motion sensors need no permission. A ride keeps recording with the screen off.",
                            style = DearType.footnote,
                            color = ReceiptMuted,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = requestPermissions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ReceiptInk,
                        contentColor = ReceiptPaper,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_ph_map_pin_bold),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.size(8.dp))
                        Text("Set up permissions", style = DearType.headline)
                        Spacer(Modifier.weight(1f))
                        Icon(
                            painter = painterResource(R.drawable.ic_ph_caret_right_bold),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                TextButton(
                    onClick = onFinished,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Not now",
                        style = DearType.subheadlineMedium,
                        color = ReceiptMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(
    index: String,
    title: String,
    description: String,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(ReceiptInk.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = index,
                style = DearType.captionBold,
                color = ReceiptInk,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = title, style = DearType.subheadlineMedium)
            Text(text = description, style = DearType.caption, color = ReceiptMuted)
        }
    }
}

private fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
}

private fun hasNotificationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
    ) == PackageManager.PERMISSION_GRANTED
