package com.tuneflow.core.network.radio

import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class RadioAddressReaderTest {
    private val server = MockWebServer().apply { start() }

    @After
    fun stopServer() = server.shutdown()

    @Test
    fun readsAStreamAndAList() =
        runTest {
            server.enqueue(MockResponse().setHeader("Content-Type", "audio/mpeg").setBody("sound"))
            server.enqueue(
                MockResponse()
                    .setHeader("Content-Type", "audio/x-mpegurl")
                    .setBody("#EXTM3U\nhttp://a/one\nhttp://a/two"),
            )
            server.enqueue(
                MockResponse()
                    .setHeader("Content-Type", "application/octet-stream")
                    .setBody("""{"stations":[{"name":"Three","streams":[{"url":"http://a/three"}]}]}"""),
            )
            val reader = RadioAddressReader()
            val address = server.url("/radio").toString()

            assertEquals("My radio", reader.read(address, "My radio").single().name)
            assertEquals(listOf("http://a/one", "http://a/two"), reader.read(address).map { it.stream.url })
            assertEquals("Three", reader.read(address).single().name)
        }
}
