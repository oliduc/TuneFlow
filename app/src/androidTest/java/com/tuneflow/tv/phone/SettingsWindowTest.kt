package com.tuneflow.tv.phone

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performScrollTo
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.tuneflow.tv.AppSettingsDialog
import com.tuneflow.tv.TuneFlowTheme
import com.tuneflow.tv.saveScreenshot
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Held upright, the buttons ending the settings must be scrolled entirely onto the screen. */
class SettingsWindowTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun lastButtonsAreEntirelyOnScreen() {
        // As the application does on a phone held upright.
        rule.runOnUiThread { WindowCompat.setDecorFitsSystemWindows(rule.activity.window, false) }
        rule.setContent {
            TuneFlowTheme(motionEnabled = false) {
                AppSettingsDialog(
                    currentThemeId = "rouge",
                    onPreviewTheme = {},
                    onSaveTheme = {},
                    onCancelTheme = {},
                    onMotionPreferenceSelected = {},
                    onOpenLog = {},
                )
            }
        }

        listOf("Save and apply selected theme", "Cancel and discard theme preview").forEach(::checkOnScreen)
    }

    private fun checkOnScreen(label: String) {
        val node = rule.onNode(hasContentDescription(label))
        node.performScrollTo()
        rule.waitForIdle()
        saveScreenshot("phone-settings-bottom-" + label.substringBefore(' ').lowercase())

        // What the screen really shows, which the window of a dialog may not match.
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        val shown = checkNotNull(device.wait(Until.findObject(By.desc(label)), TIMEOUT_MS)) { "Not on screen: $label" }
        val height = node.fetchSemanticsNode().size.height
        var lowest = 0
        rule.runOnUiThread {
            val decor = rule.activity.window.decorView
            val bars = ViewCompat.getRootWindowInsets(decor)?.getInsets(WindowInsetsCompat.Type.systemBars())
            lowest = decor.height - (bars?.bottom ?: 0)
        }
        val bounds = shown.visibleBounds
        assertTrue("Cut off: $label, ${bounds.height()} of $height px", bounds.height() >= height - 2)
        assertTrue("Under the bottom bar: $label, ${bounds.bottom} > $lowest", bounds.bottom <= lowest)
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L
    }
}
