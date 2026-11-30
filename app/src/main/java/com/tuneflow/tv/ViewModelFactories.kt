package com.tuneflow.tv

import android.content.Context
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tuneflow.core.network.DefaultNavidromeClientProvider
import com.tuneflow.core.network.NetworkResult
import com.tuneflow.core.network.SearchHistoryStore
import com.tuneflow.core.network.SessionStore
import com.tuneflow.core.network.radio.RadioBrowserDirectory
import com.tuneflow.core.network.radio.RadioStation
import com.tuneflow.core.network.radio.RadioStationsStore
import com.tuneflow.core.network.radio.serverRadioStations
import com.tuneflow.core.player.ScrobbleReporter
import com.tuneflow.core.player.TvPlayerManager
import com.tuneflow.feature.auth.AuthRepository
import com.tuneflow.feature.auth.AuthViewModel
import com.tuneflow.feature.browse.AlbumDetailViewModel
import com.tuneflow.feature.browse.AlbumsViewModel
import com.tuneflow.feature.browse.ArtistDetailViewModel
import com.tuneflow.feature.browse.BrowseRepository
import com.tuneflow.feature.browse.HomeCategoryViewModel
import com.tuneflow.feature.browse.PlaylistsViewModel
import com.tuneflow.feature.browse.SearchViewModel
import com.tuneflow.feature.browse.SharedPreferencesAlbumSortStore
import com.tuneflow.feature.playback.LyricsProvider
import com.tuneflow.feature.playback.PlaybackViewModel
import com.tuneflow.feature.video.SharedPreferencesVideoConsentStore
import com.tuneflow.feature.video.VideoViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale

fun authViewModelFactory(
    repository: AuthRepository,
    sessionStore: SessionStore,
) = viewModelFactory {
    initializer { AuthViewModel(repository, sessionStore) }
}

fun homeViewModelFactory(repository: BrowseRepository) =
    viewModelFactory {
        initializer { HomeViewModel(repository) }
    }

fun albumsViewModelFactory(
    repository: BrowseRepository,
    context: Context,
) = viewModelFactory {
    initializer { AlbumsViewModel(repository, SharedPreferencesAlbumSortStore(context.applicationContext)) }
}

fun homeCategoryViewModelFactory(repository: BrowseRepository) =
    viewModelFactory {
        initializer { HomeCategoryViewModel(repository) }
    }

fun albumDetailViewModelFactory(repository: BrowseRepository) =
    viewModelFactory {
        initializer { AlbumDetailViewModel(repository) }
    }

fun artistDetailViewModelFactory(repository: BrowseRepository) =
    viewModelFactory {
        initializer { ArtistDetailViewModel(repository) }
    }

fun playlistsViewModelFactory(repository: BrowseRepository) =
    viewModelFactory {
        initializer { PlaylistsViewModel(repository) }
    }

fun searchViewModelFactory(
    repository: BrowseRepository,
    historyStore: SearchHistoryStore,
) = viewModelFactory {
    initializer { SearchViewModel(repository, historyStore) }
}

internal fun radioViewModelFactory(
    context: Context,
    appVersionName: String,
    sessionStore: SessionStore,
) = viewModelFactory {
    initializer {
        RadioViewModel(
            store = RadioStationsStore(context.applicationContext),
            directory = RadioBrowserDirectory(userAgent = "TuneFlow/$appVersionName"),
            countryCode = Locale.getDefault().country,
            serverStations = { readServerRadios(sessionStore) },
        )
    }
}

fun playbackViewModelFactory(
    manager: TvPlayerManager,
    lyricsProvider: LyricsProvider,
) = viewModelFactory {
    initializer { PlaybackViewModel(manager, lyricsProvider) }
}

fun videoViewModelFactory(
    context: Context,
    manager: TvPlayerManager,
    scrobbleReporter: ScrobbleReporter,
) = viewModelFactory {
    initializer {
        VideoViewModel(
            audio = manager,
            consentStore = SharedPreferencesVideoConsentStore(context),
            nativeBackend = createNativeVideoBackend(context),
            scrobbleReporter = scrobbleReporter,
            externalLauncher = YouTubeAppLauncher(context.applicationContext),
        )
    }
}

private suspend fun readServerRadios(sessionStore: SessionStore): List<RadioStation> =
    withContext(Dispatchers.IO) {
        val session = sessionStore.sessionState.value ?: throw IOException("signed out")
        when (val result = DefaultNavidromeClientProvider.create(session).getInternetRadios()) {
            is NetworkResult.Success -> serverRadioStations(result.data)
            is NetworkResult.Error -> throw IOException(result.message)
        }
    }
