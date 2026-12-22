package app.saat.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import app.saat.core.SaatController
import app.saat.core.Tab
import app.saat.core.ThemeMode
import app.saat.core.DesignStyle

internal enum class Page(val title: String) {
    HOME("Ayarlar"), THEME("Tema ve renk"), NAV("Alt menü"), SOUND("Ses ve titreşim"),
    SNOOZE("Erteleme ve susma"), RING("Çalma ekranı"), PERMISSIONS("İzinler"), ABOUT("Hakkında"),
}

private val themeNames = mapOf(
    ThemeMode.SYSTEM to "Sistem", ThemeMode.DARK to "Koyu", ThemeMode.AMOLED to "Siyah", ThemeMode.LIGHT to "Açık",
)

@Composable
fun SettingsDialog(controller: SaatController, onDismiss: () -> Unit) {
    val s by controller.settings.collectAsState()
    var page by rememberSaveable { mutableStateOf(Page.HOME) }
    val back = { if (page == Page.HOME) onDismiss() else page = Page.HOME }

    Dialog(onDismissRequest = back, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        SaatTheme(s) {
            val c = LocalSaat.current
            Column(Modifier.fillMaxSize().background(c.background).windowInsetsPadding(WindowInsets.safeDrawing)) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, end = 24.dp, top = 24.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (page != Page.HOME) {
                        RoundIconButton(Glyph.ChevronLeft, "Geri", onClick = back)
                        Spacer(Modifier.width(12.dp))
                    } else {
                        Spacer(Modifier.width(8.dp))
                    }
                    Txt(page.title, Type.title.copy(fontSize = if (page == Page.HOME) 40.sp else 28.sp), c.text, Modifier.weight(1f))
                    if (page == Page.HOME) RoundIconButton(Glyph.Close, "Kapat", onClick = onDismiss)
                }
                AnimatedContent(
                    targetState = page,
                    transitionSpec = {
                        val forward = targetState != Page.HOME
                        (slideInHorizontally { if (forward) it / 4 else -it / 4 } + fadeIn()) togetherWith
                            (slideOutHorizontally { if (forward) -it / 4 else it / 4 } + fadeOut())
                    },
                    modifier = Modifier.weight(1f),
                ) { p ->
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
                        when (p) {
                            Page.HOME -> Home(controller, onOpen = { page = it }, onDismiss = onDismiss)
                            Page.THEME -> ThemePage(controller)
                            Page.NAV -> NavPage(controller)
                            Page.SOUND -> SoundPage(controller)
                            Page.SNOOZE -> SnoozePage(controller)
                            Page.RING -> RingPage(controller)
                            Page.PERMISSIONS -> Inset { PermissionList(rememberPermissions()) }
                            Page.ABOUT -> AboutPage()
                        }
                        Spacer(Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Ana menü

@Composable
internal fun Home(controller: SaatController, onOpen: (Page) -> Unit, onDismiss: () -> Unit) {
    val c = LocalSaat.current
    val s by controller.settings.collectAsState()
    val missing = rememberPermissions().count { it.granted == false }

    Group("Görünüm")
    MenuRow(
        Glyph.Palette, "Tema ve renk",
        value = if (s.style == DesignStyle.EXPRESSIVE) "Expressive" else themeNames[s.theme], swatch = Color(s.accent),
    ) { onOpen(Page.THEME) }
    MenuRow(Glyph.Menu, "Alt menü", value = "${s.tabs.size} sekme") { onOpen(Page.NAV) }

    Group("Alarm")
    MenuRow(Glyph.Bell, "Ses ve titreşim", value = s.ringtoneName ?: "Varsayılan") { onOpen(Page.SOUND) }
    MenuRow(Glyph.Stopwatch, "Erteleme ve susma", value = "${s.snoozeMinutes} dk") { onOpen(Page.SNOOZE) }
    MenuRow(Glyph.Image, "Çalma ekranı") { onOpen(Page.RING) }

    if (rememberPermissions().isNotEmpty()) {
        Group("Sistem")
        MenuRow(Glyph.Shield, "İzinler", badge = missing.takeIf { it > 0 }) { onOpen(Page.PERMISSIONS) }
    }

    Group("Yardım")
    MenuRow(Glyph.Refresh, "Tanıtımı yeniden göster", chevron = false) {
        controller.updateSettings { it.copy(onboardingDone = false) }
        onDismiss()
    }
    MenuRow(Glyph.Info, "Hakkında") { onOpen(Page.ABOUT) }

    Spacer(Modifier.height(24.dp))
    // Örnek tasarımdaki "Bakiye" kartı gibi: vurgu renginde çerçeveli bilgi kartı.
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(c.accent.copy(alpha = 0.10f))
            .border(1.dp, c.accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Glyph.Code, c.accent, size = 24.dp)
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Txt("Saat $APP_VERSION", Type.body.copy(fontWeight = FontWeight.SemiBold), c.text)
            Txt("Açık kaynak • Çevrim dışı • Reklamsız", Type.small, c.muted)
        }
    }
}

/** "MÜŞTERİ PANELİ" tarzı küçük, aralıklı büyük harf grup başlığı. */
@Composable
private fun Group(title: String) {
    Txt(
        title.uppercase(),
        TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.6.sp),
        LocalSaat.current.muted,
        Modifier.padding(start = 12.dp, top = 28.dp, bottom = 8.dp),
    )
}

@Composable
private fun MenuRow(
    glyph: Glyph,
    title: String,
    value: String? = null,
    badge: Int? = null,
    swatch: Color? = null,
    chevron: Boolean = true,
    onClick: () -> Unit,
) {
    val c = LocalSaat.current
    Row(
        Modifier.fillMaxWidth().height(60.dp).clip(RoundedCornerShape(if (c.expressive) 20.dp else 14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (c.expressive) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(30)).background(c.container), contentAlignment = Alignment.Center) {
                Icon(glyph, c.onContainer, size = 22.dp)
            }
        } else {
            Icon(glyph, c.text, size = 24.dp)
        }
        Txt(title, Type.body.copy(fontSize = 18.sp), c.text, Modifier.weight(1f).padding(start = if (c.expressive) 14.dp else 18.dp))
        if (value != null) Txt(value, Type.small.copy(fontSize = 15.sp), c.muted, Modifier.padding(end = 8.dp))
        if (swatch != null) Box(Modifier.padding(end = 8.dp).size(16.dp).clip(CircleShape).background(swatch))
        if (badge != null) {
            Box(Modifier.padding(end = 8.dp).size(28.dp).clip(CircleShape).background(c.text), contentAlignment = Alignment.Center) {
                Txt("$badge", TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold), c.background)
            }
        }
        if (chevron) Icon(Glyph.ChevronRight, c.muted, size = 18.dp)
    }
}

