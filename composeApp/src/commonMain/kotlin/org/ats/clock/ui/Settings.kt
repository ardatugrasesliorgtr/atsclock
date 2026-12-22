package org.ats.clock.ui

import androidx.compose.foundation.layout.widthIn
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
import org.ats.clock.core.SaatController
import org.ats.clock.core.Tab
import org.ats.clock.core.ThemeMode
import org.ats.clock.core.MONO_ACCENT
import org.ats.clock.core.Language
import org.ats.clock.core.TimeStyle
import org.ats.clock.core.DialStyle
import org.ats.clock.core.Dial
import org.ats.clock.core.AppSettings
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.draw.alpha
import org.ats.clock.core.HourCycle
import org.ats.clock.core.systemRegion
import org.ats.clock.core.Format
import org.ats.clock.core.I18n
import org.ats.clock.core.t
import org.ats.clock.core.widgetStyle
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxHeight

internal enum class Page(val title: String) {
    HOME("Ayarlar"), THEME("Tema ve renk"), NAV("Alt menü"), SOUND("Ses ve titreşim"),
    SNOOZE("Erteleme ve susma"), RING("Çalma ekranı"), PERMISSIONS("İzinler"), ABOUT("Hakkında"),
    WIDGETS("Uygulamacıklar"), LANGUAGE("Dil"), LOCALE("Yerel ayarlar"),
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
            Column(
                Modifier.fillMaxSize().background(c.background).windowInsetsPadding(WindowInsets.safeDrawing),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    Modifier.widthIn(max = 680.dp).fillMaxWidth().padding(start = 16.dp, end = 24.dp, top = 24.dp, bottom = 8.dp),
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
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) { Column(Modifier.widthIn(max = 640.dp)) {
                        when (p) {
                            Page.HOME -> Home(controller, onOpen = { page = it }, onDismiss = onDismiss)
                            Page.THEME -> ThemePage(controller)
                            Page.NAV -> NavPage(controller)
                            Page.SOUND -> SoundPage(controller)
                            Page.SNOOZE -> SnoozePage(controller)
                            Page.RING -> RingPage(controller)
                            Page.PERMISSIONS -> Inset { PermissionList(rememberPermissions()) }
                            Page.ABOUT -> AboutPage()
                            Page.WIDGETS -> WidgetPage(controller)
                            Page.LANGUAGE -> LanguagePage(controller)
                            Page.LOCALE -> LocalePage(controller)
                        }
                        Spacer(Modifier.height(32.dp))
                    } }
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

    Group("Görünüm") {
        MenuRow(Glyph.Palette, "Tema ve renk", value = themeNames[s.theme], swatch = s.accent) { onOpen(Page.THEME) }
        MenuRow(Glyph.Menu, "Alt menü", value = t("{0} sekme", s.tabs.size)) { onOpen(Page.NAV) }
        if (LocalPlatform.current.hasWidgets) MenuRow(Glyph.Widgets, "Uygulamacıklar") { onOpen(Page.WIDGETS) }
        MenuRow(Glyph.Language, "Dil", value = s.language.label) { onOpen(Page.LANGUAGE) }
        MenuRow(Glyph.Region, "Yerel ayarlar", value = Format.time(6, 56)) { onOpen(Page.LOCALE) }
    }
    Group("Alarm") {
        MenuRow(Glyph.Bell, "Ses ve titreşim", value = s.ringtoneName ?: "Varsayılan") { onOpen(Page.SOUND) }
        MenuRow(Glyph.Stopwatch, "Erteleme ve susma", value = t("{0} dk", s.snoozeMinutes)) { onOpen(Page.SNOOZE) }
        MenuRow(Glyph.Image, "Çalma ekranı") { onOpen(Page.RING) }
    }
    if (rememberPermissions().isNotEmpty()) {
        Group("Sistem") {
            MenuRow(Glyph.Shield, "İzinler", badge = missing.takeIf { it > 0 }) { onOpen(Page.PERMISSIONS) }
        }
    }
    Group("Yardım") {
        MenuRow(Glyph.Refresh, "Tanıtımı yeniden göster", chevron = false) {
            controller.updateSettings { it.copy(onboardingDone = false) }
            onDismiss()
        }
        MenuRow(Glyph.Info, "Hakkında") { onOpen(Page.ABOUT) }
        val platform = LocalPlatform.current
        if (SHOW_SUPPORT) MenuRow(Glyph.Heart, "Geliştiriciyi destekle", chevron = false) { platform.openUrl(SUPPORT_URL) }
    }
}

