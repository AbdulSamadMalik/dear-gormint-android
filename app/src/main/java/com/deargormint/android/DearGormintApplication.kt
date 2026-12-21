package com.deargormint.android

import android.app.Application
import com.deargormint.android.data.RideStore
import com.deargormint.android.data.SettingsStore
import com.deargormint.android.service.RideSessionController

/**
 * Process-lifetime singletons shared by the UI and the ride foreground service.
 *
 * Keeping the ride session here instead of in a ViewModel is what lets an
 * active recording outlive the activity (screen off, task removed, ...).
 */
class DearGormintApplication : Application() {
    val rideStore: RideStore by lazy { RideStore(this) }
    val settingsStore: SettingsStore by lazy { SettingsStore(this) }
    val rideSession: RideSessionController by lazy { RideSessionController(this, rideStore) }
}
