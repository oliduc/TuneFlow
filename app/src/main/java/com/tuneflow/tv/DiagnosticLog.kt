package com.tuneflow.tv

import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * A short journal kept on the device to understand what went wrong, in particular during updates and
 * crashes. Nothing leaves the device unless the user shares it, and addresses are removed from it.
 */
internal class DiagnosticLog(
    directory: File,
    private val now: () -> Date = ::Date,
) {
    private val file = File(directory, "diagnostic.log")
    private val crashMarker = File(directory, "diagnostic.crash")

    @Synchronized
    fun add(message: String) {
        val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(now())
        val entry = "$time ${redactAddresses(message).trimEnd()}\n"
        // A journal that cannot be written must never be the reason the application fails.
        try {
            file.writeText((read() + entry).takeLast(MAX_LOG_CHARACTERS))
        } catch (_: IOException) {
            return
        }
    }

    @Synchronized
    fun read(): String =
        try {
            if (file.exists()) file.readText() else ""
        } catch (_: IOException) {
            ""
        }

    @Synchronized
    fun clear() {
        file.delete()
    }

    fun recordCrash(
        threadName: String,
        error: Throwable,
    ) {
        add("CRASH on thread $threadName\n${error.stackTraceToString().take(MAX_TRACE_CHARACTERS)}")
        try {
            crashMarker.writeText("")
        } catch (_: IOException) {
            return
        }
    }

    /** Whether the application crashed since this was last asked. */
    fun consumeCrash(): Boolean = crashMarker.delete()

    /** Writes every crash to the journal, then lets Android handle it as usual. */
    fun installCrashHandler() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        if (previous is CrashRecorder) return
        Thread.setDefaultUncaughtExceptionHandler(CrashRecorder(this, previous))
    }

    private class CrashRecorder(
        private val log: DiagnosticLog,
        private val previous: Thread.UncaughtExceptionHandler?,
    ) : Thread.UncaughtExceptionHandler {
        override fun uncaughtException(
            thread: Thread,
            error: Throwable,
        ) {
            runCatching { log.recordCrash(thread.name, error) }
            previous?.uncaughtException(thread, error)
        }
    }
}

/** Server addresses and stream links carry the account name and its access token. */
internal fun redactAddresses(text: String): String =
    text
        .replace(ADDRESS_REGEX, "<address>")
        .replace(HOST_REGEX, "host <address>")

/** One journal line per step of an update. The download progress is left out. */
internal fun AppUpdateUiState.journalLine(): String =
    when (this) {
        AppUpdateUiState.Hidden -> "update: no window"
        is AppUpdateUiState.Available -> "update: ${release.version} offered"
        is AppUpdateUiState.PermissionRequired ->
            "update: install permission required, denied before: $permissionWasDenied"
        is AppUpdateUiState.Downloading -> "update: downloading ${release.version} (${release.apkSizeBytes} bytes)"
        is AppUpdateUiState.ReadyToInstall -> "update: downloaded, ready to install"
        is AppUpdateUiState.Failed -> "update: failed, $message"
    }

private val ADDRESS_REGEX = Regex("[a-zA-Z][a-zA-Z0-9+.-]*://[^\\s\"']+")
private val HOST_REGEX = Regex("host \"[^\"]*\"")
private const val MAX_LOG_CHARACTERS = 40_000
private const val MAX_TRACE_CHARACTERS = 12_000
