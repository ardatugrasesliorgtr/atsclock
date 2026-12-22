package org.ats.clock.ui

import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.AnimatedVisibility
import org.ats.clock.core.t

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyListState
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import org.ats.clock.core.Alarm
import org.ats.clock.core.Format
import org.ats.clock.core.SaatController
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json

internal val AlarmSaver = Saver<Alarm?, String>(
    save = { it?.let { a -> Json.encodeToString(Alarm.serializer(), a) } },
    restore = { runCatching { Json.decodeFromString(Alarm.serializer(), it) }.getOrNull() },
)

@Composable
fun AlarmScreen(controller: SaatController, listState: LazyListState, onEdit: (Alarm) -> Unit) {
    val c = LocalSaat.current
    val alarms by controller.alarms.collectAsState()

    // Başlıktaki geri sayım dakikada bir tazelensin.
    var now by remember { mutableLongStateOf(controller.now()) }
    LaunchedEffect(Unit) { while (true) { delay(15_000); now = controller.now() } }

    if (alarms.isEmpty()) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Glyph.Alarm, c.disabled, size = 56.dp)
            Spacer(Modifier.height(16.dp))
            Txt("Henüz alarm yok", Type.body.copy(fontSize = 20.sp), c.text)
            Txt("Eklemek için + düğmesine dokun", Type.body, c.muted)
        }
        return
    }

    // "… için yeniden aç" düğmesi geçicidir: yalnızca alarm kapatıldığı anda görünür,
    // uygulamadan çıkılıp dönülünce (refreshTick artar) kaybolur.
    var reopenOffer by remember { mutableStateOf<Int?>(null) }
    val tick by LocalPlatform.current.refreshTick.collectAsState()
    LaunchedEffect(tick) { reopenOffer = null }

    val next = alarms.filter { it.active }.minByOrNull { controller.nextTrigger(it) }
    val nextAt = next?.let { controller.nextTrigger(it) }
    LazyColumn(Modifier.fillMaxSize(), state = listState, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(key = "hero") { AlarmHero(nextAt, now) }
        items(alarms, key = { it.id }) { alarm ->
            Box(Modifier.animateItem()) {
                SwipeToDelete(onDelete = { controller.delete(alarm.id) }) {
                    AlarmCard(
                        alarm,
                        onClick = { onEdit(alarm) },
                        onDelete = { controller.delete(alarm.id) },
                        onToggle = { on ->
                            controller.setEnabled(alarm.id, on)
                            reopenOffer = if (on) null else alarm.id
                        },
                        reopenDay = if (reopenOffer == alarm.id && !alarm.active) reopenLabel(controller, alarm) else null,
                        onReopen = { controller.scheduleReopen(alarm.id); reopenOffer = null },
                        reopenNote = alarm.reopenOn?.let { reopenNote(controller, alarm) },
                    )
                }
            }
        }
        item(key = "hint") {
            Txt(
                "Seçenekler için basılı tut, silmek için kaydır",
                Type.small, c.disabled, Modifier.fillMaxWidth().padding(vertical = 12.dp), center = true,
            )
        }
    }
}

/** Örnekteki gibi ekranın üst kısmını kaplayan büyük "… içinde alarm" başlığı. */
@Composable
private fun AlarmHero(nextAt: Long?, now: Long) {
    val c = LocalSaat.current
    Column(
        Modifier.fillMaxWidth().padding(top = 36.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (nextAt == null) {
            Txt("Tüm alarmlar kapalı", Type.title.copy(fontSize = 30.sp), c.text, center = true)
        } else {
            Txt(
                Format.durationLong(nextAt - now)?.let { t("{0} içinde alarm", it) } ?: t("1 dakikadan kısa sürede alarm"),
                Type.title.copy(fontSize = 32.sp, lineHeight = 40.sp), c.text,
                Modifier.padding(horizontal = 8.dp), center = true,
            )
            Spacer(Modifier.height(10.dp))
            val local = Instant.fromEpochMilliseconds(nextAt).toLocalDateTime(TimeZone.currentSystemDefault())
            Txt(Format.dateTime(local), Type.body, c.accent, center = true)
        }
    }
}

/** "Yarın için yeniden aç" / "Perşembe için yeniden aç". */
private fun reopenLabel(controller: SaatController, alarm: Alarm): String {
    val d = controller.reopenDate(alarm)
    val tomorrow = controller.today().plus(1, kotlinx.datetime.DateTimeUnit.DAY)
    return if (d == tomorrow) t("Yarın için yeniden aç") else t("{0} için yeniden aç", Format.dayName(d.dayOfWeek.isoDayNumber))
}

/** Kartta: "Yeniden açılacak: Yarın 06.00". */
private fun reopenNote(controller: SaatController, alarm: Alarm): String {
    val d = runCatching { kotlinx.datetime.LocalDate.parse(alarm.reopenOn!!) }.getOrNull() ?: return ""
    val tomorrow = controller.today().plus(1, kotlinx.datetime.DateTimeUnit.DAY)
    val day = if (d == tomorrow) t("Yarın") else Format.dayName(d.dayOfWeek.isoDayNumber)
    return t("Yeniden açılacak: {0}", "$day ${Format.time(alarm.hour, alarm.minute)}")
}

@Composable
private fun AlarmCard(
    alarm: Alarm, onClick: () -> Unit, onDelete: () -> Unit, onToggle: (Boolean) -> Unit,
    reopenDay: String? = null, onReopen: () -> Unit = {}, reopenNote: String? = null,
) {
    val c = LocalSaat.current
    var menu by remember { mutableStateOf(false) }
    val shape = cardShape()
    Box {
        Row(
            Modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.outline, shape)
                .combinedClickable(onClick = onClick, onLongClick = { menu = true }, onLongClickLabel = "Seçenekler")
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                if (alarm.label.isNotBlank()) Txt(alarm.label, Type.small.copy(fontSize = 15.sp), c.muted, translate = false)
                TimeText(
                    alarm.hour, alarm.minute,
                    Type.bigTime.copy(fontSize = 56.sp, fontWeight = FontWeight.Medium),
                    if (alarm.enabled) c.text else c.disabled,
                )
                Txt(Format.days(alarm.days), Type.body, if (alarm.enabled) c.accent else c.disabled)
                if (reopenNote != null) Txt(reopenNote, Type.small, c.accent, Modifier.padding(top = 4.dp), translate = false)
                AnimatedVisibility(reopenDay != null) {
                    PillButton(
                        reopenDay ?: "", filled = false, onClick = onReopen, glyph = Glyph.Refresh,
                        modifier = Modifier.padding(top = 12.dp).height(44.dp),
                    )
                }
            }
            SaatSwitch(alarm.enabled, onToggle)
        }
        DropdownMenu(
            expanded = menu,
            onDismissRequest = { menu = false },
            containerColor = c.surfaceHigh,
            shape = RoundedCornerShape(16.dp),
        ) {
            DropdownMenuItem(
                text = { Txt("Düzenle", Type.body, c.text) },
                leadingIcon = { Icon(Glyph.Edit, c.text, size = 20.dp) },
                onClick = { menu = false; onClick() },
            )
            DropdownMenuItem(
                text = { Txt("Sil", Type.body, c.accent) },
                leadingIcon = { Icon(Glyph.Trash, c.accent, size = 20.dp) },
                onClick = { menu = false; onDelete() },
            )
        }
    }
}

