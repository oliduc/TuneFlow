@file:Suppress("MatchingDeclarationName")

package com.tuneflow.core.design

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor

/** The drawings that stand for a missing cover, all made from the logo of the application. */
enum class NoCoverStyle(
    internal val periodMs: Int,
) {
    Sulking(3600),
    Face(4000),
    Floating(4800),
    Record(7000),
}

/** Drawn at random at each launch, so that a list keeps its drawings while it scrolls. */
private val launchSeed = (0..Int.MAX_VALUE).random()

/** The drawing of the item named [key]. */
fun noCoverStyle(
    key: String,
    seed: Int = launchSeed,
): NoCoverStyle {
    // Mixed so that names that look alike get unrelated drawings.
    var mixed = (key.hashCode() xor seed) * -0x61c88647
    mixed = mixed xor (mixed ushr 16)
    return NoCoverStyle.entries[Math.floorMod(mixed, NoCoverStyle.entries.size)]
}

/** The moment of its movement at which a drawing that does not move is shown. */
private const val STILL_MOMENT = 0.6f

@Composable
fun NoCoverArtwork(
    style: NoCoverStyle,
    animated: Boolean,
    modifier: Modifier = Modifier,
) {
    val moment = if (animated && LocalTuneFlowMotion.current.enabled) movingMoment(style) else stillMoment()
    Canvas(modifier = modifier) {
        clipRect {
            background(style)
            // The drawings are made on a square of 384 units, centred in the space given.
            val unit = size.minDimension / SIDE
            translate((size.width - SIDE * unit) / 2f, (size.height - SIDE * unit) / 2f) {
                scale(unit, pivot = Offset.Zero) {
                    when (style) {
                        NoCoverStyle.Sulking -> sulking(moment.value)
                        NoCoverStyle.Face -> face(moment.value)
                        NoCoverStyle.Floating -> floating(moment.value)
                        NoCoverStyle.Record -> record(moment.value)
                    }
                }
            }
        }
    }
}

/** From 0 to 1 over and over, at the pace of the drawing. */
@Composable
private fun movingMoment(style: NoCoverStyle): State<Float> =
    rememberInfiniteTransition(label = "noCover").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(style.periodMs, easing = LinearEasing), RepeatMode.Restart),
        label = "noCoverMoment",
    )

@Composable
private fun stillMoment(): State<Float> = remember { mutableStateOf(STILL_MOMENT) }

private const val SIDE = 384f
private val CENTRE = Offset(192f, 192f)
private val cyan = Color(0xFF12D6F0)
private val indigo = Color(0xFF3D4FE6)
private val violet = Color(0xFFA417E8)
private val ink = Color(0xFF232A66)
private val tearBlue = Color(0xFF12B9F0)

private fun DrawScope.background(style: NoCoverStyle) {
    if (style == NoCoverStyle.Record) {
        drawRect(Color(0xFF17171C))
    } else {
        drawRect(brandBrush(Offset.Zero, Offset(size.width, size.height)))
    }
}

private fun brandBrush(
    start: Offset,
    end: Offset,
) = Brush.linearGradient(listOf(cyan, indigo, violet), start = start, end = end)

/** From -1 to 1 and back over one period. */
private fun wave(moment: Float): Float = -cos(2f * PI.toFloat() * moment)

/** The white X of the logo. */
private fun DrawScope.logoCross() {
    drawLine(Color.White, Offset(98f, 88f), Offset(286f, 296f), strokeWidth = 70f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(286f, 88f), Offset(98f, 296f), strokeWidth = 70f, cap = StrokeCap.Round)
}

private fun DrawScope.logo() {
    logoCross()
    drawPath(triangle(176f, 168f, 218f, 192f, 216f), indigo)
}

/** A triangle pointing to the right. */
private fun triangle(
    left: Float,
    top: Float,
    tip: Float,
    middle: Float,
    bottom: Float,
) = Path().apply {
    moveTo(left, top)
    lineTo(tip, middle)
    lineTo(left, bottom)
    close()
}

/** A curve from [from] to [to], pulled towards [control]. */
private fun DrawScope.curve(
    from: Offset,
    control: Offset,
    to: Offset,
    width: Float,
) {
    val path =
        Path().apply {
            moveTo(from.x, from.y)
            quadraticBezierTo(control.x, control.y, to.x, to.y)
        }
    drawPath(path, ink, style = Stroke(width = width, cap = StrokeCap.Round))
}

