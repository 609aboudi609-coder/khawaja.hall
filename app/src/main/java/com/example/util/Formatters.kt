package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToLong

object Formatters {
    private val numberFormat: NumberFormat
        get() = NumberFormat.getIntegerInstance(Locale.US)

    fun formatAmount(amountSyp: Long): String = numberFormat.format(amountSyp)

    fun formatSyp(amountSyp: Long): String = "${numberFormat.format(amountSyp)} ل.س"

    fun formatTimer(totalSeconds: Long): String {
        val safe = max(0L, totalSeconds)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun formatMinutesOfDay(minutesOfDay: Int): String {
        val safe = minutesOfDay.coerceIn(0, 1439)
        val hour24 = safe / 60
        val min = safe % 60
        val period = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%02d:%02d %s", hour12, min, period)
    }

    fun formatTimeRange(startMinutes: Int, durationMinutes: Int): String {
        val end = (startMinutes + durationMinutes) % 1440
        return "${formatMinutesOfDay(startMinutes)} - ${formatMinutesOfDay(end)}"
    }

    fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun offsetDateKey(dateKey: String, daysOffset: Int): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        cal.time = runCatching { sdf.parse(dateKey) }.getOrNull() ?: Date()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return sdf.format(cal.time)
    }

    fun formatDateArabic(dateKey: String): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = runCatching { sdf.parse(dateKey) }.getOrNull() ?: return dateKey
        val today = todayDateKey()
        val yesterday = offsetDateKey(today, -1)
        val tomorrow = offsetDateKey(today, 1)
        val dayMonth = SimpleDateFormat("dd / MM / yyyy", Locale.US).format(parsed)
        val dayName = when (Calendar.getInstance().apply { time = parsed }.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "الأحد"
            Calendar.MONDAY -> "الاثنين"
            Calendar.TUESDAY -> "الثلاثاء"
            Calendar.WEDNESDAY -> "الأربعاء"
            Calendar.THURSDAY -> "الخميس"
            Calendar.FRIDAY -> "الجمعة"
            Calendar.SATURDAY -> "السبت"
            else -> ""
        }
        return when (dateKey) {
            today -> "اليوم • $dayName ($dayMonth)"
            yesterday -> "أمس • $dayName ($dayMonth)"
            tomorrow -> "غداً • $dayName ($dayMonth)"
            else -> "$dayName • $dayMonth"
        }
    }

    fun formatShortTimestamp(ms: Long): String {
        return SimpleDateFormat("yyyy-MM-dd  HH:mm", Locale.US).format(Date(ms))
    }

    fun formatTimeOnly(ms: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = ms }
        val minOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return formatMinutesOfDay(minOfDay)
    }

    fun currentMinutesOfDay(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    /** Calculates live charge in SYP with minimum billing time and nearest rounding step */
    fun calculateTimeChargeSyp(
        elapsedSeconds: Long,
        hourlyRateSyp: Long,
        minBillingMinutes: Int,
        roundingStepSyp: Long,
    ): Long {
        if (elapsedSeconds <= 0L || hourlyRateSyp <= 0L) return 0L
        val elapsedMinutes = elapsedSeconds / 60.0
        val billableMinutes = max(elapsedMinutes, minBillingMinutes.coerceAtLeast(1).toDouble())
        val rawCharge = (billableMinutes / 60.0) * hourlyRateSyp
        if (roundingStepSyp <= 1L) return rawCharge.roundToLong()
        val rounded = (rawCharge / roundingStepSyp.toDouble()).roundToLong() * roundingStepSyp
        return if (rounded == 0L && rawCharge > 0.0) roundingStepSyp else rounded
    }

    /** True if [startA, startA+durA) overlaps [startB, startB+durB) */
    fun doTimeRangesOverlap(
        startA: Int,
        durationA: Int,
        startB: Int,
        durationB: Int,
    ): Boolean {
        val endA = startA + durationA
        val endB = startB + durationB
        return startA < endB && startB < endA
    }
}