/** Küçük, aralıklı büyük harf grup başlığı ve altında ince çerçeveli kart. */
@Composable
private fun Group(title: String, rows: @Composable ColumnScope.() -> Unit) {
    val c = LocalSaat.current
    Txt(
        // Türkçede "i" → "İ" doğru büyüsün diye dile göre büyük harf.
        t(title).let { if (I18n.language == Language.TR) it.replace('i', 'İ').uppercase() else it.uppercase() },
        TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.6.sp),
        c.muted,
        Modifier.padding(start = 14.dp, top = 24.dp, bottom = 8.dp),
        translate = false,
    )
    val shape = RoundedCornerShape(Radius.large)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.outline, shape).padding(4.dp),
        content = rows,
    )
}

@Composable
private fun MenuRow(
    glyph: Glyph,
    title: String,
    value: String? = null,
    badge: Int? = null,
    swatch: Long? = null,
    chevron: Boolean = true,
    onClick: () -> Unit,
) {
    val c = LocalSaat.current
    Row(
        Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(Radius.medium + 2.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(Radius.small + 1.dp)).background(c.container), contentAlignment = Alignment.Center) {
            Icon(glyph, c.onContainer, size = 21.dp)
        }
        Txt(title, Type.body, c.text, Modifier.weight(1f).padding(start = 14.dp))
        if (value != null) Txt(value, Type.small.copy(fontSize = 15.sp), c.muted, Modifier.padding(end = 8.dp))
        if (swatch != null) AccentDot(swatch, Modifier.padding(end = 8.dp).size(16.dp))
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
    var picking by remember { mutableStateOf(false) }
    Label("Tema")
    Options(themeNames.toList(), s.theme) { m -> controller.updateSettings { it.copy(theme = m) } }
    Label("Vurgu rengi")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AccentChoices.forEach { argb ->
            val sel = s.accent == argb
            Box(
                Modifier.size(38.dp).clip(CircleShape)
                    .border(if (sel) 3.dp else 1.dp, if (sel) c.text else c.outline, CircleShape)
                    .padding(if (sel) 5.dp else 0.dp)
                    .clickable(role = Role.RadioButton) { controller.updateSettings { it.copy(accent = argb) } }
                    .semantics { contentDescription = t(if (argb == MONO_ACCENT) "Siyah-beyaz" else "Renk") },
            ) { AccentDot(argb, Modifier.fillMaxSize()) }
        }
        val customAccent = s.accent.takeIf { it !in AccentChoices }
        CustomColorSwatch(customAccent, 38.dp) { picking = true }
    }
    if (picking) {
        ColorPickerDialog(
            initial = if (s.accent == MONO_ACCENT) 0xFFD97757 else s.accent, title = "Vurgu rengi",
            onPick = { argb -> controller.updateSettings { it.copy(accent = argb) } },
            onDismiss = { picking = false },
        )
    }
    Txt(
        when {
            s.accent == MONO_ACCENT -> "Siyah-beyaz: koyu temada beyaz, açık temada siyah vurgu."
            s.accent !in AccentChoices -> t("Özel renk {0}. Değiştirmek için gökkuşağı düğmesine dokun.", s.accent.toHex())
            else -> "Serbest renk için gökkuşağı düğmesine dokun."
        },
        Type.small, c.muted, Modifier.padding(top = 10.dp),
    )
    if (s.accent != MONO_ACCENT) {
        Spacer(Modifier.height(8.dp))
        SwitchRow(
            "Arka plan ışıltısı", s.glow, { v -> controller.updateSettings { it.copy(glow = v) } },
            description = "Vurgu renginde yumuşak bir parıltı",
        )
    }
}

/** Vurgu rengi noktası; siyah-beyaz seçeneği yarısı siyah yarısı beyaz çizilir. */
// ---------------------------------------------------------------- Widget'lar

