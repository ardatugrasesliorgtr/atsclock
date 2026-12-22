package app.saat

import app.saat.core.Alarm
import app.saat.core.AppSettings
import app.saat.core.MONO_ACCENT
import app.saat.core.I18n
import app.saat.core.TimeStyle
import app.saat.core.Language
import app.saat.core.t
import app.saat.core.AlarmMath
import app.saat.core.AlarmScheduler
import app.saat.core.FileStore
import app.saat.core.Format
import app.saat.core.SaatController
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class AlarmMathTest {
    init { I18n.timeSeparator = ':' }

    // 2026-12-22 bir Salı.
    private val tue0700 = LocalDateTime(2026, 12, 22, 7, 0)

    @Test fun oneShotLaterToday() {
        val next = AlarmMath.nextOccurrence(Alarm(hour = 8, minute = 30), tue0700)
        assertEquals(LocalDateTime(2026, 12, 22, 8, 30), next)
    }

    @Test fun oneShotPassedGoesTomorrow() {
        val next = AlarmMath.nextOccurrence(Alarm(hour = 6, minute = 56), tue0700)
        assertEquals(LocalDateTime(2026, 12, 23, 6, 56), next)
    }

    @Test fun sameMinuteIsNotNow() {
        val next = AlarmMath.nextOccurrence(Alarm(hour = 7, minute = 0), tue0700)
        assertEquals(LocalDateTime(2026, 12, 23, 7, 0), next)
    }

    @Test fun weekdaysSkipWeekend() {
        val fri2200 = LocalDateTime(2026, 12, 25, 22, 0)
        val next = AlarmMath.nextOccurrence(Alarm(hour = 8, minute = 30, days = setOf(1, 2, 3, 4, 5)), fri2200)
        assertEquals(LocalDateTime(2026, 12, 28, 8, 30), next) // Pazartesi
    }

    @Test fun singleDayNextWeek() {
        // Yalnızca Salı, saati geçmiş -> bir hafta sonra
        val next = AlarmMath.nextOccurrence(Alarm(hour = 6, minute = 0, days = setOf(2)), tue0700)
        assertEquals(LocalDateTime(2026, 12, 29, 6, 0), next)
    }

    @Test fun formats() {
        assertEquals("Her gün", Format.days((1..7).toSet()))
        assertEquals("Hafta içi", Format.days(setOf(1, 2, 3, 4, 5)))
        assertEquals("Pzt, Çar", Format.days(setOf(3, 1)))
        assertEquals("1 sa 2 dk sonra", Format.remaining(62 * 60_000L))
        assertEquals("1 dk sonra", Format.remaining(10_000))
        assertEquals("01:05.20", Format.stopwatch(65_200))
        assertEquals("05:00", Format.countdown(300_000))
        assertEquals("18 saat 49 dakika içinde", Format.remainingLong((18 * 60 + 49) * 60_000L))
        assertEquals("1 gün 2 saat içinde", Format.remainingLong((26 * 60 + 5) * 60_000L))
        assertEquals("23 Ara Çar 06:56", Format.dateTime(LocalDateTime(2026, 12, 23, 6, 56)))
    }

    @Test fun oneShotDisablesAfterFiring() {
        val sched = FakeScheduler()
        val c = SaatController(MemFiles(), sched, FixedClock(Instant.parse("2026-12-22T07:00:00Z")), { TimeZone.UTC })
        c.save(Alarm(hour = 8, minute = 0))
        assertEquals(Instant.parse("2026-12-22T08:00:00Z").toEpochMilliseconds(), sched.pending[1])
        c.onFired(1, "")
        assertFalse(c.alarms.value.single().enabled)
        c.dismiss()
        assertNull(c.ringing.value)
    }

    @Test fun deleteAndUndo() {
        val sched = FakeScheduler()
        val c = SaatController(MemFiles(), sched, FixedClock(Instant.parse("2026-12-22T07:00:00Z")), { TimeZone.UTC })
        c.save(Alarm(hour = 9, minute = 0))
        c.delete(1)
        assertEquals(0, c.alarms.value.size)
        assertNull(sched.pending[1])
        c.undoDelete()
        assertEquals(1, c.alarms.value.size)
        assertEquals(Instant.parse("2026-12-22T09:00:00Z").toEpochMilliseconds(), sched.pending[1])
    }

    @Test fun tabsKeepAtLeastOne() {
        val c = SaatController(MemFiles(), FakeScheduler())
        c.setTabVisible(app.saat.core.Tab.WORLD, true)
        assertEquals(app.saat.core.Tab.WORLD, c.settings.value.tabs.last())
        c.moveTab(app.saat.core.Tab.WORLD, -3)
        assertEquals(app.saat.core.Tab.WORLD, c.settings.value.tabs.first())
        app.saat.core.Tab.entries.forEach { c.setTabVisible(it, false) }
        assertEquals(1, c.settings.value.tabs.size)
    }

    @Test fun perAlarmSoundOverridesDefault() {
        val c = SaatController(MemFiles(), FakeScheduler())
        c.updateSettings { it.copy(ringtoneUri = "content://default", vibrate = true) }
        c.save(Alarm(hour = 9, minute = 0, ringtoneUri = "content://ozel", vibrate = false))
        c.save(Alarm(hour = 10, minute = 0))
        c.onFired(1, "")
        assertEquals("content://ozel", c.ringing.value?.ringtoneUri)
        assertEquals(false, c.ringing.value?.vibrate)
        c.onFired(2, "")
        assertEquals("content://default", c.ringing.value?.ringtoneUri)
        c.onFired(SaatController.TIMER_KEY, "")
        assertEquals("Süre doldu", c.ringing.value?.label)
    }

    private class FixedClock(val t: Instant) : Clock { override fun now() = t }
    private class MemFiles : FileStore {
        val m = mutableMapOf<String, String>()
        override fun read(name: String) = m[name]
        override fun write(name: String, text: String) { m[name] = text }
        val b = mutableMapOf<String, ByteArray>()
        override fun readBytes(name: String) = b[name]
        override fun writeBytes(name: String, bytes: ByteArray) { b[name] = bytes }
        override fun delete(name: String) { m.remove(name); b.remove(name) }
    }
    private class FakeScheduler : AlarmScheduler {
        val pending = mutableMapOf<Int, Long>()
        override fun set(key: Int, triggerAtMillis: Long, label: String) { pending[key] = triggerAtMillis }
        override fun cancel(key: Int) { pending.remove(key) }
    }

    @Test
    fun oldDefaultAccentMigratesToMono() {
        val old = AppSettings(accent = 0xFFE8664A, glow = true)
        val m = SaatController.migrate(old)
        assertEquals(MONO_ACCENT, m.accent)
        assertEquals(false, m.glow)
        assertEquals(1, m.schema)
        // Kullanıcının seçtiği başka bir renk korunur.
        assertEquals(0xFF7BB38A, SaatController.migrate(AppSettings(accent = 0xFF7BB38A)).accent)
    }

    @Test
    fun translationsFollowLanguage() {
        try {
            I18n.language = Language.EN
            assertEquals("Every day", Format.days((1..7).toSet()))
            assertEquals("Mon, Wed", Format.days(setOf(3, 1)))
            assertEquals("in 18 hours 49 minutes", Format.remainingLong((18 * 60 + 49) * 60_000L))
            assertEquals("in 1 day 2 hours", Format.remainingLong((26 * 60 + 5) * 60_000L))
            assertEquals("Lap 3", t("Tur {0}", 3))
            I18n.language = Language.DE
            assertEquals("Wecker", t("Alarm"))
            // Çevirisi olmayan metin (ör. kullanıcının etiketi) olduğu gibi kalır.
            assertEquals("Okul", t("Okul"))
        } finally {
            I18n.language = Language.TR
        }
    }

    @Test
    fun timeSeparatorFollowsRegionSetting() {
        try {
            assertEquals('.', I18n.separatorFor(TimeStyle.AUTO, "TR"))
            assertEquals(':', I18n.separatorFor(TimeStyle.AUTO, "US"))
            assertEquals('.', I18n.separatorFor(TimeStyle.TURKEY, "US"))
            assertEquals(':', I18n.separatorFor(TimeStyle.UNIVERSAL, "TR"))
            I18n.timeSeparator = '.'
            assertEquals("06.56", Format.time(6, 56))
            assertEquals("23 Ara Çar 06.56", Format.dateTime(LocalDateTime(2026, 12, 23, 6, 56)))
            // Süreler her zaman iki nokta kullanır.
            assertEquals("04:59", Format.countdown(299_000))
        } finally {
            I18n.timeSeparator = ':'
        }
    }
}