/** Sola ya da sağa kaydırınca silen sarmalayıcı. Alarm ve şehir listelerinde kullanılır. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDelete(onDelete: () -> Unit, content: @Composable () -> Unit) {
    val c = LocalSaat.current
    val state = rememberSwipeToDismissBoxState(confirmValueChange = { value ->
        if (value != SwipeToDismissBoxValue.Settled) onDelete()
        value != SwipeToDismissBoxValue.Settled
    })
    SwipeToDismissBox(
        state = state,
        backgroundContent = {
            val toStart = state.dismissDirection == SwipeToDismissBoxValue.EndToStart
            // Kaydırma yokken arka planı çizme: kart kenarında hale bırakmasın.
            if (state.dismissDirection == SwipeToDismissBoxValue.Settled) return@SwipeToDismissBox
            Row(
                Modifier.fillMaxSize().clip(RoundedCornerShape(Radius.card)).background(c.surfaceHigh).padding(horizontal = 24.dp),
                horizontalArrangement = if (toStart) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Glyph.Trash, c.accent, size = 24.dp)
                Txt("Sil", Type.body, c.accent, Modifier.padding(start = 8.dp))
            }
        },
    ) { content() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmEditor(initial: Alarm, onDismiss: () -> Unit, onSave: (Alarm) -> Unit, onDelete: () -> Unit) {
    val c = LocalSaat.current
    val time = rememberTimePickerState(initial.hour, initial.minute, is24Hour = !org.ats.clock.core.I18n.use12h)
    var days by rememberSaveable { mutableStateOf(initial.days.toList()) }
    var label by rememberSaveable { mutableStateOf(initial.label) }
    var ringtoneUri by rememberSaveable { mutableStateOf(initial.ringtoneUri) }
    var ringtoneName by rememberSaveable { mutableStateOf(initial.ringtoneName) }
    var vibrate by rememberSaveable { mutableStateOf(initial.vibrate) }
    var math by rememberSaveable { mutableStateOf(initial.mathChallenge) }
    val platform = LocalPlatform.current

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) { Proportional {
        Column(
            Modifier.fillMaxSize().background(c.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) { Column(Modifier.widthIn(max = 600.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RoundIconButton(Glyph.Close, "Vazgeç", onClick = onDismiss)
                Txt(
                    if (initial.id == 0) "Yeni alarm" else "Alarmı düzenle",
                    Type.title.copy(fontSize = 26.sp), c.text,
                    Modifier.weight(1f).padding(horizontal = 16.dp),
                )
                RoundIconButton(Glyph.Check, "Kaydet") {
                    onSave(
                        initial.copy(
                            hour = time.hour, minute = time.minute, days = days.toSet(), label = label.trim(), enabled = true,
                            ringtoneUri = ringtoneUri, ringtoneName = ringtoneName, vibrate = vibrate,
                            mathChallenge = math, reopenOn = null,
                        )
                    )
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
                            .semantics { contentDescription = t("Gün {0}", day) },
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
            Spacer(Modifier.height(12.dp))
            if (platform.canPickRingtone) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .clickable {
                            platform.pickRingtone(ringtoneUri) { uri, name -> ringtoneUri = uri; ringtoneName = name }
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Glyph.Bell, c.muted, size = 22.dp)
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Txt("Alarm sesi", Type.body, c.text)
                        Txt(ringtoneName ?: "Varsayılan", Type.small, c.muted)
                    }
                    Icon(Glyph.ChevronRight, c.muted, size = 18.dp)
                }
            }
            SwitchRow("Titreşim", vibrate, { vibrate = it })
            SwitchRow(
                "Kapatmak için işlem sor", math, { math = it },
                description = "Basit bir toplama ya da çıkarma çözülmeden alarm kapanmaz. Ertele her zaman sorusuz çalışır.",
            )
            Spacer(Modifier.height(24.dp))
            if (initial.id != 0) {
                PillButton("Alarmı sil", filled = false, onClick = onDelete, modifier = Modifier.width(200.dp))
            }
        } }
    } }
}
