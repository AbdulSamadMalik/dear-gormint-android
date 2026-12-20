package com.deargormint.android.util

import com.deargormint.android.model.RideSummary
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

object DearGormintFormat {
    fun rupees(amount: Int): String {
        val sign = if (amount < 0) "-" else ""
        val digits = abs(amount).toString()
        if (digits.length <= 3) return "$sign₹$digits"

        val tail = digits.takeLast(3)
        val head = digits.dropLast(3)
        val groups = mutableListOf<String>()
        var index = head.length
        while (index > 0) {
            val start = max(0, index - 2)
            groups.add(0, head.substring(start, index))
            index = start
        }
        return "$sign₹${groups.joinToString(",")},$tail"
    }

    fun distance(meters: Double): String {
        if (meters >= 1_000) {
            return String.format(Locale.US, "%.1f km", meters / 1_000)
        }
        return "${meters.roundToInt()} m"
    }

    fun duration(duration: Double): String {
        val totalSeconds = max(0, duration.roundToInt())
        val hours = totalSeconds / 3_600
        val minutes = (totalSeconds % 3_600) / 60
        val seconds = totalSeconds % 60
        if (hours > 0) {
            return String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        }
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    fun speed(metersPerSecond: Double?): String {
        if (metersPerSecond == null) return "—"
        return String.format(Locale.US, "%.0f km/h", metersPerSecond * 3.6)
    }

    fun quantity(count: Int, singular: String, plural: String = "${singular}s"): String {
        return "$count ${if (count == 1) singular else plural}"
    }

    fun rideDate(instant: Instant): String {
        val formatter = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.getDefault())
            .withZone(ZoneId.systemDefault())
        return formatter.format(instant)
    }

    fun rideYear(instant: Instant): Int = instant.atZone(ZoneId.systemDefault()).year

    fun reportId(ride: RideSummary): String {
        return "BLR/${rideYear(ride.startedAt)}/${ride.id.take(6).uppercase(Locale.US)}"
    }
}
