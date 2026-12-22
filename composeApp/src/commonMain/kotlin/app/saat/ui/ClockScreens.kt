package app.saat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.saat.core.Format
import app.saat.core.SaatController
import kotlinx.coroutines.delay

@Composable
fun StopwatchScreen(controller: SaatController) {
    val c = LocalSaat.current
    val sw by controller.stopwatch.collectAsState()
    var now by remember { mutableLongStateOf(controller.now()) }
    LaunchedEffect(sw.isRunning) {
        now = controller.now()
        while (sw.isRunning) withFrameMillis { now = controller.now() }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(48.dp))
        Txt(Format.stopwatch(sw.elapsed(now)), Type.hugeTime, c.text)
        Spacer(Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            PillButton(
                if (sw.isRunning) "Tur" else "Sıfırla", filled = false,
                onClick = controller::lapOrReset, modifier = Modifier.width(140.dp),
            )
            PillButton(
                if (sw.isRunning) "Durdur" else if (sw.accumulated > 0) "Sürdür" else "Başlat", filled = true,
                onClick = controller::toggleStopwatch, modifier = Modifier.width(140.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
        LazyColumn(Modifier.fillMaxWidth()) {
            itemsIndexed(sw.laps) { i, lapTotal ->
                val prev = sw.laps.getOrNull(i + 1) ?: 0L
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                    Txt("Tur ${sw.laps.size - i}", Type.body, c.muted, Modifier.weight(1f))
                    Txt("+" + Format.stopwatch(lapTotal - prev), Type.body, c.muted, Modifier.padding(end = 20.dp))
                    Txt(Format.stopwatch(lapTotal), Type.body, c.text)
                }
                Divider()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimerScreen(controller: SaatController) {
    val c = LocalSaat.current
    val t by controller.timer.collectAsState()
    var now by remember { mutableLongStateOf(controller.now()) }
    LaunchedEffect(t.isRunning) {
        while (t.isRunning) { now = controller.now(); delay(200) }
    }
    val remaining = t.endAt?.let { it - now } ?: t.pausedRemaining ?: t.durationMs

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(48.dp))
        Txt(Format.countdown(remaining), Type.hugeTime, if (t.isPaused) c.muted else c.text)
        Spacer(Modifier.height(24.dp))

        if (t.isIdle) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Chip("−1 dk") { controller.setTimerDuration(t.durationMs - 60_000) }
                Chip("+1 dk") { controller.setTimerDuration(t.durationMs + 60_000) }
                Chip("+10 sn") { controller.setTimerDuration(t.durationMs + 10_000) }
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(1, 3, 5, 10, 15, 25, 30, 60).forEach { m ->
                    Chip("$m dk", selected = t.durationMs == m * 60_000L) { controller.setTimerDuration(m * 60_000L) }
                }
            }
            Spacer(Modifier.height(32.dp))
            PillButton("Başlat", filled = true, onClick = controller::startTimer, modifier = Modifier.width(200.dp))
        } else {
            Spacer(Modifier.height(32.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PillButton("İptal", filled = false, onClick = controller::resetTimer, modifier = Modifier.width(140.dp))
                PillButton(
                    if (t.isRunning) "Duraklat" else "Sürdür", filled = true,
                    onClick = { if (t.isRunning) controller.pauseTimer() else controller.startTimer() },
                    modifier = Modifier.width(140.dp),
                )
            }
        }
    }
}

@Composable
private fun Chip(text: String, selected: Boolean = false, onClick: () -> Unit) {
    val c = LocalSaat.current
    Box(
        Modifier.clip(CircleShape).background(if (selected) c.surfaceHigh else c.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
    ) { Txt(text, Type.body, if (selected) c.accent else c.text) }
}
