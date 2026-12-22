package org.ats.clock.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import org.ats.clock.core.t

/** Hazır palet: 8 ton × 4 açıklık + gri tonları. */
private val Palette: List<Long> = buildList {
    val hues = listOf(0f, 20f, 40f, 140f, 175f, 205f, 250f, 320f)
    for ((l, sat) in listOf(0.82f to 0.75f, 0.66f to 0.7f, 0.52f to 0.65f, 0.36f to 0.6f)) {
        hues.forEach { h -> add(Color.hsl(h, sat, l).toArgb().toLong() and 0xFFFFFFFFL) }
    }
    listOf(0xFFFFFFFF, 0xFFE5E2D8, 0xFFB0ADA4, 0xFF73726C, 0xFF4A4945, 0xFF2A2927, 0xFF1F1E1D, 0xFF000000).forEach { add(it) }
}

private fun Color.toHsv(): Triple<Float, Float, Float> {
    val mx = maxOf(red, green, blue)
    val mn = minOf(red, green, blue)
    val d = mx - mn
    val h = when {
        d == 0f -> 0f
        mx == red -> 60f * (((green - blue) / d) % 6f)
        mx == green -> 60f * ((blue - red) / d + 2f)
        else -> 60f * ((red - green) / d + 4f)
    }.let { if (it < 0f) it + 360f else it }
    return Triple(h, if (mx == 0f) 0f else d / mx, mx)
}

