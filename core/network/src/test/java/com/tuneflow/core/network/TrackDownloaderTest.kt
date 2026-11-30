package com.tuneflow.core.network

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

class TrackDownloaderTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val server = MockWebServer()

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.shutdown()

    private fun download(
        target: File,
        resume: Boolean = false,
    ) = FileDownloader().download(server.url("/track").toString(), target, resume)

    @Test
    fun savesTheFileOnceComplete() {
        server.enqueue(MockResponse().addHeader("Content-Type", "audio/flac").setBody("music"))
        val target = File(folder.root, "track.flac")

        download(target)

        assertEquals("music", target.readText())
    }

    @Test
    fun refusesAnErrorSentWithTheStatusOfASuccess() {
        server.enqueue(MockResponse().addHeader("Content-Type", "application/json").setBody("{}"))
        val target = File(folder.root, "track.flac")

        assertThrows(IOException::class.java) { download(target) }

        assertFalse(target.exists())
    }

    @Test
    fun completesWhatAnInterruptedAttemptLeft() {
        server.enqueue(MockResponse().setResponseCode(206).addHeader("Content-Type", "audio/flac").setBody("sic"))
        val target = File(folder.root, "track.flac")
        File(folder.root, "track.flac.part").writeText("mu")

        download(target, resume = true)

        assertEquals("music", target.readText())
        assertEquals("bytes=2-", server.takeRequest().getHeader("Range"))
    }
}
