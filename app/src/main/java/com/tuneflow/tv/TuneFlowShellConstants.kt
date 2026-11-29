@file:Suppress("MatchingDeclarationName")

package com.tuneflow.tv

import com.tuneflow.feature.browse.HomeCategoryKind

internal enum class NavSection { Home, Library, Search, Radio }

/** The name of the section in the menu, before translation. */
internal val NavSection.title: String
    get() =
        when (this) {
            NavSection.Home -> "Home"
            NavSection.Library -> "Library"
            NavSection.Search -> "Search"
            NavSection.Radio -> "Radio"
        }

/** The two views of the library. */
internal enum class LibraryTab { Albums, Playlists }

internal fun LibraryTab.toDestination(): ShellDestination =
    when (this) {
        LibraryTab.Albums -> ShellDestination.Albums
        LibraryTab.Playlists -> ShellDestination.Playlists
    }

internal const val EXIT_CONFIRM_TIMEOUT_MS = 2000L

internal sealed interface ShellDestination {
    data object Home : ShellDestination

    data object Albums : ShellDestination

    data object Playlists : ShellDestination

    data object Search : ShellDestination

    data object Radio : ShellDestination

    data class HomeCategory(val category: HomeCategoryKind) : ShellDestination

    data class Album(val albumId: String) : ShellDestination

    data class Artist(val artistId: String) : ShellDestination

    data object NowPlaying : ShellDestination
}

internal fun NavSection.toDestination(libraryTab: LibraryTab): ShellDestination =
    when (this) {
        NavSection.Home -> ShellDestination.Home
        NavSection.Library -> libraryTab.toDestination()
        NavSection.Search -> ShellDestination.Search
        NavSection.Radio -> ShellDestination.Radio
    }
