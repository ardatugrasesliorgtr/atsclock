package app.saat.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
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

/**
 * Metin. Expressive stilde serif başlıklar otomatik olarak dolgun sans-serif'e çevrilir,
 * böylece ekranlar stil bilmeden iki tasarıma da uyar.
 */
@Composable
fun Txt(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier, center: Boolean = false) {
    val expressive = LocalSaat.current.expressive
    val st = if (expressive && style.fontFamily == FontFamily.Serif) {
        style.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp)
    } else style
    BasicText(
        text, modifier,
        style = st.copy(color = color, textAlign = if (center) TextAlign.Center else st.textAlign),
    )
}

/** Klasik: çerçeveli anahtar. Expressive: dolgulu iz, açıkken tik işaretli büyük düğme. */
@Composable
fun SaatSwitch(checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalSaat.current
    if (c.expressive) {
        val track by animateColorAsState(if (checked) c.accent else c.surfaceHigh)
        val thumb by animateColorAsState(if (checked) c.onAccent else c.muted)
        val x by animateDpAsState(if (checked) 30.dp else 6.dp, spring(dampingRatio = 0.6f, stiffness = 500f))
        val d by animateDpAsState(if (checked) 26.dp else 18.dp, spring(dampingRatio = 0.6f, stiffness = 500f))
        Box(
            modifier.size(width = 60.dp, height = 34.dp).clip(CircleShape).background(track)
                .border(2.dp, if (checked) track else c.muted, CircleShape)
                .clickable(role = Role.Switch) { onChange(!checked) }
                .semantics { contentDescription = if (checked) "Açık" else "Kapalı" },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                Modifier.offset(x = x + (26.dp - d) / 2).size(d).clip(CircleShape).background(thumb),
                contentAlignment = Alignment.Center,
            ) { if (checked) Icon(Glyph.Check, c.accent, size = 16.dp) }
        }
        return
    }
    val border by animateColorAsState(if (checked) c.text else c.disabled)
    val knob by animateColorAsState(if (checked) c.accent else c.disabled)
    val x by animateDpAsState(if (checked) 30.dp else 4.dp)
    Box(
        modifier
            .size(width = 62.dp, height = 34.dp)
            .clip(CircleShape)
            .border(2.dp, border, CircleShape)
            .clickable(role = Role.Switch) { onChange(!checked) }
            .semantics { contentDescription = if (checked) "Açık" else "Kapalı" },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.offset(x = x).size(26.dp).clip(CircleShape).background(knob))
    }
}

/**
 * Üst köşedeki simge düğmeleri. Expressive'de yuvarlatılmış kare; basınca yuvarlaklaşır.
 * [highlight]: ikincil vurgu rengiyle öne çıkar (ör. "+").
 */