@Composable
internal fun WidgetPage(controller: SaatController) = Inset {
    val c = LocalSaat.current
    val s by controller.settings.collectAsState()
    var picking by remember { mutableStateOf<String?>(null) }
    val st = widgetStyle(s, c.isDark)

    Txt("Ana ekrandaki tüm Saat uygulamacıklarına uygulanır.", Type.small, c.muted, Modifier.padding(top = 8.dp, bottom = 14.dp))
    WidgetPreview(st)

    Label(t("Saydamlık  •  %{0}", 100 - s.widgetOpacity))
    Slider(
        value = s.widgetOpacity.toFloat(),
        onValueChange = { v -> controller.updateSettings { it.copy(widgetOpacity = v.toInt()) } },
        valueRange = 0f..100f,
        colors = SliderDefaults.colors(
            thumbColor = c.accent, activeTrackColor = c.accent, inactiveTrackColor = c.surfaceHigh,
        ),
    )
    Row(Modifier.fillMaxWidth()) {
        Txt("Saydam", Type.small, c.muted, Modifier.weight(1f))
        Txt("Opak", Type.small, c.muted)
    }

    Label("Renkler")
    val shape = RoundedCornerShape(Radius.large)
    Column(Modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.outline, shape).padding(4.dp)) {
        ColorRow("Arka plan", s.widgetBg, "Temaya uygun", st.bg, onOpen = { picking = "bg" }) {
            controller.updateSettings { it.copy(widgetBg = 0L) }
        }
        ColorRow("Yazı", s.widgetText, "Otomatik", st.text, onOpen = { picking = "text" }) {
            controller.updateSettings { it.copy(widgetText = 0L) }
        }
    }
    Txt("Otomatik renkler zemine göre açık ya da koyu seçilir.", Type.small, c.muted, Modifier.padding(top = 10.dp))

    // ---- Analog saat
    val platform = LocalPlatform.current
    val handsOk = platform.widgetHandsCustomizable
    Label("Analog saat")
    AnalogPreview(s, st)
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DialStyle.entries.forEach { style ->
            val sel = style == s.dialStyle
            val tile = RoundedCornerShape(Radius.medium)
            Column(
                Modifier.weight(1f).clip(tile).background(if (sel) c.container else c.surface)
                    .border(if (sel) 2.dp else 1.dp, if (sel) c.accent else c.outline, tile)
                    .clickable(role = Role.RadioButton) { controller.updateSettings { it.copy(dialStyle = style) } }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DialCanvas(style, st.copy(dial = c.text.toArgbLong(), dialMinor = c.muted.toArgbLong()), Modifier.size(40.dp))
                Txt(style.title, Type.small.copy(fontSize = 11.sp), if (sel) c.onContainer else c.muted, Modifier.padding(top = 6.dp))
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    Column(Modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.outline, shape).padding(4.dp)) {
        ColorRow("Kadran", s.dialColor, "Yazı rengi", st.dial, onOpen = { picking = "dial" }) {
            controller.updateSettings { it.copy(dialColor = 0L) }
        }
        HandRow("Akrep", s.showHourHand, s.hourHandColor, st.hourHand, "Yazı rengi", handsOk,
            onToggle = { v -> controller.updateSettings { it.copy(showHourHand = v) } },
            onOpen = { picking = "hour" }, onReset = { controller.updateSettings { it.copy(hourHandColor = 0L) } })
        HandRow("Yelkovan", s.showMinuteHand, s.minuteHandColor, st.minuteHand, "Yazı rengi", handsOk,
            onToggle = { v -> controller.updateSettings { it.copy(showMinuteHand = v) } },
            onOpen = { picking = "minute" }, onReset = { controller.updateSettings { it.copy(minuteHandColor = 0L) } })
        HandRow("Saniye ibresi", s.showSecondHand, s.secondHandColor, st.secondHand, "Vurgu rengi", handsOk,
            onToggle = { v -> controller.updateSettings { it.copy(showSecondHand = v) } },
            onOpen = { picking = "second" }, onReset = { controller.updateSettings { it.copy(secondHandColor = 0L) } })
    }
    if (!handsOk && platform.hasWidgets) {
        Txt(
            "İbreleri gizlemek, boyamak ve saniye ibresi Android 12 ve üstünde çalışır. Bu cihazda ibreler zemine göre açık ya da koyu olur; kadran seçenekleri çalışır.",
            Type.small, c.muted, Modifier.padding(top = 10.dp),
        )
    }

    // ---- Dijital saat
    Label("Dijital saat")
    Column(Modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.outline, shape).padding(horizontal = 16.dp, vertical = 4.dp)) {
        SwitchRow("Saniyeyi göster", s.digitalSeconds, { v -> controller.updateSettings { it.copy(digitalSeconds = v) } })
    }

    picking?.let { which ->
        val (initial, title) = when (which) {
            "bg" -> st.bg to "Arka plan rengi"
            "text" -> st.text to "Yazı rengi"
            "dial" -> st.dial to "Kadran rengi"
            "hour" -> st.hourHand to "Akrep rengi"
            "minute" -> st.minuteHand to "Yelkovan rengi"
            else -> st.secondHand to "Saniye ibresi rengi"
        }
        ColorPickerDialog(
            initial = initial,
            title = title,
            onPick = { argb ->
                controller.updateSettings {
                    when (which) {
                        "bg" -> it.copy(widgetBg = argb)
                        "text" -> it.copy(widgetText = argb)
                        "dial" -> it.copy(dialColor = argb)
                        "hour" -> it.copy(hourHandColor = argb)
                        "minute" -> it.copy(minuteHandColor = argb)
                        else -> it.copy(secondHandColor = argb)
                    }
                }
            },
            onDismiss = { picking = null },
        )
    }
}

