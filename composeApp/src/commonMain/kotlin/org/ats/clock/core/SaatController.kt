package org.ats.clock.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json

/**
 * Uygulamanın tek durum kaynağı. Arayüz, Android alıcıları ve Linux zamanlayıcısı hep bunu kullanır.
 */
class SaatController(
    private val files: FileStore,
    private val scheduler: AlarmScheduler,
    private val clock: Clock = Clock.System,
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = true }

    private val _alarms = MutableStateFlow(load<List<Alarm>>(ALARMS_FILE) ?: emptyList())
    val alarms: StateFlow<List<Alarm>> = _alarms.asStateFlow()

    private val _settings = MutableStateFlow(migrate(load<AppSettings>(SETTINGS_FILE) ?: AppSettings()))
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    init { I18n.apply(_settings.value) }

    private val _ringing = MutableStateFlow<RingInfo?>(null)
    val ringing: StateFlow<RingInfo?> = _ringing.asStateFlow()

    val timer = MutableStateFlow(TimerState())
    val focus = MutableStateFlow(FocusState())
    val stopwatch = MutableStateFlow(StopwatchState())

    fun now(): Long = clock.now().toEpochMilliseconds()

    fun nextTrigger(alarm: Alarm): Long {
        val tz = zone()
        return AlarmMath.nextOccurrence(alarm, clock.now().toLocalDateTime(tz)).toInstant(tz).toEpochMilliseconds()
    }

    /** En yakın açık alarm ve çalacağı an (epoch ms); yoksa null. Widget'lar kullanır. */
    fun nextAlarm(): Pair<Alarm, Long>? =
        _alarms.value.filter { it.active }.map { it to nextTrigger(it) }.minByOrNull { it.second }

    // ---------- Alarmlar ----------

    fun save(alarm: Alarm) {
        val a = if (alarm.id == 0) alarm.copy(id = (_alarms.value.maxOfOrNull { it.id } ?: 0) + 1) else alarm
        _alarms.update { list ->
            (list.filterNot { it.id == a.id } + a).sortedWith(compareBy({ it.hour }, { it.minute }))
        }
        persistAlarms()
        apply(a)
    }

    /** Son silinen alarm: "Geri al" için tutulur. */
    private val _lastDeleted = MutableStateFlow<Alarm?>(null)
    val lastDeleted: StateFlow<Alarm?> = _lastDeleted.asStateFlow()

    fun delete(id: Int) {
        _lastDeleted.value = _alarms.value.firstOrNull { it.id == id }
        _alarms.update { list -> list.filterNot { it.id == id } }
        persistAlarms()
        scheduler.cancel(id)
    }

    fun undoDelete() {
        _lastDeleted.value?.let(::save)
        _lastDeleted.value = null
    }

    fun clearUndo() {
        _lastDeleted.value = null
    }

    fun setEnabled(id: Int, enabled: Boolean) {
        _alarms.value.firstOrNull { it.id == id }?.let { save(it.copy(enabled = enabled, reopenOn = null)) }
    }

    fun today(): kotlinx.datetime.LocalDate = clock.now().toLocalDateTime(zone()).date

    /** Kapalı alarm için önerilen yeniden açılma günü. */
    fun reopenDate(alarm: Alarm): kotlinx.datetime.LocalDate = AlarmMath.reopenDate(alarm, today())

    /** Kapalı alarmı önerilen günde kendiliğinden yeniden açılacak şekilde kurar. */
    fun scheduleReopen(id: Int) {
        val a = _alarms.value.firstOrNull { it.id == id } ?: return
        save(a.copy(enabled = false, reopenOn = reopenDate(a).toString()))
    }

    /** Açılışta, yeniden başlatmada ve saat dilimi değişince çağrılır. */
    fun rescheduleAll() = _alarms.value.forEach(::apply)

    private fun apply(a: Alarm) {
        if (a.active) scheduler.set(a.id, nextTrigger(a), a.label) else scheduler.cancel(a.id)
    }

    // ---------- Çalma ----------

    /** Platform bir alarmı tetiklediğinde çağırır. */
    fun onFired(key: Int, label: String) {
        if (key == FOCUS_KEY) { onFocusFired(); return }
        val alarm = _alarms.value.firstOrNull { it.id == key }.takeIf { key != TIMER_KEY }
        val st = _settings.value
        _ringing.value = RingInfo(
            key = key,
            label = label.ifBlank { if (key == TIMER_KEY) "Süre doldu" else "Alarm" },
            ringtoneUri = alarm?.ringtoneUri ?: st.ringtoneUri,
            vibrate = alarm?.vibrate ?: st.vibrate,
            mathChallenge = alarm?.mathChallenge == true,
        )
        if (key == TIMER_KEY) {
            timer.update { TimerState(durationMs = it.durationMs) }
            return
        }
        var a = _alarms.value.firstOrNull { it.id == key } ?: return
        if (a.reopenOn != null) {
            // Yeniden açılma günü geldi: alarm artık normal şekilde açık.
            a = a.copy(enabled = true, reopenOn = null)
            _alarms.update { list -> list.map { if (it.id == key) a else it } }
            persistAlarms()
        }
        if (a.days.isEmpty()) {
            _alarms.update { list -> list.map { if (it.id == key) it.copy(enabled = false) else it } }
            persistAlarms()
        } else {
            apply(a)
        }
    }

    fun snooze() {
        val r = _ringing.value ?: return
        scheduler.set(r.key, now() + _settings.value.snoozeMinutes * 60_000L, r.label)
        _ringing.value = null
    }

    fun dismiss() {
        _ringing.value = null
    }

    // ---------- Zamanlayıcı ----------

    fun setTimerDuration(ms: Long) = timer.update { it.copy(durationMs = ms.coerceIn(0L, 99 * 3_600_000L + 59 * 60_000L + 59_000L)) }

    fun startTimer() {
        val t = timer.value
        val remaining = t.pausedRemaining ?: t.durationMs
        if (remaining <= 0) return
        val end = now() + remaining
        timer.value = t.copy(endAt = end, pausedRemaining = null)
        scheduler.set(TIMER_KEY, end, "Süre doldu")
    }

    fun pauseTimer() {
        val end = timer.value.endAt ?: return
        scheduler.cancel(TIMER_KEY)
        timer.update { it.copy(endAt = null, pausedRemaining = (end - now()).coerceAtLeast(0)) }
    }

    fun resetTimer() {
        scheduler.cancel(TIMER_KEY)
        timer.update { TimerState(durationMs = it.durationMs) }
    }

    // ---------- Çalışma sayacı ----------

    private fun focusDuration(phase: FocusPhase): Long =
        (if (phase == FocusPhase.WORK) _settings.value.focusWorkMin else _settings.value.focusBreakMin) * 60_000L

    fun focusRemaining(f: FocusState = focus.value): Long =
        f.endAt?.let { (it - now()).coerceAtLeast(0) } ?: f.pausedRemaining ?: focusDuration(f.phase)

    fun focusTotal(f: FocusState = focus.value): Long = focusDuration(f.phase)

    fun startFocus() {
        val f = focus.value
        val remaining = f.pausedRemaining ?: focusDuration(f.phase)
        val end = now() + remaining
        focus.value = f.copy(endAt = end, pausedRemaining = null)
        scheduler.set(FOCUS_KEY, end, if (f.phase == FocusPhase.WORK) "Mola zamanı" else "Çalışma zamanı")
    }

    fun pauseFocus() {
        val end = focus.value.endAt ?: return
        scheduler.cancel(FOCUS_KEY)
        focus.update { it.copy(endAt = null, pausedRemaining = (end - now()).coerceAtLeast(0)) }
    }

    /** Durdur ve başa al; çalışırken geçen süre bugünkü toplama eklenir. */
    fun resetFocus() {
        val f = focus.value
        scheduler.cancel(FOCUS_KEY)
        if (f.phase == FocusPhase.WORK && !f.isIdle) addFocusTime(focusDuration(FocusPhase.WORK) - focusRemaining(f))
        focus.value = FocusState()
    }

    /** Sıradaki aşamaya geç (çalışma ↔ mola), beklemede başlar. */
    fun skipFocusPhase() {
        val f = focus.value
        scheduler.cancel(FOCUS_KEY)
        if (f.phase == FocusPhase.WORK && !f.isIdle) addFocusTime(focusDuration(FocusPhase.WORK) - focusRemaining(f))
        focus.value = nextPhase(f)
    }

    private fun nextPhase(f: FocusState) =
        if (f.phase == FocusPhase.WORK) FocusState(FocusPhase.BREAK, round = f.round)
        else FocusState(FocusPhase.WORK, round = f.round + 1)

    private fun onFocusFired() {
        val f = focus.value
        if (f.phase == FocusPhase.WORK) addFocusTime(focusDuration(FocusPhase.WORK))
        val st = _settings.value
        _ringing.value = RingInfo(
            key = FOCUS_KEY,
            label = if (f.phase == FocusPhase.WORK) "Mola zamanı" else "Çalışma zamanı",
            ringtoneUri = st.ringtoneUri,
            vibrate = st.vibrate,
        )
        focus.value = nextPhase(f)
    }

    /** Bugün toplam çalışma süresi (ms). */
    fun focusToday(): Long = _settings.value.let { if (it.focusDay == today().toString()) it.focusTodayMs else 0L }

    private fun addFocusTime(ms: Long) {
        if (ms <= 0) return
        val day = today().toString()
        updateSettings { if (it.focusDay == day) it.copy(focusTodayMs = it.focusTodayMs + ms) else it.copy(focusDay = day, focusTodayMs = ms) }
    }

    // ---------- Kronometre ----------

    fun toggleStopwatch() = stopwatch.update {
        val now = now()
        if (it.isRunning) it.copy(accumulated = it.elapsed(now), startedAt = null) else it.copy(startedAt = now)
    }

    fun lapOrReset() = stopwatch.update {
        if (it.isRunning) it.copy(laps = listOf(it.elapsed(now())) + it.laps) else StopwatchState()
    }

    // ---------- Ayarlar ----------

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        _settings.update(transform)
        I18n.apply(_settings.value)
        files.write(SETTINGS_FILE, json.encodeToString(AppSettings.serializer(), _settings.value))
    }

    // ---------- Çalma ekranı arka planı ----------

    private val _ringImageVersion = MutableStateFlow(0)
    /** Resim değişince artar; arayüz resmi yeniden yükler. */
    val ringImageVersion: StateFlow<Int> = _ringImageVersion.asStateFlow()

    fun ringImage(): ByteArray? = files.readBytes(RING_IMAGE_FILE)

    fun setRingImage(bytes: ByteArray) {
        files.writeBytes(RING_IMAGE_FILE, bytes)
        _ringImageVersion.update { it + 1 }
        updateSettings { it.copy(ringBackground = "image") }
    }

    fun setRingBackground(value: String) {
        if (value != "image") {
            files.delete(RING_IMAGE_FILE)
            _ringImageVersion.update { it + 1 }
        }
        updateSettings { it.copy(ringBackground = value) }
    }

    // ---------- Dünya saati ----------

    fun addCity(zoneId: String) = updateSettings { if (zoneId in it.cities) it else it.copy(cities = it.cities + zoneId) }
    fun removeCity(zoneId: String) = updateSettings { it.copy(cities = it.cities - zoneId) }
    fun moveCity(zoneId: String, delta: Int) = updateSettings { s ->
        val i = s.cities.indexOf(zoneId)
        val j = i + delta
        if (i < 0 || j !in s.cities.indices) s
        else s.copy(cities = s.cities.toMutableList().apply { add(j, removeAt(i)) })
    }

    // ---------- Alt menü ----------

    fun setTabVisible(tab: Tab, visible: Boolean) = updateSettings { s ->
        val tabs = if (visible) {
            if (tab in s.tabs) s.tabs else s.tabs + tab
        } else {
            (s.tabs - tab).ifEmpty { s.tabs } // en az bir sekme kalmalı
        }
        s.copy(tabs = tabs, startTab = if (s.startTab in tabs) s.startTab else tabs.first())
    }

    fun moveTab(tab: Tab, delta: Int) = updateSettings { s ->
        val i = s.tabs.indexOf(tab)
        val j = i + delta
        if (i < 0 || j !in s.tabs.indices) s
        else s.copy(tabs = s.tabs.toMutableList().apply { add(j, removeAt(i)) })
    }

    private fun persistAlarms() = files.write(ALARMS_FILE, json.encodeToString(_alarms.value))

    private inline fun <reified T> load(name: String): T? =
        files.read(name)?.let { runCatching { json.decodeFromString<T>(it) }.getOrNull() }

    companion object {
        /** Zamanlayıcının ayrılmış anahtarı; alarm kimlikleri 1'den başlar. */
        const val TIMER_KEY = 0
        /** Çalışma sayacı. Erteleme yok. */
        const val FOCUS_KEY = -1
        private const val ALARMS_FILE = "alarms.json"
        private const val SETTINGS_FILE = "settings.json"

        /** Eski sürümlerin varsayılanlarını yenilerine taşır; kullanıcının kendi seçtiklerine dokunmaz. */
        internal fun migrate(s: AppSettings): AppSettings {
            var r = s
            if (r.schema < 1) {
                // 0.6.0: varsayılan vurgu mercandan siyah-beyaza, ışıltı kapalıya geçti.
                if (r.accent == 0xFFE8664A) r = r.copy(accent = MONO_ACCENT, glow = false)
                r = r.copy(schema = 1)
            }
            return r
        }
        private const val RING_IMAGE_FILE = "ring_background.img"
    }
}
