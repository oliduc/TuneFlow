package com.tuneflow.core.network.radio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RadioListParserTest {
    @Test
    fun readsStationsWithTheirQualities() {
        val stations =
            RadioListParser.parse(
                """{"stations":[{"name":"One","country":"fr","preferred":1,""" +
                    """"streams":[{"label":"32k","url":"https://a/low"},{"label":"128k","url":"https://a/high"}]},""" +
                    """{"name":"Empty","streams":[]}]}""",
            )

        assertEquals(1, stations.size)
        assertEquals("FR", stations.single().countryCode)
        assertEquals("https://a/high", stations.single().stream.url)
    }

    @Test
    fun readsPlaylists() {
        val m3u = "#EXTM3U\n#EXTINF:-1 tvg-logo=\"https://a/logo.png\",Two\nhttp://a/two\nhttp://a.example:8000/three"
        val pls = "[playlist]\nFile1=http://a/four\nTitle1=Four"

        val fromM3u = RadioListParser.parse(m3u)

        assertEquals(listOf("Two", "a.example"), fromM3u.map { it.name })
        assertEquals("https://a/logo.png", fromM3u.first().logoUrl)
        assertEquals("Four", RadioListParser.parse(pls).single().name)
    }

    @Test
    fun unreadableTextAndSegmentedStreamsListNothing() {
        assertTrue(RadioListParser.parse("{not json").isEmpty())
        assertTrue(RadioListParser.parse("#EXTM3U\n#EXT-X-VERSION:3\nhttps://a/segment.ts").isEmpty())
    }
}
