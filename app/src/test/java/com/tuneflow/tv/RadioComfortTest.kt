package com.tuneflow.tv

import com.tuneflow.core.network.radio.NowOnAir
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RadioComfortTest {
    @Test
    fun aSongCanBeLookedUpAndAShowCannot() {
        val links = songSearchLinks(NowOnAir(song = "Ça ira", artist = "Joyce"))

        assertEquals("https://www.deezer.com/search/Joyce%20%C3%87a%20ira", links.last().second)
        assertTrue(songSearchLinks(NowOnAir(show = "News")).isEmpty())
    }

    @Test
    fun theTimeLeftIsWrittenInMinutes() {
        assertEquals("15:00", sleepCountdown(15 * 60_000L))
        assertEquals("0:05", sleepCountdown(4_200L))
    }
}
