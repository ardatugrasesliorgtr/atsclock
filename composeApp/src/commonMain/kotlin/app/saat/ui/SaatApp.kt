package app.saat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.saat.core.Alarm
import app.saat.core.SaatController

private val navItems = listOf(
    NavItem(Glyph.Stopwatch, "Kronometre"),
    NavItem(Glyph.Alarm, "Alarm"),
    NavItem(Glyph.Hourglass, "Zamanlayıcı"),
)

@Composable
fun SaatApp(controller: SaatController) {
    val settings by controller.settings.collectAsState()
    SaatTheme(settings) {
        val c = LocalSaat.current
        var tab by rememberSaveable { mutableIntStateOf(1) }
        var editing by mutableStateOfAlarm()
        var showSettings by rememberSaveable { mutableStateOf(false) }

        Column(
            Modifier.fillMaxSize().background(c.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Txt(navItems[tab].label, Type.title, c.text, Modifier.weight(1f))
                RoundIconButton(Glyph.Settings, "Ayarlar") { showSettings = true }
                if (tab == 1) {
                    Spacer(Modifier.width(12.dp))
                    RoundIconButton(Glyph.Plus, "Alarm ekle") { editing = Alarm(hour = 7, minute = 0) }
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (tab) {
                    0 -> StopwatchScreen(controller)
                    1 -> AlarmScreen(controller, onEdit = { editing = it })
                    else -> TimerScreen(controller)
                }
            }
            BottomNav(navItems, tab, { tab = it }, Modifier.padding(vertical = 16.dp))
        }

        editing?.let { alarm ->
            AlarmEditor(
                initial = alarm,
                onDismiss = { editing = null },
                onSave = { controller.save(it); editing = null },
                onDelete = { controller.delete(alarm.id); editing = null },
            )
        }
        if (showSettings) SettingsDialog(controller) { showSettings = false }
    }
}

@Composable
private fun mutableStateOfAlarm() = rememberSaveable(stateSaver = AlarmSaver) { mutableStateOf<Alarm?>(null) }
