package org.ats.clock

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import org.ats.clock.core.Dial
import org.ats.clock.core.DialStyle
import org.ats.clock.core.WidgetStyle

/**
 * Analog uygulamacığın kadranını ortak [Dial] geometrisinden çizer. Bitmap'in yoğunluğu,
 * görüntülendiğinde AnalogClock'un 180dp'lik kadranıyla aynı boyda olacak şekilde ayarlanır.
 */
object DialBitmap {
    fun draw(context: Context, dialStyle: DialStyle, st: WidgetStyle): Bitmap? {
        if (dialStyle == DialStyle.NONE) return null
        val dm = context.resources.displayMetrics
        val px = (180 * dm.density).toInt().coerceAtMost(480)
        val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        bmp.density = (px * 160 / 180f).toInt()
        val c = Canvas(bmp)
        c.scale(px / 200f, px / 200f)

        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
        for (t in Dial.ticks(dialStyle)) {
            line.strokeWidth = t.width
            line.color = when (t.weight) {
                Dial.Weight.QUARTER -> st.dial.toInt()
                Dial.Weight.FIVE -> st.dialMinor.toInt()
                Dial.Weight.MINOR -> withAlpha(st.dialMinor, 0.7f)
            }
            c.drawLine(t.x1, t.y1, t.x2, t.y2, line)
        }
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = st.dial.toInt()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        for (n in Dial.numbers(dialStyle)) {
            text.textSize = n.size
            // Dikeyde ortala: yazı taban çizgisini rakam yüksekliğinin yarısı kadar aşağı al.
            val bounds = android.graphics.Rect().also { text.getTextBounds(n.text, 0, n.text.length, it) }
            c.drawText(n.text, n.x, n.y + bounds.height() / 2f, text)
        }
        return bmp
    }

    private fun withAlpha(argb: Long, a: Float): Int =
        ((((argb ushr 24) and 0xFF) * a).toInt() shl 24) or (argb and 0xFFFFFF).toInt()
}
