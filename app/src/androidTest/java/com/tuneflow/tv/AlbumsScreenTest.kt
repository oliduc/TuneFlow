package com.tuneflow.tv

import android.content.Context
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.tuneflow.feature.browse.AlbumSort
import com.tuneflow.feature.browse.AlbumsScreen
import com.tuneflow.feature.browse.AlbumsViewModel
import com.tuneflow.feature.browse.SharedPreferencesAlbumSortStore
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Albums screen scenarios driven with remote control keys, on made-up albums. */
class AlbumsScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val openedAlbums = mutableListOf<String>()

    @Before
    fun useRemoteControlMode() {
        instrumentation.setInTouchMode(false)
    }

    @Test
    fun opensWithNewestAlbumsFirst() {
        show(albumsViewModel())

        chip("Newest").assertIsSelected()
        assertFirstRow("Delta by Bruno, 2024", "Alpha by Diane, 2018", "Echo by Chloé, 2011", "Charlie by Alice, 2003")
        screenshot("1-albums-newest")
    }

    @Test
    fun remoteControl_changesSortAndStaysOnTheBar() {
        show(albumsViewModel())

        selectFromAlbums(position = ARTIST_POSITION)

        chip("Artist").assertIsSelected()
        assertFirstRow("Charlie by Alice", "Foxtrot by Alice", "Delta by Bruno", "Echo by Chloé")
        screenshot("2-albums-artist")

        // The chip to the right is only reached if the remote is still on "Artist".
        press(KeyEvent.KEYCODE_DPAD_RIGHT)
        press(KeyEvent.KEYCODE_DPAD_CENTER)

        chip("Newest").assertIsSelected()
    }

    @Test
    fun oldestSort_reversesTheYears() {
        show(albumsViewModel())

        selectFromAlbums(position = OLDEST_POSITION)

        chip("Oldest").assertIsSelected()
        assertFirstRow("Bravo by Emma, 1975", "Foxtrot by Alice, 1989", "Charlie by Alice, 2003", "Echo by Chloé, 2011")
        screenshot("3-albums-oldest")
    }

    @Test
    fun remoteControl_goesDownFromTheBarAndOpensAnAlbum() {
        show(albumsViewModel())
        selectFromAlbums(position = NAME_POSITION)

        press(KeyEvent.KEYCODE_DPAD_DOWN)
        press(KeyEvent.KEYCODE_DPAD_LEFT, times = AlbumSort.entries.size)
        press(KeyEvent.KEYCODE_DPAD_CENTER)

        assertEquals(listOf("Alpha"), openedAlbums)
    }

    @Test
    fun chosenSort_isKeptForTheNextVisit() {
        val context: Context = instrumentation.targetContext
        context.getSharedPreferences("tuneflow_album_preferences", Context.MODE_PRIVATE).edit().clear().commit()
        var current by mutableStateOf(albumsViewModel(SharedPreferencesAlbumSortStore(context)))
        showCurrent { current }
        selectFromAlbums(position = OLDEST_POSITION)

        rule.runOnUiThread { current = albumsViewModel(SharedPreferencesAlbumSortStore(context)) }
        waitForAlbums()

        chip("Oldest").assertIsSelected()
    }

    @Test
    fun serverError_keepsTheSortBar() {
        show(albumsViewModel(serverError = "Server unreachable"), expectAlbums = false)

        rule.onNodeWithText("Server unreachable").assertIsDisplayed()
        chip("Newest").assertIsDisplayed()
        screenshot("4-albums-error")
    }

    private fun show(
        viewModel: AlbumsViewModel,
        expectAlbums: Boolean = true,
    ) = showCurrent(expectAlbums) { viewModel }

    private fun showCurrent(
        expectAlbums: Boolean = true,
        current: () -> AlbumsViewModel,
    ) {
        rule.setContent {
            TuneFlowTheme(motionEnabled = false) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                ) {
                    val shown = current()
                    key(shown) {
                        AlbumsScreen(viewModel = shown, onAlbumSelected = { openedAlbums += it })
                    }
                }
            }
        }
        if (expectAlbums) waitForAlbums() else rule.waitForIdle()
    }

    /** Goes up from the albums to the sort bar, then picks the choice at [position]. */
    private fun selectFromAlbums(position: Int) {
        press(KeyEvent.KEYCODE_DPAD_UP)
        press(KeyEvent.KEYCODE_DPAD_LEFT, times = AlbumSort.entries.size)
        press(KeyEvent.KEYCODE_DPAD_RIGHT, times = position)
        press(KeyEvent.KEYCODE_DPAD_CENTER)
        waitForAlbums()
    }

    private fun press(
        keyCode: Int,
        times: Int = 1,
    ) {
        repeat(times) {
            instrumentation.sendKeyDownUpSync(keyCode)
            rule.waitForIdle()
        }
    }

    private fun chip(label: String) = rule.onNodeWithContentDescription("Sort albums by $label")

    private fun albumNodes() = rule.onAllNodes(hasContentDescription("Album: ", substring = true))

    private fun waitForAlbums() {
        rule.waitUntil(TIMEOUT_MS) { albumNodes().fetchSemanticsNodes().isNotEmpty() }
        rule.waitForIdle()
    }

    private fun assertFirstRow(vararg expected: String) {
        val nodes = albumNodes().fetchSemanticsNodes()
        // Centres are compared because the focused card is drawn slightly larger.
        val top = nodes.minOf { it.boundsInRoot.center.y }
        val firstRow =
            nodes
                .filter { it.boundsInRoot.center.y - top < it.boundsInRoot.height / 2 }
                .sortedBy { it.boundsInRoot.center.x }
                .map { it.config[SemanticsProperties.ContentDescription].first().removePrefix("Album: ") }
        assertEquals(expected.toList(), firstRow.take(expected.size))
    }

    private fun screenshot(name: String) {
        rule.waitForIdle()
        saveScreenshot(name)
    }

    private companion object {
        const val NAME_POSITION = 1
        const val ARTIST_POSITION = 2
        const val OLDEST_POSITION = 4
        const val TIMEOUT_MS = 10_000L
    }
}
