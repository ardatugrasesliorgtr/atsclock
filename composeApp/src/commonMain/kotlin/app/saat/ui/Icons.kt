package app.saat.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * İkonlar kodla çiziliyor: ek kütüphane yok, APK küçük, her renkte ve boyutta keskin.
 * 24x24 birimlik bir ızgarada tanımlı.
 */
enum class Glyph { Stopwatch, Alarm, Hourglass, Globe, Plus, Settings, Close, Check, Up, Down, Trash }

@Composable
fun Icon(glyph: Glyph, color: Color, modifier: Modifier = Modifier, size: Dp = 26.dp) {
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 24f
        val stroke = Stroke(width = 1.8f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun p(x: Float, y: Float) = Offset(x * u, y * u)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, p(x1, y1), p(x2, y2), strokeWidth = stroke.width, cap = StrokeCap.Round)

        when (glyph) {
            Glyph.Stopwatch -> {
                drawCircle(color, 8f * u, p(12f, 13.5f), style = stroke)
                line(10f, 2.5f, 14f, 2.5f)
                line(12f, 2.5f, 12f, 5.5f)
                line(12f, 13.5f, 12f, 9f)
                line(18.5f, 6.5f, 19.8f, 5.2f)
            }
            Glyph.Alarm -> {
                drawCircle(color, 7.6f * u, p(12f, 13f), style = stroke)
                line(12f, 13f, 12f, 9f)
                line(12f, 13f, 14.8f, 14.8f)
                line(3.5f, 6f, 6.5f, 3.2f)
                line(20.5f, 6f, 17.5f, 3.2f)
                line(6.5f, 19.5f, 5f, 21.2f)
                line(17.5f, 19.5f, 19f, 21.2f)
            }
            Glyph.Hourglass -> {
                line(6f, 3f, 18f, 3f)
                line(6f, 21f, 18f, 21f)
                drawPath(path(u) {
                    moveTo(7.5f, 3f); lineTo(7.5f, 6.5f); lineTo(12f, 12f); lineTo(16.5f, 6.5f); lineTo(16.5f, 3f)
                    moveTo(7.5f, 21f); lineTo(7.5f, 17.5f); lineTo(12f, 12f); lineTo(16.5f, 17.5f); lineTo(16.5f, 21f)
                }, color, style = stroke)
            }
            Glyph.Globe -> {
                drawCircle(color, 9f * u, p(12f, 12f), style = stroke)
                line(3f, 12f, 21f, 12f)
                drawOval(color, p(8f, 3f), androidx.compose.ui.geometry.Size(8f * u, 18f * u), style = stroke)
            }
            Glyph.Up -> drawPath(path(u) { moveTo(6f, 15f); lineTo(12f, 9f); lineTo(18f, 15f) }, color, style = stroke)
            Glyph.Down -> drawPath(path(u) { moveTo(6f, 9f); lineTo(12f, 15f); lineTo(18f, 9f) }, color, style = stroke)
            Glyph.Trash -> {
                line(4f, 6.5f, 20f, 6.5f)
                line(9.5f, 6.5f, 9.5f, 3.5f); line(9.5f, 3.5f, 14.5f, 3.5f); line(14.5f, 3.5f, 14.5f, 6.5f)
                drawPath(path(u) { moveTo(6f, 6.5f); lineTo(7f, 20.5f); lineTo(17f, 20.5f); lineTo(18f, 6.5f) }, color, style = stroke)
            }
            Glyph.Plus -> { line(12f, 5f, 12f, 19f); line(5f, 12f, 19f, 12f) }
            Glyph.Close -> { line(6f, 6f, 18f, 18f); line(18f, 6f, 6f, 18f) }
            Glyph.Check -> drawPath(path(u) { moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 7f) }, color, style = stroke)
            Glyph.Settings -> {
                // Üç kaydırıcı: özelleştirmeyi çağrıştırır.
                line(4f, 7f, 20f, 7f); line(4f, 12f, 20f, 12f); line(4f, 17f, 20f, 17f)
                knob(color, p(15f, 7f), 2.2f * u)
                knob(color, p(9f, 12f), 2.2f * u)
                knob(color, p(13f, 17f), 2.2f * u)
            }
        }
    }
}

private fun DrawScope.knob(color: Color, c: Offset, r: Float) {
    drawCircle(color, r, c)
}

private inline fun path(u: Float, block: ScaledPath.() -> Unit): Path = ScaledPath(u).apply(block).path

private class ScaledPath(val u: Float) {
    val path = Path()
    fun moveTo(x: Float, y: Float) = path.moveTo(x * u, y * u)
    fun lineTo(x: Float, y: Float) = path.lineTo(x * u, y * u)
}