private fun Color.toArgbLong(): Long = toArgb().toLong() and 0xFFFFFFFFL

/** İbre satırı: göster/gizle anahtarı ve renk. Android 12 öncesinde soluk ve dokunulamaz. */
@Composable
private fun HandRow(
    title: String, shown: Boolean, value: Long, color: Long, autoLabel: String, enabled: Boolean,
    onToggle: (Boolean) -> Unit, onOpen: () -> Unit, onReset: () -> Unit,
) {
    val c = LocalSaat.current
    Row(
        Modifier.fillMaxWidth().height(58.dp).alpha(if (enabled) 1f else 0.45f).clip(RoundedCornerShape(Radius.medium + 2.dp))
            .clickable(enabled = enabled && shown, role = Role.Button, onClick = onOpen).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(30.dp).clip(CircleShape).background(Color(color)).border(1.dp, c.outline, CircleShape))
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Txt(title, Type.body, c.text)
            Txt(if (!shown) t("Gizli") else if (value == 0L) t(autoLabel) else value.toHex(), Type.small, c.muted, translate = false)
        }
        if (value != 0L && shown && enabled) {
            Box(
                Modifier.clip(RoundedCornerShape(Radius.small)).clickable(role = Role.Button, onClick = onReset)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) { Txt("Sıfırla", Type.small, c.muted) }
        }
        SaatSwitch(shown, { if (enabled) onToggle(it) })
    }
}

/** Kadranı ortak geometriden çizer (uygulamacıkla birebir aynı). */
@Composable
internal fun DialCanvas(style: DialStyle, st: org.ats.clock.core.WidgetStyle, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    Canvas(modifier) {
        val k = size.minDimension / 200f
        for (tk in Dial.ticks(style)) {
            val col = when (tk.weight) {
                Dial.Weight.QUARTER -> Color(st.dial)
                Dial.Weight.FIVE -> Color(st.dialMinor)
                Dial.Weight.MINOR -> Color(st.dialMinor).copy(alpha = Color(st.dialMinor).alpha * 0.7f)
            }
            drawLine(col, Offset(tk.x1 * k, tk.y1 * k), Offset(tk.x2 * k, tk.y2 * k), strokeWidth = tk.width * k, cap = StrokeCap.Round)
        }
        for (n in Dial.numbers(style)) {
            val layout = measurer.measure(
                n.text,
                TextStyle(color = Color(st.dial), fontSize = (n.size * k).toSp(), fontWeight = FontWeight.Medium),
            )
            drawText(layout, topLeft = Offset(n.x * k - layout.size.width / 2f, n.y * k - layout.size.height / 2f))
        }
    }
}

