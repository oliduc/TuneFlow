package com.tuneflow.tv.phone

import androidx.activity.ComponentActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import com.tuneflow.core.network.AppRelease
import com.tuneflow.core.network.AppUpdateRepository
import com.tuneflow.tv.AppUpdateCoordinator
import com.tuneflow.tv.AppUpdateDialog
import com.tuneflow.tv.AppUpdatePromptStore
import com.tuneflow.tv.TuneFlowTheme
import kotlinx.coroutines.CompletableDeferred
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Presses the update button on a device and follows the window through the whole download. */
class UpdateWindowTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val halfway = CompletableDeferred<Unit>()
    private val finished = CompletableDeferred<Unit>()

    @Test
    fun updateButtonGoesThroughTheDownload() {
        lateinit var coordinator: AppUpdateCoordinator
        rule.setContent {
            val scope = rememberCoroutineScope()
            coordinator =
                remember {
                    AppUpdateCoordinator(
                        repository = SlowRepository(),
                        promptStore = ForgetfulPromptStore(),
                        updateCacheDirectory = File(rule.activity.cacheDir, "updates-test"),
                        currentVersion = "1.0.0",
                        scope = scope,
                    )
                }
            val state by coordinator.state.collectAsState()
            TuneFlowTheme(motionEnabled = true) {
                AppUpdateDialog(
                    state = state,
                    onUpdateNow = coordinator::startDownload,
                    onOpenInstallSettings = {},
                    onRetry = coordinator::retryDownload,
                    onLater = coordinator::snooze,
                )
            }
        }
        rule.runOnIdle { coordinator.checkNow() }
        waitFor("Update Now")

        rule.onNode(hasText("Update Now")).performClick()
        waitFor("0%")

        halfway.complete(Unit)
        waitFor("50%")

        finished.complete(Unit)
        waitFor("Preparing Update")
    }

    private fun waitFor(text: String) {
        rule.waitUntil(TIMEOUT_MS) {
            rule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private inner class SlowRepository : AppUpdateRepository {
        override suspend fun latestRelease() = AppRelease("2.0.0", "https://github.com/demo.apk", 100L, null)

        override suspend fun downloadApk(
            release: AppRelease,
            destination: File,
            onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
        ) {
            halfway.await()
            onProgress(50L, 100L)
            finished.await()
        }
    }

    private class ForgetfulPromptStore : AppUpdatePromptStore {
        override val lastSuccessfulCheckAtMs = 0L
        override val snoozeUntilMs = 0L

        override fun recordSuccessfulCheck(atMs: Long) = Unit

        override fun snooze(untilMs: Long) = Unit
    }
}

private const val TIMEOUT_MS = 10_000L
