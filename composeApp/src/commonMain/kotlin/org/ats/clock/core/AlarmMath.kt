package org.ats.clock.core

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus

object AlarmMath {
    /** [now] anından kesinlikle sonraki ilk çalma anı. */
    fun nextOccurrence(alarm: Alarm, now: LocalDateTime): LocalDateTime {
        val time = LocalTime(alarm.hour, alarm.minute)
        // Yeniden açılmayı bekleyen alarm o günden önce çalmaz.
        val reopen = alarm.reopenOn?.let { runCatching { kotlinx.datetime.LocalDate.parse(it) }.getOrNull() }
        var date = if (reopen != null && reopen > now.date) reopen else now.date
        repeat(8) {
            val candidate = LocalDateTime(date, time)
            val dayOk = alarm.days.isEmpty() || date.dayOfWeek.isoDayNumber in alarm.days
            if (dayOk && candidate > now) return candidate
            date = date.plus(1, DateTimeUnit.DAY)
        }
        error("Geçersiz gün listesi: ${alarm.days}")
    }

    /**
     * Kapatılan alarm için önerilen yeniden açılma günü: her gün çalan ya da tek seferlik alarmda
     * yarın; belirli günlerde çalanda bugünden sonraki ilk tekrar günü.
     */
    fun reopenDate(alarm: Alarm, today: kotlinx.datetime.LocalDate): kotlinx.datetime.LocalDate {
        if (alarm.days.isEmpty() || alarm.days.size == 7) return today.plus(1, DateTimeUnit.DAY)
        var d = today.plus(1, DateTimeUnit.DAY)
        repeat(7) {
            if (d.dayOfWeek.isoDayNumber in alarm.days) return d
            d = d.plus(1, DateTimeUnit.DAY)
        }
        return today.plus(1, DateTimeUnit.DAY)
    }
}

object Format {
    private val shortDaysByLang = mapOf(
        Language.TR to listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"),
        Language.EN to listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
        Language.FR to listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"),
        Language.ES to listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"),
        Language.DE to listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"),
    )
    private val longDaysByLang = mapOf(
        Language.TR to listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar"),
        Language.EN to listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"),
        Language.FR to listOf("lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche"),
        Language.ES to listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo"),
        Language.DE to listOf("Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag", "Sonntag"),
    )

    /** Uzun gün adı (ISO: 1 = Pazartesi). */
    fun dayName(isoDay: Int): String = longDaysByLang.getValue(I18n.language)[isoDay - 1]

    private val lettersByLang = mapOf(
        Language.TR to listOf("P", "S", "Ç", "P", "C", "C", "P"),
        Language.EN to listOf("M", "T", "W", "T", "F", "S", "S"),
        Language.FR to listOf("L", "M", "M", "J", "V", "S", "D"),
        Language.ES to listOf("L", "M", "X", "J", "V", "S", "D"),
        Language.DE to listOf("M", "D", "M", "D", "F", "S", "S"),
    )
    private val monthsByLang = mapOf(
        Language.TR to listOf("Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"),
        Language.EN to listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"),
        Language.FR to listOf("janv.", "févr.", "mars", "avr.", "mai", "juin", "juil.", "août", "sept.", "oct.", "nov.", "déc."),
        Language.ES to listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"),
        Language.DE to listOf("Jan.", "Feb.", "März", "Apr.", "Mai", "Juni", "Juli", "Aug.", "Sep.", "Okt.", "Nov.", "Dez."),
    )
    private val shortDays get() = shortDaysByLang.getValue(I18n.language)
    private val months get() = monthsByLang.getValue(I18n.language)
    val dayLetters: List<String> get() = lettersByLang.getValue(I18n.language)

    fun two(n: Int) = n.toString().padStart(2, '0')
    /** Günün saati: bölge ayarına göre "06.56" ya da "06:56". Süreler (kronometre, zamanlayıcı) hep ":" kullanır. */
    fun time(hour: Int, minute: Int): String = timeParts(hour, minute).let { (main, suffix) -> if (suffix == null) main else "$main $suffix" }

    /** Saat ve (12 saatlik düzende) ÖÖ/ÖS eki ayrı: büyük yazılarda ek küçük gösterilir. */
    fun timeParts(hour: Int, minute: Int): Pair<String, String?> {
        val sep = I18n.timeSeparator
        if (!I18n.use12h) return "${two(hour)}$sep${two(minute)}" to null
        val h12 = (hour + 11) % 12 + 1
        return "$h12$sep${two(minute)}" to t(if (hour < 12) "ÖÖ" else "ÖS")
    }

    fun days(days: Set<Int>): String = when {
        days.isEmpty() -> t("Bir kez")
        days.size == 7 -> t("Her gün")
        days == setOf(1, 2, 3, 4, 5) -> t("Hafta içi")
        days == setOf(6, 7) -> t("Hafta sonu")
        else -> days.sorted().joinToString(", ") { shortDays[it - 1] }
    }

    /** "1 sa 2 dk sonra" gibi. */
    fun remaining(ms: Long): String {
        val totalMin = (ms + 59_999) / 60_000
        val d = totalMin / (24 * 60)
        val h = (totalMin / 60) % 24
        val m = totalMin % 60
        val parts = buildList {
            if (d > 0) add(t("{0} gün", d))
            if (h > 0) add(t("{0} sa", h))
            if (m > 0 || (d == 0L && h == 0L)) add(t("{0} dk", m))
        }
        return t("{0} sonra", parts.joinToString(" "))
    }

    private fun plural(n: Long, one: String, other: String) = if (n == 1L) t(one) else t(other, n)

    /** "18 saat 49 dakika" gibi; bir dakikadan azsa null. */
    fun durationLong(ms: Long): String? {
        val totalMin = (ms + 59_999) / 60_000
        if (totalMin <= 1) return null
        val d = totalMin / (24 * 60)
        val h = (totalMin / 60) % 24
        val m = totalMin % 60
        return listOfNotNull(
            d.takeIf { it > 0 }?.let { plural(it, "1 gün", "{0} gün") },
            h.takeIf { it > 0 }?.let { plural(it, "1 saat", "{0} saat") },
            m.takeIf { it > 0 && d == 0L }?.let { plural(it, "1 dakika", "{0} dakika") },
        ).joinToString(" ")
    }

    /** "18 saat 49 dakika içinde" */
    fun remainingLong(ms: Long): String =
        durationLong(ms)?.let { t("{0} içinde", it) } ?: t("1 dakikadan kısa sürede")

    /** "23 Ara Çar 06:56" (dile göre sıralanır). */
    fun dateTime(t: kotlinx.datetime.LocalDateTime): String {
        val day = shortDays[t.dayOfWeek.ordinal]
        val month = months[t.monthNumber - 1]
        val clock = time(t.hour, t.minute)
        return when (I18n.language) {
            Language.TR -> "${t.dayOfMonth} $month $day $clock"
            Language.DE -> "$day, ${t.dayOfMonth}. $month $clock"
            Language.EN -> "$day, $month ${t.dayOfMonth} $clock"
            else -> "$day ${t.dayOfMonth} $month $clock"
        }
    }

    /** "Çar 06:56" */
    fun dayTime(t: kotlinx.datetime.LocalDateTime): String =
        "${shortDays[t.dayOfWeek.ordinal]} ${time(t.hour, t.minute)}"

    /** Kronometre: 01:23.45 veya 1:01:23.45 */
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