/** Analog uygulamacığın önizlemesi: duvar kâğıdı üzerinde kadran, 10.09.30'da ibreler. */
@Composable
private fun AnalogPreview(s: AppSettings, st: org.ats.clock.core.WidgetStyle) {
    val wall = RoundedCornerShape(Radius.card)
    Box(
        Modifier.fillMaxWidth().height(200.dp).clip(wall)
            .background(Brush.linearGradient(listOf(Color(0xFF5B6E8C), Color(0xFFC98A6B), Color(0xFF2E3A4F)))),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(168.dp).clip(CircleShape).background(Color(st.bg).copy(alpha = st.alpha / 255f)))
        DialCanvas(s.dialStyle, st, Modifier.size(168.dp))
        Canvas(Modifier.size(168.dp)) {
            val k = size.minDimension / 200f
            val center = Offset(100 * k, 100 * k)
            fun hand(angle: Float, back: Float, len: Float, w: Float, color: Long) {
                rotate(angle, center) {
                    drawLine(Color(color), Offset(100 * k, (100 + back) * k), Offset(100 * k, (100 - len) * k), w * k, StrokeCap.Round)
                }
            }
            if (s.showHourHand) hand(Dial.hourAngle(10, 9), Dial.HOUR_BACK, Dial.HOUR_LEN, Dial.HOUR_W, st.hourHand)
            if (s.showMinuteHand) {
                hand(Dial.minuteAngle(9, 30), Dial.MINUTE_BACK, Dial.MINUTE_LEN, Dial.MINUTE_W, st.minuteHand)
                drawCircle(Color(st.minuteHand), Dial.CENTER_R * k, center)
            }
            if (s.showSecondHand) {
                hand(Dial.secondAngle(30), Dial.SECOND_BACK, Dial.SECOND_LEN, Dial.SECOND_W, st.secondHand)
                drawCircle(Color(st.secondHand), 4 * k, center)
            }
        }
    }
}

@Composable
private fun ColorRow(title: String, value: Long, autoLabel: String, shown: Long, onOpen: () -> Unit, onReset: () -> Unit) {
    val c = LocalSaat.current
    Row(
        Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(Radius.medium + 2.dp))
            .clickable(role = Role.Button, onClick = onOpen).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(30.dp).clip(CircleShape).background(Color(shown)).border(1.dp, c.outline, CircleShape))
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Txt(title, Type.body, c.text)
            Txt(if (value == 0L) autoLabel else value.toHex(), Type.small, c.muted)
        }
        if (value != 0L) {
            Box(
                Modifier.clip(RoundedCornerShape(Radius.small)).clickable(role = Role.Button, onClick = onReset)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) { Txt("Sıfırla", Type.small, c.muted) }
        }
        Icon(Glyph.ChevronRight, c.muted, size = 18.dp)
    }
}

/** Duvar kâğıdı üzerinde "Saat ve sonraki alarm" uygulamacığının canlı önizlemesi. */
@Composable
private fun WidgetPreview(st: org.ats.clock.core.WidgetStyle) {
    val wall = RoundedCornerShape(Radius.card)
    Box(
        Modifier.fillMaxWidth().height(190.dp).clip(wall)
            .background(Brush.linearGradient(listOf(Color(0xFF5B6E8C), Color(0xFFC98A6B), Color(0xFF2E3A4F))))
            .padding(22.dp),
        contentAlignment = Alignment.Center,
    ) {
        val shape = RoundedCornerShape(24.dp)
        Box(Modifier.fillMaxWidth().clip(shape)) {
            Box(Modifier.matchParentSize().background(Color(st.bg).copy(alpha = st.alpha / 255f)))
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                TimeText(12, 45, TextStyle(fontSize = 52.sp, fontWeight = FontWeight.Light), Color(st.text))
                Txt(t("22 Aralık Salı"), Type.small.copy(fontSize = 15.sp), Color(st.muted))
                Row(
                    Modifier.padding(top = 8.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (st.lightInk) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.08f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Glyph.Alarm, Color(st.accent), size = 16.dp)
                    Txt(Format.dayTime(kotlinx.datetime.LocalDateTime(2026, 12, 23, 6, 56)) + " · " + t("Uyan"), Type.small, Color(st.text), Modifier.padding(start = 6.dp))
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Yerel ayarlar

@Composable
internal fun LocalePage(controller: SaatController) = Inset {
    val c = LocalSaat.current
    val s by controller.settings.collectAsState()
    val region = remember { systemRegion() }
    val platform = LocalPlatform.current
    val regionName = region.ifBlank { "?" }

    Label("Saat ile dakika ayracı")
    RadioCard(
        listOf(
            TimeStyle.AUTO to t("Bölgeye göre ({0})", regionName),
            TimeStyle.TURKEY to t("Türkiye"),
            TimeStyle.UNIVERSAL to t("Evrensel"),
        ),
        s.timeStyle,
        example = { style -> "06${I18n.separatorFor(style, region)}56" },
    ) { v -> controller.updateSettings { it.copy(timeStyle = v) } }
    Txt(
        "Türkiye'de saat ile dakika nokta ile ayrılır (06.56). Uygulamanın her yerinde ve uygulamacıklarda geçerlidir. Kronometre ve zamanlayıcı gibi süreler iki nokta ile gösterilir.",
        Type.small, c.muted, Modifier.padding(top = 10.dp),
    )

    Label("Saat düzeni")
    RadioCard(
        listOf(
            HourCycle.AUTO to t("Bölgeye göre ({0})", regionName),
            HourCycle.H24 to t("24 saat"),
            HourCycle.H12 to t("12 saat (ÖÖ/ÖS)"),
        ),
        s.hourCycle,
        example = { cycle ->
            val sep = I18n.timeSeparator
            // Akşam saatiyle göster: 12 saatlik düzen farkı belli olsun.
            if (I18n.twelveHour(cycle, region)) "6${sep}56 " + t("ÖS") else "18${sep}56"
        },
    ) { v -> controller.updateSettings { it.copy(hourCycle = v) } }

    if (platform.canOpenDateSettings) {
        Label("Sistem")
        val shape = RoundedCornerShape(Radius.large)
        Column(Modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.outline, shape).padding(4.dp)) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.medium + 2.dp))
                    .clickable(role = Role.Button) { platform.openDateSettings() }
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(38.dp).clip(RoundedCornerShape(Radius.small + 1.dp)).background(c.container), contentAlignment = Alignment.Center) {
                    Icon(Glyph.Region, c.onContainer, size = 21.dp)
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Txt("Sistem saatini düzenle", Type.body, c.text)
                    Txt("Telefonun tarih, saat ve saat dilimi ayarlarını açar", Type.small, c.muted)
                }
                Icon(Glyph.Link, c.muted, size = 18.dp)
            }
        }
    }
}

