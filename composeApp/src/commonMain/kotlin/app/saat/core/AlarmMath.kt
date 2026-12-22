package app.saat.core

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus

object AlarmMath {
    /** [now] anından kesinlikle sonraki ilk çalma anı. */
    fun nextOccurrence(alarm: Alarm, now: LocalDateTime): LocalDateTime {
        val time = LocalTime(alarm.hour, alarm.minute)
        var date = now.date
        repeat(8) {
            val candidate = LocalDateTime(date, time)
            val dayOk = alarm.days.isEmpty() || date.dayOfWeek.isoDayNumber in alarm.days
            if (dayOk && candidate > now) return candidate
            date = date.plus(1, DateTimeUnit.DAY)
        }
        error("Geçersiz gün listesi: ${alarm.days}")
    }
}

object Format {
    private val shortDays = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    val dayLetters = listOf("P", "S", "Ç", "P", "C", "C", "P")

    fun two(n: Int) = n.toString().padStart(2, '0')
    fun time(hour: Int, minute: Int) = "${two(hour)}:${two(minute)}"

    fun days(days: Set<Int>): String = when {
        days.isEmpty() -> "Bir kez"
        days.size == 7 -> "Her gün"
        days == setOf(1, 2, 3, 4, 5) -> "Hafta içi"
        days == setOf(6, 7) -> "Hafta sonu"
        else -> days.sorted().joinToString(", ") { shortDays[it - 1] }
    }

    /** "7 sa 12 dk sonra" gibi. */
    fun remaining(ms: Long): String {
        val totalMin = (ms + 59_999) / 60_000
        val d = totalMin / (24 * 60)
        val h = (totalMin / 60) % 24
        val m = totalMin % 60
        return buildString {
            if (d > 0) append("$d gün ")
            if (h > 0) append("$h sa ")
            if (m > 0 || (d == 0L && h == 0L)) append("$m dk ")
            append("sonra")
        }
    }

    /** "18 saat 49 dakika" gibi, ana başlık için. */
    fun remainingLong(ms: Long): String {
        val totalMin = (ms + 59_999) / 60_000
        val d = totalMin / (24 * 60)
        val h = (totalMin / 60) % 24
        val m = totalMin % 60
        if (totalMin <= 1) return "1 dakikadan kısa sürede"
        return listOfNotNull(
            d.takeIf { it > 0 }?.let { "$it gün" },
            h.takeIf { it > 0 }?.let { "$it saat" },
            m.takeIf { it > 0 && d == 0L }?.let { "$it dakika" },
        ).joinToString(" ") + " içinde"
    }

    private val months = listOf("Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara")

    /** "23 Ara Çar 06:56" */
    fun dateTime(t: kotlinx.datetime.LocalDateTime): String =
        "${t.dayOfMonth} ${months[t.monthNumber - 1]} ${shortDays[t.dayOfWeek.ordinal]} ${time(t.hour, t.minute)}"

    /** Kronometre: 01:23.45 veya 1:01:23.45 */
    /** "Çar 06:56" */
    fun dayTime(t: kotlinx.datetime.LocalDateTime): String =
        "${shortDays[t.dayOfWeek.ordinal]} ${time(t.hour, t.minute)}"

    fun stopwatch(ms: Long): String {
        val cs = (ms / 10) % 100
        val s = (ms / 1000) % 60
        val m = (ms / 60_000) % 60
        val h = ms / 3_600_000
        val base = "${two(m.toInt())}:${two(s.toInt())}.${two(cs.toInt())}"
        return if (h > 0) "$h:$base" else base
    }

    /** Zamanlayıcı: 04:59 veya 1:04:59 (yukarı yuvarlar). */
    fun countdown(ms: Long): String {
        val total = (ms.coerceAtLeast(0) + 999) / 1000
        val s = total % 60
        val m = (total / 60) % 60
        val h = total / 3600
        return if (h > 0) "$h:${two(m.toInt())}:${two(s.toInt())}" else "${two(m.toInt())}:${two(s.toInt())}"
    }
}
