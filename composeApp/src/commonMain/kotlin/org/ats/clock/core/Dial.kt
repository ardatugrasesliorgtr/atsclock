package org.ats.clock.core

import kotlinx.serialization.Serializable
import kotlin.math.cos
import kotlin.math.sin

/** Analog kadran tipi. */
@Serializable
enum class DialStyle(val title: String) {
    TICKS("Çizgiler"), NUMBERS("Sayılar"), BOTH("İkisi"), QUARTERS("Dörtlü"), NONE("Yalın"),
}

/**
 * Kadran ve ibre geometrisi, 200 birimlik kare içinde (merkez 100,100). Android'deki uygulamacık
 * (Canvas) ile ayarlardaki önizleme (Compose) aynı veriyi çizer; ikisi birebir aynı görünür.
 * Akrep ve yelkovan ölçüleri res/drawable/analog_*.xml ile aynıdır.
 */
object Dial {
    enum class Weight { MINOR, FIVE, QUARTER }
    data class Tick(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val width: Float, val weight: Weight)
    data class Num(val x: Float, val y: Float, val text: String, val size: Float)

    // İbreler: (merkezden geriye taşma, uç uzunluğu, kalınlık)
    const val HOUR_BACK = 8f; const val HOUR_LEN = 44f; const val HOUR_W = 8f
    const val MINUTE_BACK = 12f; const val MINUTE_LEN = 74f; const val MINUTE_W = 5f
    const val SECOND_BACK = 22f; const val SECOND_LEN = 80f; const val SECOND_W = 2.4f
    const val CENTER_R = 7f

    private fun point(angleDeg: Float, r: Float): Pair<Float, Float> {
        val a = (angleDeg - 90.0) * kotlin.math.PI / 180.0
        return (100 + r * cos(a)).toFloat() to (100 + r * sin(a)).toFloat()
    }

    private fun tick(i: Int, r1: Float, r2: Float, w: Float, weight: Weight): Tick {
        val (x1, y1) = point(i * 6f, r1); val (x2, y2) = point(i * 6f, r2)
        return Tick(x1, y1, x2, y2, w, weight)
    }

    fun ticks(style: DialStyle): List<Tick> = when (style) {
        DialStyle.TICKS -> (0 until 60).map { i ->
            when {
                i % 15 == 0 -> tick(i, 72f, 90f, 4f, Weight.QUARTER)
                i % 5 == 0 -> tick(i, 78f, 90f, 3f, Weight.FIVE)
                else -> tick(i, 84f, 90f, 1.6f, Weight.MINOR)
            }
        }
        DialStyle.BOTH -> (0 until 60).map { i ->
            if (i % 5 == 0) tick(i, 82f, 90f, 3f, Weight.FIVE) else tick(i, 86f, 90f, 1.4f, Weight.MINOR)
        }
        DialStyle.QUARTERS -> (0 until 60).filter { it % 5 == 0 && it % 15 != 0 }.map { tick(it, 80f, 90f, 3f, Weight.FIVE) }
        DialStyle.NUMBERS, DialStyle.NONE -> emptyList()
    }

    fun numbers(style: DialStyle): List<Num> {
        fun num(h: Int, r: Float, size: Float) = point(h * 30f, r).let { (x, y) -> Num(x, y, h.toString(), size) }
        return when (style) {
            DialStyle.NUMBERS -> (1..12).map { num(it, 72f, 20f) }
            DialStyle.BOTH -> (1..12).map { num(it, 65f, 17f) }
            DialStyle.QUARTERS -> listOf(12, 3, 6, 9).map { num(it, 70f, 26f) }
            DialStyle.TICKS, DialStyle.NONE -> emptyList()
        }
    }

    /** İbre açıları (derece, 12 yönünden saat yönünde). */
    fun hourAngle(h: Int, m: Int) = (h % 12) * 30f + m * 0.5f
    fun minuteAngle(m: Int, s: Int) = m * 6f + s * 0.1f
    fun secondAngle(s: Int) = s * 6f
}
