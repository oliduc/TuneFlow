package com.tuneflow.core.design

import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class NoCoverTest {
    @Test
    fun anItemKeepsItsDrawingDuringALaunch() {
        assertEquals(noCoverStyle("Unusual", seed = 7), noCoverStyle("Unusual", seed = 7))
    }

    @Test
    fun everyDrawingIsUsed() {
        val drawn = (1..100).map { noCoverStyle("Album $it", seed = 7) }.toSet()

        assertEquals(NoCoverStyle.entries.toSet(), drawn)
    }

    @Test
    fun anOrdinaryPictureIsNotTakenForTheOneOfTheServer() {
        // The same size as one of the pictures of the server, but another content.
        val picture = Buffer().write(ByteArray(546))

        assertFalse(isServerPlaceholder(picture))
        assertEquals(546L, picture.size)
    }
}
