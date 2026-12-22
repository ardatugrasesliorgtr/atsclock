package org.ats.clock

import org.ats.clock.core.t
import android.Manifest
import android.app.AlarmManager
import android.app.Activity
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import org.ats.clock.core.PermissionItem
import org.ats.clock.core.PlatformActions
import org.ats.clock.core.SaatController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.ByteArrayOutputStream

/**
 * Android'e özgü işler: izin durumları ve istekleri, galeri, zil sesi seçici.
 * MainActivity.onCreate içinde oluşturulmalı (sonuç alıcıları o anda kaydedilir).
 */
class AndroidPlatform(
    private val activity: ComponentActivity,
    private val controller: SaatController,
) : PlatformActions {
    private val ctx: Context get() = activity
    private val pkgUri get() = Uri.parse("package:${ctx.packageName}")

    private val tick = MutableStateFlow(0)
    override val refreshTick: StateFlow<Int> = tick

    /** Kullanıcı sistem ayarlarından dönünce çağrılır. */
    fun refresh() { tick.value++ }

    private val notificationLauncher =
        activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // Kalıcı olarak reddedilmişse sistem penceresi açılmaz; ayarlara yönlendir.
            if (!granted) openNotificationSettings()
            refresh()
        }

    private var imageCallback: ((ByteArray?) -> Unit)? = null
    private val imageLauncher =
        activity.registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            val bytes = uri?.let { loadScaledJpeg(it) }
            val cb = imageCallback ?: { b: ByteArray? -> if (b != null) controller.setRingImage(b) }
            imageCallback = null
            cb(bytes)
        }

    private var ringtoneCallback: ((String?, String?) -> Unit)? = null
    private val ringtoneLauncher =
        activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK) return@registerForActivityResult
            val uri = result.data?.let {
                IntentCompat.getParcelableExtra(it, RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            }
            val isDefault = uri == null || uri == Settings.System.DEFAULT_ALARM_ALERT_URI
            val name = if (isDefault) null else runCatching { RingtoneManager.getRingtone(ctx, uri)?.getTitle(ctx) }.getOrNull()
            ringtoneCallback?.invoke(if (isDefault) null else uri.toString(), name)
            ringtoneCallback = null
        }

    // ---------------- İzinler ----------------

    override fun permissions(): List<PermissionItem> = buildList {
        add(
            PermissionItem(
                "notifications", "Bildirimler",
                "Alarm çalarken ekranda görünmesi ve Ertele/Kapat düğmeleri için.",
                NotificationManagerCompat.from(ctx).areNotificationsEnabled(),
            )
        )
        if (Build.VERSION.SDK_INT >= 31) {
            val am = ctx.getSystemService(AlarmManager::class.java)
            add(
                PermissionItem(
                    "exact", "Tam zamanında alarm",
                    "Alarmın dakikası dakikasına çalması için.",
                    am.canScheduleExactAlarms(),
                )
            )
        }
        if (Build.VERSION.SDK_INT >= 34) {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            add(
                PermissionItem(
                    "fullscreen", "Tam ekran alarm",
                    "Ekran kapalı ya da kilitliyken alarmın ekranı açıp tam ekran görünmesi için.",
                    nm.canUseFullScreenIntent(),
                )
            )
        }
        if (Build.VERSION.SDK_INT >= 23) {
            val pm = ctx.getSystemService(PowerManager::class.java)
            add(
                PermissionItem(
                    "battery", "Pil optimizasyonunu kapat",
                    "Sistemin uygulamayı uyutup alarmı geciktirmemesi için.",
                    pm.isIgnoringBatteryOptimizations(ctx.packageName),
                )
            )
        }
        if (Build.MANUFACTURER.lowercase() in aggressiveMakers) {
            add(
                PermissionItem(
                    "autostart", "Otomatik başlatma",
                    t(
                        "{0} telefonlarda uygulamalar arka planda kapatılabiliyor. Açılan ekranda Saat için 'Otomatik başlat'ı aç. (Durumu sistem bildirmiyor.)",
                        Build.MANUFACTURER,
                    ),
                    null,
                )
            )
        }
    }

    override fun requestPermission(id: String) {
        when (id) {
            "notifications" -> {
                val needsRuntime = Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                if (needsRuntime) notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) else openNotificationSettings()
            }
            "exact" -> if (Build.VERSION.SDK_INT >= 31) open(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkgUri))
            "fullscreen" -> if (Build.VERSION.SDK_INT >= 34) open(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, pkgUri))
            "battery" -> if (Build.VERSION.SDK_INT >= 23) {
                @Suppress("BatteryLife") // Alarm uygulaması: güvenilir çalma için gerekli.
                val direct = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkgUri)
                if (!tryStart(direct)) open(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
            "autostart" -> {
                val miui = Intent().setComponent(
                    ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")
                )
                if (!tryStart(miui)) openAppDetails()
            }
        }
    }

    private fun openNotificationSettings() {
        val i = if (Build.VERSION.SDK_INT >= 26) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri)
        }
        open(i)
    }

    private fun openAppDetails() { tryStart(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri)) }

    /** Açılamazsa uygulama bilgileri ekranına düşer. */
    private fun open(intent: Intent) { if (!tryStart(intent)) openAppDetails() }

    private fun tryStart(intent: Intent): Boolean =
        runCatching { activity.startActivity(intent); true }.getOrDefault(false)

    // ---------------- Galeri ----------------

    override fun pickImage(onResult: (ByteArray?) -> Unit) {
        imageCallback = onResult
        runCatching { imageLauncher.launch("image/*") }.onFailure { imageCallback = null; onResult(null) }
    }

    /** Büyük fotoğrafları bellek dostu boyuta (en uzun kenar ~1600 px) küçültüp JPEG olarak saklar. */
    private fun loadScaledJpeg(uri: Uri): ByteArray? = runCatching {
        val resolver = ctx.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1600) sample *= 2
        val raw = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null
        // Telefonlar dik fotoğrafı çoğu zaman yatık kaydedip yönü EXIF etiketine yazar; onu uygula.
        val orientation = resolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL
        val matrix = Matrix().apply {
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> { postRotate(90f); postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_TRANSVERSE -> { postRotate(270f); postScale(-1f, 1f) }
            }
        }
        val bmp = if (matrix.isIdentity) raw else {
            Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true).also { if (it !== raw) raw.recycle() }
        }
        ByteArrayOutputStream().use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 88, out)
            bmp.recycle()
            out.toByteArray()
        }
    }.getOrNull()

    // ---------------- Zil sesi ----------------

    override val canPickRingtone: Boolean get() = true
    override val hasWidgets: Boolean get() = true
    override val widgetHandsCustomizable: Boolean get() = Build.VERSION.SDK_INT >= 31

    override val canOpenDateSettings: Boolean get() = true
    override fun openDateSettings() {
        runCatching { activity.startActivity(Intent(Settings.ACTION_DATE_SETTINGS)) }
            .onFailure { runCatching { activity.startActivity(Intent(Settings.ACTION_SETTINGS)) } }
    }

    override fun openUrl(url: String) {
        val uri = Uri.parse(url)
        val intent = if (url.startsWith("mailto:")) Intent(Intent.ACTION_SENDTO, uri) else Intent(Intent.ACTION_VIEW, uri)
        runCatching { activity.startActivity(intent) }
    }

    override fun pickRingtone(current: String?, onResult: (uri: String?, name: String?) -> Unit) {
        ringtoneCallback = onResult
        val existing = current?.let(Uri::parse) ?: Settings.System.DEFAULT_ALARM_ALERT_URI
        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existing)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, t("Alarm sesi"))
        runCatching { ringtoneLauncher.launch(intent) }
    }

    private companion object {
        /** Arka plandaki uygulamaları agresif kapattığı bilinen üreticiler. */
        val aggressiveMakers = setOf("xiaomi", "redmi", "poco", "huawei", "honor", "oppo", "vivo", "realme", "oneplus", "meizu", "asus", "letv", "tecno", "infinix")
    }
}
