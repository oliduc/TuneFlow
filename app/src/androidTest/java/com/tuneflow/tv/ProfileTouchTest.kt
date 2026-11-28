package com.tuneflow.tv

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performTouchInput
import com.tuneflow.core.player.PlaybackQueue
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProfileTouchTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun tappingTheProfileOpensTheInformationWindow() {
        var openings = 0
        rule.setContent {
            TuneFlowTheme(motionEnabled = false) {
                NavRail(
                    currentSection = NavSection.Home,
                    playbackQueue = PlaybackQueue(),
                    playbackPositionMs = 0L,
                    videoVisible = false,
                    onVideoViewportBoundsChanged = {},
                    onSectionSelected = {},
                    onNowPlaying = {},
                    isNowPlayingActive = false,
                    username = "demo",
                    currentTimeText = "20:45",
                    appVersionName = "1.2.0",
                    onOpenAbout = { openings++ },
                )
            }
        }

        rule.onNode(hasContentDescription("User profile: demo", substring = true)).performTouchInput { click() }

        rule.runOnIdle { assertEquals(1, openings) }
    }
}
