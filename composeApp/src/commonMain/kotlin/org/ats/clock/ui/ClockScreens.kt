package org.ats.clock.ui

import org.ats.clock.core.FocusPhase
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.BoxWithConstraints
import org.ats.clock.core.t

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.ats.clock.core.Format
import org.ats.clock.core.SaatController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// ------------------------------------------------------------------ Kronometre

@Composable
fun StopwatchScreen(controller: SaatController) {
    val c = LocalSaat.current
    val sw by controller.stopwatch.collectAsState()
    var now by remember { mutableLongStateOf(controller.now()) }
    LaunchedEffect(sw.isRunning) {
        now = controller.now()
        while (sw.isRunning) withFrameMillis { now = controller.now() }
    }
    val elapsed = sw.elapsed(now)

    val dial = @Composable { m: Modifier ->
        Dial(progress = (elapsed % 60_000) / 60_000f, modifier = m) {
            Txt(Format.stopwatch(elapsed), Type.hugeTime.copy(fontSize = 46.sp, fontWeight = FontWeight.Normal), c.text)
            if (sw.laps.isNotEmpty()) {
                val prev = sw.laps.first()
                Txt(t("Tur {0}", sw.laps.size + 1) + "  +" + Format.stopwatch(elapsed - prev), Type.small, c.muted)
            }
        }
    }
    val laps: LazyListScope.() -> Unit = {
        itemsIndexed(sw.laps) { i, lapTotal ->
            val prev = sw.laps.getOrNull(i + 1) ?: 0L
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp)) {
                Txt(t("Tur {0}", sw.laps.size - i), Type.body, c.muted, Modifier.weight(1f))
                Txt("+" + Format.stopwatch(lapTotal - prev), Type.body, c.muted, Modifier.padding(end = 20.dp))
                Txt(Format.stopwatch(lapTotal), Type.body, c.text)
            }
            Divider()
        }
    }
    val buttons = @Composable {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BigRoundButton(
                if (sw.isRunning) "Tur" else "Sıfırla", filled = false,
                enabled = sw.isRunning || elapsed > 0, onClick = controller::lapOrReset,
            )
            BigRoundButton(
                if (sw.isRunning) "Durdur" else if (elapsed > 0) "Sürdür" else "Başlat", filled = true,
                onClick = controller::toggleStopwatch,
            )
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val maxW = maxWidth; val maxH = maxHeight
        if (isLandscape()) {
            // Yatay: solda kadran, sağda turlar ve düğmeler. Düğmeler hiçbir zaman ekran dışına taşmaz.
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    dial(Modifier.size(minOf(maxH * 0.92f, maxW * 0.46f)))
                }
                Column(Modifier.weight(1f).fillMaxHeight().widthIn(max = 520.dp)) {
                    LazyColumn(Modifier.weight(1f).fillMaxWidth()) { laps() }
                    buttons()
                }
            }
        } else {
            val size = minOf(maxWidth * 0.86f, maxHeight * 0.55f)
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                LazyColumn(Modifier.weight(1f).fillMaxWidth().widthIn(max = 640.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    item { dial(Modifier.padding(top = 12.dp, bottom = 16.dp).size(size)) }
                    laps()
                }
                Box(Modifier.widthIn(max = 640.dp)) { buttons() }
            }
        }
    }
}

/** Ekran belirgin biçimde yatay mı (genişlik yüksekliğin 1.15 katından büyük). */
private fun BoxWithConstraintsScope.isLandscape() = maxWidth > maxHeight * 1.15f

/**
 * Çentikli kadran: 60 çentik, beşte bir uzun; ibre [progress] (0–1) kadar döner.
 * İçerik ortada çizilir.
 */
