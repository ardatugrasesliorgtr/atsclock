package org.ats.clock

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.ats.clock.ui.RingScreen
import org.ats.clock.ui.SaatApp
import org.ats.clock.ui.rememberRingImage

class MainActivity : ComponentActivity() {
    private lateinit var platform: AndroidPlatform

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val controller = SaatApplication.controller
        // Uygulama güncellenmiş ya da izin değişmiş olabilir; kurulu alarmları tazele.
        controller.rescheduleAll()
        platform = AndroidPlatform(this, controller)
        setContent { SaatApp(controller, platform) }
    }

    override fun onResume() {
        super.onResume()
        // Kullanıcı sistem ayarlarından dönmüş olabilir: izin durumlarını yeniden oku.
        platform.refresh()
        SaatApplication.controller.rescheduleAll()
    }
}

/** Kilit ekranının üstünde açılan "alarm çalıyor" ekranı. */
class RingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        showOverLockScreen()
        // Geri tuşu alarmı sessizce kapatmasın; kullanıcı Ertele ya da Kapat'a bassın.
        onBackPressedDispatcher.addCallback(this) { }
        val controller = SaatApplication.controller
        setContent {
            val info by controller.ringing.collectAsState()
            val settings by controller.settings.collectAsState()
            val image = rememberRingImage(controller)
            LaunchedEffect(info) { if (info == null) finish() }
            info?.let {
                RingScreen(
                    it, settings, image, controller::now,
                    onSnooze = { RingService.send(this, RingService.ACTION_SNOOZE) },
                    onDismiss = { RingService.send(this, RingService.ACTION_DISMISS) },
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}
