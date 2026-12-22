package org.ats.clock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

/** AlarmManager zamanı gelince bunu çağırır. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_FIRE) return
        val key = intent.getIntExtra(EXTRA_KEY, -1)
        if (key < 0) return
        val label = intent.getStringExtra(EXTRA_LABEL).orEmpty()
        SaatApplication.controller.onFired(key, label)
        RingService.start(context)
        Widgets.updateAll(context)
    }

    companion object {
        const val ACTION_FIRE = "org.ats.clock.FIRE"
        const val EXTRA_KEY = "key"
        const val EXTRA_LABEL = "label"
    }
}

/** Telefon yeniden başlayınca, saat/dilim değişince ya da uygulama güncellenince alarmları yeniden kurar. */
class RescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in ACTIONS) return
        SaatApplication.controller.rescheduleAll()
        Widgets.updateAll(context)
    }

    private companion object {
        val ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED",
        )
    }
}

internal fun Context.startForegroundServiceCompat(intent: Intent) {
    try {
        ContextCompat.startForegroundService(this, intent)
    } catch (e: IllegalStateException) {
        // Android 12+: arka plandan servis başlatma reddedilirse (ör. tam zamanlı alarm izni yoksa).
        android.util.Log.w("Saat", "Servis başlatılamadı", e)
    }
}