fun Long.toHex(): String = "#" + (this and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')

private fun parseHex(text: String): Long? {
    val h = text.trim().removePrefix("#")
    if (h.length != 6 || h.any { it !in "0123456789abcdefABCDEF" }) return null
    return 0xFF000000L or h.toLong(16)
}

/**
 * Renk seçici: hazır paletten ya da serbestçe (doygunluk/parlaklık alanı, ton çubuğu, HEX kodu).
 * Tamamen kodla çizilir, ek kütüphane yok.
 */
@Composable
fun ColorPickerDialog(initial: Long, title: String, onPick: (Long) -> Unit, onDismiss: () -> Unit) {
    val c = LocalSaat.current
    val (h0, s0, v0) = Color(initial).toHsv()
    var hue by remember { mutableFloatStateOf(h0) }
    var sat by remember { mutableFloatStateOf(s0) }
    var value by remember { mutableFloatStateOf(v0) }
    var custom by remember { mutableStateOf(false) }
    val current = Color.hsv(hue, sat, value)
    val currentArgb = current.toArgb().toLong() and 0xFFFFFFFFL
    var hex by remember { mutableStateOf(initial.toHex()) }
    fun setColor(argb: Long) {
        val (h, s, v) = Color(argb).toHsv()
        if (s > 0f && v > 0f) hue = h
        sat = s; value = v
        hex = argb.toHex()
    }

    Dialog(onDismissRequest = onDismiss) { Proportional {
        val shape = RoundedCornerShape(Radius.card)
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                Modifier.fillMaxWidth().clip(shape).background(c.background).border(1.dp, c.outline, shape)
                    .verticalScroll(rememberScrollState()).padding(20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Txt(title, Type.title.copy(fontSize = 24.sp()), c.text, Modifier.weight(1f))
                    Box(Modifier.size(36.dp).clip(RoundedCornerShape(Radius.small)).background(current).border(1.dp, c.outline, RoundedCornerShape(Radius.small)))
                }
                Spacer(Modifier.height(14.dp))
                ChoiceGroup(listOf(false to t("Palet"), true to t("Serbest")), custom) { custom = it }
                Spacer(Modifier.height(16.dp))

                if (!custom) {
                    Palette.chunked(8).forEach { row ->
                        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            row.forEach { argb ->
                                val sel = argb == currentArgb
                                Box(
                                    Modifier.size(30.dp).clip(CircleShape).background(Color(argb))
                                        .border(if (sel) 3.dp else 1.dp, if (sel) c.text else c.outline, CircleShape)
                                        .clickable(role = Role.RadioButton) { setColor(argb) }
                                        .semantics { contentDescription = argb.toHex() },
                                )
                            }
                        }
                    }
                } else {
                    // Doygunluk (yatay) × parlaklık (dikey) alanı.
                    Canvas(
                        Modifier.fillMaxWidth().aspectRatio(1.5f).clip(RoundedCornerShape(Radius.medium))
                            .pointerInput(Unit) {
                                fun upd(o: Offset) {
                                    sat = (o.x / size.width).coerceIn(0f, 1f)
                                    value = 1f - (o.y / size.height).coerceIn(0f, 1f)
                                    hex = (Color.hsv(hue, sat, value).toArgb().toLong() and 0xFFFFFFFFL).toHex()
                                }
                                detectDragGestures(onDragStart = ::upd) { ch, _ -> ch.consume(); upd(ch.position) }
                            }
                            .pointerInput(Unit) {
                                detectTapGestures { o ->
                                    sat = (o.x / size.width).coerceIn(0f, 1f)
                                    value = 1f - (o.y / size.height).coerceIn(0f, 1f)
                                    hex = (Color.hsv(hue, sat, value).toArgb().toLong() and 0xFFFFFFFFL).toHex()
                                }
                            },
                    ) {
                        drawRect(Brush.horizontalGradient(listOf(Color.White, Color.hsv(hue, 1f, 1f))))
                        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                        val p = Offset(sat * size.width, (1f - value) * size.height)
                        drawCircle(Color.White, 11.dp.toPx(), p, style = Stroke(3.dp.toPx()))
                        drawCircle(Color.Black.copy(alpha = 0.4f), 12.5.dp.toPx(), p, style = Stroke(1.dp.toPx()))
                    }
                    Spacer(Modifier.height(14.dp))
                    // Ton çubuğu.
                    Canvas(
                        Modifier.fillMaxWidth().height(30.dp).clip(RoundedCornerShape(Radius.small))
                            .pointerInput(Unit) {
                                fun upd(o: Offset) {
                                    hue = (o.x / size.width).coerceIn(0f, 1f) * 359.9f
                                    hex = (Color.hsv(hue, sat, value).toArgb().toLong() and 0xFFFFFFFFL).toHex()
                                }
                                detectDragGestures(onDragStart = ::upd) { ch, _ -> ch.consume(); upd(ch.position) }
                            }
                            .pointerInput(Unit) {
                                detectTapGestures { o ->
                                    hue = (o.x / size.width).coerceIn(0f, 1f) * 359.9f
                                    hex = (Color.hsv(hue, sat, value).toArgb().toLong() and 0xFFFFFFFFL).toHex()
                                }
                            },
                    ) {
                        drawRect(Brush.horizontalGradient((0..6).map { Color.hsv(it * 60f % 360f, 1f, 1f) }))
                        val x = hue / 360f * size.width
                        drawRoundRect(
                            Color.White, Offset(x - 4.dp.toPx(), 2.dp.toPx()),
                            androidx.compose.ui.geometry.Size(8.dp.toPx(), size.height - 4.dp.toPx()),
                            androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()), style = Stroke(3.dp.toPx()),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = hex,
                        onValueChange = { v ->
                            hex = v.take(7)
                            parseHex(hex)?.let { argb ->
                                val (h, s, vv) = Color(argb).toHsv()
                                if (s > 0f && vv > 0f) hue = h
                                sat = s; value = vv
                            }
                        },
                        label = { Txt(t("HEX kodu"), Type.small, c.muted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        textStyle = Type.body.copy(color = c.text),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = c.text, unfocusedBorderColor = c.outline, cursorColor = c.text,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillButton(t("İptal"), filled = false, onClick = onDismiss, modifier = Modifier.weight(1f))
                    PillButton(t("Seç"), filled = true, onClick = { onPick(currentArgb); onDismiss() }, modifier = Modifier.weight(1f))
                }
            }
        }
    } }
}

private fun Int.sp() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)

/** Gökkuşağı halkalı "özel renk" düğmesi. */
@Composable
fun CustomColorSwatch(selectedColor: Long?, size: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    val c = LocalSaat.current
    Box(
        Modifier.size(size).clip(CircleShape)
            .background(Brush.sweepGradient((0..6).map { Color.hsv(it * 60f % 360f, 0.75f, 0.95f) }))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = t("Özel renk") }
            .padding(if (selectedColor != null) 4.dp else 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (selectedColor != null) {
            Box(Modifier.fillMaxSize().clip(CircleShape).background(Color(selectedColor)).border(2.dp, c.background, CircleShape))
        } else {
            Box(Modifier.fillMaxSize().clip(CircleShape).background(c.background), contentAlignment = Alignment.Center) {
                Icon(Glyph.Plus, c.text, size = 16.dp)
            }
        }
    }
}

