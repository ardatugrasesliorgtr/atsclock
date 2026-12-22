package app.saat.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.saat.core.AppSettings
import app.saat.core.Format
import app.saat.core.RingInfo
import app.saat.core.SaatController
import app.saat.core.Tab
import app.saat.core.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** Çalma ekranı için hazır renk geçişleri ("g0".."g5"). */
private val RingGradients = listOf(
    listOf(Color(0xFF2A1410), Color(0xFF0A0A0C)), // akşam közü
    listOf(Color(0xFF0F2233), Color(0xFF07090D)), // gece mavisi
    listOf(Color(0xFF3A2A12), Color(0xFF120D08)), // gün doğumu
    listOf(Color(0xFF14261B), Color(0xFF070B08)), // orman
    listOf(Color(0xFF241A33), Color(0xFF0B0910)), // lavanta
    listOf(Color(0xFF4A2518), Color(0xFF1B1730), Color(0xFF07070B)), // şafak
)

@Composable
fun SettingsDialog(controller: SaatController, onDismiss: () -> Unit) {
    val s by controller.settings.collectAsState()
    val platform = LocalPlatform.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        SaatTheme(s) {
            val c = LocalSaat.current
            Column(
                Modifier.fillMaxSize().background(c.background)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState()).padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Txt("Ayarlar", Type.title, c.text, Modifier.weight(1f))
                    RoundIconButton(Glyph.Close, "Kapat", onDismiss)
                }

                // ---------------- Görünüm ----------------
                Header("Görünüm")
                Section("Tema")
                Options(
                    listOf(ThemeMode.SYSTEM to "Sistem", ThemeMode.DARK to "Koyu", ThemeMode.AMOLED to "Siyah", ThemeMode.LIGHT to "Açık"),
                    s.theme,
                ) { m -> controller.updateSettings { it.copy(theme = m) } }

                Section("Vurgu rengi")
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

                // ---------------- Alt menü ----------------
                Header("Alt menü")
                Txt("Sekmeleri aç/kapat, oklarla sırala.", Type.small, c.muted, Modifier.padding(bottom = 8.dp))
                val ordered = s.tabs + Tab.entries.filter { it !in s.tabs }
                ordered.forEach { tab ->
                    val visible = tab in s.tabs
                    val i = s.tabs.indexOf(tab)
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(tab.glyph(), if (visible) c.accent else c.disabled, size = 24.dp)
                        Txt(tab.title, Type.body, if (visible) c.text else c.muted, Modifier.weight(1f).padding(start = 14.dp))
                        if (visible) {
                            SmallIcon(Glyph.Up, "Yukarı", enabled = i > 0) { controller.moveTab(tab, -1) }
                            SmallIcon(Glyph.Down, "Aşağı", enabled = i < s.tabs.lastIndex) { controller.moveTab(tab, 1) }
                            Spacer(Modifier.width(8.dp))
                        }
                        SaatSwitch(visible, { controller.setTabVisible(tab, it) })
                    }
                }
                SwitchRow("Simge adlarını göster", s.showTabLabels, { v -> controller.updateSettings { it.copy(showTabLabels = v) } })
                Section("Açılış sekmesi")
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

                // ---------------- Alarm ----------------
                Header("Alarm")
                if (platform.canPickRingtone) {
                    Row(
                        Modifier.fillMaxWidth().clickable { platform.pickRingtone() }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Txt("Alarm sesi", Type.body, c.text)
                            Txt(s.ringtoneName ?: "Varsayılan", Type.small, c.muted)
                        }
                        Txt("Değiştir", Type.body, c.accent)
                    }
                }
                SwitchRow("Titreşim", s.vibrate, { v -> controller.updateSettings { it.copy(vibrate = v) } })
                SwitchRow(
                    "Sesi yavaşça yükselt", s.gradualVolume, { v -> controller.updateSettings { it.copy(gradualVolume = v) } },
                    description = "30 saniyede kısıktan tam sese çıkar",
                )
                Section("Erteleme süresi")
                Options(listOf(5, 10, 15, 20).map { it to "$it dk" }, s.snoozeMinutes) { m ->
                    controller.updateSettings { it.copy(snoozeMinutes = m) }
                }
                Section("Kapatılmazsa sustur")
                Options(listOf(5, 10, 20, 30).map { it to "$it dk" }, s.ringMinutes) { m ->
                    controller.updateSettings { it.copy(ringMinutes = m) }
                }

                Section("Çalma ekranı arka planı")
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
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillButton(
                        if (s.ringBackground == "image") "Resmi değiştir" else "Galeriden resim seç", filled = false,
                        onClick = { platform.pickImage { bytes -> if (bytes != null) controller.setRingImage(bytes) } },
                    )
                }

                // ---------------- İzinler ----------------
                val perms = rememberPermissions()
                if (perms.isNotEmpty()) {
                    Header("İzinler")
                    PermissionList(perms)
                }

                Header("Hakkında")
                Txt(
                    "Tanıtımı yeniden göster", Type.body, c.accent,
                    Modifier.clickable { controller.updateSettings { it.copy(onboardingDone = false) }; onDismiss() }
                        .padding(vertical = 10.dp),
                )
                Txt("Saat 0.2.0 • Açık kaynak (GPL-3.0) • İnternet izni yok", Type.small, c.muted)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun Header(title: String) {
    Txt(title, Type.title.copy(fontSize = 24.sp), LocalSaat.current.text, Modifier.padding(top = 36.dp, bottom = 4.dp))
}

