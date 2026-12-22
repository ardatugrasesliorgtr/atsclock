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
    /** null: ayarlardaki varsayılan ses. */
    val ringtoneUri: String? = null,
    val ringtoneName: String? = null,
    val vibrate: Boolean = true,
)

@Serializable
enum class ThemeMode { SYSTEM, DARK, AMOLED, LIGHT }

/** Klasik: sade, serif başlıklı. Expressive: tonal renkler, şekil değiştiren düğmeler (Material 3 Expressive esinli). */
@Serializable
enum class DesignStyle { CLASSIC, EXPRESSIVE }

/** Alt menü sekmeleri. */
@Serializable
enum class Tab(val title: String) { WORLD("Dünya saati"), STOPWATCH("Kronometre"), ALARM("Alarm"), TIMER("Zamanlayıcı") }

@Serializable
data class AppSettings(
    val theme: ThemeMode = ThemeMode.DARK,
    val style: DesignStyle = DesignStyle.EXPRESSIVE,
    /** ARGB renk. */
    val accent: Long = 0xFFE8664A,
    val snoozeMinutes: Int = 10,
    /** Kapatılmazsa alarm kaç dakika sonra susar. */
    val ringMinutes: Int = 10,

    /** İlk açılış tanıtımı tamamlandı mı. */
    val onboardingDone: Boolean = false,

    /** Alt menüde görünen sekmeler, bu sırayla. Dünya saati varsayılan olarak kapalı. */
    val tabs: List<Tab> = listOf(Tab.STOPWATCH, Tab.ALARM, Tab.TIMER),
    val showTabLabels: Boolean = false,
    val startTab: Tab = Tab.ALARM,

    /** Dünya saati şehirleri (IANA saat dilimi kimlikleri). */
    val cities: List<String> = listOf("Europe/London", "America/New_York", "Asia/Tokyo"),

    /** Çalma ekranı arka planı: "none", "g0".."g5" (hazır geçişler) ya da "image". */
    val ringBackground: String = "g0",
    /** Boşsa sistemin varsayılan alarm sesi. */
    val ringtoneUri: String? = null,
    val ringtoneName: String? = null,
    val vibrate: Boolean = true,
    /** Ses sıfırdan başlayıp yavaşça yükselir. */
    val gradualVolume: Boolean = true,
    /** Arka planda vurgu renginde hafif ışıltı. */
    val glow: Boolean = true,
)

/** Şu an çalan alarm (ya da zamanlayıcı). */
data class RingInfo(
    val key: Int,
    val label: String,
    /** null: sistemin varsayılan alarm sesi. */
    val ringtoneUri: String? = null,
    val vibrate: Boolean = true,
)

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
