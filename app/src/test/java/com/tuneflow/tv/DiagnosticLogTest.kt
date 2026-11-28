package com.tuneflow.tv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DiagnosticLogTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun addressesAndHostNamesNeverReachTheLog() {
        val log = DiagnosticLog(folder.root)

        log.add("failed on https://music.example/rest/stream.view?u=me&t=secret&s=salt")
        log.add("Unable to resolve host \"music.example\"")

        val text = log.read()
        assertFalse(text.contains("music.example"))
        assertFalse(text.contains("secret"))
        assertTrue(text.contains("failed on <address>"))
    }

    @Test
    fun crashIsKeptAndReportedOnce() {
        DiagnosticLog(folder.root).recordCrash("main", IllegalStateException("boom"))

        val log = DiagnosticLog(folder.root)
        assertTrue(log.consumeCrash())
        assertFalse(log.consumeCrash())
        assertTrue(log.read().contains("java.lang.IllegalStateException: boom"))
    }

    @Test
    fun onlyTheMostRecentPartIsKept() {
        val log = DiagnosticLog(folder.root)

        repeat(100) { log.add("$it " + "x".repeat(1_000)) }

        assertEquals(40_000, log.read().length)
        assertTrue(log.read().contains(" 99 "))
    }

    @Test
    fun clearingEmptiesTheLog() {
        val log = DiagnosticLog(folder.root)
        log.add("line")

        log.clear()

        assertEquals("", log.read())
    }
}
