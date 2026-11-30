package com.tuneflow.core.network.radio

import com.tuneflow.core.network.InternetRadioDto
import org.junit.Assert.assertEquals
import org.junit.Test

class ServerRadiosTest {
    @Test
    fun entriesWithoutAnAddressAreLeftOut() {
        val stations =
            serverRadioStations(
                listOf(
                    InternetRadioDto("A", "https://a/stream", "https://a"),
                    InternetRadioDto("B", "  "),
                ),
            )

        assertEquals(listOf("A"), stations.map { it.name })
        assertEquals("https://a", stations.single().homepage)
    }
}
