package com.deargormint.android.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.deargormint.android.DearGormintApplication
import com.deargormint.android.MainActivity
import com.deargormint.android.R
import com.deargormint.android.util.DearGormintFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * Keeps a ride recording alive while the app is in the background.
 *
 * The service drives the process-lifetime [RideSessionController] held by
 * [DearGormintApplication] and promotes the process to a typed foreground
 * service for the duration of the ride. A partial wake lock keeps the CPU
 * awake so sensor and location callbacks still arrive with the screen off.
 */
class RideRecordService : Service() {

    private val dearest: DearGormintApplication by lazy { application as DearGormintApplication }
    private val session: RideSessionController
        get() = dearest.rideSession

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var foregroundStarted = false
    private var hasRideStarted = false
    private var wakeLock: PowerManager.WakeLock? = null
    private var lastNotificationKey: String? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        scope.launch {
            session.uiState.collect { state -> onSessionState(state) }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            session.stopRide()
            if (!session.uiState.value.isPresentingRecorder) {
                finishService()
            }
            return START_NOT_STICKY
        }

        if (!ensureForeground()) {
            // Could not be promoted to the foreground; stop instead of
            // risking a "did not call startForeground" crash.
            stopSelf()
            return START_NOT_STICKY
        }

        if (session.uiState.value.state == RideSessionState.IDLE && !hasRideStarted) {
            session.startRide()
            hasRideStarted = session.uiState.value.state != RideSessionState.IDLE
            if (!hasRideStarted) {
                finishService()
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        if (session.uiState.value.isPresentingRecorder) {
            // Best effort: save the ride instead of leaving a half-written one.
            session.stopRide()
        }
        releaseWakeLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    private fun onSessionState(state: RideSessionUiState) {
        if (state.state != RideSessionState.IDLE) {
            hasRideStarted = true
        }
        if (foregroundStarted) {
            updateNotification(state)
        }
        if (foregroundStarted && hasRideStarted && state.state == RideSessionState.IDLE) {
            hasRideStarted = false
            finishService()
        }
    }

    private fun ensureForeground(): Boolean {
        if (foregroundStarted) return true
        return runCatching {
            startForeground(
                NOTIFICATION_ID,
                buildNotification(session.uiState.value),
                foregroundTypes(),
            )
            foregroundStarted = true
            acquireWakeLock()
        }.isSuccess
    }

    private fun finishService() {
        releaseWakeLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
        foregroundStarted = false
        stopSelf()
    }

    /**
     * A location foreground service is what keeps GPS updates flowing in the
     * background. Without location permission the health type lets the
     * accelerometer keep recording.
     */
    private fun foregroundTypes(): Int {
        val fine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return if (fine || coarse) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION or
                ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
        } else {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
        }
    }

    private fun acquireWakeLock() {
        // Keep the CPU awake for the ride so sensor and location callbacks are
        // still delivered with the screen off. The 12 h timeout is a safety
        // net; the lock is released as soon as the ride finishes.
        val powerManager = getSystemService(PowerManager::class.java) ?: return
        wakeLock = powerManager
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "DearGormint:ride")
            .apply {
                setReferenceCounted(false)
                acquire(TimeUnit.HOURS.toMillis(12))
            }
    }

    private fun releaseWakeLock() {
        wakeLock?.let { lock ->
            if (lock.isHeld) lock.release()
        }
        wakeLock = null
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.ride_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.ride_channel_description)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun updateNotification(state: RideSessionUiState) {
        val key = "${state.state}:${state.elapsedTime.toInt()}:${state.events.size}:" +
            "${state.distanceMeters.toInt()}:${state.locationStatusText}"
        if (key == lastNotificationKey) return
        lastNotificationKey = key
        getSystemService(NotificationManager::class.java)
            ?.notify(NOTIFICATION_ID, buildNotification(state))
    }

    private fun buildNotification(state: RideSessionUiState): Notification {
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, RideRecordService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = when (state.state) {
            RideSessionState.PREPARING -> "Starting ride recording"
            RideSessionState.RECORDING -> "Recording ride"
            RideSessionState.STOPPING -> "Saving ride"
            RideSessionState.IDLE -> "Ride saved"
        }
        val detail = when (state.state) {
            RideSessionState.PREPARING -> state.locationStatusText
            RideSessionState.RECORDING -> listOf(
                DearGormintFormat.duration(state.elapsedTime),
                DearGormintFormat.distance(state.distanceMeters),
                "${state.events.size} bumps",
            ).joinToString(" · ")
            RideSessionState.STOPPING -> "Finishing up…"
            RideSessionState.IDLE -> "Recording stopped"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_ride)
            .setContentTitle(title)
            .setContentText(detail)
            .setContentIntent(contentIntent)
            .addAction(R.drawable.ic_symbol_close, getString(R.string.ride_notification_stop), stopIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setShowWhen(false)
            .build()
    }

    companion object {
        const val ACTION_START = "com.deargormint.android.action.RIDE_START"
        const val ACTION_STOP = "com.deargormint.android.action.RIDE_STOP"

        private const val CHANNEL_ID = "ride_recording"
        private const val NOTIFICATION_ID = 7

        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, RideRecordService::class.java).setAction(ACTION_START),
            )
        }
    }
}