@Composable
private fun Dial(progress: Float, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = LocalSaat.current
    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val unit = r / 100f
            // İç yüzey
            drawCircle(c.surface, r * 0.80f, center)
            drawCircle(c.outline, r * 0.80f, center, style = Stroke(1.2f * unit))
            // Çentikler
            for (i in 0 until 60) {
                val a = (i / 60f) * 2 * PI - PI / 2
                val long = i % 5 == 0
                val r1 = r * (if (long) 0.86f else 0.89f)
                val r2 = r * 0.96f
                drawLine(
                    if (long) c.text.copy(alpha = 0.8f) else c.muted.copy(alpha = 0.6f),
                    Offset(center.x + (cos(a) * r1).toFloat(), center.y + (sin(a) * r1).toFloat()),
                    Offset(center.x + (cos(a) * r2).toFloat(), center.y + (sin(a) * r2).toFloat()),
                    strokeWidth = (if (long) 2.6f else 1.6f) * unit,
                    cap = StrokeCap.Round,
                )
            }
            // İbre: yazının üstünden geçmesin diye yalnızca dış halkada gezer.
            val a = progress * 2 * PI - PI / 2
            fun at(rr: Float) = Offset(center.x + (cos(a) * rr).toFloat(), center.y + (sin(a) * rr).toFloat())
            drawLine(c.accent, at(r * 0.80f), at(r * 0.99f), strokeWidth = 3.2f * unit, cap = StrokeCap.Round)
            drawCircle(c.accent, 3.2f * unit, at(r * 0.80f))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) { content() }
    }
}

// ------------------------------------------------------------------ Zamanlayıcı

@Composable
fun TimerScreen(controller: SaatController) {
    val c = LocalSaat.current
    val t by controller.timer.collectAsState()
    var now by remember { mutableLongStateOf(controller.now()) }
    LaunchedEffect(t.isRunning) {
        while (t.isRunning) { now = controller.now(); delay(100) }
    }
    val remaining = t.endAt?.let { it - now } ?: t.pausedRemaining ?: t.durationMs

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val landscape = isLandscape()
        val maxH = maxHeight
        if (t.isIdle) {
            val totalSec = t.durationMs / 1000
            val h = (totalSec / 3600).toInt()
            val m = ((totalSec / 60) % 60).toInt()
            val s = (totalSec % 60).toInt()
            fun set(hh: Int, mm: Int, ss: Int) = controller.setTimerDuration((hh * 3600L + mm * 60L + ss) * 1000L)

            val picker = @Composable {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf("Saat", "Dakika", "Saniye").forEach { Txt(it, Type.body, c.muted, Modifier.width(96.dp), center = true) }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        Wheel(100, h) { set(it, m, s) }
                        Txt(":", Type.hugeTime.copy(fontSize = 44.sp), c.muted)
                        Wheel(60, m) { set(h, it, s) }
                        Txt(":", Type.hugeTime.copy(fontSize = 44.sp), c.muted)
                        Wheel(60, s) { set(h, m, it) }
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf(5, 10, 15, 30).forEach { min ->
                            val sel = t.durationMs == min * 60_000L
                            val bg = if (sel) c.accent else c.surface
                            val fg = if (sel) c.onAccent else c.text
                            Box(
                                Modifier.clip(RoundedCornerShape(Radius.medium)).background(bg).border(1.dp, if (sel) bg else c.outline, RoundedCornerShape(Radius.medium))
                                    .clickable(role = Role.Button) { controller.setTimerDuration(min * 60_000L) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            ) { Txt(t("{0} dk", min), Type.body, fg) }
                        }
                    }
                }
            }
            val start = @Composable { BigRoundButton("Başlat", filled = true, enabled = t.durationMs > 0, onClick = controller::startTimer) }
            if (landscape) {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1.4f).widthIn(max = 560.dp)) { picker() }
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { start() }
                }
            } else {
                Column(
                    Modifier.fillMaxSize().widthIn(max = 640.dp).align(Alignment.TopCenter).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(16.dp))
                    picker()
                    Spacer(Modifier.height(maxOf(24.dp, maxH - 420.dp)))
                    start()
                    Spacer(Modifier.height(8.dp))
                }
            }
        } else {
            val total = t.durationMs.coerceAtLeast(1)
            val ring = @Composable { m: Modifier ->
                ProgressRing(progress = (remaining.toFloat() / total).coerceIn(0f, 1f), modifier = m) {
                    Txt(Format.countdown(remaining), Type.hugeTime.copy(fontSize = 54.sp), if (t.isPaused) c.muted else c.text)
                    Txt(t("Toplam {0}", Format.countdown(total)), Type.small, c.muted)
                }
            }
            val buttons = @Composable {
                BigRoundButton("İptal", filled = false, onClick = controller::resetTimer)
                BigRoundButton(
                    if (t.isRunning) "Duraklat" else "Sürdür", filled = true,
                    onClick = { if (t.isRunning) controller.pauseTimer() else controller.startTimer() },
                )
            }
            RingLayout(landscape, maxWidth, maxHeight, ring, buttons)
        }
    }
}

