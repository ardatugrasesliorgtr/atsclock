package app.saat.core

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

    private val _settings = MutableStateFlow(load<AppSettings>(SETTINGS_FILE) ?: AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _ringing = MutableStateFlow<RingInfo?>(null)
    val ringing: StateFlow<RingInfo?> = _ringing.asStateFlow()

    val timer = MutableStateFlow(TimerState())
    val stopwatch = MutableStateFlow(StopwatchState())

    fun now(): Long = clock.now().toEpochMilliseconds()

    fun nextTrigger(alarm: Alarm): Long {
        val tz = zone()
        return AlarmMath.nextOccurrence(alarm, clock.now().toLocalDateTime(tz)).toInstant(tz).toEpochMilliseconds()
    }

    // ---------- Alarmlar ----------

    fun save(alarm: Alarm) {
        val a = if (alarm.id == 0) alarm.copy(id = (_alarms.value.maxOfOrNull { it.id } ?: 0) + 1) else alarm
        _alarms.update { list ->
            (list.filterNot { it.id == a.id } + a).sortedWith(compareBy({ it.hour }, { it.minute }))
        }
        persistAlarms()
        apply(a)
    }

    fun delete(id: Int) {
        _alarms.update { list -> list.filterNot { it.id == id } }
        persistAlarms()
        scheduler.cancel(id)
    }

    fun setEnabled(id: Int, enabled: Boolean) {
        _alarms.value.firstOrNull { it.id == id }?.let { save(it.copy(enabled = enabled)) }
    }

    /** Açılışta, yeniden başlatmada ve saat dilimi değişince çağrılır. */
    fun rescheduleAll() = _alarms.value.forEach(::apply)

    private fun apply(a: Alarm) {
        if (a.enabled) scheduler.set(a.id, nextTrigger(a), a.label) else scheduler.cancel(a.id)
    }

    // ---------- Çalma ----------

    /** Platform bir alarmı tetiklediğinde çağırır. */
    fun onFired(key: Int, label: String) {
        _ringing.value = RingInfo(key, label.ifBlank { if (key == TIMER_KEY) "Süre doldu" else "Alarm" })
        if (key == TIMER_KEY) {
            timer.update { TimerState(durationMs = it.durationMs) }
            return
        }
        val a = _alarms.value.firstOrNull { it.id == key } ?: return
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

    fun setTimerDuration(ms: Long) = timer.update { it.copy(durationMs = ms.coerceIn(1_000L, 99 * 3_600_000L)) }

    fun startTimer() {
        val t = timer.value
        val remaining = t.pausedRemaining ?: t.durationMs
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
        files.write(SETTINGS_FILE, json.encodeToString(AppSettings.serializer(), _settings.value))
    }

    private fun persistAlarms() = files.write(ALARMS_FILE, json.encodeToString(_alarms.value))

    private inline fun <reified T> load(name: String): T? =
        files.read(name)?.let { runCatching { json.decodeFromString<T>(it) }.getOrNull() }

    companion object {
        /** Zamanlayıcının ayrılmış anahtarı; alarm kimlikleri 1'den başlar. */
        const val TIMER_KEY = 0
        private const val ALARMS_FILE = "alarms.json"
        private const val SETTINGS_FILE = "settings.json"
    }
}