/** The logo with a sad face, which sighs and sheds a tear. */
private fun DrawScope.sulking(moment: Float) {
    translate(top = 4f + 4f * wave(moment)) {
        logoCross()
        drawCircle(ink, 9f, Offset(168f, 178f))
        drawCircle(ink, 9f, Offset(216f, 178f))
        curve(Offset(168f, 218f), Offset(192f, 196f), Offset(216f, 218f), 8f)
        // The tear forms after a third of the sigh, then falls and fades.
        val fall = (moment - 0.4f) / 0.5f
        if (fall in 0f..1f) {
            translate(top = 46f * fall) {
                val tear =
                    Path().apply {
                        moveTo(222f, 188f)
                        quadraticBezierTo(237f, 210f, 222f, 212f)
                        quadraticBezierTo(207f, 210f, 222f, 188f)
                        close()
                    }
                drawPath(tear, tearBlue, alpha = 1f - fall * fall)
            }
        }
    }
}

/** A sad face that sways and blinks, the play triangle for a nose. */
private fun DrawScope.face(moment: Float) {
    rotate(4f * wave(moment), pivot = Offset(192f, 320f)) {
        drawCircle(Color.White, 128f, CENTRE)
        drawLine(ink, Offset(126f, 134f), Offset(164f, 122f), strokeWidth = 9f, cap = StrokeCap.Round)
        drawLine(ink, Offset(258f, 134f), Offset(220f, 122f), strokeWidth = 9f, cap = StrokeCap.Round)
        val open = if (moment in 0.91f..0.97f) 0.15f else 1f
        listOf(148f, 236f).forEach { x ->
            drawOval(ink, topLeft = Offset(x - 14f, 164f - 14f * open), size = Size(28f, 28f * open))
        }
        val nose = triangle(177f, 188f, 215f, 210f, 232f)
        drawPath(nose, indigo)
        drawPath(nose, indigo, style = Stroke(width = 6f, join = StrokeJoin.Round))
        curve(Offset(142f, 276f), Offset(192f, 236f), Offset(242f, 276f), 12f)
    }
}

/** The logo floating above its shadow while notes rise. */
private fun DrawScope.floating(moment: Float) {
    val height = wave(moment)
    val shadow = 0.92f - 0.12f * height
    drawOval(
        Color(0xFF1C1660),
        topLeft = Offset(192f - 86f * shadow, 332f - 11f * shadow),
        size = Size(172f * shadow, 22f * shadow),
        alpha = 0.45f,
    )
    translate(top = 12f * height - 12f) {
        scale(0.72f, pivot = CENTRE) { logo() }
    }
    listOf(Offset(62f, 250f), Offset(312f, 218f), Offset(300f, 96f)).forEachIndexed { index, start ->
        val raised = moment + index / 3f
        note(start, raised - floor(raised))
    }
}

/** A musical note [progress] of the way up from [start]; it appears, then fades. */
private fun DrawScope.note(
    start: Offset,
    progress: Float,
) {
    val alpha = 0.85f * minOf(1f, progress / 0.3f, (1f - progress) / 0.4f)
    translate(start.x, start.y + 18f - 60f * progress) {
        drawOval(Color.White, topLeft = Offset(-10f, 18f), size = Size(20f, 16f), alpha = alpha)
        drawRect(Color.White, topLeft = Offset(6f, -8f), size = Size(4f, 34f), alpha = alpha)
        val flag =
            Path().apply {
                moveTo(10f, -8f)
                quadraticBezierTo(28f, -4f, 26f, 12f)
                quadraticBezierTo(22f, 3f, 10f, 2f)
                close()
            }
        drawPath(flag, Color.White, alpha = alpha)
    }
}

/** A record that turns, the logo on its label. */
private fun DrawScope.record(moment: Float) {
    rotate(360f * moment, pivot = CENTRE) {
        drawCircle(Color(0xFF0B0B0E), 166f, CENTRE)
        listOf(150f, 134f, 118f, 102f).forEach { radius ->
            drawCircle(Color(0xFF34343C), radius, CENTRE, style = Stroke(width = 2f))
        }
        // A reflection, which shows that the record turns.
        drawArc(
            Color(0xFF6E6E7A),
            startAngle = -90f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(42f, 42f),
            size = Size(300f, 300f),
            style = Stroke(width = 5f, cap = StrokeCap.Round),
        )
        drawCircle(brandBrush(Offset(110f, 110f), Offset(274f, 274f)), 82f, CENTRE)
        scale(0.4f, pivot = CENTRE) { logo() }
    }
}