@Composable
private fun Inset(content: @Composable ColumnScope.() -> Unit) = Column(Modifier.padding(horizontal = 8.dp), content = content)

@Composable
private fun Label(title: String) {
    Txt(title, Type.small.copy(fontSize = 15.sp), LocalSaat.current.muted, Modifier.padding(top = 20.dp, bottom = 10.dp))
}

// ---------------------------------------------------------------- Alt sayfalar

@Composable
internal fun ThemePage(controller: SaatController) = Inset {
    val c = LocalSaat.current
    val s by controller.settings.collectAsState()
    Label("Tasarım stili")
    Options(listOf(DesignStyle.EXPRESSIVE to "Expressive", DesignStyle.CLASSIC to "Klasik"), s.style) { v ->
        controller.updateSettings { it.copy(style = v) }
    }
    Label("Tema")
    Options(themeNames.toList(), s.theme) { m -> controller.updateSettings { it.copy(theme = m) } }
    Spacer(Modifier.height(8.dp))
    SwitchRow(
        "Arka plan ışıltısı", s.glow, { v -> controller.updateSettings { it.copy(glow = v) } },
        description = "Vurgu renginde yumuşak bir parıltı",
    )
    Label("Vurgu rengi")
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AccentChoices.forEach { argb ->
            val sel = s.accent == argb
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Color(argb))
                    .border(if (sel) 3.dp else 0.dp, if (sel) c.text else Color.Transparent, CircleShape)
                    .clickable(role = Role.RadioButton) { controller.updateSettings { it.copy(accent = argb) } }
                    .semantics { contentDescription = "Renk" },
            )
        }
    }
}

