package com.tuneflow.core.network

import com.google.gson.Gson
import org.junit.Assert.assertTrue
import org.junit.Test

class EmptyListParsingTest {
    private val gson = Gson()

    private inline fun <reified T> parse(json: String): T = gson.fromJson(json, T::class.java)

    @Test
    fun `an artist without any album has an empty album list`() {
        val artist = parse<ArtistDetailDto>("""{"id":"ar-1","name":"Guest","albumCount":0}""")

        assertTrue(artist.toDetail().albums.isEmpty())
    }

    @Test
    fun `an empty playlist has no track`() {
        val playlist = parse<PlaylistDetailDto>("""{"id":"pl-1","name":"New"}""")

        assertTrue(playlist.toDetail().tracks.isEmpty())
    }

    @Test
    fun `an album without any song has no track`() {
        val album = parse<AlbumDetailDto>("""{"id":"al-1","name":"Empty"}""")

        assertTrue(album.toDetail().tracks.isEmpty())
    }

    @Test
    fun `an extension without any version has an empty version list`() {
        assertTrue(parse<OpenSubsonicExtensionDto>("""{"name":"songLyrics"}""").versions.isEmpty())
    }
}
