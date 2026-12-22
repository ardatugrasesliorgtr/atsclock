package org.ats.clock.ui

import org.ats.clock.core.t

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Txt(
    text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier, center: Boolean = false,
    /** false: olduğu gibi göster (ör. uygulamanın adı "Saat"). */
    translate: Boolean = true,
) =
    BasicText(
        if (translate) t(text) else text, modifier,
        style = style.copy(color = color, textAlign = if (center) TextAlign.Center else style.textAlign),
    )

/** Dolgulu iz; açıkken tik işaretli büyük düğme, kapalıyken küçük gri düğme. Yaylanarak geçer. */
@Composable
fun SaatSwitch(checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalSaat.current
    val track by animateColorAsState(if (checked) c.accent else c.surfaceHigh)
    val thumb by animateColorAsState(if (checked) c.onAccent else c.muted)
    val x by animateDpAsState(if (checked) 30.dp else 6.dp, spring(dampingRatio = 0.6f, stiffness = 500f))
    val d by animateDpAsState(if (checked) 26.dp else 18.dp, spring(dampingRatio = 0.6f, stiffness = 500f))
    Box(
        modifier.size(width = 60.dp, height = 34.dp).clip(CircleShape).background(track)
            .border(2.dp, if (checked) track else c.muted, CircleShape)
            .clickable(role = Role.Switch) { onChange(!checked) }
            .semantics { contentDescription = t(if (checked) "Etkin" else "Devre dışı") },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier.offset(x = x + (26.dp - d) / 2).size(d).clip(CircleShape).background(thumb),
            contentAlignment = Alignment.Center,
        ) { if (checked) Icon(Glyph.Check, c.accent, size = 16.dp) }
    }
}

/**
 * Üst köşedeki simge düğmeleri: yumuşak kare, basınca yuvarlaklaşır.
 * [highlight]: ikincil vurguyla öne çıkar (ör. "+").
 */
@Composable
fun RoundIconButton(glyph: Glyph, description: String, highlight: Boolean = false, onClick: () -> Unit) {
    val c = LocalSaat.current
    val source = remember { MutableInteractionSource() }
    val shape = morphShape(source, rest = 28, pressed = 50)
    Box(
        Modifier.size(48.dp).clip(shape)
            .background(if (highlight) c.tertiary else c.surface)
            .then(if (highlight) Modifier else Modifier.border(1.dp, c.outline, shape))
            .clickable(interactionSource = source, indication = LocalIndication.current, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = t(description) },
        contentAlignment = Alignment.Center,
    ) { Icon(glyph, if (highlight) c.onTertiary else c.text, size = 22.dp) }
}

/** Dolgulu ya da tonal düğme; basınca köşeleri yuvarlaklaşır. */
@Composable
fun PillButton(text: String, filled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, glyph: Glyph? = null) {
    val c = LocalSaat.current
    val source = remember { MutableInteractionSource() }
    val shape = morphShape(source, rest = 28, pressed = 50)
    val fg = if (filled) c.onAccent else c.onContainer
    Row(
        modifier.height(56.dp).clip(shape).background(if (filled) c.accent else c.container)
            .clickable(interactionSource = source, indication = LocalIndication.current, role = Role.Button, onClick = onClick)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (glyph != null) {
            Icon(glyph, fg, size = 22.dp)
            Box(Modifier.width(10.dp))
        }
        Txt(text, TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Medium), fg)
    }
}

data class NavItem(val glyph: Glyph, val label: String)

/**
 * Yüzen alt menü: ince çerçeveli yumuşak kare kutu; seçili sekme genişleyip
 * (etiketler açıksa) adıyla birlikte dolgulu hale gelir.
 */
@Composable
fun BottomNav(
    items: List<NavItem>,
    selected: Int,
    showLabels: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    /** Geniş yatay ekranda: solda dikey şerit. */
    vertical: Boolean = false,
) {
    val c = LocalSaat.current
    val outer = RoundedCornerShape(Radius.large + 6.dp)
    val frame = Modifier.clip(outer).background(c.surface).border(1.dp, c.outline, outer).padding(6.dp)
    val content: @Composable () -> Unit = {
            // 5 sekmede yatay menü dar ekrana sığsın.
            val crowded = !vertical && items.size >= 5
            items.forEachIndexed { i, item ->
                val sel = i == selected
                val bg by animateColorAsState(if (sel) c.accent else Color.Transparent)
                Row(
                    Modifier.height(52.dp).widthIn(min = if (crowded) 44.dp else 56.dp).clip(RoundedCornerShape(Radius.large))
                        .background(bg)
                        .clickable(role = Role.Tab) { onSelect(i) }
                        .semantics { contentDescription = t(item.label) }
                        .animateContentSize(spring(dampingRatio = 0.7f, stiffness = 400f))
                        .padding(horizontal = if (sel && showLabels) (if (crowded) 12.dp else 18.dp) else if (crowded) 9.dp else 15.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(item.glyph, if (sel) c.onAccent else c.muted, size = 26.dp)
                    if (sel && showLabels) {
                        BasicText(
                            t(item.label).substringBefore(' '), Modifier.padding(start = if (crowded) 6.dp else 8.dp),
                            style = TextStyle(fontSize = if (crowded) 14.sp else 15.sp, fontWeight = FontWeight.SemiBold, color = c.onAccent),
                            maxLines = 1, softWrap = false,
                        )
                    }
                }
            }
    }
    if (vertical) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Column(frame, verticalArrangement = Arrangement.spacedBy(4.dp)) { content() }
        }
    } else {
        Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(frame, horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) { content() }
        }
    }
}

