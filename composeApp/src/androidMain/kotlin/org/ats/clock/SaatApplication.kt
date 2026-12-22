package org.ats.clock

import org.ats.clock.core.t
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.ats.clock.core.AlarmScheduler
import org.ats.clock.core.FileStore
import org.ats.clock.core.SaatController
import java.io.File
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class SaatApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        controller = SaatController(AndroidFileStore(filesDir), AndroidAlarmScheduler(this))
        createChannels(this)
        // Alarmlar ya da ayarlar değişince ana ekran widget'larını yenile.
        MainScope().launch {
            combine(controller.alarms, controller.settings) { _, _ -> }.collect { Widgets.updateAll(this@SaatApplication) }
        }
    }

    companion object {
        /** Basit servis bulucu: Activity, Service ve alıcılar aynı durumu paylaşır. */
        lateinit var controller: SaatController
            private set

        const val CHANNEL_ALARM = "alarm"

        fun createChannels(context: Context) {
            if (Build.VERSION.SDK_INT < 26) return
            val nm = context.getSystemService(NotificationManager::class.java)
            val ch = NotificationChannel(CHANNEL_ALARM, t("Çalan alarmlar"), NotificationManager.IMPORTANCE_HIGH).apply {
                description = t("Alarm ve zamanlayıcı çalarken gösterilir")
                setSound(null, null) // Sesi RingService çalar.
                enableVibration(false)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannel(ch)
        }

        fun immutableFlag(): Int = if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0
    }
}

class AndroidFileStore(private val dir: File) : FileStore {
    override fun read(name: String): String? = File(dir, name).takeIf { it.exists() }?.readText()
    override fun write(name: String, text: String) {
        val tmp = File(dir, "$name.tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(File(dir, name))) {
            File(dir, name).writeText(text)
            tmp.delete()
        }
    }
    override fun readBytes(name: String): ByteArray? = File(dir, name).takeIf { it.exists() }?.readBytes()
    override fun writeBytes(name: String, bytes: ByteArray) = File(dir, name).writeBytes(bytes)
    override fun delete(name: String) { File(dir, name).delete() }
}

class AndroidAlarmScheduler(private val context: Context) : AlarmScheduler {
    private val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun set(key: Int, triggerAtMillis: Long, label: String) {
        val fire = firePending(key, label)
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            // İzin geri alınmışsa: dakikalar içinde sapabilir ama yine de çalar.
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, fire)
            return
        }
        val show = PendingIntent.getActivity(
            context, key, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or SaatApplication.immutableFlag(),
        )
        // setAlarmClock: Doze'u deler, durum çubuğunda alarm simgesi gösterir. API 21+.
        am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMillis, show), fire)
    }

    override fun cancel(key: Int) {
        am.cancel(firePending(key, ""))
    }

    private fun firePending(key: Int, label: String): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java)
            .setAction(AlarmReceiver.ACTION_FIRE)
            .putExtra(AlarmReceiver.EXTRA_KEY, key)
            .putExtra(AlarmReceiver.EXTRA_LABEL, label)
        return PendingIntent.getBroadcast(
            context, key, intent, PendingIntent.FLAG_UPDATE_CURRENT or SaatApplication.immutableFlag(),
        )
    }
}
