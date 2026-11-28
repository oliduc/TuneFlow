package com.tuneflow.tv

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tuneflow.core.design.LocalCompactScreen
import com.tuneflow.core.design.LocalTuneFlowMotion
import com.tuneflow.core.design.TuneFlowArtwork
import com.tuneflow.core.design.TuneFlowShapes
import com.tuneflow.core.design.tr
import com.tuneflow.core.player.PlaybackQueue
import com.tuneflow.core.player.QueueItem
import com.tuneflow.feature.playback.LyricsRenderer
import com.tuneflow.feature.playback.LyricsUiState
import com.tuneflow.feature.playback.songProgress

@Composable
internal fun CinematicPlaybackScreensaverOverlay(
    playbackQueue: PlaybackQueue,
    playbackPositionMs: Long,
    lyricsState: LyricsUiState,
    currentTimeText: String,
) {
    val currentItem = playbackQueue.currentItem ?: return
    val lyrics = resolveScreensaverLyrics(lyricsState, currentItem.id)
    val motion = LocalTuneFlowMotion.current
    val offset = ambientBurnInOffset(playbackPositionMs)
    val offsetX by
        animateDpAsState(
            targetValue = offset.xDp.dp,
            animationSpec =
                if (motion.enabled) {
                    tween(1_200, easing = FastOutSlowInEasing)
                } else {
                    snap()
                },
            label = "ambient-offset-x",
        )
    val offsetY by
        animateDpAsState(
            targetValue = offset.yDp.dp,
            animationSpec =
                if (motion.enabled) {
                    tween(1_200, easing = FastOutSlowInEasing)
                } else {
                    snap()
                },
            label = "ambient-offset-y",
        )
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        TuneFlowArtwork(
            model = currentItem.artUrl,
            contentDescription = null,
            width = 1280.dp,
            height = 720.dp,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.68f,
            placeholderText = currentItem.title,
            fallbackPainterResId = R.drawable.ic_tuneflow_brand,
            requestSizePx = AMBIENT_BACKGROUND_REQUEST_PX,
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors =
                                listOf(
                                    Color.Black.copy(alpha = 0.90f),
                                    Color.Black.copy(alpha = 0.62f),
                                    Color.Black.copy(alpha = 0.82f),
                                ),
                        ),
                    ),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.20f), Color.Black.copy(alpha = 0.70f)),
                        ),
                    ),
        )

        Text(
            text = currentTimeText,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 44.dp, end = 56.dp),
        )

        val compact = LocalCompactScreen.current
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .offset(x = offsetX, y = offsetY)
                    .padding(
                        horizontal = if (compact) 32.dp else 64.dp,
                        vertical = if (compact) 20.dp else 60.dp,
                    ),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 24.dp else 56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NowPlayingSummary(
                item = currentItem,
                positionMs = playbackPositionMs,
                narrow = compact || lyrics != null,
                modifier = Modifier.weight(1f),
            )

            if (lyrics != null) {
                Column(
                    modifier =
                        Modifier
                            .width(if (compact) 300.dp else 470.dp)
                            .fillMaxHeight(if (compact) 1f else 0.84f)
                            .clip(TuneFlowShapes.panel)
                            .background(Color.Black.copy(alpha = 0.30f))
                            .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = tr("Lyrics"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    LyricsRenderer(
                        lyrics = lyrics,
                        positionMs = playbackPositionMs,
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        autoFollow = true,
                        interactive = false,
                        songProgress = songProgress(playbackPositionMs, currentItem.durationMs),
                    )
                }
            }
        }
    }
}

/** The cover with the song beside it, then the progress bar and the playback buttons. */
@Composable
private fun NowPlayingSummary(
    item: QueueItem,
    positionMs: Long,
    narrow: Boolean,
    modifier: Modifier = Modifier,
) {
    val compact = LocalCompactScreen.current
    val artSize =
        when {
            compact -> 140.dp
            narrow -> 220.dp
            else -> 320.dp
        }
    val durationMs = item.durationMs.coerceAtLeast(0L)
    Column(modifier = modifier, verticalArrangement = Arrangement.Center) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(if (compact) 20.dp else 32.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TuneFlowArtwork(
                model = item.artUrl,
                contentDescription = item.title,
                width = artSize,
                height = artSize,
                modifier = Modifier.size(artSize).clip(TuneFlowShapes.artwork),
                contentScale = ContentScale.Crop,
                placeholderText = item.title,
                fallbackPainterResId = R.drawable.ic_tuneflow_brand,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = item.title,
                    style =
                        if (narrow) {
                            MaterialTheme.typography.headlineMedium
                        } else {
                            MaterialTheme.typography.displaySmall
                        },
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.artist,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                item.album.takeIf(String::isNotBlank)?.let { album ->
                    Text(
                        text = album,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(if (compact) 12.dp else 28.dp))
        LinearProgressIndicator(
            progress = { songProgress(positionMs, durationMs) },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(TuneFlowShapes.progressTrack),
            trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = ambientFormatTime(positionMs),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = ambientFormatTime(durationMs),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FullScreenControlsRow(
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = if (compact) 8.dp else 16.dp),
        )
    }
}

internal data class AmbientBurnInOffset(
    val xDp: Int,
    val yDp: Int,
)

internal fun ambientBurnInOffset(positionMs: Long): AmbientBurnInOffset =
    when ((positionMs.coerceAtLeast(0L) / AMBIENT_SHIFT_INTERVAL_MS) % 4L) {
        0L -> AmbientBurnInOffset(-8, -4)
        1L -> AmbientBurnInOffset(8, -4)
        2L -> AmbientBurnInOffset(8, 4)
        else -> AmbientBurnInOffset(-8, 4)
    }

private fun ambientFormatTime(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSeconds = ms / 1_000L
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

private const val AMBIENT_BACKGROUND_REQUEST_PX = 96
private const val AMBIENT_SHIFT_INTERVAL_MS = 60_000L