/** Tek seçimli kart listesi; sağda örnek gösterim ve seçim düğmesi. */
@Composable
private fun <T> RadioCard(options: List<Pair<T, String>>, selected: T, example: (T) -> String, onSelect: (T) -> Unit) {
    val c = LocalSaat.current
    val shape = RoundedCornerShape(Radius.large)
    Column(Modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.outline, shape).padding(4.dp)) {
        options.forEach { (value, name) ->
            val sel = value == selected
            Row(
                Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(Radius.medium + 2.dp))
                    .clickable(role = Role.RadioButton) { onSelect(value) }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Txt(name, Type.body, c.text, Modifier.weight(1f), translate = false)
                Txt(example(value), Type.body.copy(fontWeight = FontWeight.SemiBold), c.muted, Modifier.padding(end = 14.dp), translate = false)
                Box(
                    Modifier.size(24.dp).clip(CircleShape).background(if (sel) c.accent else Color.Transparent)
                        .border(2.dp, if (sel) c.accent else c.muted, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { if (sel) Icon(Glyph.Check, c.onAccent, size = 14.dp) }
            }
        }
    }
}

// ---------------------------------------------------------------- Dil

@Composable
internal fun LanguagePage(controller: SaatController) = Inset {
    val c = LocalSaat.current
    val s by controller.settings.collectAsState()
    Spacer(Modifier.height(8.dp))
    val shape = RoundedCornerShape(Radius.large)
    Column(Modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.outline, shape).padding(4.dp)) {
        Language.entries.forEach { lang ->
            val sel = lang == s.language
            Row(
                Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(Radius.medium + 2.dp))
                    .clickable(role = Role.RadioButton) { controller.updateSettings { it.copy(language = lang) } }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Txt(lang.label, Type.body, c.text, Modifier.weight(1f))
                if (lang == Language.TR) Txt(t("Asıl dil"), Type.small, c.muted, Modifier.padding(end = 10.dp))
                Box(
                    Modifier.size(24.dp).clip(CircleShape).background(if (sel) c.accent else Color.Transparent)
                        .border(2.dp, if (sel) c.accent else c.muted, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { if (sel) Icon(Glyph.Check, c.onAccent, size = 14.dp) }
            }
        }
    }
    Txt(
        "Çeviriler henüz gözden geçirilmedi; hata görürsen düzeltilebilir.",
        Type.small, c.muted, Modifier.padding(top = 12.dp),
    )
}

