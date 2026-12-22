package org.ats.clock

import org.ats.clock.core.t
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.net.Uri
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat

/**
 * Alarm çalarken ön planda çalışan servis: sesi çalar, titretir, kilit ekranına tam ekran bildirim gönderir.
 * Çalma durumu SaatController.ringing'dedir; o null olunca servis kendini kapatır.
 */
class RingService : Service() {
    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var volume = 1f
    private val volumeStep = object : Runnable {
        override fun run() {
            val p = player ?: return
            volume = (volume + 1f / 30f).coerceAtMost(1f)
            runCatching { p.setVolume(volume, volume) }
            if (volume < 1f) handler.postDelayed(this, 1_000)
        }
    }
    private val handler = Handler(Looper.getMainLooper())
    private val timeout = Runnable { finish(snooze = false) }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val controller = SaatApplication.controller
        when (intent?.action) {
            ACTION_SNOOZE -> finish(snooze = true)
            ACTION_DISMISS -> finish(snooze = false)
            else -> {
                val info = controller.ringing.value
                if (info == null) { stopSelf(); return START_NOT_STICKY }
                val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK else 0
                ServiceCompat.startForeground(this, NOTIFICATION_ID, buildNotification(info.label, info.key), type)
                wakeScreen()
                showRingScreen()
                startSound(info.ringtoneUri, controller.settings.value.gradualVolume)
                if (info.vibrate) startVibration()
                handler.removeCallbacks(timeout)
                handler.postDelayed(timeout, controller.settings.value.ringMinutes * 60_000L)
            }
        }
        return START_NOT_STICKY
    }

    private fun finish(snooze: Boolean) {
        val controller = SaatApplication.controller
        if (snooze) controller.snooze() else controller.dismiss()
        stopAll()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopAll()
        super.onDestroy()
    }

    /** Ekranı uyandırır (özellikle Android 7 ve öncesinde tam ekran bildirim için gerekli). */
    @Suppress("DEPRECATION")
    private fun wakeScreen() {
        if (wakeLock?.isHeld == true) return
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(
            PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP or PowerManager.ON_AFTER_RELEASE,
            "saat:ring",
        ).apply { acquire(60_000) }
    }

    /**
     * Çalma ekranını doğrudan açmayı dener. Android 9 ve öncesinde her zaman çalışır;
     * 10+ sürümlerde arka plandan engellenir, o zaman tam ekran bildirim devreye girer.
     */
    private fun showRingScreen() {
        runCatching {
            startActivity(
                Intent(this, RingActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)
            )
        }
    }

    private fun stopAll() {
        handler.removeCallbacks(timeout)
        handler.removeCallbacks(volumeStep)
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        runCatching { player?.stop() }
        player?.release()
        player = null
        vibrator?.cancel()
        vibrator = null
    }

    private fun startSound(customUri: String?, gradual: Boolean) {
        if (player != null) return
        val custom = customUri?.let(Uri::parse)
        if (custom != null && tryPlay(custom, gradual)) return
        val uri = RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: return
        tryPlay(uri, gradual)
    }

    private fun tryPlay(uri: Uri, gradual: Boolean): Boolean {
        volume = if (gradual) 0.05f else 1f
        player = runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@RingService, uri)
                isLooping = true
                setVolume(volume, volume)
                prepare()
                start()
            }
        }.getOrNull()
        if (player != null && gradual) handler.postDelayed(volumeStep, 1_000)
        return player != null
    }

    @Suppress("DEPRECATION")
    private fun startVibration() {
        val v = if (Build.VERSION.SDK_INT >= 31) {
            getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        if (!v.hasVibrator()) return
        val pattern = longArrayOf(0, 800, 700)
        if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createWaveform(pattern, 0)) else v.vibrate(pattern, 0)
        vibrator = v
    }

    private fun buildNotification(label: String, key: Int): Notification {
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or SaatApplication.immutableFlag()
        val full = PendingIntent.getActivity(
            this, 0, Intent(this, RingActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), flags,
        )
        fun action(a: String, code: Int) =
            PendingIntent.getService(this, code, Intent(this, RingService::class.java).setAction(a), flags)

        return NotificationCompat.Builder(this, SaatApplication.CHANNEL_ALARM)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(t(label))
            .setContentText("Saat")
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setFullScreenIntent(full, true)
            .setContentIntent(full)
            .apply { if (key > 0) addAction(0, t("Ertele"), action(ACTION_SNOOZE, 1)) }
            .apply {
                // İşlem sorusu açıksa bildirimden kapatılamaz; soru çalma ekranında çözülür.
                val math = key > 0 && SaatApplication.controller.alarms.value.firstOrNull { it.id == key }?.mathChallenge == true
                if (!math) addAction(0, t(if (key > 0) "Alarmı kapat" else "Kapat"), action(ACTION_DISMISS, 2))
            }
            .build()
    }

    companion object {
        const val ACTION_SNOOZE = "org.ats.clock.SNOOZE"
        const val ACTION_DISMISS = "org.ats.clock.DISMISS"
        private const val NOTIFICATION_ID = 42

        fun start(context: Context) = context.startForegroundServiceCompat(Intent(context, RingService::class.java))

        fun send(context: Context, action: String) {
            context.startService(Intent(context, RingService::class.java).setAction(action))
        }
    }
}
