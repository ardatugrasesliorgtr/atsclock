package org.ats.clock

import org.ats.clock.core.Alarm
import org.ats.clock.core.AppSettings
import org.ats.clock.core.MONO_ACCENT
import org.ats.clock.core.I18n
import org.ats.clock.core.TimeStyle
import org.ats.clock.core.HourCycle
import org.ats.clock.core.Dial
import org.ats.clock.core.DialStyle
import org.ats.clock.core.Language
import org.ats.clock.core.t
import org.ats.clock.core.AlarmMath
import org.ats.clock.core.AlarmScheduler
import org.ats.clock.core.FileStore
import org.ats.clock.core.Format
import org.ats.clock.core.SaatController
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class AlarmMathTest {
    @BeforeTest
    fun resetFormat() { I18n.timeSeparator = ':'; I18n.use12h = false }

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
        c.setTabVisible(org.ats.clock.core.Tab.WORLD, true)
        assertEquals(org.ats.clock.core.Tab.WORLD, c.settings.value.tabs.last())
        c.moveTab(org.ats.clock.core.Tab.WORLD, -3)
        assertEquals(org.ats.clock.core.Tab.WORLD, c.settings.value.tabs.first())
        org.ats.clock.core.Tab.entries.forEach { c.setTabVisible(it, false) }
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

    @Test
    fun twelveHourClock() {
        try {
            I18n.use12h = true
            assertEquals("6:56 ÖS", Format.time(18, 56))
            assertEquals("12:05 ÖÖ", Format.time(0, 5))
            assertEquals("12:30 ÖS", Format.time(12, 30))
            assertEquals(true, I18n.twelveHour(HourCycle.AUTO, "US"))
            assertEquals(false, I18n.twelveHour(HourCycle.AUTO, "TR"))
        } finally {
            I18n.use12h = false
        }
    }

    @Test
    fun dialGeometry() {
        assertEquals(60, Dial.ticks(DialStyle.TICKS).size)
        assertEquals(12, Dial.numbers(DialStyle.NUMBERS).size)
        assertEquals(listOf("12", "3", "6", "9"), Dial.numbers(DialStyle.QUARTERS).map { it.text })
        assertEquals(0, Dial.ticks(DialStyle.NONE).size + Dial.numbers(DialStyle.NONE).size)
        // 12 rakamı tepede, 3 sağda.
        val twelve = Dial.numbers(DialStyle.NUMBERS).last()
        assertEquals(100f, twelve.x, 0.01f)
        assertEquals(true, twelve.y < 50f)
    }

    // 2026-12-22 bir Salı.
    private fun at(iso: String) = Instant.parse(iso).toEpochMilliseconds()

    @Test fun reopenDayFollowsRepeatDays() {
        val c = SaatController(MemFiles(), FakeScheduler(), FixedClock(Instant.parse("2026-12-22T07:00:00Z")), { TimeZone.UTC })
        val today = kotlinx.datetime.LocalDate(2026, 12, 22)
        assertEquals(today.toString(), c.today().toString())
        // Her gün ve tek seferlik: yarın.
        assertEquals("2026-12-23", c.reopenDate(Alarm(hour = 6, minute = 0, days = (1..7).toSet())).toString())
        assertEquals("2026-12-23", c.reopenDate(Alarm(hour = 6, minute = 0)).toString())
        // Salı + Perşembe alarmı Salı kapatıldı: Perşembe.
        assertEquals("2026-12-24", c.reopenDate(Alarm(hour = 6, minute = 0, days = setOf(2, 4))).toString())
        // Yalnızca Salı: gelecek Salı.
        assertEquals("2026-12-29", c.reopenDate(Alarm(hour = 6, minute = 0, days = setOf(2))).toString())
    }

    @Test fun reopenedAlarmRingsOnThatDayAndTurnsOn() {
        val sched = FakeScheduler()
        val c = SaatController(MemFiles(), sched, FixedClock(Instant.parse("2026-12-22T05:00:00Z")), { TimeZone.UTC })
        c.save(Alarm(hour = 6, minute = 0, days = setOf(2, 4)))
        c.setEnabled(1, false)
        assertNull(sched.pending[1])
        c.scheduleReopen(1)
        val a = c.alarms.value.single()
        assertFalse(a.enabled)
        assertEquals("2026-12-24", a.reopenOn)
        // Bugün (Salı) 06:00 değil, Perşembe 06:00'da çalar.
        assertEquals(at("2026-12-24T06:00:00Z"), sched.pending[1])
        c.onFired(1, "")
        val after = c.alarms.value.single()
        assertEquals(true, after.enabled)
        assertNull(after.reopenOn)
        // Elle açınca yeniden açma iptal olur.
        c.scheduleReopen(1); c.setEnabled(1, true)
        assertNull(c.alarms.value.single().reopenOn)
    }

    @Test fun timerAcceptsSecondsOnly() {
        val sched = FakeScheduler()
        val c = SaatController(MemFiles(), sched, FixedClock(Instant.parse("2026-12-22T07:00:00Z")), { TimeZone.UTC })
        c.setTimerDuration(1_000)
        c.startTimer()
        assertEquals(at("2026-12-22T07:00:01Z"), sched.pending[SaatController.TIMER_KEY])
    }

    @Test fun focusCyclesAndCountsWork() {
        val sched = FakeScheduler()
        val c = SaatController(MemFiles(), sched, FixedClock(Instant.parse("2026-12-22T07:00:00Z")), { TimeZone.UTC })
        c.startFocus()
        assertEquals(at("2026-12-22T07:25:00Z"), sched.pending[SaatController.FOCUS_KEY])
        c.onFired(SaatController.FOCUS_KEY, "")
        assertEquals(org.ats.clock.core.FocusPhase.BREAK, c.focus.value.phase)
        assertEquals(25 * 60_000L, c.focusToday())
        assertEquals("Mola zamanı", c.ringing.value?.label)
        c.dismiss()
        c.skipFocusPhase()
        assertEquals(org.ats.clock.core.FocusPhase.WORK, c.focus.value.phase)
        assertEquals(2, c.focus.value.round)
    }
}
