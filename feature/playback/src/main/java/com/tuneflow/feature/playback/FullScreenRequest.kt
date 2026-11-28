package com.tuneflow.feature.playback

import androidx.compose.runtime.staticCompositionLocalOf

/** Shows the full screen playback view at once. Null where there is no such view. */
val LocalFullScreenRequest = staticCompositionLocalOf<(() -> Unit)?> { null }