/** Sekmeleri basılı tutup sürükleyerek sıralama. */
@Composable
internal fun NavPage(controller: SaatController) = Inset {
    val c = LocalSaat.current
    val s by controller.settings.collectAsState()
    val rowHeight = 60.dp
    val rowPx = with(LocalDensity.current) { rowHeight.toPx() }
    var dragging by remember { mutableStateOf<Tab?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }

    Txt("Görünen sekmeler", Type.small.copy(fontSize = 15.sp), c.muted, Modifier.padding(top = 8.dp))
    Txt("Sırayı değiştirmek için bir sekmeyi basılı tutup sürükle.", Type.small, c.muted, Modifier.padding(bottom = 10.dp))

    Column(Modifier.clip(RoundedCornerShape(18.dp)).background(c.surface)) {
        s.tabs.forEach { tab -> key(tab) {
            val isDragged = dragging == tab
            val elevation by animateDpAsState(if (isDragged) 12.dp else 0.dp)
            Row(
                Modifier.fillMaxWidth().height(rowHeight)
                    .zIndex(if (isDragged) 1f else 0f)
                    .graphicsLayer { translationY = if (isDragged) offset else 0f }
                    .shadow(elevation, RoundedCornerShape(14.dp))
                    .background(if (isDragged) c.surfaceHigh else c.surface, RoundedCornerShape(14.dp))
                    .pointerInput(tab) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { dragging = tab; offset = 0f },
                            onDragEnd = { dragging = null; offset = 0f },
                            onDragCancel = { dragging = null; offset = 0f },
                            onDrag = { change, amount ->
                                change.consume()
                                offset += amount.y
                                val tabs = controller.settings.value.tabs
                                val i = tabs.indexOf(tab)
                                if (offset > rowPx / 2 && i < tabs.lastIndex) {
                                    controller.moveTab(tab, 1); offset -= rowPx
                                } else if (offset < -rowPx / 2 && i > 0) {
                                    controller.moveTab(tab, -1); offset += rowPx
                                }
                            },
                        )
                    }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Glyph.Drag, c.muted, size = 20.dp)
                Spacer(Modifier.width(12.dp))
                Icon(tab.glyph(), c.accent, size = 24.dp)
                Txt(tab.title, Type.body, c.text, Modifier.weight(1f).padding(start = 14.dp))
                SaatSwitch(true, { controller.setTabVisible(tab, false) })
            }
        } }
    }

    val hidden = Tab.entries.filter { it !in s.tabs }
    if (hidden.isNotEmpty()) {
        Label("Gizli sekmeler")
        Column(Modifier.clip(RoundedCornerShape(18.dp)).background(c.surface)) {
            hidden.forEach { tab ->
                Row(
                    Modifier.fillMaxWidth().height(rowHeight).padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(Modifier.width(32.dp))
                    Icon(tab.glyph(), c.disabled, size = 24.dp)
                    Txt(tab.title, Type.body, c.muted, Modifier.weight(1f).padding(start = 14.dp))
                    SaatSwitch(false, { controller.setTabVisible(tab, true) })
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    SwitchRow("Simge adlarını göster", s.showTabLabels, { v -> controller.updateSettings { it.copy(showTabLabels = v) } })
    Label("Açılış sekmesi")
    Row(
        Modifier.fillMaxWidth().clip(CircleShape).background(c.surface).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        s.tabs.forEach { t ->
            val sel = t == s.startTab
            Box(
                Modifier.weight(1f).height(44.dp).clip(CircleShape)
                    .background(if (sel) c.surfaceHigh else Color.Transparent)
                    .clickable(role = Role.RadioButton) { controller.updateSettings { it.copy(startTab = t) } }
                    .semantics { contentDescription = t.title },
                contentAlignment = Alignment.Center,
            ) { Icon(t.glyph(), if (sel) c.accent else c.text, size = 22.dp) }
        }
    }
}

@Composable
private fun SoundPage(controller: SaatController) = Inset {
    val c = LocalSaat.current
    val s by controller.settings.collectAsState()
    val platform = LocalPlatform.current
    Txt("Yeni alarmlar bu ayarları kullanır; her alarm kendi sesini ve titreşimini ayrıca seçebilir.", Type.small, c.muted)
    Spacer(Modifier.height(8.dp))
    if (platform.canPickRingtone) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                .clickable {
                    platform.pickRingtone(s.ringtoneUri) { uri, name ->
                        controller.updateSettings { it.copy(ringtoneUri = uri, ringtoneName = name) }
                    }
                }
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Txt("Varsayılan alarm sesi", Type.body, c.text)
                Txt(s.ringtoneName ?: "Sistem varsayılanı", Type.small, c.muted)
            }
            Icon(Glyph.ChevronRight, c.muted, size = 18.dp)
        }
    }
    SwitchRow("Titreşim", s.vibrate, { v -> controller.updateSettings { it.copy(vibrate = v) } })
    SwitchRow(
        "Sesi yavaşça yükselt", s.gradualVolume, { v -> controller.updateSettings { it.copy(gradualVolume = v) } },
        description = "30 saniyede kısıktan tam sese çıkar",
    )
}

