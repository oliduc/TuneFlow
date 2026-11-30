package com.tuneflow.tv.phone

import android.app.NotificationManager
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import com.tuneflow.core.player.PlayerGraph
import com.tuneflow.core.player.TuneFlowPlaybackService
import com.tuneflow.tv.MainActivity
import com.tuneflow.tv.saveScreenshot
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.roundToInt

/**
 * Goes through the whole application on a simulated phone, using finger taps only. Every step is
 * tried even after a failure, and the report lists what did not answer or did not fit the screen.
 */
class PhoneJourneyTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val server = FakeNavidromeServer()
    private val failures = mutableListOf<String>()
    private var stepNumber = 0

    @After
    fun stopServer() = server.close()

    @Test
    fun everyScreenAnswersToTouch() {
        step("sign-in") {
            type("Navidrome URL", server.address)
            type("Username", "demo")
            type("Password", "demo")
            tap(hasText("Login"))
            waitFor(description("Home navigation tab"))
        }
        step("home") { reach(description("Album: ")) }
        step("home-show-all-in-headings") {
            waitFor(hasText("Show all ›"))
            assertTrue("The large cards are still there", !exists(hasText("Load more")))
        }
        step("profile-window") {
            tap(description("User profile:"))
            waitFor(hasText("Check for Updates"))
        }
        step("settings-french") {
            tap(hasText("Settings"))
            tap(hasText("Français"))
            waitFor(hasText("Paramètres"))
        }
        step("settings-theme") {
            tap(description("Thème Bleu."))
            tap(description("Enregistrer et appliquer"))
            waitFor(description("Onglet Accueil"))
        }
        step("home-french") { waitFor(description("Onglet Bibliothèque")) }
        step("back-to-english") {
            tap(description("Profil :"))
            buttonsFit("Se déconnecter", "Paramètres", "Fermer", "Rechercher une mise à jour")
            saveScreenshot("phone-about-french")
            tap(hasText("Paramètres"))
            tap(hasText("English"))
            tap(description("Save and apply selected theme"))
            waitFor(description("Home navigation tab"))
        }
        step("albums") {
            tap(description("Library navigation tab"))
            tap(description("Sort albums by Artist"))
            waitFor(description("Album: Alpha"))
        }
        step("album-page") {
            tap(description("Album: Alpha"))
            waitFor(description("Play album"))
        }
        step("play-album") {
            tap(description("Play album"))
            waitFor(description("Now Playing: Song"))
        }
        step("player") {
            // Held upright, the bar at the bottom also has a "Next track" button: look for the player's own.
            if (!exists(exactDescription("Track list"))) tap(description("Now Playing: Song"))
            waitFor(exactDescription("Track list"))
        }
        step("player-pause") {
            tap(exactDescription("Pause"))
            waitFor(exactDescription("Play"))
        }
        step("player-next") {
            tap(exactDescription("Next track"))
            waitFor(playing("Song 2"))
        }
        step("player-track-list") {
            if (!exists(description("Track: Song"))) tap(exactDescription("Track list"))
            tap(description("Track: Song 3"))
            // Held upright, the list takes the place of the player: back to its buttons.
            if (exists(hasText("Back to the player"))) tap(hasText("Back to the player"))
            waitFor(playing("Song 3"))
        }
        step("player-favorite") {
            tap(exactDescription("Add to favorites"))
            waitFor(exactDescription("Remove from favorites"))
        }
        step("player-album-page") {
            tap(exactDescription("Show the album"))
            // The album being played: the same button pauses it, then resumes it.
            tap(description("Pause album"))
            tap(description("Play album"))
            waitFor(description("Pause album"))
            Espresso.pressBack()
            waitFor(description("Next track"))
        }
        step("player-focus-after-album") { waitFor(playPause() and isFocused()) }
        step("player-artist-page") {
            tap(exactDescription("Show the artist"))
            waitFor(description("Album: Bravo"))
            Espresso.pressBack()
            waitFor(description("Next track"))
        }
        step("player-focus-after-artist") { waitFor(playPause() and isFocused()) }
        step("player-lyrics") {
            tap(exactDescription("Lyrics"))
            waitFor(hasText("Follow"))
        }
        step("playlists") {
            tap(description("Library navigation tab"))
            tap(description("Playlists view"))
            tap(description("Playlist: Morning"))
            waitFor(description("Play playlist"))
        }
        step("play-playlist") {
            tap(description("Play playlist"))
            waitFor(description("Now Playing: Song 1"))
        }
        step("search") {
            tap(description("Search navigation tab"))
            tap(hasText("Search your library"))
            waitFor(hasSetTextAction())
            rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("Alp")
            Espresso.closeSoftKeyboard()
            reach(description("Album: Alpha"))
        }
        step("home-again") {
            tap(description("Home navigation tab"))
            reach(description("Album: "))
        }
        // The radio added here is the test server itself: the public directory is not needed.
        step("radio-add-by-address") {
            tap(description("Radio navigation tab"))
            tap(hasText("Add by address"))
            type("Address", "${server.address}/rest/stream")
            tap(hasText("Add"))
            waitFor(description("Radio: 127.0.0.1"))
        }
        step("radio-play") {
            tap(description("Radio: 127.0.0.1"))
            tap(description("Now Playing: 127.0.0.1"))
            waitFor(hasText("♥ In my radios"))
            waitFor(exactDescription("Next radio"))
        }
        step("radio-pause-and-resume") {
            waitFor(exactDescription("Pause"))
            tap(exactDescription("Pause"))
            tap(exactDescription("Play"))
            waitFor(exactDescription("Pause"))
        }
        step("radio-sideways") {
            turn(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, Configuration.ORIENTATION_LANDSCAPE)
            waitFor(exactDescription("Next radio"))
            tap(exactDescription("Pause"))
            tap(exactDescription("Play"))
            saveScreenshot("phone-radio-sideways-player")
            tap(description("Radio navigation tab"))
            waitFor(description("Radio: 127.0.0.1"))
            saveScreenshot("phone-radio-sideways-list")
        }
        // Whatever happened sideways, the following steps are made upright.
        step("radio-upright-again") {
            turn(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, Configuration.ORIENTATION_PORTRAIT)
        }
        step("radio-organise") {
            tap(description("Radio navigation tab"))
            tap(hasText("Organise"))
            tap(description("Remove 127.0.0.1"))
            waitFor(hasText("Explore radios"))
        }
        step("background-playback") {
            tap(description("User profile:"))
            tap(hasText("Settings"))
            waitFor(hasText("15 seconds", substring = true))
            assertTrue("A removed delay is still offered", !exists(hasText("5 minutes", substring = true)))
            tap(exactDescription("Keep playing in the background : On"))
            tap(description("Save and apply selected theme"))
            tap(description("Library navigation tab"))
            tap(description("Albums view"))
            tap(description("Album: Alpha"))
            tap(description("Play album"))
            waitFor(description("Now Playing: Song 1"))
            checkMusicGoesOnAfterLeaving()
        }
        step("playback-after-service-stop") { checkPlayerSurvivesItsService() }
        step("log-out") {
            tap(description("User profile:"))
            tap(hasText("Log Out"))
            waitFor(hasText("Log Out of TuneFlowX?"))
            tap(hasText("Log Out"))
            waitFor(hasText("Navidrome URL"))
        }

        assertTrue("Steps that failed: ${failures.joinToString()}", failures.isEmpty())
    }

    private fun step(
        name: String,
        actions: () -> Unit,
    ) {
        stepNumber++
        val label = "phone-%02d-%s".format(stepNumber, name)
        try {
            dismissUpdateOffer()
            actions()
            report("OK      $label")
        } catch (failure: Throwable) {
            failures += name
            report("FAILED  $label : ${failure.message?.lineSequence()?.take(3)?.joinToString(" ")}")
        }
        runCatching { saveScreenshot(label) }
    }

    /** Taps like a finger would, after noting whether the target is comfortable to reach. */
    private fun tap(matcher: SemanticsMatcher) {
        waitFor(matcher)
        val node = rule.onAllNodes(matcher).onFirst()
        // Only scrollable containers can bring a node into view.
        runCatching { node.performScrollTo() }
        val semantics = node.fetchSemanticsNode()
        val shown = semantics.boundsInRoot
        val full = semantics.size.width.toFloat() * semantics.size.height
        val visible = if (full > 0) (shown.width * shown.height / full * 100).roundToInt() else 0
        val height = (shown.height / rule.activity.resources.displayMetrics.density).roundToInt()
        if (visible < MOSTLY_VISIBLE) report("LAYOUT  only $visible% visible: ${matcher.description}")
        // Fingers need 48 dp; a little is allowed for rounding.
        if (height < COMFORTABLE_HEIGHT) report("LAYOUT  only $height dp high: ${matcher.description}")
        if (visible < MOSTLY_VISIBLE) throw AssertionError("Off the screen, cannot be touched: ${matcher.description}")
        node.performTouchInput { click() }
        rule.waitForIdle()
    }

    private fun turn(
        requested: Int,
        expected: Int,
    ) {
        rule.runOnUiThread { rule.activity.requestedOrientation = requested }
        rule.waitUntil(TIMEOUT_MS) { rule.activity.resources.configuration.orientation == expected }
        rule.waitForIdle()
    }

    /** Presses Home, then expects the music and its notification, and comes back. */
    private fun checkMusicGoesOnAfterLeaving() {
        val context = rule.activity.applicationContext
        val player = PlayerGraph.get(context)
        rule.waitUntil(TIMEOUT_MS) { player.isPlaying.value }
        shell("input keyevent KEYCODE_HOME")
        Thread.sleep(BACKGROUND_MS)
        val playing = player.isPlaying.value
        val notifications = context.getSystemService(NotificationManager::class.java).activeNotifications.size
        shell("monkey -p ${context.packageName} -c android.intent.category.LAUNCHER 1")
        Thread.sleep(RETURN_MS)
        assertTrue("The music stopped in the background", playing)
        assertTrue("No playback notification", notifications > 0)
        waitFor(description("Now Playing: Song 1"))
    }

    /** Android stops an idle service on its own: the music must still start afterwards. */
    private fun checkPlayerSurvivesItsService() {
        val context = rule.activity.applicationContext
        val player = PlayerGraph.get(context)
        rule.runOnUiThread { player.pause() }
        context.stopService(Intent(context, TuneFlowPlaybackService::class.java))
        Thread.sleep(RETURN_MS)
        rule.runOnUiThread { player.play() }
        rule.waitUntil(TIMEOUT_MS) { player.isPlaying.value }
    }

    private fun shell(command: String) {
        val output = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
        // Reading to the end waits for the command to finish.
        ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
    }

    /** Every button must be entirely on screen, with its label on a single line. */
    private fun buttonsFit(vararg labels: String) {
        val nodes =
            labels.map { label ->
                waitFor(hasText(label))
                rule.onAllNodes(hasText(label)).onFirst().fetchSemanticsNode()
            }
        val lowest = nodes.minOf { it.size.height }
        nodes.zip(labels).forEach { (node, label) ->
            val shown = node.boundsInRoot
            assertTrue("Cut off: $label", shown.height >= node.size.height - 1 && shown.width >= node.size.width - 1)
            assertTrue("On several lines: $label", node.size.height <= lowest * 1.2f)
        }
    }

    /** Swipes up as a finger would until the target shows, for content below the fold. */
    private fun reach(matcher: SemanticsMatcher) {
        waitFor(hasScrollAction())
        var swipes = 0
        while (!appears(matcher) && swipes < MAX_SWIPES) {
            rule.onRoot().performTouchInput { swipeUp(startY = height * SWIPE_FROM, endY = height * SWIPE_TO) }
            swipes++
        }
        waitFor(matcher)
        if (swipes > 0) report("SCROLL  $swipes swipe(s) needed to reach: ${matcher.description}")
    }

    private fun appears(matcher: SemanticsMatcher) = runCatching { rule.waitUntil(SHORT_TIMEOUT_MS) { exists(matcher) } }.isSuccess

    private fun type(
        field: String,
        text: String,
    ) {
        tap(hasText(field))
        waitFor(hasSetTextAction())
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(text)
        Espresso.closeSoftKeyboard()
        rule.waitForIdle()
    }

    private fun dismissUpdateOffer() {
        if (exists(hasText("Update Available"))) tap(hasText("Later"))
    }

    private fun exists(matcher: SemanticsMatcher) = rule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

    private fun waitFor(matcher: SemanticsMatcher) {
        try {
            rule.waitUntil(TIMEOUT_MS) { exists(matcher) }
        } catch (failure: Throwable) {
            throw AssertionError("Nothing on screen matches: ${matcher.description}", failure)
        }
    }

    /** The track named by the player: in the side rail when held sideways, under the cover when upright. */
    private fun playing(title: String) = description("Now Playing: $title") or hasText(title)

    private fun playPause() = exactDescription("Pause") or exactDescription("Play")

    private fun description(text: String) = hasContentDescription(text, substring = true)

    private fun exactDescription(text: String) = hasContentDescription(text)

    private fun report(line: String) {
        Log.i("TOUCH_REPORT", line)
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L
        const val BACKGROUND_MS = 8_000L
        const val RETURN_MS = 2_000L
        const val SHORT_TIMEOUT_MS = 2_000L
        const val MAX_SWIPES = 8
        const val SWIPE_FROM = 0.85f
        const val SWIPE_TO = 0.35f
        const val MOSTLY_VISIBLE = 90
        const val COMFORTABLE_HEIGHT = 46
    }
}
