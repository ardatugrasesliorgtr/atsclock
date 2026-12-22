package org.ats.clock.ui

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.ats.clock.core.Alarm
import org.ats.clock.core.PlatformActions
import org.ats.clock.core.SaatController
import org.ats.clock.core.Tab
import kotlinx.coroutines.delay

val LocalPlatform = staticCompositionLocalOf<PlatformActions> { error("PlatformActions sağlanmadı") }

fun Tab.glyph() = when (this) {
    Tab.WORLD -> Glyph.Globe
    Tab.STOPWATCH -> Glyph.Stopwatch
    Tab.ALARM -> Glyph.Alarm
    Tab.TIMER -> Glyph.Hourglass
    Tab.FOCUS -> Glyph.Focus
}

@Composable
fun SaatApp(controller: SaatController, platform: PlatformActions) {
    val settings by controller.settings.collectAsState()
    CompositionLocalProvider(LocalPlatform provides platform) {
        SaatTheme(settings) {
            if (!settings.onboardingDone) {
                Onboarding(onDone = { controller.updateSettings { it.copy(onboardingDone = true) } })
                return@SaatTheme
            }
            MainScaffold(controller)
            if (!settings.keepOpenShown) {
                KeepAndroidOpenDialog(onDismiss = { controller.updateSettings { it.copy(keepOpenShown = true) } })
            }
        }
    }
}

@Composable
private fun MainScaffold(controller: SaatController) {
    val c = LocalSaat.current
    val settings by controller.settings.collectAsState()
    var selected by rememberSaveable { mutableStateOf(settings.startTab) }
    // Seçili sekme ayarlardan gizlendiyse ilk görünen sekmeye geç.
    val tab = if (selected in settings.tabs) selected else settings.tabs.first()
    var editing by rememberSaveable(stateSaver = AlarmSaver) { mutableStateOf<Alarm?>(null) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var addingCity by rememberSaveable { mutableStateOf(false) }

    val alarmList = rememberLazyListState()
    val alarmsNow by controller.alarms.collectAsState()
    // Alarm sekmesinde büyük "… içinde alarm" başlığı var; küçük başlık ancak kaydırınca görünür.
    val heroGone by remember { derivedStateOf { alarmList.firstVisibleItemIndex > 0 || alarmList.firstVisibleItemScrollOffset > 160 } }
    val titleAlpha by animateFloatAsState(if (tab != Tab.ALARM || heroGone || alarmsNow.isEmpty()) 1f else 0f)

    SaatBackground {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            // Geniş ve yatay ekran (tablet, masaüstü): menü solda dikey şerit olur.
            val rail = maxWidth >= 600.dp && maxWidth > maxHeight && settings.tabs.size > 1
            val nav = @Composable { vertical: Boolean, m: Modifier ->
                BottomNav(
                    items = settings.tabs.map { NavItem(it.glyph(), it.title) },
                    selected = settings.tabs.indexOf(tab),
                    showLabels = settings.showTabLabels,
                    onSelect = { selected = settings.tabs[it] },
                    modifier = m,
                    vertical = vertical,
                )
            }
            Row(Modifier.fillMaxSize()) {
                if (rail) nav(true, Modifier.fillMaxHeight().padding(start = 16.dp, top = 12.dp, bottom = 12.dp))
                Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 20.dp)) {
                    Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Txt(tab.title, Type.title.copy(fontSize = 34.sp), c.text, Modifier.weight(1f).alpha(titleAlpha))
                        when (tab) {
                            Tab.ALARM -> {
                                RoundIconButton(Glyph.Plus, "Alarm ekle", highlight = true) { editing = Alarm(hour = 7, minute = 0) }
                                Spacer(Modifier.width(10.dp))
                            }
                            Tab.WORLD -> {
                                RoundIconButton(Glyph.Plus, "Şehir ekle", highlight = true) { addingCity = true }
                                Spacer(Modifier.width(10.dp))
                            }
                            else -> {}
                        }
                        RoundIconButton(Glyph.Settings, "Ayarlar") { showSettings = true }
                    }
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                        // Listeler geniş ekranda okunaklı genişlikte ortalanır.
                        val list = Modifier.fillMaxHeight().widthIn(max = 720.dp)
                        when (tab) {
                            Tab.WORLD -> Box(list) { WorldClockScreen(controller) }
                            Tab.STOPWATCH -> StopwatchScreen(controller)
                            Tab.ALARM -> Box(list) { AlarmScreen(controller, alarmList, onEdit = { editing = it }) }
                            Tab.TIMER -> TimerScreen(controller)
                            Tab.FOCUS -> FocusScreen(controller)
                        }
                        UndoBar(controller, Modifier.align(Alignment.BottomCenter).widthIn(max = 720.dp))
                    }
                    if (!rail && settings.tabs.size > 1) nav(false, Modifier.padding(top = 8.dp, bottom = 12.dp))
                    else if (!rail) Spacer(Modifier.padding(8.dp))
                    else Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    editing?.let { alarm ->
        AlarmEditor(
            initial = alarm,
            onDismiss = { editing = null },
            onSave = { controller.save(it); editing = null },
            onDelete = { controller.delete(alarm.id); editing = null },
        )
    }
    if (addingCity) CityPicker(onPick = { controller.addCity(it); addingCity = false }, onDismiss = { addingCity = false })
    if (showSettings) SettingsDialog(controller) { showSettings = false }
}

/** Silinen alarm için birkaç saniyelik "Geri al" çubuğu. */
@Composable
private fun UndoBar(controller: SaatController, modifier: Modifier) {
    val c = LocalSaat.current
    val deleted by controller.lastDeleted.collectAsState()
    LaunchedEffect(deleted) {
        if (deleted != null) { delay(5_000); controller.clearUndo() }
    }
    AnimatedVisibility(deleted != null, modifier, enter = fadeIn(), exit = fadeOut()) {
        Row(
            Modifier.fillMaxWidth().padding(bottom = 4.dp)
                .clip(RoundedCornerShape(16.dp)).background(c.surfaceHigh)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Txt("Alarm silindi", Type.body, c.text, Modifier.weight(1f))
            Txt(
                "Geri al", Type.body.copy(fontWeight = FontWeight.SemiBold), c.accent,
                Modifier.clip(RoundedCornerShape(8.dp)).clickable { controller.undoDelete() }.padding(6.dp),
            )
        }
    }
}