@Composable
private fun SnoozePage(controller: SaatController) = Inset {
    val s by controller.settings.collectAsState()
    Label("Erteleme süresi")
    Options(listOf(5, 10, 15, 20).map { it to "$it dk" }, s.snoozeMinutes) { m ->
        controller.updateSettings { it.copy(snoozeMinutes = m) }
    }
    Label("Kapatılmazsa sustur")
    Options(listOf(5, 10, 20, 30).map { it to "$it dk" }, s.ringMinutes) { m ->
        controller.updateSettings { it.copy(ringMinutes = m) }
    }
}

@Composable
private fun RingPage(controller: SaatController) = Inset {
    val c = LocalSaat.current
    val s by controller.settings.collectAsState()
    val platform = LocalPlatform.current
    Label("Arka plan")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        BackgroundSwatch(s.ringBackground == "none", Brush.verticalGradient(listOf(c.background, c.background)), "Düz") {
            controller.setRingBackground("none")
        }
        RingGradients.forEachIndexed { i, colors ->
            BackgroundSwatch(s.ringBackground == "g$i", Brush.verticalGradient(colors), "Geçiş ${i + 1}") {
                controller.setRingBackground("g$i")
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    PillButton(
        if (s.ringBackground == "image") "Resmi değiştir" else "Galeriden resim seç", filled = false,
        onClick = { platform.pickImage { bytes -> if (bytes != null) controller.setRingImage(bytes) } },
    )
    Label("Önizleme")
    val image = rememberRingImage(controller)
    Box(Modifier.fillMaxWidth().height(360.dp).clip(RoundedCornerShape(24.dp)).border(1.dp, c.outline, RoundedCornerShape(24.dp))) {
        RingScreen(app.saat.core.RingInfo(1, "Önizleme"), s, image, controller::now, {}, {})
    }
}

@Composable
private fun AboutPage() = Inset {
    val c = LocalSaat.current
    listOf(
        Glyph.Code to ("Açık kaynak" to "GPL-3.0 lisanslı. Kodu herkes inceleyebilir, değiştirebilir, paylaşabilir."),
        Glyph.Offline to ("Tamamen çevrim dışı" to "İnternet izni yok. Hiçbir veri cihazdan çıkmaz."),
        Glyph.Shield to ("Reklamsız, takipsiz" to "Analitik, reklam ya da hesap yok."),
    ).forEach { (g, t) ->
        Row(Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.Top) {
            Icon(g, c.accent, size = 24.dp)
            Column(Modifier.padding(start = 16.dp)) {
                Txt(t.first, Type.body, c.text)
                Txt(t.second, Type.small, c.muted)
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Txt("Sürüm $APP_VERSION", Type.small, c.muted)
}

@Composable
private fun BackgroundSwatch(selected: Boolean, brush: Brush, description: String, onClick: () -> Unit) {
    val c = LocalSaat.current
    Box(
        Modifier.size(width = 36.dp, height = 56.dp).clip(RoundedCornerShape(10.dp)).background(brush)
            .border(if (selected) 2.dp else 1.dp, if (selected) c.accent else c.outline, RoundedCornerShape(10.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description },
    )
}

@Composable
private fun <T> Options(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) =
    ChoiceGroup(options, selected, onSelect)

const val APP_VERSION = "0.5.0"
