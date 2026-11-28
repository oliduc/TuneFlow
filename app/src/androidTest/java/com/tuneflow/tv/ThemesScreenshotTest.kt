package com.tuneflow.tv

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.tuneflow.core.design.AppLanguage
import com.tuneflow.core.design.Translations
import com.tuneflow.core.design.TuneFlowChromeColors
import com.tuneflow.core.design.TuneFlowShapes
import com.tuneflow.core.design.TuneFlowThemes
import com.tuneflow.core.network.ScreenScaleOption
import com.tuneflow.core.player.PlaybackQueue
import com.tuneflow.feature.browse.AlbumsScreen
import org.junit.After
import org.junit.Rule
import org.junit.Test

/** Pictures of the Red and Blue themes, to be looked at; the layout mirrors the main screen frame. */
class ThemesScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @After
    fun restoreEnglish() {
        Translations.language = AppLanguage.English
    }

    @Test
    fun french_albums() {
        Translations.language = AppLanguage.French
        albums("rouge", "french-albums", albumPrefix = "Album : ")
    }

    @Test
    fun french_homeBanner() {
        Translations.language = AppLanguage.French
        homeBanner("bleu", "french-home")
    }

    @Test
    fun french_settings() {
        Translations.language = AppLanguage.French
        settings("default", "french-settings")
        rule.onNodeWithText("Paramètres").assertExists()
    }

    @Test
    fun rouge_albums() = albums("rouge")

    @Test
    fun bleu_albums() = albums("bleu")

    @Test
    fun rouge_homeBanner() = homeBanner("rouge")

    @Test
    fun bleu_homeBanner() = homeBanner("bleu")

    @Test
    fun rouge_settings() = settings("rouge")

    @Test
    fun bleu_settings() = settings("bleu")

    private fun albums(
        themeId: String,
        name: String = "theme-$themeId-albums",
        albumPrefix: String = "Album: ",
    ) {
        val viewModel = albumsViewModel()
        rule.setContent {
            Frame(themeId) {
                AlbumsScreen(viewModel = viewModel, onAlbumSelected = {})
            }
        }
        rule.waitUntil(TIMEOUT_MS) {
            rule.onAllNodes(hasContentDescription(albumPrefix, substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
        capture(name)
    }

    private fun homeBanner(
        themeId: String,
        name: String = "theme-$themeId-home",
    ) {
        rule.setContent {
            Frame(themeId) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    TuneFlowChromeColors {
                        HomeHero(
                            playbackQueue = PlaybackQueue(),
                            onPrimaryAction = {},
                            onSecondaryAction = {},
                            onShuffleLibrary = {},
                        )
                    }
                }
            }
        }
        capture(name)
    }

    private fun settings(
        themeId: String,
        name: String = "theme-$themeId-settings",
    ) {
        rule.setContent {
            Frame(themeId) {
                AppSettingsDialog(
                    currentThemeId = themeId,
                    onPreviewTheme = {},
                    onSaveTheme = {},
                    onCancelTheme = {},
                )
            }
        }
        capture(name)
    }

    @Composable
    private fun Frame(
        themeId: String,
        content: @Composable () -> Unit,
    ) {
        TuneFlowTheme(theme = TuneFlowThemes.fromId(themeId), motionEnabled = false) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
            ) {
                TuneFlowSafeArea {
                    TuneFlowScaledContent(scaleFactor = ScreenScaleOption.Compact.factor) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .clip(TuneFlowShapes.surface)
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                    .padding(22.dp),
                            horizontalArrangement = Arrangement.spacedBy(22.dp),
                        ) {
                            TuneFlowChromeColors {
                                NavRail(
                                    currentSection = NavSection.Albums,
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
                                    onOpenAbout = {},
                                )
                            }
                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                            ) {
                                content()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun capture(name: String) {
        rule.waitForIdle()
        saveScreenshot(name)
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L
    }
}
