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

/** True on a phone, held either way. Always false on a television. */
val LocalCompactScreen = staticCompositionLocalOf { false }

/** True on a phone or tablet held upright. Always false on a television. */
val LocalPortraitScreen = staticCompositionLocalOf { false }

private const val COMPACT_HEIGHT_LIMIT_DP = 500
private const val PHONE_WIDTH_LIMIT_DP = 600
private const val FINGER_SIZE_DP = 48

fun isCompactScreen(configuration: Configuration): Boolean =
    !isTelevision(configuration) &&
        (
            configuration.screenHeightDp < COMPACT_HEIGHT_LIMIT_DP ||
                // A phone held upright is high, but its narrow side gives it away.
                configuration.smallestScreenWidthDp in 1 until PHONE_WIDTH_LIMIT_DP
        )

fun isPortraitScreen(configuration: Configuration): Boolean =
    !isTelevision(configuration) && configuration.screenHeightDp > configuration.screenWidthDp

fun isTelevision(configuration: Configuration): Boolean =
    configuration.uiMode and Configuration.UI_MODE_TYPE_MASK == Configuration.UI_MODE_TYPE_TELEVISION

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
