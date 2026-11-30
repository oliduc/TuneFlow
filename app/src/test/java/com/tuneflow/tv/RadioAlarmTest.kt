package com.tuneflow.tv

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone

class RadioAlarmTest {
    private val utc = TimeZone.getTimeZone("UTC")
    private val hour = 3_600_000L

    @Test
    fun ringsLaterTheSameDayOrTheNextOne() {
        // 1 January 1970, 06:00.
        val now = 6 * hour

        assertEquals(7 * hour, nextAlarmTime(7, 0, now, utc))
        assertEquals(29 * hour, nextAlarmTime(5, 0, now, utc))
        assertEquals(30 * hour, nextAlarmTime(6, 0, now, utc))
    }

    @Test
    fun theTimeIsWrittenWithTwoFigures() {
        assertEquals("07:05", RadioAlarm(7, 5, false, "A", "https://a").time)
    }
}
