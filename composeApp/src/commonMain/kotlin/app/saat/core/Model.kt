package app.saat.core

import kotlinx.serialization.Serializable

/**
 * Bir alarm.
 * [days]: ISO gün numaraları (1 = Pazartesi … 7 = Pazar). Boşsa alarm bir kez çalar.
 */
@Serializable
data class Alarm(
    val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val days: Set<Int> = emptySet(),
    val enabled: Boolean = true,
)

@Serializable
enum class ThemeMode { SYSTEM, DARK, AMOLED, LIGHT }

@Serializable
data class AppSettings(
    val theme: ThemeMode = ThemeMode.DARK,
    /** ARGB renk. */
    val accent: Long = 0xFFE8664A,
    val snoozeMinutes: Int = 10,
    /** Kapatılmazsa alarm kaç dakika sonra susar. */
    val ringMinutes: Int = 10,
)

/** Şu an çalan alarm (ya da zamanlayıcı). */
data class RingInfo(val key: Int, val label: String)

data class TimerState(
    val durationMs: Long = 5 * 60_000L,
    /** Çalışıyorsa bitiş anı (epoch ms). */
    val endAt: Long? = null,
    /** Duraklatıldıysa kalan süre. */
    val pausedRemaining: Long? = null,
) {
    val isRunning get() = endAt != null
    val isPaused get() = pausedRemaining != null
    val isIdle get() = !isRunning && !isPaused
}

data class StopwatchState(
    val accumulated: Long = 0,
    val startedAt: Long? = null,
    val laps: List<Long> = emptyList(),
) {
    val isRunning get() = startedAt != null
    fun elapsed(now: Long) = accumulated + (startedAt?.let { now - it } ?: 0)
}
