package org.ats.clock.ui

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
enum class Glyph {
    Stopwatch, Alarm, Hourglass, Globe, Plus, Settings, Close, Check, Up, Down, Trash,
    Drag, ChevronRight, ChevronLeft, Palette, Menu, Bell, Image, Shield, Info, Code, Offline, Refresh, Edit, Widgets, Language, Mail, Link, Region, Focus, Heart,
}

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
            Glyph.Drag -> {
                listOf(8f, 16f).forEach { x -> listOf(6f, 12f, 18f).forEach { y -> drawCircle(color, 1.4f * u, p(x, y)) } }
            }
            Glyph.ChevronRight -> drawPath(path(u) { moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f) }, color, style = stroke)
            Glyph.ChevronLeft -> drawPath(path(u) { moveTo(15f, 5f); lineTo(8f, 12f); lineTo(15f, 19f) }, color, style = stroke)
            Glyph.Palette -> {
                drawCircle(color, 9f * u, p(12f, 12f), style = stroke)
                drawCircle(color, 1.5f * u, p(8f, 9.5f)); drawCircle(color, 1.5f * u, p(12f, 7.5f))
                drawCircle(color, 1.5f * u, p(16f, 9.5f)); drawCircle(color, 1.5f * u, p(15f, 15f))
            }
            Glyph.Widgets -> {
                // 2x2 kutu: biri yuvarlak (widget seçicisi simgesi gibi).
                drawRoundRect(color, p(4f, 4f), androidx.compose.ui.geometry.Size(7f * u, 7f * u), androidx.compose.ui.geometry.CornerRadius(2f * u), style = stroke)
                drawRoundRect(color, p(13f, 13f), androidx.compose.ui.geometry.Size(7f * u, 7f * u), androidx.compose.ui.geometry.CornerRadius(2f * u), style = stroke)
                drawRoundRect(color, p(4f, 13f), androidx.compose.ui.geometry.Size(7f * u, 7f * u), androidx.compose.ui.geometry.CornerRadius(2f * u), style = stroke)
                drawCircle(color, 3.6f * u, p(16.5f, 7.5f), style = stroke)
            }
            Glyph.Language -> {
                // "A" ve konuşma çizgisi: dil seçimi.
                line(3.5f, 17f, 8f, 5f); line(8f, 5f, 12.5f, 17f); line(5.2f, 12.6f, 10.8f, 12.6f)
                line(14f, 7f, 21f, 7f); line(17.5f, 5f, 17.5f, 7f)
                drawPath(path(u) { moveTo(15f, 7f); cubicTo(15.5f, 11f, 18f, 14f, 21f, 15.5f) }, color, style = stroke)
                drawPath(path(u) { moveTo(20f, 7f); cubicTo(19.5f, 11f, 17f, 14f, 14f, 15.5f) }, color, style = stroke)
            }
            Glyph.Menu -> { line(4f, 7f, 20f, 7f); line(4f, 12f, 20f, 12f); line(4f, 17f, 14f, 17f) }
            Glyph.Bell -> {
                drawPath(path(u) {
                    moveTo(6f, 17f); lineTo(6f, 11f); cubicTo(6f, 4f, 18f, 4f, 18f, 11f); lineTo(18f, 17f)
                }, color, style = stroke)
                line(4f, 17f, 20f, 17f)
                line(10.5f, 20.5f, 13.5f, 20.5f)
            }
            Glyph.Image -> {
                drawRoundRect(color, p(3.5f, 4.5f), androidx.compose.ui.geometry.Size(17f * u, 15f * u),
                    androidx.compose.ui.geometry.CornerRadius(3f * u), style = stroke)
                drawCircle(color, 1.6f * u, p(9f, 9.5f))
                drawPath(path(u) { moveTo(4f, 17f); lineTo(10f, 12.5f); lineTo(14f, 15.5f); lineTo(16.5f, 13.5f); lineTo(20f, 16.5f) }, color, style = stroke)
            }
            Glyph.Shield -> drawPath(path(u) {
                moveTo(12f, 3f); lineTo(19.5f, 6f); lineTo(19.5f, 11.5f); cubicTo(19.5f, 16f, 16f, 19.5f, 12f, 21f)
                cubicTo(8f, 19.5f, 4.5f, 16f, 4.5f, 11.5f); lineTo(4.5f, 6f); close()
            }, color, style = stroke)
            Glyph.Focus -> {
                // Hedef: iç içe iki halka ve merkez nokta (odaklanma).
                drawCircle(color, 9f * u, p(12f, 12f), style = stroke)
                drawCircle(color, 5f * u, p(12f, 12f), style = stroke)
                drawCircle(color, 1.6f * u, p(12f, 12f))
            }
            Glyph.Heart -> drawPath(path(u) {
                moveTo(12f, 20f)
                cubicTo(5f, 15.5f, 3f, 12f, 3f, 8.8f); cubicTo(3f, 6f, 5.2f, 4f, 7.7f, 4f)
                cubicTo(9.6f, 4f, 11.1f, 5f, 12f, 6.6f); cubicTo(12.9f, 5f, 14.4f, 4f, 16.3f, 4f)
                cubicTo(18.8f, 4f, 21f, 6f, 21f, 8.8f); cubicTo(21f, 12f, 19f, 15.5f, 12f, 20f); close()
            }, color, style = stroke)
            Glyph.Mail -> {
                drawRoundRect(color, p(3f, 5.5f), androidx.compose.ui.geometry.Size(18f * u, 13f * u), androidx.compose.ui.geometry.CornerRadius(2.5f * u), style = stroke)
                drawPath(path(u) { moveTo(3.8f, 7f); lineTo(12f, 13f); lineTo(20.2f, 7f) }, color, style = stroke)
            }
            Glyph.Link -> {
                // Dışarı açılan bağlantı: kutu + köşeden çıkan ok.
                drawPath(path(u) { moveTo(11f, 5f); lineTo(5f, 5f); lineTo(5f, 19f); lineTo(19f, 19f); lineTo(19f, 13f) }, color, style = stroke)
                line(13f, 11f, 20f, 4f)
                drawPath(path(u) { moveTo(14.5f, 4f); lineTo(20f, 4f); lineTo(20f, 9.5f) }, color, style = stroke)
            }
            Glyph.Region -> {
                // Saat kadranı ve yanında nokta/iki nokta: saat yazım biçimi.
                drawCircle(color, 8.5f * u, p(12f, 12f), style = stroke)
                line(12f, 12f, 12f, 7.5f); line(12f, 12f, 15.5f, 12f)
            }
            Glyph.Info -> { drawCircle(color, 9f * u, p(12f, 12f), style = stroke); line(12f, 11f, 12f, 16.5f); drawCircle(color, 1.2f * u, p(12f, 7.8f)) }
            Glyph.Code -> {
                drawPath(path(u) { moveTo(8.5f, 7f); lineTo(3.5f, 12f); lineTo(8.5f, 17f) }, color, style = stroke)
                drawPath(path(u) { moveTo(15.5f, 7f); lineTo(20.5f, 12f); lineTo(15.5f, 17f) }, color, style = stroke)
            }
            Glyph.Offline -> {
                // Bulut + üstünden çizgi: internet yok.
                drawPath(path(u) {
                    moveTo(7f, 18f); cubicTo(3f, 18f, 3f, 12f, 7f, 12f); cubicTo(7.5f, 7f, 15f, 6f, 16.5f, 10.5f)
                    cubicTo(21f, 10.5f, 21f, 18f, 16.5f, 18f); close()
                }, color, style = stroke)
                line(4f, 4f, 20f, 21f)
            }
            Glyph.Refresh -> {
                drawArc(color, 40f, 290f, false, p(4f, 4f), androidx.compose.ui.geometry.Size(16f * u, 16f * u), style = stroke)
                drawPath(path(u) { moveTo(20f, 4.5f); lineTo(20f, 9f); lineTo(15.5f, 9f) }, color, style = stroke)
            }
            Glyph.Edit -> {
                drawPath(path(u) { moveTo(4f, 20f); lineTo(5f, 15.5f); lineTo(15.5f, 5f); lineTo(19f, 8.5f); lineTo(8.5f, 19f); close() }, color, style = stroke)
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
    fun cubicTo(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) =
        path.cubicTo(x1 * u, y1 * u, x2 * u, y2 * u, x3 * u, y3 * u)
    fun close() = path.close()
}
