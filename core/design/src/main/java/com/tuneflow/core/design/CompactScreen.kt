package com.tuneflow.core.design

import android.content.res.Configuration
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** True on a phone: a screen held in the hand and not very high. Always false on a television. */
val LocalCompactScreen = staticCompositionLocalOf { false }

private const val COMPACT_HEIGHT_LIMIT_DP = 500
private const val FINGER_SIZE_DP = 48

fun isCompactScreen(configuration: Configuration): Boolean {
    val isTelevision =
        configuration.uiMode and Configuration.UI_MODE_TYPE_MASK == Configuration.UI_MODE_TYPE_TELEVISION
    return !isTelevision && configuration.screenHeightDp < COMPACT_HEIGHT_LIMIT_DP
}

/**
 * On a phone, makes a control at least as big as a fingertip, even inside content that is drawn
 * at a reduced scale. Does nothing on other screens. Place it before any fixed size.
 */
fun Modifier.fingerTarget(): Modifier =
    composed {
        if (LocalCompactScreen.current) {
            val minimum = fingerSize()
            sizeIn(minWidth = minimum, minHeight = minimum)
        } else {
            this
        }
    }

@Composable
private fun fingerSize() = (FINGER_SIZE_DP * LocalContext.current.resources.displayMetrics.density / LocalDensity.current.density).dp

/** Picks the size meant for a phone or the usual one. */
@Composable
fun compactOr(
    phone: Dp,
    usual: Dp,
): Dp = if (LocalCompactScreen.current) phone else usual