/**
 * Büyük eylem düğmesi (Başlat, Tur, Durdur…). Ana düğme çiçek biçimli,
 * ikincil düğme yumuşak kare; basınca yaylanarak küçülür.
 */
@Composable
fun BigRoundButton(text: String, filled: Boolean, onClick: () -> Unit, enabled: Boolean = true, size: Dp = 108.dp) {
    val c = LocalSaat.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, spring(dampingRatio = 0.45f, stiffness = 500f))
    val cookie = remember { CookieShape() }
    val shape: Shape = if (filled) cookie else RoundedCornerShape(30)
    val realSize = if (filled) size + 12.dp else size
    val bg = when {
        !enabled -> c.surface
        filled -> c.accent
        else -> c.surfaceHigh
    }
    val fg = when {
        !enabled -> c.disabled
        filled -> c.onAccent
        else -> c.text
    }
    Box(
        Modifier.size(realSize).scale(scale).clip(shape).background(bg)
            .clickable(enabled = enabled, interactionSource = source, indication = LocalIndication.current, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Txt(text, TextStyle(fontSize = if (text.length > 7) 17.sp else 19.sp, fontWeight = FontWeight.SemiBold), fg)
    }
}

/**
 * Seçenek grubu: birbirine bitişik ayrı düğmeler; uçlar daha yuvarlak,
 * seçili olan dolgulu, tikli ve tamamen yuvarlatılmış.
 */
@Composable
fun <T> ChoiceGroup(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    val c = LocalSaat.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        options.forEachIndexed { i, (value, text) ->
            val sel = value == selected
            val big = Radius.medium
            val small = 4.dp
            val shape = if (sel) RoundedCornerShape(big) else RoundedCornerShape(
                topStart = if (i == 0) big else small, bottomStart = if (i == 0) big else small,
                topEnd = if (i == options.lastIndex) big else small, bottomEnd = if (i == options.lastIndex) big else small,
            )
            val bg by animateColorAsState(if (sel) c.accent else c.surfaceHigh)
            Row(
                Modifier.weight(1f).height(48.dp).clip(shape).background(bg)
                    .clickable(role = Role.RadioButton) { onSelect(value) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (sel) {
                    Icon(Glyph.Check, c.onAccent, size = 16.dp)
                    Box(Modifier.width(4.dp))
                }
                Txt(text, TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium), if (sel) c.onAccent else c.text)
            }
        }
    }
}

/** Kart şekli. */
fun cardShape(): RoundedCornerShape = RoundedCornerShape(Radius.card)

/** Ayarlar satırı: başlık, isteğe bağlı açıklama ve sağda anahtar. */
@Composable
fun SwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit, description: String? = null) {
    val c = LocalSaat.current
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Txt(title, TextStyle(fontSize = 17.sp), c.text)
            if (description != null) Txt(description, TextStyle(fontSize = 14.sp), c.muted)
        }
        SaatSwitch(checked, onChange)
    }
}

@Composable
fun Divider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(LocalSaat.current.outline))
}

/** Büyük saat yazısı: 12 saatlik düzende ÖÖ/ÖS (AM/PM) eki küçük ve sönük gösterilir. */
@Composable
fun TimeText(hour: Int, minute: Int, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val (main, suffix) = org.ats.clock.core.Format.timeParts(hour, minute)
    Row(modifier, verticalAlignment = Alignment.Bottom) {
        Txt(main, style, color, translate = false)
        if (suffix != null) {
            val size = style.fontSize * 0.32f
            Txt(
                suffix, style.copy(fontSize = size, fontWeight = FontWeight.Medium, letterSpacing = 0.sp),
                color.copy(alpha = color.alpha * 0.7f),
                Modifier.padding(start = 6.dp, bottom = with(androidx.compose.ui.platform.LocalDensity.current) { (style.fontSize * 0.18f).toDp() }),
                translate = false,
            )
        }
    }
}
