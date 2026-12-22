package org.ats.clock.ui

import org.ats.clock.core.t

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.ats.clock.core.Format
import org.ats.clock.core.SaatController
import kotlinx.coroutines.delay
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.offsetAt
import kotlinx.datetime.toLocalDateTime
import kotlin.math.abs

/** "Europe/Istanbul" -> "Istanbul", "America/Argentina/Buenos_Aires" -> "Buenos Aires" */
private fun cityName(zoneId: String) = zoneId.substringAfterLast('/').replace('_', ' ')
private fun region(zoneId: String) = zoneId.substringBefore('/')

/** Telefonda kayıtlı saat dilimi listesi: internet gerekmez. */
private val allZones: List<String> by lazy {
    TimeZone.availableZoneIds
        .filter { '/' in it && !it.startsWith("Etc/") && !it.startsWith("SystemV/") && region(it)[0].isUpperCase() }
        .sortedBy { cityName(it) }
}

@Composable
fun WorldClockScreen(controller: SaatController) {
    val c = LocalSaat.current
    val settings by controller.settings.collectAsState()
    var now by remember { mutableLongStateOf(controller.now()) }
    LaunchedEffect(Unit) { while (true) { now = controller.now(); delay(1_000) } }

    val instant = Instant.fromEpochMilliseconds(now)
    val localZone = TimeZone.currentSystemDefault()
    val localOffset = localZone.offsetAt(instant).totalSeconds
    val local = instant.toLocalDateTime(localZone)

    // Sürükleme durumu: basılı tutup bırakınca menü, basılı tutup sürükleyince sıralama.
    var dragging by remember { mutableStateOf<String?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    var travelled by remember { mutableFloatStateOf(0f) }
    var menuFor by remember { mutableStateOf<String?>(null) }
    var rowPx by remember { mutableFloatStateOf(1f) }
    val gapPx = with(LocalDensity.current) { 10.dp.toPx() }
    val moveThreshold = with(LocalDensity.current) { 12.dp.toPx() }

    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            TimeText(local.hour, local.minute, Type.hugeTime, c.text, Modifier.padding(top = 16.dp))
            Txt(t("Yerel saat • {0}", cityName(localZone.id)), Type.body, c.muted, Modifier.padding(bottom = 8.dp))
        }
        if (settings.cities.isEmpty()) {
            item { Txt("Şehir eklemek için + düğmesine dokun.", Type.body, c.muted, Modifier.padding(top = 24.dp)) }
        }
        items(settings.cities, key = { it }) { id ->
            val zone = runCatching { TimeZone.of(id) }.getOrNull() ?: return@items
            val t = instant.toLocalDateTime(zone)
            val diffMin = (zone.offsetAt(instant).totalSeconds - localOffset) / 60
            val dayShift = t.date.toEpochDays() - local.date.toEpochDays()
            val diffText = when {
                diffMin == 0 -> "Aynı saat"
                else -> {
                    val h = abs(diffMin) / 60
                    val m = abs(diffMin) % 60
                    val amount = if (m == 0) t("{0} sa", h) else t("{0} sa {1} dk", h, m)
                    if (diffMin > 0) t("{0} ileri", amount) else t("{0} geri", amount)
                }
            } + when {
                dayShift > 0 -> " • " + t("Yarın")
                dayShift < 0 -> " • " + t("Dün")
                else -> ""
            }
            val isDragged = dragging == id
            val elevation by animateDpAsState(if (isDragged) 12.dp else 0.dp)
            val shape = cardShape()
            Box(
                (if (isDragged) Modifier else Modifier.animateItem())
                    .zIndex(if (isDragged) 1f else 0f)
                    .graphicsLayer { translationY = if (isDragged) offset else 0f }
            ) {
                SwipeToDelete(onDelete = { controller.removeCity(id) }) {
                    Row(
                        Modifier.fillMaxWidth()
                            .onSizeChanged { rowPx = it.height + gapPx }
                            .shadow(elevation, shape)
                            .clip(shape)
                            .background(if (isDragged) c.surfaceHigh else c.surface)
                            .border(1.dp, c.outline, shape)
                            .pointerInput(id) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = { dragging = id; offset = 0f; travelled = 0f },
                                    onDragEnd = {
                                        // Hiç kımıldamadıysa bu bir "basılı tut": seçenekleri göster.
                                        if (travelled < moveThreshold) menuFor = id
                                        dragging = null; offset = 0f
                                    },
                                    onDragCancel = { dragging = null; offset = 0f },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        offset += amount.y
                                        travelled += abs(amount.y) + abs(amount.x)
                                        val cities = controller.settings.value.cities
                                        val i = cities.indexOf(id)
                                        if (offset > rowPx / 2 && i < cities.lastIndex) {
                                            controller.moveCity(id, 1); offset -= rowPx
                                        } else if (offset < -rowPx / 2 && i > 0) {
                                            controller.moveCity(id, -1); offset += rowPx
                                        }
                                    },
                                )
                            }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Txt(cityName(id), Type.body.copy(fontSize = 20.sp), c.text)
                            Txt(diffText, Type.small, c.muted)
                        }
                        TimeText(t.hour, t.minute, Type.bigTime.copy(fontSize = 44.sp), c.text)
                    }
                }
                DropdownMenu(
                    expanded = menuFor == id,
                    onDismissRequest = { menuFor = null },
                    containerColor = c.surfaceHigh,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    DropdownMenuItem(
                        text = { Txt("Sil", Type.body, c.accent) },
                        leadingIcon = { Icon(Glyph.Trash, c.accent, size = 20.dp) },
                        onClick = { menuFor = null; controller.removeCity(id) },
                    )
                }
            }
        }
        if (settings.cities.size > 1) {
            item {
                Txt(
                    "Sıralamak için basılı tutup sürükle, silmek için basılı tut ya da kaydır",
                    Type.small.copy(fontSize = 13.sp), c.disabled, Modifier.fillMaxWidth().padding(top = 6.dp), center = true,
                )
            }
        }
    }
}

@Composable
fun CityPicker(onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val c = LocalSaat.current
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) allZones else allZones.filter { q in it.lowercase().replace('_', ' ') }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) { Proportional {
        Column(
            Modifier.fillMaxSize().background(c.background)
                .windowInsetsPadding(WindowInsets.safeDrawing).padding(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Txt("Şehir ekle", Type.title.copy(fontSize = 28.sp), c.text, Modifier.weight(1f))
                RoundIconButton(Glyph.Close, "Kapat", onClick = onDismiss)
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Txt("Ara: Istanbul, Tokyo, Berlin…", Type.body, c.muted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = c.text, unfocusedTextColor = c.text,
                    focusedBorderColor = c.accent, unfocusedBorderColor = c.outline, cursorColor = c.accent,
                ),
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(Modifier.fillMaxSize()) {
                items(results, key = { it }) { id ->
                    Box(Modifier.fillMaxWidth().clickable { onPick(id) }.padding(vertical = 14.dp)) {
                        Column {
                            Txt(cityName(id), Type.body, c.text)
                            Txt(id.substringBeforeLast('/').replace('_', ' '), Type.small, c.muted)
                        }
                    }
                }
            }
        }
    } }
}
