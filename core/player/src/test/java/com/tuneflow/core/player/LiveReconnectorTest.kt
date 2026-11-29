package com.tuneflow.core.player

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LiveReconnectorTest {
    @Test
    fun `waits longer after each failure and stops when cancelled`() =
        runTest {
            var retries = 0
            val reconnector = LiveReconnector(this, { true }, { retries++ })

            reconnector.onFailure()
            advanceTimeBy(reconnectDelayMs(0))
            runCurrent()
            reconnector.onFailure()
            advanceTimeBy(reconnectDelayMs(0))
            runCurrent()
            assertEquals(1, retries)
            advanceTimeBy(reconnectDelayMs(1))
            runCurrent()
            assertEquals(2, retries)

            reconnector.onFailure()
            reconnector.cancel()
            advanceTimeBy(LIVE_STALL_TIMEOUT_MS * 2)
            assertEquals(2, retries)
        }
}
