package com.tuneflow.tv

import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.printToString
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.tuneflow.core.network.radio.RadioDirectory
import com.tuneflow.core.network.radio.RadioFilter
import com.tuneflow.core.network.radio.RadioFilterValue
import com.tuneflow.core.network.radio.RadioSearch
import com.tuneflow.core.network.radio.RadioStation
import com.tuneflow.core.network.radio.RadioStations
import com.tuneflow.core.network.radio.radioStream
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Radio screen scenarios driven with remote control keys, on a made-up directory. */
class RadioScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val store = MemoryStations()
    private val directory = FakeDirectory()
    private val played = mutableListOf<Pair<List<String>, Int>>()

    @Before
    fun useRemoteControlMode() {
        instrumentation.setInTouchMode(false)
    }

    @Test
    fun emptyPage_offersToExploreOrToTypeAnAddress() {
        show()

        node(hasText("Explore radios")).assertIsDisplayed()
        node(hasText("Add by address")).assertIsDisplayed()
        // A television has no files to pick from.
        assertEquals(false, exists(hasText("Import a list (file)")))
        saveScreenshot("radio-tv-1-welcome")

        select(hasText("Add by address"))
        waitFor(hasText("Name (optional)"))
        saveScreenshot("radio-tv-2-address")
    }

    @Test
    fun explorer_listensAddsAndFiltersByGenre() {
        show()
        select(hasText("Explore radios"))
        waitFor(description("Radio: Bossa FM"))
        node(hasText("Brazil", substring = true)).assertIsDisplayed()

        select(description("Add Bossa FM to my radios"))
        waitFor(description("Remove Bossa FM from my radios"))
        assertEquals(listOf("Bossa FM"), store.names())

        select(description("Radio: Samba FM"))
        assertEquals(listOf(listOf("Bossa FM", "Samba FM") to 1), played)
        saveScreenshot("radio-tv-3-explorer")

        select(hasText("Genre ▾"))
        waitFor(hasText("Jazz"))
        saveScreenshot("radio-tv-4-genres")
        select(hasText("Jazz"))
        rule.waitUntil(TIMEOUT_MS) { directory.searches.last().genre == "jazz" }
    }

    @Test
    fun myRadios_movesToTheNeighbourWithTheRemote() {
        store.stations.value = stations("One", "Two", "Three")
        show()
        waitFor(description("Radio: One"))

        focus(description("Radio: One"))
        press(KeyEvent.KEYCODE_DPAD_RIGHT)
        press(KeyEvent.KEYCODE_DPAD_CENTER)

        assertEquals(listOf(listOf("One", "Two", "Three") to 1), played)
        saveScreenshot("radio-tv-5-mine")
    }

    @Test
    fun organise_movesThenRemovesEverything() {
        store.stations.value = stations("One", "Two")
        show()
        waitFor(description("Radio: One"))

        select(hasText("Organise"))
        select(description("Move down One"))
        rule.waitUntil(TIMEOUT_MS) { store.names() == listOf("Two", "One") }
        saveScreenshot("radio-tv-6-organise")

        select(description("Remove Two"))
        select(description("Remove One"))
        waitFor(hasText("Explore radios"))
    }

    private fun show() {
        val viewModel = RadioViewModel(store = store, directory = directory, countryCode = "BR")
        val host = RadioHost(viewModel) { items, index -> played += items.map { it.title } to index }
        rule.setContent {
            TuneFlowTheme(motionEnabled = false) {
                CompositionLocalProvider(LocalRadio provides host) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                        RadioScreen(playingId = null)
                    }
                }
            }
        }
        // A key sent before the window is ready for the remote control is lost.
        val window = rule.activity.window.decorView
        rule.waitUntil(TIMEOUT_MS) { window.hasWindowFocus() }
        instrumentation.setInTouchMode(false)
        rule.waitUntil(TIMEOUT_MS) { !window.isInTouchMode }
        rule.waitForIdle()
        // As someone would, move before pressing: the very first key only wakes the focus up.
        press(KeyEvent.KEYCODE_DPAD_DOWN)
    }

    private fun focus(matcher: SemanticsMatcher) {
        waitFor(matcher)
        node(matcher).performSemanticsAction(SemanticsActions.RequestFocus)
        rule.waitForIdle()
    }

    /** Puts the remote on the target, then presses its middle button. */
    private fun select(matcher: SemanticsMatcher) {
        focus(matcher)
        press(KeyEvent.KEYCODE_DPAD_CENTER)
    }

    private fun press(keyCode: Int) {
        instrumentation.sendKeyDownUpSync(keyCode)
        rule.waitForIdle()
    }

    private fun node(matcher: SemanticsMatcher) = rule.onAllNodes(matcher).onFirst()

    private fun exists(matcher: SemanticsMatcher) = rule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

    /** On failure, tells what the screen was showing instead. */
    private fun waitFor(matcher: SemanticsMatcher) {
        try {
            rule.waitUntil(TIMEOUT_MS) { exists(matcher) }
        } catch (error: ComposeTimeoutException) {
            val screen = rule.onAllNodes(isRoot()).onFirst().printToString()
            throw AssertionError("Never shown: ${matcher.description}\nSearches: ${directory.searches}\n$screen", error)
        }
    }

    private fun description(text: String) = hasContentDescription(text)

    private fun stations(vararg names: String) = names.map { RadioStation(it, it, listOf(radioStream("https://demo.invalid/$it"))) }

    private class MemoryStations : RadioStations {
        override val stations = MutableStateFlow(emptyList<RadioStation>())

        override suspend fun change(transform: (List<RadioStation>) -> List<RadioStation>) {
            stations.value = transform(stations.value)
        }

        fun names() = stations.value.map { it.name }
    }

    private inner class FakeDirectory : RadioDirectory {
        val searches = mutableListOf<RadioSearch>()

        override suspend fun search(search: RadioSearch): List<RadioStation> {
            searches += search
            return stations("Bossa FM", "Samba FM")
        }

        override suspend fun values(filter: RadioFilter) = listOf(RadioFilterValue("jazz", 12), RadioFilterValue("samba", 8))

        override suspend fun findLogo(station: RadioStation): String? = null

        override suspend fun reportListen(directoryId: String) = Unit
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L
    }
}
