package app.saat.ui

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
import androidx.compose.ui.graphics.Color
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
import app.saat.core.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun SettingsDialog(controller: SaatController, onDismiss: () -> Unit) {
    val s by controller.settings.collectAsState()
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        // Dialog kendi penceresinde açılır; temayı yeniden sağlıyoruz.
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

                Section("Erteleme süresi")
                Options(listOf(5, 10, 15, 20).map { it to "$it dk" }, s.snoozeMinutes) { m ->
                    controller.updateSettings { it.copy(snoozeMinutes = m) }
                }

                Section("Kapatılmazsa sustur")
                Options(listOf(5, 10, 20, 30).map { it to "$it dk" }, s.ringMinutes) { m ->
                    controller.updateSettings { it.copy(ringMinutes = m) }
                }

                Spacer(Modifier.height(40.dp))
                Txt("Saat 0.1.0 • Açık kaynak (GPL-3.0) • İnternet izni yok", Type.small, c.muted)
            }
        }
    }
}

@Composable
private fun Section(title: String) {
    Txt(title, Type.small.copy(fontSize = 15.sp), LocalSaat.current.muted, Modifier.padding(top = 28.dp, bottom = 12.dp))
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
fun RingScreen(info: RingInfo, settings: AppSettings, now: () -> Long, onSnooze: () -> Unit, onDismiss: () -> Unit) {
    SaatTheme(settings) {
        val c = LocalSaat.current
        var t by remember { mutableLongStateOf(now()) }
        LaunchedEffect(Unit) { while (true) { t = now(); delay(1_000) } }
        val local = Instant.fromEpochMilliseconds(t).toLocalDateTime(TimeZone.currentSystemDefault())

        Column(
            Modifier.fillMaxSize().background(c.background).windowInsetsPadding(WindowInsets.safeDrawing).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(Glyph.Alarm, c.accent, size = 48.dp)
            Spacer(Modifier.height(24.dp))
            Txt(Format.time(local.hour, local.minute), Type.hugeTime.copy(fontSize = 96.sp), c.text)
            Txt(info.label, Type.body.copy(fontSize = 22.sp), c.muted)
            Spacer(Modifier.height(64.dp))
            if (info.key != SaatController.TIMER_KEY) {
                PillButton("${settings.snoozeMinutes} dk ertele", filled = false, onClick = onSnooze, modifier = Modifier.width(240.dp))
                Spacer(Modifier.height(16.dp))
            }
            PillButton("Kapat", filled = true, onClick = onDismiss, modifier = Modifier.width(240.dp))
        }
    }
}
