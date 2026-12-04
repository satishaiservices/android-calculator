package `in`.satishyadav.ganakayantram.ui.theme

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class ThemeScheduleTest {

    @Test
    fun dayAndNightSchedule_switchesAtExact0600And1800Boundaries() {
        assertFalse(ThemeSchedule.isDaytime(LocalTime.of(5, 59, 59)))
        assertTrue(ThemeSchedule.isDaytime(LocalTime.of(6, 0, 0)))
        assertTrue(ThemeSchedule.isDaytime(LocalTime.of(12, 30, 0)))
        assertTrue(ThemeSchedule.isDaytime(LocalTime.of(17, 59, 59)))
        assertFalse(ThemeSchedule.isDaytime(LocalTime.of(18, 0, 0)))
        assertFalse(ThemeSchedule.isDaytime(LocalTime.of(23, 59, 59)))
        assertFalse(ThemeSchedule.isDaytime(LocalTime.of(0, 0, 0)))
    }

    @Test
    fun manualOverride_takesPrecedenceOverLocalTime() {
        val noon = LocalTime.of(12, 0)
        val midnight = LocalTime.of(0, 0)

        assertFalse(ThemeSchedule.isNightThemeActive(ThemeMode.AUTO, noon))
        assertTrue(ThemeSchedule.isNightThemeActive(ThemeMode.AUTO, midnight))

        assertTrue(ThemeSchedule.isNightThemeActive(ThemeMode.MANUAL_NIGHT, noon))
        assertFalse(ThemeSchedule.isNightThemeActive(ThemeMode.MANUAL_DAY, midnight))
    }
}