@Composable
private fun AccentDot(argb: Long, modifier: Modifier) {
    if (argb != MONO_ACCENT) {
        Box(modifier.clip(CircleShape).background(Color(argb)))
        return
    }
    Box(
        modifier.clip(CircleShape).background(
            Brush.linearGradient(
                0f to Color(0xFFF5F4EF), 0.5f to Color(0xFFF5F4EF), 0.5f to Color(0xFF141413), 1f to Color(0xFF141413),
            )
        ).border(1.dp, Color(0xFF73726C), CircleShape)
    )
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
    fun start(tab: Tab) { dragging = tab; offset = 0f }
    fun stop() { dragging = null; offset = 0f }
    fun drag(tab: Tab, dy: Float) {
        offset += dy
        val tabs = controller.settings.value.tabs
        val i = tabs.indexOf(tab)
        if (offset > rowPx / 2 && i < tabs.lastIndex) {
            controller.moveTab(tab, 1); offset -= rowPx
        } else if (offset < -rowPx / 2 && i > 0) {
            controller.moveTab(tab, -1); offset += rowPx
        }
    }

    Txt("Görünen sekmeler", Type.small.copy(fontSize = 15.sp), c.muted, Modifier.padding(top = 8.dp))
    Txt("Sırayı değiştirmek için soldaki tutamaktan sürükle ya da satırı basılı tutup sürükle.", Type.small, c.muted, Modifier.padding(bottom = 10.dp))

    Column(Modifier.clip(RoundedCornerShape(Radius.large)).background(c.surface).border(1.dp, c.outline, RoundedCornerShape(Radius.large))) {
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
                            onDragStart = { start(tab) }, onDragEnd = ::stop, onDragCancel = ::stop,
                            onDrag = { change, amount -> change.consume(); drag(tab, amount.y) },
                        )
                    }
                    .padding(end = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Tutamak: buradan beklemeden sürüklenir (satırın geri kalanında basılı tutmak gerekir).
                Box(
                    Modifier.fillMaxHeight().width(48.dp)
                        .pointerInput(tab) {
                            detectDragGestures(
                                onDragStart = { start(tab) }, onDragEnd = ::stop, onDragCancel = ::stop,
                                onDrag = { change, amount -> change.consume(); drag(tab, amount.y) },
                            )
                        }
                        .semantics { contentDescription = t("{0} sekmesini taşı", t(tab.title)) },
                    contentAlignment = Alignment.Center,
                ) { Icon(Glyph.Drag, if (isDragged) c.text else c.muted, size = 22.dp) }
                Icon(tab.glyph(), c.accent, size = 24.dp)
                Txt(tab.title, Type.body, c.text, Modifier.weight(1f).padding(start = 14.dp))
                SaatSwitch(true, { controller.setTabVisible(tab, false) })
            }
        } }
    }

    val hidden = Tab.entries.filter { it !in s.tabs }
    if (hidden.isNotEmpty()) {
        Label("Gizli sekmeler")
        Column(Modifier.clip(RoundedCornerShape(Radius.large)).background(c.surface).border(1.dp, c.outline, RoundedCornerShape(Radius.large))) {
            hidden.forEach { tab ->
                Row(
                    Modifier.fillMaxWidth().height(rowHeight).padding(end = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(Modifier.width(48.dp))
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
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        s.tabs.forEachIndexed { i, t ->
            val sel = t == s.startTab
            val big = Radius.medium
            val small = 4.dp
            val shape = if (sel) RoundedCornerShape(big) else RoundedCornerShape(
                topStart = if (i == 0) big else small, bottomStart = if (i == 0) big else small,
                topEnd = if (i == s.tabs.lastIndex) big else small, bottomEnd = if (i == s.tabs.lastIndex) big else small,
            )
            Box(
                Modifier.weight(1f).height(48.dp).clip(shape)
                    .background(if (sel) c.accent else c.surfaceHigh)
                    .clickable(role = Role.RadioButton) { controller.updateSettings { it.copy(startTab = t) } }
                    .semantics { contentDescription = t(t.title) },
                contentAlignment = Alignment.Center,
            ) { Icon(t.glyph(), if (sel) c.onAccent else c.text, size = 22.dp) }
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
    Options(listOf(5, 10, 15, 20).map { it to t("{0} dk", it) }, s.snoozeMinutes) { m ->
        controller.updateSettings { it.copy(snoozeMinutes = m) }
    }
    Label("Kapatılmazsa sustur")
    Options(listOf(5, 10, 20, 30).map { it to t("{0} dk", it) }, s.ringMinutes) { m ->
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
            BackgroundSwatch(s.ringBackground == "g$i", Brush.verticalGradient(colors), t("Geçiş {0}", i + 1)) {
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
        RingScreen(org.ats.clock.core.RingInfo(1, "Önizleme"), s, image, controller::now, {}, {})
    }
}

@Composable
internal fun AboutPage() = Inset {
    val c = LocalSaat.current
    val shape = RoundedCornerShape(Radius.card)
    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp).clip(shape).background(c.surface).border(1.dp, c.outline, shape)
            .padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(72.dp).clip(RoundedCornerShape(Radius.large)).background(c.accent), contentAlignment = Alignment.Center) {
            Icon(Glyph.Alarm, c.onAccent, size = 40.dp)
        }
        Txt("Saat", Type.title.copy(fontSize = 34.sp), c.text, Modifier.padding(top = 14.dp), translate = false)
        Txt(t("Sürüm {0}", APP_VERSION), Type.small, c.muted, Modifier.padding(top = 2.dp))
    }
    Spacer(Modifier.height(8.dp))
    listOf(
        Glyph.Code to ("Açık kaynak" to "GPL-3.0 lisanslı. Kodu herkes inceleyebilir, değiştirebilir, paylaşabilir."),
        Glyph.Offline to ("Tamamen çevrim dışı" to "İnternet izni yok. Hiçbir veri cihazdan çıkmaz."),
        Glyph.Shield to ("Reklamsız, takipsiz" to "Analitik, reklam ya da hesap yok."),
    ).forEach { (g, t) ->
        Row(Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(Radius.small + 1.dp)).background(c.container), contentAlignment = Alignment.Center) {
                Icon(g, c.onContainer, size = 21.dp)
            }
            Column(Modifier.padding(start = 14.dp)) {
                Txt(t.first, Type.body, c.text)
                Txt(t.second, Type.small, c.muted)
            }
        }
    }

    Label("İletişim")
    val platform = LocalPlatform.current
    val box = RoundedCornerShape(Radius.large)
    Column(Modifier.fillMaxWidth().clip(box).background(c.surface).border(1.dp, c.outline, box).padding(4.dp)) {
        listOf(
            Triple(Glyph.Mail, "E-posta", "ardatugrasesli@proton.me") to "mailto:ardatugrasesli@proton.me",
            Triple(Glyph.Code, "Kaynak kodu", "github.com/ardatugrasesliorgtr/atsclock") to "https://github.com/ardatugrasesliorgtr/atsclock",
            Triple(Glyph.Globe, "Web sitesi", "ardatugrasesli.org.tr/apps/clock") to "https://ardatugrasesli.org.tr/apps/clock",
        ).forEach { (row, url) ->
            val (g, title, shown) = row
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.medium + 2.dp))
                    .clickable(role = Role.Button) { platform.openUrl(url) }
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(38.dp).clip(RoundedCornerShape(Radius.small + 1.dp)).background(c.container), contentAlignment = Alignment.Center) {
                    Icon(g, c.onContainer, size = 21.dp)
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Txt(title, Type.body, c.text)
                    Txt(shown, Type.small, c.muted, translate = false)
                }
                Icon(Glyph.Link, c.muted, size = 18.dp)
            }
        }
    }

    Txt(
        "Biz sizi Allah rızası için doyuruyoruz; sizden ne bir karşılık ne de bir teşekkür bekliyoruz.",
        Type.body.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, lineHeight = 24.sp),
        c.text, Modifier.fillMaxWidth().padding(top = 28.dp, start = 12.dp, end = 12.dp), center = true,
    )
    Txt("Kur'an 76:9", Type.small, c.muted, Modifier.fillMaxWidth().padding(top = 6.dp), center = true)
    Txt(
        t("❤️ ile {0} tarafından yapıldı", "Arda Tuğra SESLİ"),
        Type.body, c.muted, Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp), center = true, translate = false,
    )
}

@Composable
private fun BackgroundSwatch(selected: Boolean, brush: Brush, description: String, onClick: () -> Unit) {
    val c = LocalSaat.current
    Box(
        Modifier.size(width = 36.dp, height = 56.dp).clip(RoundedCornerShape(10.dp)).background(brush)
            .border(if (selected) 2.dp else 1.dp, if (selected) c.accent else c.outline, RoundedCornerShape(10.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = t(description) },
    )
}

@Composable
private fun <T> Options(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) =
    ChoiceGroup(options, selected, onSelect)

const val APP_VERSION = "1.0.0"

/** "Geliştiriciyi destekle" satırı. Play reddederse yalnızca bunu false yapmak yeter. */
const val SHOW_SUPPORT = true

/** Geliştiriciye destek sayfası (tarayıcıda açılır). */
const val SUPPORT_URL = "https://buymeacoffee.com/ardatugrasesli"
