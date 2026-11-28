package com.tuneflow.core.design

import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The one color that says "the remote control is here", the same in every theme. */
val TuneFlowFocusColor = Color(0xFFFFD600)

private val FOCUS_WIDTH = 4.dp

// The black line inside keeps the yellow apart from a colored button or a cover picture.
private val FOCUS_SEPARATION = 2.dp
private val PAGE_BAR_WIDTH = 5.dp
private val PAGE_BAR_INSET = 4.dp
private const val PAGE_BAR_HEIGHT_SHARE = 0.64f

/** A thick yellow outline for the focused element. No other state may use a colored outline. */
fun Modifier.focusOutline(
    focused: Boolean,
    shape: Shape,
    restingColor: Color = Color.Transparent,
    restingWidth: Dp = 1.dp,
): Modifier =
    if (focused) {
        // The first border is drawn on top: yellow outside, black showing inside it.
        border(FOCUS_WIDTH, TuneFlowFocusColor, shape).border(FOCUS_WIDTH + FOCUS_SEPARATION, Color.Black, shape)
    } else {
        border(restingWidth, restingColor, shape)
    }

/** The focus outline for controls that do not report their focus themselves. */
@Composable
fun Modifier.focusRing(shape: Shape): Modifier {
    var focused by remember { mutableStateOf(false) }
    return onFocusChanged { focused = it.hasFocus }.focusOutline(focused, shape)
}

/** A short bar on the left of the menu entry whose page is shown. */
fun Modifier.currentPageBar(
    visible: Boolean,
    color: Color,
): Modifier =
    drawWithContent {
        drawContent()
        if (visible) {
            val width = PAGE_BAR_WIDTH.toPx()
            val height = size.height * PAGE_BAR_HEIGHT_SHARE
            drawRoundRect(
                color = color,
                topLeft = Offset(PAGE_BAR_INSET.toPx(), (size.height - height) / 2),
                size = Size(width, height),
                cornerRadius = CornerRadius(width / 2),
            )
        }
    }
