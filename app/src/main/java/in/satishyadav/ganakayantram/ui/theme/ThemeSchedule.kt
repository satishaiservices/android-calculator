package `in`.satishyadav.ganakayantram.ui.theme

import java.time.LocalTime

enum class ThemeMode {
    AUTO,
    MANUAL_DAY,
    MANUAL_NIGHT
}

/**
 * Pure local-time schedule logic:
 * - Day Theme: 06:00 AM through 05:59:59 PM (hours 6..17)
 * - Night Theme: 06:00 PM through 05:59:59 AM (hours 18..23 and 0..5)
 */
object ThemeSchedule {
    const val DAY_START_HOUR = 6
    const val NIGHT_START_HOUR = 18

    fun isDaytime(localTime: LocalTime = LocalTime.now()): Boolean {
        return localTime.hour in DAY_START_HOUR until NIGHT_START_HOUR
    }

    fun isNightThemeActive(mode: ThemeMode, localTime: LocalTime = LocalTime.now()): Boolean {
        return when (mode) {
            ThemeMode.AUTO -> !isDaytime(localTime)
            ThemeMode.MANUAL_DAY -> false
            ThemeMode.MANUAL_NIGHT -> true
        }
    }

    /**
     * Computes milliseconds until the next minute boundary (+50ms buffer) so the
     * lightweight ticker refreshes promptly at 06:00 and 18:00 without polling.
     */
    fun millisUntilNextMinuteTick(localTime: LocalTime = LocalTime.now()): Long {
        val remainingSeconds = 60 - localTime.second
        val remainingMillis = (remainingSeconds * 1000L) - (localTime.nano / 1_000_000L) + 50L
        return remainingMillis.coerceIn(500L, 60_500L)
    }
}
