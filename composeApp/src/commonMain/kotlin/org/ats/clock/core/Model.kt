package org.ats.clock.core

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
    /** Kapalı alarmın kendiliğinden yeniden açılacağı gün (ISO tarih, "2026-12-24"); null: yok. */
    val reopenOn: String? = null,
    /** Kapatmak için basit bir işlem sorulsun mu (Ertele her zaman sorusuz). */
    val mathChallenge: Boolean = false,
) {
    /** Çalacak mı: açık ya da yeniden açılmayı bekliyor. */
    val active: Boolean get() = enabled || reopenOn != null
}

@Serializable
enum class ThemeMode { SYSTEM, DARK, AMOLED, LIGHT }

/**
 * Saat yazımı. Türkiye'de saat ile dakika nokta ile ayrılır (06.56), evrensel yazım iki noktadır (06:56).
 * AUTO: cihazın bölgesine göre.
 */
@Serializable
enum class TimeStyle { AUTO, TURKEY, UNIVERSAL }

/** 24 saat (06.56) ya da 12 saat (6.56 ÖÖ / 6:56 AM). AUTO: bölgeye göre. */
@Serializable
enum class HourCycle { AUTO, H24, H12 }

/** Vurgu rengi olarak "siyah-beyaz": koyu temada beyaz, açık temada siyah. */
const val MONO_ACCENT: Long = 0L

/** Alt menü sekmeleri. */
@Serializable
enum class Tab(val title: String) {
    WORLD("Dünya saati"), STOPWATCH("Kronometre"), ALARM("Alarm"), TIMER("Zamanlayıcı"), FOCUS("Çalışma"),
}

@Serializable
data class AppSettings(
    val theme: ThemeMode = ThemeMode.DARK,
    /** ARGB renk ya da [MONO_ACCENT]. */
    val accent: Long = MONO_ACCENT,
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
    val glow: Boolean = false,
    /** Ana ekran widget'ları: arka plan rengi (0 = temaya uygun), saydamlık (yüzde opaklık), yazı rengi (0 = otomatik). */
    val widgetBg: Long = 0L,
    val widgetOpacity: Int = 95,
    val widgetText: Long = 0L,
    val language: Language = Language.TR,
    val timeStyle: TimeStyle = TimeStyle.AUTO,
    val hourCycle: HourCycle = HourCycle.AUTO,
    /** Analog uygulamacık: kadran tipi, ibrelerin görünürlüğü ve renkleri (0 = otomatik). */
    val dialStyle: DialStyle = DialStyle.TICKS,
    val dialColor: Long = 0L,
    val showHourHand: Boolean = true,
    val showMinuteHand: Boolean = true,
    val showSecondHand: Boolean = false,
    val hourHandColor: Long = 0L,
    val minuteHandColor: Long = 0L,
    val secondHandColor: Long = 0L,
    /** Dijital uygulamacıkta saniye. */
    val digitalSeconds: Boolean = false,
    /** Çalışma sayacı: süreler (dakika) ve bugünkü toplam çalışma. */
    val focusWorkMin: Int = 25,
    val focusBreakMin: Int = 5,
    val focusDay: String = "",
    val focusTodayMs: Long = 0L,
    /** "Keep Android Open" bilgilendirmesi bir kez gösterildi mi. */
    val keepOpenShown: Boolean = false,
    /** Ayar dosyası sürümü; [SaatController.migrate] kullanır. */
    val schema: Int = 0,
)

/** Şu an çalan alarm (ya da zamanlayıcı). */
data class RingInfo(
    val key: Int,
    val label: String,
    /** null: sistemin varsayılan alarm sesi. */
    val ringtoneUri: String? = null,
    val vibrate: Boolean = true,
    /** Kapatmadan önce işlem sorusu. */
    val mathChallenge: Boolean = false,
)

enum class FocusPhase { WORK, BREAK }

/** Çalışma sayacının anlık durumu (kalıcı değil; zamanlayıcı gibi). */
data class FocusState(
    val phase: FocusPhase = FocusPhase.WORK,
    val endAt: Long? = null,
    val pausedRemaining: Long? = null,
    val round: Int = 1,
) {
    val isRunning get() = endAt != null
    val isPaused get() = endAt == null && pausedRemaining != null
    val isIdle get() = endAt == null && pausedRemaining == null
}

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
