package com.tuneflow.core.design

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Colors for the parts of the screen that a light theme draws differently from its pages.
 * A null scheme means that part uses the theme's main colors.
 */
data class TuneFlowThemeZones(
    /** Navigation rail, home banner and sign-in screen: white text on a vivid color. */
    val chrome: ColorScheme? = null,
    /** Player, screensaver and video controls: light text on a deep color, over artwork. */
    val immersive: ColorScheme? = null,
)

val LocalTuneFlowThemeZones = staticCompositionLocalOf { TuneFlowThemeZones() }

@Composable
fun TuneFlowChromeColors(content: @Composable () -> Unit) {
    ZoneColors(LocalTuneFlowThemeZones.current.chrome, content)
}

@Composable
fun TuneFlowImmersiveColors(content: @Composable () -> Unit) {
    ZoneColors(LocalTuneFlowThemeZones.current.immersive, content)
}

@Composable
private fun ZoneColors(
    scheme: ColorScheme?,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = scheme ?: MaterialTheme.colorScheme,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        content = content,
    )
}