/**
 * Halka + iki düğme düzeni (zamanlayıcı ve çalışma sayacı). Dikeyde halka üstte, düğmeler altta;
 * yatayda halka solda, düğmeler sağda. Halka her zaman düğmelere yer bırakacak kadar küçülür.
 */
@Composable
private fun RingLayout(
    landscape: Boolean, maxW: androidx.compose.ui.unit.Dp, maxH: androidx.compose.ui.unit.Dp,
    ring: @Composable (Modifier) -> Unit, buttons: @Composable () -> Unit,
    above: @Composable () -> Unit = {}, below: @Composable () -> Unit = {},
) {
    if (landscape) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                ring(Modifier.size(minOf(maxH * 0.9f, maxW * 0.46f)))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                above()
                below()
                Row(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) { buttons() }
            }
        }
    } else {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            above()
            ring(Modifier.padding(top = 12.dp).size(minOf(maxW * 0.86f, maxH * 0.52f)))
            below()
            Spacer(Modifier.weight(1f))
            Row(
                Modifier.fillMaxWidth().widthIn(max = 640.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) { buttons() }
        }
    }
}

// ------------------------------------------------------------------ Çalışma sayacı

@Composable
fun FocusScreen(controller: SaatController) {
    val c = LocalSaat.current
    val f by controller.focus.collectAsState()
    val settings by controller.settings.collectAsState()
    var now by remember { mutableLongStateOf(controller.now()) }
    LaunchedEffect(f.isRunning) {
        now = controller.now()
        while (f.isRunning) { delay(250); now = controller.now() }
    }
    val remaining = f.endAt?.let { (it - now).coerceAtLeast(0) } ?: controller.focusRemaining(f)
    val total = controller.focusTotal(f).coerceAtLeast(1)
    val work = f.phase == FocusPhase.WORK
    val today = remember(settings.focusTodayMs, settings.focusDay, f) { controller.focusToday() }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val landscape = isLandscape()
        val ring = @Composable { m: Modifier ->
            ProgressRing(progress = (remaining.toFloat() / total).coerceIn(0f, 1f), modifier = m) {
                Txt(if (work) "Çalışma" else "Mola", Type.body, c.muted)
                Txt(Format.countdown(remaining), Type.hugeTime.copy(fontSize = 54.sp), if (f.isPaused) c.muted else c.text)
                Txt(t("Tur {0}", f.round), Type.small, c.muted)
            }
        }
        val above = @Composable {
            Txt(
                Format.durationLong(today)?.let { t("Bugün {0} çalıştın", it) } ?: t("Bugün henüz çalışmadın"),
                Type.body, c.accent, Modifier.padding(top = 4.dp), center = true,
            )
        }
        val below = @Composable {
            if (f.isIdle) {
                Column(Modifier.widthIn(max = 420.dp).padding(horizontal = 8.dp, vertical = 12.dp)) {
                    Txt("Çalışma süresi", Type.small, c.muted, Modifier.padding(bottom = 6.dp))
                    ChoiceGroup(listOf(15, 25, 45, 50).map { it to t("{0} dk", it) }, settings.focusWorkMin) { v ->
                        controller.updateSettings { it.copy(focusWorkMin = v) }
                    }
                    Txt("Mola süresi", Type.small, c.muted, Modifier.padding(top = 12.dp, bottom = 6.dp))
                    ChoiceGroup(listOf(5, 10, 15).map { it to t("{0} dk", it) }, settings.focusBreakMin) { v ->
                        controller.updateSettings { it.copy(focusBreakMin = v) }
                    }
                }
            }
        }
        val buttons = @Composable {
            if (f.isIdle) BigRoundButton(if (work) "Mola" else "Atla", filled = false, onClick = controller::skipFocusPhase)
            else BigRoundButton("Sıfırla", filled = false, onClick = controller::resetFocus)
            BigRoundButton(
                when { f.isRunning -> "Duraklat"; f.isPaused -> "Sürdür"; else -> "Başlat" }, filled = true,
                onClick = { if (f.isRunning) controller.pauseFocus() else controller.startFocus() },
            )
        }
        RingLayout(landscape, maxWidth, maxHeight, ring, buttons, above, below)
    }
}

