package app.saat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.saat.core.Alarm
import app.saat.core.Format
import app.saat.core.SaatController
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json

internal val AlarmSaver = Saver<Alarm?, String>(
    save = { it?.let { a -> Json.encodeToString(Alarm.serializer(), a) } },
    restore = { runCatching { Json.decodeFromString(Alarm.serializer(), it) }.getOrNull() },
)

@Composable
fun AlarmScreen(controller: SaatController, onEdit: (Alarm) -> Unit) {
    val c = LocalSaat.current
    val alarms by controller.alarms.collectAsState()

    // "Sonraki alarm" satırı dakikada bir tazelensin.
    var now by remember { mutableLongStateOf(controller.now()) }
    LaunchedEffect(Unit) { while (true) { delay(15_000); now = controller.now() } }

    if (alarms.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Txt("Alarm yok. + ile ekle.", Type.body, c.muted)
        }
        return
    }

    val next = alarms.filter { it.enabled }.minOfOrNull { controller.nextTrigger(it) }
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Txt(
                if (next != null) "Sonraki alarm ${Format.remaining(next - now)}" else "Tüm alarmlar kapalı",
                Type.small, c.muted, Modifier.padding(bottom = 8.dp),
            )
        }
        items(alarms, key = { it.id }) { alarm ->
            AlarmRow(alarm, onClick = { onEdit(alarm) }, onToggle = { controller.setEnabled(alarm.id, it) })
            Divider()
        }
    }
}

@Composable
private fun AlarmRow(alarm: Alarm, onClick: () -> Unit, onToggle: (Boolean) -> Unit) {
    val c = LocalSaat.current
    val subtitle = listOf(alarm.label, Format.days(alarm.days)).filter { it.isNotBlank() }.joinToString(" • ")
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Txt(Format.time(alarm.hour, alarm.minute), Type.bigTime, if (alarm.enabled) c.text else c.disabled)
            Txt(subtitle, Type.body, c.muted)
        }
        SaatSwitch(alarm.enabled, onToggle)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmEditor(initial: Alarm, onDismiss: () -> Unit, onSave: (Alarm) -> Unit, onDelete: () -> Unit) {
    val c = LocalSaat.current
    val time = rememberTimePickerState(initial.hour, initial.minute, is24Hour = true)
    var days by rememberSaveable { mutableStateOf(initial.days.toList()) }
    var label by rememberSaveable { mutableStateOf(initial.label) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxSize().background(c.background)
                .windowInsetsPadding(WindowInsets.safeDrawing).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RoundIconButton(Glyph.Close, "Vazgeç", onDismiss)
                Txt(
                    if (initial.id == 0) "Yeni alarm" else "Alarmı düzenle",
                    Type.title.copy(fontSize = 26.sp), c.text,
                    Modifier.weight(1f).padding(horizontal = 16.dp),
                )
                RoundIconButton(Glyph.Check, "Kaydet") {
                    onSave(initial.copy(hour = time.hour, minute = time.minute, days = days.toSet(), label = label.trim(), enabled = true))
                }
            }
            Spacer(Modifier.height(24.dp))
            TimePicker(
                state = time,
                colors = TimePickerDefaults.colors(
                    clockDialColor = c.surface,
                    clockDialSelectedContentColor = c.onAccent,
                    clockDialUnselectedContentColor = c.text,
                    selectorColor = c.accent,
                    timeSelectorSelectedContainerColor = c.accent,
                    timeSelectorUnselectedContainerColor = c.surface,
                    timeSelectorSelectedContentColor = c.onAccent,
                    timeSelectorUnselectedContentColor = c.text,
                ),
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Format.dayLetters.forEachIndexed { i, letter ->
                    val day = i + 1
                    val on = day in days
                    Box(
                        Modifier.size(42.dp).clip(CircleShape)
                            .background(if (on) c.accent else c.surface)
                            .clickable(role = Role.Checkbox) { days = if (on) days - day else days + day }
                            .semantics { contentDescription = "Gün $day" },
                        contentAlignment = Alignment.Center,
                    ) { Txt(letter, TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium), if (on) c.onAccent else c.text) }
                }
            }
            Txt(Format.days(days.toSet()), Type.small, c.muted, Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = label,
                onValueChange = { label = it.take(40) },
                label = { Txt("Etiket", Type.small, c.muted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = c.text, unfocusedTextColor = c.text,
                    focusedBorderColor = c.accent, unfocusedBorderColor = c.outline, cursorColor = c.accent,
                ),
            )
            Spacer(Modifier.weight(1f))
            if (initial.id != 0) {
                PillButton("Alarmı sil", filled = false, onClick = onDelete, modifier = Modifier.width(200.dp))
            }
        }
    }
}