@Composable
private fun Section(title: String) {
    Txt(title, Type.small.copy(fontSize = 15.sp), LocalSaat.current.muted, Modifier.padding(top = 20.dp, bottom = 10.dp))
}

@Composable
private fun SmallIcon(glyph: Glyph, description: String, enabled: Boolean, onClick: () -> Unit) {
    val c = LocalSaat.current
    Box(
        Modifier.size(40.dp).clip(CircleShape).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { Icon(glyph, if (enabled) c.text else c.outline, size = 20.dp) }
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
private fun <T> Options(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    val c = LocalSaat.current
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
            ) { Txt(text, Type.body, if (sel) c.accent else c.text) }
        }
    }
}

/** Alarm çalarken gösterilen ekran (Android kilit ekranı ve Linux açılır penceresi). */
@Composable
fun RingScreen(
    info: RingInfo,
    settings: AppSettings,
    image: ImageBitmap?,
    now: () -> Long,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit,
) {
    SaatTheme(settings) {
        val c = LocalSaat.current
        var t by remember { mutableLongStateOf(now()) }
        LaunchedEffect(Unit) { while (true) { t = now(); delay(1_000) } }
        val local = Instant.fromEpochMilliseconds(t).toLocalDateTime(TimeZone.currentSystemDefault())
        val bg = settings.ringBackground
        // Resim ya da geçiş varsa metin her zaman açık renk olsun.
        val onBg = if (bg == "none") c.text else Color(0xFFF3EDE4)
        val onBgMuted = if (bg == "none") c.muted else Color(0xCCF3EDE4)

        Box(Modifier.fillMaxSize().background(c.background)) {
            when {
                bg == "image" && image != null -> {
                    Image(image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    Box(Modifier.fillMaxSize().background(Color(0x73000000))) // okunabilirlik için karartma
                }
                bg.startsWith("g") -> {
                    val colors = RingGradients.getOrNull(bg.drop(1).toIntOrNull() ?: -1)
                    if (colors != null) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colors)))
                }
            }
            Column(
                Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Glyph.Alarm, c.accent, size = 48.dp)
                Spacer(Modifier.height(24.dp))
                Txt(Format.time(local.hour, local.minute), Type.hugeTime.copy(fontSize = 96.sp), onBg)
                Txt(info.label, Type.body.copy(fontSize = 22.sp), onBgMuted)
                Spacer(Modifier.height(64.dp))
                if (info.key != SaatController.TIMER_KEY) {
                    PillButton("${settings.snoozeMinutes} dk ertele", filled = false, onClick = onSnooze, modifier = Modifier.width(240.dp))
                    Spacer(Modifier.height(16.dp))
                }
                PillButton("Kapat", filled = true, onClick = onDismiss, modifier = Modifier.width(240.dp))
            }
        }
    }
}

/** Ayarlardaki arka plan resmini yükler; resim değişince yeniden okur. */
@Composable
fun rememberRingImage(controller: SaatController): ImageBitmap? {
    val version by controller.ringImageVersion.collectAsState()
    val settings by controller.settings.collectAsState()
    return remember(version, settings.ringBackground) {
        if (settings.ringBackground == "image") controller.ringImage()?.let(::decodeImage) else null
    }
}
