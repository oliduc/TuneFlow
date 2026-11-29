package com.tuneflow.core.network.radio

import org.junit.Assert.assertEquals
import org.junit.Test

class RadioStationListTest {
    private fun station(name: String) = RadioStation(name, name, listOf(radioStream("https://a/$name")))

    private val list = listOf(station("a"), station("b"), station("c"))

    @Test
    fun aStationIsListedOnce() {
        val sameAddress = station("a").copy(id = "other")

        assertEquals(list, RadioStationList.add(list, listOf(sameAddress)))
        assertEquals(4, RadioStationList.add(list, listOf(station("d"), station("d"))).size)
    }

    @Test
    fun stationsMoveWithinTheList() {
        assertEquals(listOf("b", "a", "c"), RadioStationList.move(list, "b", -1).map { it.id })
        assertEquals(listOf("a", "b", "c"), RadioStationList.move(list, "c", 1).map { it.id })
        assertEquals(listOf("a", "c"), RadioStationList.remove(list, station("b")).map { it.id })
    }

    @Test
    fun readsTheDirectoryAnswers() {
        val stations =
            RadioBrowserDirectory.parseStations(
                """[{"stationuuid":"u1","name":" Jazz ","url":"http://a/jazz","url_resolved":"http://a/jazz.m3u8",""" +
                    """"favicon":"","tags":"jazz,soul,funk","countrycode":"BR","codec":"AAC","bitrate":128,"hls":1}]""",
            )
        val countries =
            RadioBrowserDirectory.parseValues(
                """[{"name":"Brazil","iso_3166_1":"br","stationcount":3}]""",
                RadioFilter.Country,
            )

        assertEquals("radio:u1", stations.single().id)
        assertEquals("Jazz", stations.single().name)
        assertEquals("jazz, soul", stations.single().description)
        assertEquals(radioStream("http://a/jazz.m3u8", "128k AAC"), stations.single().stream)
        assertEquals(null, stations.single().logoUrl)
        assertEquals("BR", countries.single().value)
    }
}