/**
 * Sonsuz dönen sayı çarkı. Ortadaki değer seçilidir; kaydırma bitince [onChange] çağrılır.
 */
@Composable
private fun Wheel(range: Int, value: Int, onChange: (Int) -> Unit) {
    val c = LocalSaat.current
    val itemHeight = 64.dp
    val itemPx = with(LocalDensity.current) { itemHeight.toPx() }
    val loops = 200
    val base = (loops / 2) * range
    val state = rememberLazyListState(initialFirstVisibleItemIndex = base + value)
    // Kaydırma bitince güncel değerlerle çağrılsın: eski kopyalar diğer çarkları geri almasın
    // (ör. dakika 0'a alındıktan sonra saniye çevrilince dakika eski değerine dönmesin).
    val latestOnChange by rememberUpdatedState(onChange)
    val latestValue by rememberUpdatedState(value)
    val centered by remember {
        derivedStateOf {
            val extra = if (state.firstVisibleItemScrollOffset > itemPx / 2) 1 else 0
            (state.firstVisibleItemIndex + extra) % range
        }
    }
    // Kaydırma durunca değeri bildir.
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress }.distinctUntilChanged().filter { !it }
            .collect { if (centered != latestValue) latestOnChange(centered) }
    }
    // Değer dışarıdan değişirse (hazır süre düğmesi) çarkı oraya döndür.
    LaunchedEffect(value) {
        if (!state.isScrollInProgress && centered != value) {
            val cur = state.firstVisibleItemIndex
            val target = cur - (cur % range) + value
            state.animateScrollToItem(target)
        }
    }
    LazyColumn(
        Modifier.width(96.dp).height(itemHeight * 3),
        state = state,
        flingBehavior = rememberSnapFlingBehavior(state),
        contentPadding = PaddingValues(vertical = itemHeight),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(range * loops) { i ->
            val n = i % range
            val sel = n == centered
            Box(Modifier.height(itemHeight), contentAlignment = Alignment.Center) {
                Txt(
                    Format.two(n),
                    Type.hugeTime.copy(fontSize = if (sel) 52.sp else 40.sp, fontWeight = FontWeight.Normal),
                    if (sel) c.text else c.disabled.copy(alpha = 0.6f),
                )
            }
        }
    }
}

/** Zamanlayıcı çalışırken kalan süreyi gösteren halka. Expressive'de dalgalı ve dalgası akar. */
@Composable
private fun ProgressRing(progress: Float, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = LocalSaat.current
    val phase by rememberInfiniteTransition().animateFloat(
        0f, (2 * PI).toFloat(), infiniteRepeatable(tween(2400, easing = LinearEasing)),
    )
    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = size.minDimension * 0.035f
            val inset = stroke * 1.6f
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - inset
            // İz: düz ince halka; ilerleme: dalgalı kalın yay.
            val sweep = 360f * progress
            drawArc(
                c.surfaceHigh, -90f + sweep + 6f, (360f - sweep - 12f).coerceAtLeast(0f), false,
                Offset(center.x - radius, center.y - radius), androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                style = Stroke(stroke * 0.6f, cap = StrokeCap.Round),
            )
            if (sweep > 0.5f) {
                drawPath(
                    wavyArc(center, radius, amplitude = stroke * 0.28f, waves = 20, startDeg = -90f, sweepDeg = sweep, phase = phase),
                    c.accent, style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            drawCircle(c.container.copy(alpha = 0.35f), radius - stroke * 1.8f)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) { content() }
    }
}
