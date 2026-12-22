package org.ats.clock.ui

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Kenarı dalgalı "kurabiye/çiçek" şekli (Material 3 Expressive'deki yumuşak tırtıklı daire).
 * [lobes]: dalga sayısı, [depth]: dalga derinliği (yarıçapa oranla).
 */
class CookieShape(private val lobes: Int = 9, private val depth: Float = 0.045f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = minOf(cx, cy)
        val steps = 180
        for (i in 0..steps) {
            val t = i / steps.toFloat() * 2 * PI
            val rr = r * (1f - depth + depth * cos(lobes * t).toFloat())
            val x = cx + (rr * cos(t - PI / 2)).toFloat()
            val y = cy + (rr * sin(t - PI / 2)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

/**
 * Dokununca köşe yuvarlaklığı yaylanarak değişen şekil (Expressive "şekil dönüşümü").
 * [rest] ve [pressed] yüzde olarak (50 = tam yuvarlak).
 */
@Composable
fun morphShape(source: MutableInteractionSource, rest: Int, pressed: Int): RoundedCornerShape {
    val isPressed by source.collectIsPressedAsState()
    val percent by animateIntAsState(if (isPressed) pressed else rest, spring(dampingRatio = 0.5f, stiffness = 600f))
    return RoundedCornerShape(percent)
}

/** Dalgalı daire yayı için nokta listesi (zamanlayıcının dalgalı ilerleme halkası). */
fun wavyArc(
    center: Offset, radius: Float, amplitude: Float, waves: Int,
    startDeg: Float, sweepDeg: Float, phase: Float = 0f,
): Path {
    val path = Path()
    val steps = (sweepDeg * 2).toInt().coerceAtLeast(2)
    for (i in 0..steps) {
        val deg = startDeg + sweepDeg * i / steps
        val t = deg / 180f * PI
        val rr = radius + amplitude * sin(waves * t + phase).toFloat()
        val x = center.x + (rr * cos(t)).toFloat()
        val y = center.y + (rr * sin(t)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    return path
}
