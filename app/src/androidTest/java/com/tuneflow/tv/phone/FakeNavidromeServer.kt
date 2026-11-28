package com.tuneflow.tv.phone

import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.concurrent.thread

/** A made-up music server running on the device, with silent tracks. */
internal class FakeNavidromeServer : AutoCloseable {
    private val socket = ServerSocket(0, BACKLOG, InetAddress.getByName("127.0.0.1"))
    private val track = silentWave()

    val address: String = "http://127.0.0.1:${socket.localPort}"

    init {
        thread(isDaemon = true) {
            while (!socket.isClosed) {
                try {
                    val client = socket.accept()
                    thread(isDaemon = true) { answer(client) }
                } catch (_: IOException) {
                    // Closing the server ends the wait for a connection.
                }
            }
        }
    }

    override fun close() = socket.close()

    private fun answer(client: Socket) {
        try {
            client.use {
                val reader = BufferedReader(InputStreamReader(it.getInputStream()))
                val path = reader.readLine()?.split(" ")?.getOrNull(1) ?: return
                while (!reader.readLine().isNullOrEmpty()) Unit
                val endpoint = path.substringBefore('?').substringAfterLast('/').removeSuffix(".view")
                val (status, type, body) =
                    when (endpoint) {
                        "stream" -> Triple("200 OK", "audio/wav", track)
                        "getCoverArt" -> Triple("404 Not Found", "text/plain", ByteArray(0))
                        else -> Triple("200 OK", "application/json", json(endpoint).toByteArray())
                    }
                val head = "HTTP/1.1 $status\r\nContent-Type: $type\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n"
                it.getOutputStream().apply {
                    write(head.toByteArray())
                    write(body)
                    flush()
                }
            }
        } catch (_: IOException) {
            // The player drops connections when it changes track.
        }
    }

    private fun json(endpoint: String): String {
        val content =
            when (endpoint) {
                "getAlbumList" -> """"albumList":{"album":[$albums]}"""
                "getAlbum" -> """"album":{"id":"a1","name":"Alpha","artist":"Alice","song":[$songs]}"""
                "getArtists" -> """"artists":{"index":[{"name":"A","artist":[$artist]}]}"""
                "getArtist" -> """"artist":{"id":"r1","name":"Alice","albumCount":6,"album":[$albums]}"""
                "getPlaylists" -> """"playlists":{"playlist":[{"id":"p1","name":"Morning","songCount":8,"duration":480}]}"""
                "getPlaylist" -> """"playlist":{"id":"p1","name":"Morning","entry":[$songs]}"""
                "getStarred2" -> """"starred2":{"album":[],"song":[]}"""
                "search3" -> """"searchResult3":{"artist":[$artist],"album":[$albums],"song":[$songs]}"""
                "getRandomSongs" -> """"randomSongs":{"song":[$songs]}"""
                "getOpenSubsonicExtensions" -> """"openSubsonicExtensions":[{"name":"songLyrics","versions":[1]}]"""
                "getLyricsBySongId" -> """"lyricsList":{"structuredLyrics":[{"lang":"eng","synced":true,"line":[$lyrics]}]}"""
                else -> """"type":"fake""""
            }
        return """{"subsonic-response":{"status":"ok","version":"1.16.1",$content}}"""
    }

    private val artist = """{"id":"r1","name":"Alice","albumCount":6}"""

    private val albums =
        listOf("Alpha", "Bravo", "Charlie", "Delta", "Echo", "Foxtrot")
            .mapIndexed { index, name ->
                """{"id":"a${index + 1}","name":"$name","artist":"Alice","year":${2000 + index},"songCount":8}"""
            }.joinToString(",")

    private val songs =
        (1..SONGS).joinToString(",") { number ->
            """{"id":"s$number","title":"Song $number","artist":"Alice","album":"Alpha",""" +
                """"albumId":"a1","artistId":"r1",""" +
                """"duration":$SECONDS,"track":$number,"suffix":"wav","contentType":"audio/wav"}"""
        }

    private val lyrics =
        (0 until LYRIC_LINES).joinToString(",") { """{"start":${it * 2000},"value":"Line ${it + 1}"}""" }

    private fun silentWave(): ByteArray {
        val dataSize = SECONDS * SAMPLE_RATE
        return ByteBuffer
            .allocate(WAVE_HEADER + dataSize)
            .order(ByteOrder.LITTLE_ENDIAN)
            .put("RIFF".toByteArray())
            .putInt(WAVE_HEADER - 8 + dataSize)
            .put("WAVEfmt ".toByteArray())
            .putInt(16)
            .putShort(1)
            .putShort(1)
            .putInt(SAMPLE_RATE)
            .putInt(SAMPLE_RATE)
            .putShort(1)
            .putShort(8)
            .put("data".toByteArray())
            .putInt(dataSize)
            // 128 is silence for 8-bit sound.
            .put(ByteArray(dataSize) { 128.toByte() })
            .array()
    }

    private companion object {
        const val BACKLOG = 50
        const val SONGS = 8
        const val SECONDS = 60
        const val SAMPLE_RATE = 8000
        const val WAVE_HEADER = 44
        const val LYRIC_LINES = 30
    }
}
