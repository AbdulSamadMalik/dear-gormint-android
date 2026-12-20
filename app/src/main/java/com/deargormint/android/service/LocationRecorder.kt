package com.deargormint.android.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlin.math.abs

class LocationRecorder(context: Context) : LocationListener {
    sealed interface Status {
        data object WaitingForPermission : Status
        data object Recording : Status
        data object Denied : Status
        data class Unavailable(val message: String) : Status
    }

    private val applicationContext = context.applicationContext
    private val locationManager =
        applicationContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    private var onLocation: ((Location) -> Unit)? = null
    private var onStatus: ((Status) -> Unit)? = null
    private val activeProviders = mutableSetOf<String>()

    @SuppressLint("MissingPermission")
    fun start(onLocation: (Location) -> Unit, onStatus: (Status) -> Unit) {
        this.onLocation = onLocation
        this.onStatus = onStatus

        val manager = locationManager
        if (manager == null) {
            onStatus(Status.Unavailable("Location services are not available on this device."))
            return
        }

        val fineGranted = ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            onStatus(Status.Denied)
            return
        }

        val locationEnabled = runCatching { manager.isLocationEnabled }.getOrDefault(false)
        if (!locationEnabled) {
            onStatus(Status.Unavailable("Location Services are disabled."))
            return
        }

        val providers = buildList {
            if (fineGranted && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
        }

        if (providers.isEmpty()) {
            onStatus(Status.Unavailable("No location provider is available."))
            return
        }

        var started = 0
        for (provider in providers) {
            val didStart = runCatching {
                manager.requestLocationUpdates(
                    provider,
                    1_000L,
                    0f,
                    this,
                    Looper.getMainLooper(),
                )
                activeProviders += provider
                true
            }.getOrDefault(false)
            if (didStart) started += 1
        }

        if (started == 0) {
            onStatus(Status.Unavailable("Location updates could not be started."))
        } else {
            onStatus(Status.Recording)
        }
    }

    fun stop() {
        val manager = locationManager
        if (manager != null) {
            runCatching { manager.removeUpdates(this) }
        }
        activeProviders.clear()
        onLocation = null
        onStatus = null
    }

    override fun onLocationChanged(location: Location) {
        if (location.accuracy < 0 || location.accuracy > 100) return
        if (abs(location.time - System.currentTimeMillis()) > 10_000) return
        onLocation?.invoke(location)
    }

    override fun onProviderEnabled(provider: String) {
        if (activeProviders.isNotEmpty()) {
            onStatus?.invoke(Status.Recording)
        }
    }

    override fun onProviderDisabled(provider: String) {
        val manager = locationManager ?: return
        val anyEnabled = activeProviders.any { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
        if (!anyEnabled) {
            onStatus?.invoke(Status.Unavailable("Location services were turned off."))
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
}