@Composable
fun RoundIconButton(glyph: Glyph, description: String, highlight: Boolean = false, onClick: () -> Unit) {
    val c = LocalSaat.current
    val source = remember { MutableInteractionSource() }
    val shape = if (c.expressive) morphShape(source, rest = 32, pressed = 50) else CircleShape
    val bg = when {
        !c.expressive -> c.surface
        highlight -> c.tertiary
        else -> c.container
    }
    val fg = when {
        !c.expressive -> c.text
        highlight -> c.onTertiary
        else -> c.onContainer
    }
    Box(
        Modifier.size(52.dp).clip(shape).background(bg)
            .clickable(interactionSource = source, indication = LocalIndication.current, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { Icon(glyph, fg, size = 24.dp) }
}

/** Dolgulu ya da tonal hap düğme. Expressive'de basınca köşeleri hafifçe kareleşir. */
@Composable
fun PillButton(text: String, filled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, glyph: Glyph? = null) {
    val c = LocalSaat.current
    val source = remember { MutableInteractionSource() }
    val shape = if (c.expressive) morphShape(source, rest = 50, pressed = 28) else CircleShape
    val bg = when {
        filled -> c.accent
        c.expressive -> c.container
        else -> c.surface
    }
    val fg = when {
        filled -> c.onAccent
        c.expressive -> c.onContainer
        else -> c.text
    }
    Row(
        modifier.height(56.dp).clip(shape).background(bg)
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
 * Alt menü. Klasik: kompakt hap. Expressive: yüzen araç çubuğu; seçili sekme genişleyip
 * adıyla birlikte dolgulu bir hapa dönüşür, diğerleri yuvarlak tonal düğmeler.
 */
@Composable
fun BottomNav(
    items: List<NavItem>,
    selected: Int,
    showLabels: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalSaat.current
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (c.expressive) {
            Row(
                Modifier.shadow(8.dp, CircleShape).clip(CircleShape).background(c.surface).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { i, item ->
                    val sel = i == selected
                    val bg by animateColorAsState(if (sel) c.accent else c.surfaceHigh)
                    Row(
                        Modifier.height(52.dp).clip(CircleShape).background(bg)
                            .clickable(role = Role.Tab) { onSelect(i) }
                            .semantics { contentDescription = item.label }
                            .animateContentSize(spring(dampingRatio = 0.7f, stiffness = 400f))
                            .padding(horizontal = if (sel) 18.dp else 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(item.glyph, if (sel) c.onAccent else c.onContainer, size = 26.dp)
                        if (sel && showLabels) {
                            Txt(
                                item.label.substringBefore(' '), TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                                c.onAccent, Modifier.padding(start = 8.dp),
                            )
                        }
                    }
                }
            }
            return@Box
        }
        Row(
            Modifier.clip(CircleShape)
                .background(c.surface.copy(alpha = 0.92f))
                .border(1.dp, c.outline, CircleShape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { i, item ->
                val sel = i == selected
                val bg by animateColorAsState(if (sel) c.surfaceHigh else Color.Transparent)
                Column(
                    Modifier.width(if (showLabels) 78.dp else 66.dp).height(if (showLabels) 64.dp else 54.dp)
                        .clip(CircleShape).background(bg)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                        ) { onSelect(i) }
                        .semantics { contentDescription = item.label },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(item.glyph, if (sel) c.accent else c.muted, size = 26.dp)
                    if (showLabels) {
                        Txt(item.label.substringBefore(' '), TextStyle(fontSize = 11.sp), if (sel) c.text else c.muted, Modifier.padding(top = 2.dp))
                    }
                }
            }
        }
    }
}

/**
 * Büyük eylem düğmesi (Başlat, Tur, Durdur…). Expressive'de ana düğme çiçek biçimli,
 * ikincil düğme yuvarlatılmış kare; basınca yaylanarak küçülür.
 */
@Composable
fun BigRoundButton(text: String, filled: Boolean, onClick: () -> Unit, enabled: Boolean = true, size: Dp = 108.dp) {
    val c = LocalSaat.current
    val size = if (c.expressive && filled) size + 12.dp else size
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && c.expressive) 0.9f else 1f, spring(dampingRatio = 0.45f, stiffness = 500f))
    val shape: Shape = when {
        !c.expressive -> CircleShape
        filled -> remember { CookieShape() }
        else -> RoundedCornerShape(32)
    }
    val bg = when {
        !enabled -> c.surface
        filled -> c.accent
        c.expressive -> c.container
        else -> c.surfaceHigh
    }
    val fg = when {
        !enabled -> c.disabled
        filled -> c.onAccent
        c.expressive -> c.onContainer
        else -> c.text
    }
    Box(
        Modifier.size(size).scale(scale).clip(shape).background(bg)
            .clickable(enabled = enabled, interactionSource = source, indication = LocalIndication.current, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Txt(text, TextStyle(fontSize = if (text.length > 7) 17.sp else 19.sp, fontWeight = FontWeight.SemiBold), fg)
    }
}

/**
 * Seçenek grubu. Klasik: tek kap içinde hap. Expressive: birbirine bitişik ayrı düğmeler
 * ("Going / Not Going / Maybe" gibi); seçili olan dolgulu, tikli ve tam yuvarlak.
 */
@Composable
fun <T> ChoiceGroup(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    val c = LocalSaat.current
    if (c.expressive) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            options.forEachIndexed { i, (value, text) ->
                val sel = value == selected
                val first = i == 0
                val last = i == options.lastIndex
                val big = 50
                val small = 14
                val shape = if (sel) RoundedCornerShape(big) else RoundedCornerShape(
                    topStartPercent = if (first) big else small, bottomStartPercent = if (first) big else small,
                    topEndPercent = if (last) big else small, bottomEndPercent = if (last) big else small,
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
                    Txt(text, TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium), if (sel) c.onAccent else c.onContainer)
                }
            }
        }
        return
    }
    Row(
        Modifier.fillMaxWidth().clip(CircleShape).background(c.surface).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (value, text) ->
            val sel = value == selected
            Box(
                Modifier.weight(1f).height(44.dp).clip(CircleShape)
                    .background(if (sel) c.surfaceHigh else Color.Transparent)
                    .clickable(role = Role.RadioButton) { onSelect(value) },
                contentAlignment = Alignment.Center,
            ) { Txt(text, TextStyle(fontSize = 17.sp), if (sel) c.accent else c.text) }
        }
    }
}

/** Kartlar için köşe yarıçapı: Expressive'de daha yuvarlak. */
@Composable
fun cardShape(): RoundedCornerShape = RoundedCornerShape(if (LocalSaat.current.expressive) 32.dp else 28.dp)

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
