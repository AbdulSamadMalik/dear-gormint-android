package com.deargormint.android

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.deargormint.android.data.RideStore
import com.deargormint.android.data.SettingsStore
import com.deargormint.android.service.RideRecordService
import com.deargormint.android.service.RideSessionController

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val dearest = application as DearGormintApplication

    val store = dearest.rideStore
    val settings = dearest.settingsStore
    val session = dearest.rideSession

    /** Starts the foreground service, which owns the actual recording. */
    fun startRide() {
        RideRecordService.start(getApplication())
    }

    fun stopRide() {
        session.stopRide()
    }
}
