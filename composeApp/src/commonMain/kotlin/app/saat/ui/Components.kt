package app.saat.ui

import androidx.compose.animation.animateColorAsState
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
fun Txt(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier, center: Boolean = false) =
    BasicText(
        text, modifier,
        style = style.copy(color = color, textAlign = if (center) TextAlign.Center else style.textAlign),
    )

/** Ekran görüntüsündeki çerçeveli anahtar. */
@Composable
fun SaatSwitch(checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalSaat.current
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

@Composable
fun RoundIconButton(glyph: Glyph, description: String, onClick: () -> Unit) {
    val c = LocalSaat.current
    Box(
        Modifier.size(52.dp).clip(CircleShape).background(c.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { Icon(glyph, c.text, size = 24.dp) }
}

/** Dolgulu ya da sade hap biçimli düğme. */
@Composable
fun PillButton(text: String, filled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = LocalSaat.current
    Box(
        modifier.height(56.dp).clip(CircleShape)
            .background(if (filled) c.accent else c.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Txt(text, TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Medium), if (filled) c.onAccent else c.text)
    }
}

data class NavItem(val glyph: Glyph, val label: String)

/** Ortada duran kompakt hap biçimli alt menü. */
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

/** Örnekteki gibi büyük yuvarlak eylem düğmesi (Başlat, Tur, Durdur…). */
@Composable
fun BigRoundButton(text: String, filled: Boolean, onClick: () -> Unit, enabled: Boolean = true, size: Dp = 104.dp) {
    val c = LocalSaat.current
    val bg = when {
        !enabled -> c.surface
        filled -> c.accent
        else -> c.surfaceHigh
    }
    Box(
        Modifier.size(size).clip(CircleShape).background(bg)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Txt(
            text, TextStyle(fontSize = 19.sp, fontWeight = FontWeight.SemiBold),
            when { !enabled -> c.disabled; filled -> c.onAccent; else -> c.text },
        )
    }
}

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
