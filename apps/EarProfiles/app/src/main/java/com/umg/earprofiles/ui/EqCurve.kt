package com.umg.earprofiles.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Draws an equalizer curve: one point per band, with the dB scale mapped from [range]
 * (top = highest gain). A faint line marks 0 dB.
 *
 * If [onBandChange] is given, the curve can be drawn on directly. A drag sets every band it
 * crosses to the height of the finger at that point, interpolated between touch events, so the
 * shape follows the finger continuously instead of jumping between points.
 */
@Composable
fun EqCurve(
    gains: List<Int>,
    range: Pair<Int, Int>,
    color: Color,
    modifier: Modifier = Modifier,
    onBandChange: ((index: Int, db: Int) -> Unit)? = null
) {
    // Read through state holders so the gesture is not restarted when the parent recomposes.
    val currentGains = rememberUpdatedState(gains)
    val currentRange = rememberUpdatedState(range)
    val currentChange = rememberUpdatedState(onBandChange)

    val editable = if (onBandChange == null) modifier else modifier.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown()
            down.consume()
            val n = currentGains.value.size
            val w = size.width.toFloat()
            val h = size.height.toFloat()
            if (n == 0 || w <= 0f || h <= 0f) return@awaitEachGesture

            fun sweep(from: Offset, to: Offset) {
                val a = bandIndexAt(from.x, w, n)
                val b = bandIndexAt(to.x, w, n)
                for (i in (minOf(a, b))..(maxOf(a, b))) {
                    val x = w * i / (n - 1)
                    val t = if (to.x == from.x) 1f else ((x - from.x) / (to.x - from.x)).coerceIn(0f, 1f)
                    val y = from.y + t * (to.y - from.y)
                    currentChange.value?.invoke(i, dbAt(y, h, currentRange.value))
                }
            }

            var last = down.position
            sweep(last, last)
            drag(down.id) { change ->
                change.consume()
                sweep(last, change.position)
                last = change.position
            }
        }
    }

    Canvas(editable) {
        val (lo, hi) = range
        val span = (hi - lo).coerceAtLeast(1).toFloat()
        fun yFor(db: Int): Float = size.height * (hi - db) / span

        drawLine(
            color = color.copy(alpha = 0.25f),
            start = Offset(0f, yFor(0)),
            end = Offset(size.width, yFor(0)),
            strokeWidth = 1.dp.toPx()
        )
        if (gains.size < 2) return@Canvas

        val points = gains.mapIndexed { i, g -> Offset(size.width * i / (gains.size - 1), yFor(g)) }
        val path = Path().apply {
            moveTo(points[0].x, points[0].y)
            for (i in 1 until points.size) {
                val prev = points[i - 1]
                val cur = points[i]
                val midX = (prev.x + cur.x) / 2f
                cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
            }
        }
        drawPath(path, color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        points.forEach { drawCircle(color, radius = 4.dp.toPx(), center = it) }
    }
}

/** Index of the band closest to horizontal position [x] in a view [width] wide. */
private fun bandIndexAt(x: Float, width: Float, bands: Int): Int =
    ((x / width) * (bands - 1)).roundToInt().coerceIn(0, bands - 1)

/** dB value at vertical position [y] in a view [height] tall, mapped over [range]. */
private fun dbAt(y: Float, height: Float, range: Pair<Int, Int>): Int =
    (range.second - (y / height) * (range.second - range.first))
        .roundToInt()
        .coerceIn(range.first, range.second)
