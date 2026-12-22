package org.ats.clock

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.drawable.Icon
import android.os.Build
import android.widget.RemoteViews
import org.ats.clock.core.Format
import org.ats.clock.core.t
import org.ats.clock.core.I18n
import org.ats.clock.core.widgetStyle
import org.ats.clock.core.ThemeMode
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
    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        fun ids(cls: Class<*>) = manager.getAppWidgetIds(ComponentName(context, cls))
        val clockIds = ids(ClockWidget::class.java)
        val nextIds = ids(NextAlarmWidget::class.java)
        val analogIds = ids(AnalogClockWidget::class.java)
        val digitalIds = ids(DigitalClockWidget::class.java)
        if (clockIds.isEmpty() && nextIds.isEmpty() && analogIds.isEmpty() && digitalIds.isEmpty()) return

        val controller = SaatApplication.controller
        val settings = controller.settings.value
        val dark = when (settings.theme) {
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM ->
                (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            else -> true
        }
        val st = widgetStyle(settings, dark)
        val text = st.text.toInt()
        val muted = st.muted.toInt()
        val chip = if (st.lightInk) R.drawable.widget_chip_dark else R.drawable.widget_chip_light

        val next = controller.nextAlarm()
        val tz = TimeZone.currentSystemDefault()
        val whenText = next?.let { (_, at) -> Format.dayTime(Instant.fromEpochMilliseconds(at).toLocalDateTime(tz)) }
        val label = next?.first?.label?.takeIf { it.isNotBlank() }

        val open = PendingIntent.getActivity(
            context, 100, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or SaatApplication.immutableFlag(),
        )

        // Saat yazımı: Türkiye "06.56", evrensel "06:56".
        // Saat düzeni sistemden değil uygulamanın ayarından gelir: iki biçime de aynı kalıp yazılır.
        val sep = I18n.timeSeparator
        fun RemoteViews.clockFormat(seconds: Boolean = false) {
            val pattern = buildString {
                append(if (I18n.use12h) "h${sep}mm" else "HH${sep}mm")
                if (seconds) append("${sep}ss")
                if (I18n.use12h) append(" a")
            }
            setCharSequence(R.id.time, "setFormat24Hour", pattern)
            setCharSequence(R.id.time, "setFormat12Hour", pattern)
        }

        /** Zemin: beyaz şekli istenen renge boya, saydamlığı uygula. */
        fun RemoteViews.background() {
            setInt(R.id.bg, "setColorFilter", (st.bg or 0xFF000000).toInt())
            setInt(R.id.bg, "setImageAlpha", st.alpha)
            setOnClickPendingIntent(R.id.root, open)
        }

        for (id in clockIds) {
            val v = RemoteViews(context.packageName, R.layout.widget_clock)
            v.background()
            v.setInt(R.id.alarm_row, "setBackgroundResource", chip)
            v.setTextColor(R.id.time, text)
            v.clockFormat()
            v.setTextColor(R.id.date, muted)
            v.setTextColor(R.id.alarm_text, text)
            v.setInt(R.id.alarm_icon, "setColorFilter", st.accent.toInt())
            v.setTextViewText(R.id.alarm_text, whenText?.let { if (label != null) "$it · $label" else it } ?: t("Alarm yok"))
            manager.updateAppWidget(id, v)
        }
        val dial = if (analogIds.isNotEmpty()) DialBitmap.draw(context, settings.dialStyle, st) else null
        for (id in analogIds) {
            // Android 12 öncesinde ibreler koddan değiştirilemez: zemine göre açık ya da koyu takım seçilir.
            val v = RemoteViews(context.packageName, if (st.lightInk) R.layout.widget_analog_dark else R.layout.widget_analog_light)
            v.background()
            if (dial != null) v.setImageViewBitmap(R.id.dial, dial)
            if (Build.VERSION.SDK_INT >= 31) {
                fun hand(setter: String, tint: String, show: Boolean, res: Int, color: Long) {
                    v.setIcon(R.id.clock, setter, Icon.createWithResource(context, if (show) res else R.drawable.analog_blank))
                    v.setColorStateList(R.id.clock, tint, ColorStateList.valueOf(color.toInt()))
                }
                hand("setHourHand", "setHourHandTintList", settings.showHourHand, R.drawable.analog_hour_dark, st.hourHand)
                hand("setMinuteHand", "setMinuteHandTintList", settings.showMinuteHand, R.drawable.analog_minute_dark, st.minuteHand)
                // Saniye ibresi yalnızca istenirse eklenir; yoksa saat saniyede bir yeniden çizilmez.
                if (settings.showSecondHand) {
                    hand("setSecondHand", "setSecondHandTintList", true, R.drawable.analog_second, st.secondHand)
                }
            }
            manager.updateAppWidget(id, v)
        }
        for (id in digitalIds) {
            val v = RemoteViews(context.packageName, R.layout.widget_digital)
            v.background()
            v.setTextColor(R.id.time, text)
            v.clockFormat(seconds = settings.digitalSeconds)
            // Saniye ya da ÖÖ/ÖS eklenince yazı uzar: 4x2 alana sığsın.
            val size = 64f - (if (settings.digitalSeconds) 16f else 0f) - (if (I18n.use12h) 10f else 0f)
            v.setTextViewTextSize(R.id.time, android.util.TypedValue.COMPLEX_UNIT_SP, size)
            v.setTextColor(R.id.date, muted)
            manager.updateAppWidget(id, v)
        }
        for (id in nextIds) {
            val v = RemoteViews(context.packageName, R.layout.widget_next_alarm)
            v.background()
            v.setInt(R.id.icon_box, "setBackgroundResource", chip)
            v.setInt(R.id.alarm_icon, "setColorFilter", st.accent.toInt())
            v.setTextColor(R.id.alarm_time, text)
            v.setTextColor(R.id.alarm_sub, muted)
            if (next == null) {
                v.setTextViewText(R.id.alarm_time, t("Alarm yok"))
                v.setTextViewText(R.id.alarm_sub, t("Kurmak için dokun"))
            } else {
                val alarm = next.first
                v.setTextViewText(R.id.alarm_time, Format.time(alarm.hour, alarm.minute))
                val day = whenText!!.substringBefore(' ')
                v.setTextViewText(R.id.alarm_sub, listOfNotNull(day, label).joinToString(" · "))
            }
            manager.updateAppWidget(id, v)
        }
    }
}
