package app.saat

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.widget.RemoteViews
import app.saat.core.Format
import app.saat.core.MONO_ACCENT
import app.saat.core.ThemeMode
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** Ana ekran widget'ı: büyük saat, tarih ve sonraki alarm. */
class ClockWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = Widgets.updateAll(context)
}

/** Ana ekran widget'ı: yalnızca sonraki alarm. */
class NextAlarmWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = Widgets.updateAll(context)
}

/** Ana ekran widget'ı: analog saat. */
class AnalogClockWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = Widgets.updateAll(context)
}

/** Ana ekran widget'ı: büyük dijital saat ve tarih. */
class DigitalClockWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = Widgets.updateAll(context)
}

/**
 * Widget'ları uygulamanın durumundan çizer. Saat ve tarihi TextClock kendisi günceller;
 * alarm bilgisi alarmlar/ayarlar değişince, alarm çalınca ve yarım saatte bir yenilenir.
 */
object Widgets {
    private data class Palette(val bg: Int, val chip: Int, val text: Int, val muted: Int, val accent: Int)

    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val clockIds = manager.getAppWidgetIds(ComponentName(context, ClockWidget::class.java))
        val nextIds = manager.getAppWidgetIds(ComponentName(context, NextAlarmWidget::class.java))
        val analogIds = manager.getAppWidgetIds(ComponentName(context, AnalogClockWidget::class.java))
        val digitalIds = manager.getAppWidgetIds(ComponentName(context, DigitalClockWidget::class.java))
        if (clockIds.isEmpty() && nextIds.isEmpty() && analogIds.isEmpty() && digitalIds.isEmpty()) return

        val controller = SaatApplication.controller
        val settings = controller.settings.value
        val dark = when (settings.theme) {
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM ->
                (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            else -> true
        }
        val p = if (dark) {
            Palette(R.drawable.widget_bg_dark, R.drawable.widget_chip_dark, 0xFFF5F4EF.toInt(), 0xFFA6A39A.toInt(), 0xFFF5F4EF.toInt())
        } else {
            Palette(R.drawable.widget_bg_light, R.drawable.widget_chip_light, 0xFF141413.toInt(), 0xFF73726C.toInt(), 0xFF141413.toInt())
        }
        val accent = if (settings.accent == MONO_ACCENT) p.accent else settings.accent.toInt()

        val next = controller.nextAlarm()
        val tz = TimeZone.currentSystemDefault()
        val whenText = next?.let { (_, at) -> Format.dayTime(Instant.fromEpochMilliseconds(at).toLocalDateTime(tz)) }
        val label = next?.first?.label?.takeIf { it.isNotBlank() }

        val open = PendingIntent.getActivity(
            context, 100, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or SaatApplication.immutableFlag(),
        )

        for (id in clockIds) {
            val v = RemoteViews(context.packageName, R.layout.widget_clock)
            v.setInt(R.id.root, "setBackgroundResource", p.bg)
            v.setInt(R.id.alarm_row, "setBackgroundResource", p.chip)
            v.setTextColor(R.id.time, p.text)
            v.setTextColor(R.id.date, p.muted)
            v.setTextColor(R.id.alarm_text, p.text)
            v.setInt(R.id.alarm_icon, "setColorFilter", accent)
            v.setTextViewText(R.id.alarm_text, whenText?.let { if (label != null) "$it · $label" else it } ?: "Alarm yok")
            v.setOnClickPendingIntent(R.id.root, open)
            manager.updateAppWidget(id, v)
        }
        for (id in analogIds) {
            val v = RemoteViews(context.packageName, if (dark) R.layout.widget_analog_dark else R.layout.widget_analog_light)
            v.setOnClickPendingIntent(R.id.root, open)
            manager.updateAppWidget(id, v)
        }
        for (id in digitalIds) {
            val v = RemoteViews(context.packageName, R.layout.widget_digital)
            v.setInt(R.id.root, "setBackgroundResource", p.bg)
            v.setTextColor(R.id.time, p.text)
            v.setTextColor(R.id.date, p.muted)
            v.setOnClickPendingIntent(R.id.root, open)
            manager.updateAppWidget(id, v)
        }
        for (id in nextIds) {
            val v = RemoteViews(context.packageName, R.layout.widget_next_alarm)
            v.setInt(R.id.root, "setBackgroundResource", p.bg)
            v.setInt(R.id.icon_box, "setBackgroundResource", p.chip)
            v.setInt(R.id.alarm_icon, "setColorFilter", accent)
            v.setTextColor(R.id.alarm_time, p.text)
            v.setTextColor(R.id.alarm_sub, p.muted)
            if (next == null) {
                v.setTextViewText(R.id.alarm_time, "Alarm yok")
                v.setTextViewText(R.id.alarm_sub, "Kurmak için dokun")
            } else {
                val alarm = next.first
                v.setTextViewText(R.id.alarm_time, Format.time(alarm.hour, alarm.minute))
                val day = whenText!!.substringBefore(' ')
                v.setTextViewText(R.id.alarm_sub, listOfNotNull(day, label).joinToString(" · "))
            }
            v.setOnClickPendingIntent(R.id.root, open)
            manager.updateAppWidget(id, v)
        }
    }
}
