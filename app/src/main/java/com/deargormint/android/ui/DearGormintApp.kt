package com.deargormint.android.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.deargormint.android.R
import androidx.core.content.ContextCompat
import com.deargormint.android.MainViewModel
import com.deargormint.android.data.FontChoice
import com.deargormint.android.data.ThemeMode
import com.deargormint.android.ui.screens.HistoryScreen
import com.deargormint.android.ui.screens.HomeScreen
import com.deargormint.android.ui.screens.RecordingScreen
import com.deargormint.android.ui.screens.RideDetailScreen
import com.deargormint.android.ui.screens.SettingsScreen
import com.deargormint.android.ui.theme.DearType
import com.deargormint.android.ui.theme.ReceiptCanvas
import com.deargormint.android.ui.theme.ReceiptInk
import com.deargormint.android.ui.theme.ReceiptMuted
import com.deargormint.android.ui.theme.ReceiptPaper

@Composable
fun DearGormintApp(
    viewModel: MainViewModel,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    fontChoice: FontChoice,
    onFontChoiceChange: (FontChoice) -> Unit,
) {
    val context = LocalContext.current
    val rides by viewModel.store.rides.collectAsState()
    val persistenceError by viewModel.store.persistenceError.collectAsState()
    val session by viewModel.session.uiState.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedRideId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedRide = rides.firstOrNull { it.id == selectedRideId }
    val saveableStateHolder = rememberSaveableStateHolder()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.startRide()
    }

    val startRide = {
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
            viewModel.startRide()
        } else {
            permissionLauncher.launch(missingPermissions.toTypedArray())
        }
    }

    if (session.isPresentingRecorder) {
        RecordingScreen(
            session = session,
            onStopRide = viewModel::stopRide,
        )
    } else if (selectedRide != null) {
        RideDetailScreen(
            ride = selectedRide,
            fileFor = viewModel.store::fileFor,
            onBack = { selectedRideId = null },
            onDelete = { ride ->
                viewModel.store.delete(ride)
                selectedRideId = null
            },
        )
    } else {
        Scaffold(
            containerColor = ReceiptCanvas,
            bottomBar = {
                NavigationBar(containerColor = ReceiptPaper) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(painterResource(R.drawable.ic_nav_home), contentDescription = null) },
                        label = { Text("Ride", style = DearType.navLabel) },
                        colors = navigationColors(),
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(painterResource(R.drawable.ic_nav_history), contentDescription = null) },
                        label = { Text("History", style = DearType.navLabel) },
                        colors = navigationColors(),
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(painterResource(R.drawable.ic_nav_settings), contentDescription = null) },
                        label = { Text("Settings", style = DearType.navLabel) },
                        colors = navigationColors(),
                    )
                }
            },
        ) { innerPadding ->
            when (selectedTab) {
                0 -> saveableStateHolder.SaveableStateProvider(0) {
                    HomeScreen(
                        rides = rides,
                        session = session,
                        onStartRide = startRide,
                        onRideSelected = { selectedRideId = it },
                        modifier = Modifier.padding(innerPadding),
                    )
                }

                1 -> saveableStateHolder.SaveableStateProvider(1) {
                    HistoryScreen(
                        rides = rides,
                        onRideSelected = { selectedRideId = it },
                        onDeleteRide = viewModel.store::delete,
                        modifier = Modifier.padding(innerPadding),
                    )
                }

                else -> saveableStateHolder.SaveableStateProvider(2) {
                    SettingsScreen(
                        themeMode = themeMode,
                        onThemeModeChange = onThemeModeChange,
                        fontChoice = fontChoice,
                        onFontChoiceChange = onFontChoiceChange,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }

    val errorMessage = session.errorMessage ?: persistenceError
    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = {
                viewModel.session.clearError()
                viewModel.store.clearPersistenceError()
            },
            title = { Text("Dear Gormint", style = DearType.headline) },
            text = { Text(errorMessage, style = DearType.subheadline) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.session.clearError()
                        viewModel.store.clearPersistenceError()
                    },
                ) {
                    Text("OK")
                }
            },
            containerColor = ReceiptPaper,
            titleContentColor = ReceiptInk,
            textContentColor = ReceiptMuted,
        )
    }
}

@Composable
private fun navigationColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = ReceiptInk,
    selectedTextColor = ReceiptInk,
    indicatorColor = ReceiptInk.copy(alpha = 0.09f),
    unselectedIconColor = ReceiptMuted,
    unselectedTextColor = ReceiptMuted,
)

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
