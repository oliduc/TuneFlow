package com.tuneflow.core.player

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SleepTimerTest {
    @Test
    fun stopsAfterTheChosenTimeAndGivesTheVolumeBack() =
        runTest {
            var volume = 1f
            var stops = 0
            val timer = SleepTimer(this, { currentTime }, { volume = it }, { stops++ })

            timer.set(15)
            advanceTimeBy(14 * 60_000L)
            assertEquals(0, stops)
            advanceTimeBy(2 * 60_000L)

            assertEquals(1, stops)
            assertEquals(1f, volume)
            assertNull(timer.remainingMs.value)
        }

    @Test
    fun aCancelledTimerStopsNothing() =
        runTest {
            var stops = 0
            val timer = SleepTimer(this, { currentTime }, {}, { stops++ })

            timer.set(15)
            timer.set(null)
            advanceTimeBy(20 * 60_000L)

            assertEquals(0, stops)
        }
}
