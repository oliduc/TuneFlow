package com.tuneflow.core.network.radio

import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class RadioLogoPickerTest {
    private val server = MockWebServer()

    /** A picture is written here as its size alone. */
    private val picker =
        RadioLogoPicker(OkHttpClient(), "test") { bytes ->
            String(bytes).toIntOrNull()?.let { PictureSize(it, it) }
        }

    @Before
    fun start() {
        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse =
                    when (request.path) {
                        "/small.ico" -> MockResponse().setBody("16")
                        "/medium.png" -> MockResponse().setBody("128")
                        "/sharp.png", "/touch.png" -> MockResponse().setBody("512")
                        "/" -> MockResponse().setBody("""<link rel="apple-touch-icon" href="/touch.png">""")
                        else -> MockResponse().setResponseCode(404)
                    }
            }
        server.start()
    }

    @After
    fun stop() = server.shutdown()

    private fun address(path: String) = server.url(path).toString()

    @Test
    fun prefersASharpPictureToASmallOne() {
        val picked = picker.pick(address("/small.ico"), listOf(address("/gone.png"), address("/sharp.png")), emptyList())

        assertEquals(address("/sharp.png"), picked)
    }

    @Test
    fun takesTheIconOfTheSiteWhenTheDirectoryHasNothingGood() {
        val picked = picker.pick(null, listOf(address("/small.ico")), listOf(address("/")))

        assertEquals(address("/touch.png"), picked)
    }

    @Test
    fun keepsTheLargestPictureWhenNoneIsSharp() {
        val picked = picker.pick(address("/small.ico"), listOf(address("/medium.png")), emptyList())

        assertEquals(address("/medium.png"), picked)
    }

    @Test
    fun namesAreComparedWithoutSpacingOrQuality() {
        assertEquals(comparableRadioName("France Info"), comparableRadioName("franceinfo (HD) 128k"))
    }
}
