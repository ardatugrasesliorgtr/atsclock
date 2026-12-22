package org.ats.clock

import org.ats.clock.core.t
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.ats.clock.core.AlarmScheduler
import org.ats.clock.core.FileStore
import org.ats.clock.core.SaatController
import org.ats.clock.core.PlatformActions
import org.ats.clock.ui.RingScreen
import org.ats.clock.ui.rememberRingImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.awt.FileDialog
import java.awt.Frame
import org.ats.clock.ui.SaatApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.awt.Toolkit
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Veri klasörü: Linux'ta XDG (~/.local/share/saat), Windows'ta %APPDATA%\Saat. */
class DesktopFileStore(private val dir: File) : FileStore {
    init { dir.mkdirs() }
    override fun read(name: String): String? = File(dir, name).takeIf { it.exists() }?.readText()
    override fun write(name: String, text: String) {
        val tmp = File(dir, "$name.tmp")
        tmp.writeText(text)
        Files.move(tmp.toPath(), File(dir, name).toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }
    override fun readBytes(name: String): ByteArray? = File(dir, name).takeIf { it.exists() }?.readBytes()
    override fun writeBytes(name: String, bytes: ByteArray) = File(dir, name).writeBytes(bytes)
    override fun delete(name: String) { File(dir, name).delete() }

    companion object {
        fun default(): DesktopFileStore {
            if (isWindows) System.getenv("APPDATA")?.takeIf { it.isNotBlank() }?.let { return DesktopFileStore(File(it, "Saat")) }
            val base = System.getenv("XDG_DATA_HOME")?.takeIf { it.isNotBlank() }
                ?: (System.getProperty("user.home") + "/.local/share")
            return DesktopFileStore(File(base, "saat"))
        }
    }
}

val isWindows = System.getProperty("os.name").orEmpty().startsWith("Windows")

/**
 * Alarm sesi: sistemin "bip"i çoğu Linux masaüstünde sessiz olduğundan ses kartına
 * doğrudan iki tonlu kısa bir melodi yazılır. Ses aygıtı yoksa sistem bip'ine düşer.
 */
object AlarmTone {
    private val pcm: ByteArray by lazy {
        val rate = 44_100
        val out = java.io.ByteArrayOutputStream()
        fun tone(freq: Double, ms: Int, volume: Double) {
            val n = rate * ms / 1000
            for (i in 0 until n) {
                // Kısa giriş/çıkış: tık sesi olmasın.
                val env = minOf(1.0, i / 400.0, (n - i) / 400.0)
                val v = (kotlin.math.sin(2 * Math.PI * freq * i / rate) * volume * env * Short.MAX_VALUE).toInt()
                out.write(v and 0xFF); out.write((v shr 8) and 0xFF)
            }
        }
        fun rest(ms: Int) = repeat(rate * ms / 1000 * 2) { out.write(0) }
        repeat(2) { tone(880.0, 160, 0.5); rest(70); tone(1175.0, 160, 0.5); rest(70) }
        rest(400)
        out.toByteArray()
    }

    /** Bir tur çalar (~1,3 sn), bitene kadar bekler. */
    fun playOnce() {
        val ok = runCatching {
            val fmt = javax.sound.sampled.AudioFormat(44_100f, 16, 1, true, false)
            javax.sound.sampled.AudioSystem.getSourceDataLine(fmt).use { line ->
                line.open(fmt); line.start(); line.write(pcm, 0, pcm.size); line.drain()
            }
        }.isSuccess
        if (!ok) { Toolkit.getDefaultToolkit().beep(); Thread.sleep(1_000) }
    }
}

/**
 * Uygulama açıkken çalışan basit zamanlayıcı.
 * Sınırlama: Pencere kapalıyken alarm çalmaz (ileride: sistem tepsisi + otomatik başlatma).
 */
class DesktopScheduler(scope: CoroutineScope) : AlarmScheduler {
    private val pending = java.util.concurrent.ConcurrentHashMap<Int, Pair<Long, String>>()
    var onFire: (key: Int, label: String) -> Unit = { _, _ -> }

    init {
        scope.launch {
            while (isActive) {
                delay(500)
                val now = System.currentTimeMillis()
                pending.entries.filter { it.value.first <= now }.forEach { (key, v) ->
                    pending.remove(key)
                    onFire(key, v.second)
                }
            }
        }
    }

    override fun set(key: Int, triggerAtMillis: Long, label: String) { pending[key] = triggerAtMillis to label }
    override fun cancel(key: Int) { pending.remove(key) }
}

/** Masaüstünde izin sistemi yok; resim için masaüstünün dosya seçicisi açılır. */
class DesktopPlatform : PlatformActions {
    override val refreshTick: StateFlow<Int> = MutableStateFlow(0)
    override fun openUrl(url: String) {
        runCatching {
            val d = java.awt.Desktop.getDesktop()
            if (url.startsWith("mailto:")) d.mail(java.net.URI(url)) else d.browse(java.net.URI(url))
        }.onFailure {
            // Masaüstü API'si yoksa (bazı Linux masaüstleri) xdg-open dene.
            runCatching { ProcessBuilder(if (isWindows) listOf("rundll32", "url.dll,FileProtocolHandler", url) else listOf("xdg-open", url)).start() }
        }
    }
    override fun pickImage(onResult: (ByteArray?) -> Unit) {
        val dialog = FileDialog(null as Frame?, t("Arka plan resmi seç"), FileDialog.LOAD).apply {
            setFilenameFilter { _, name -> name.lowercase().substringAfterLast('.') in setOf("png", "jpg", "jpeg", "webp") }
            isVisible = true
        }
        val file = dialog.file?.let { File(dialog.directory, it) }
        onResult(file?.takeIf { it.length() < 20_000_000 }?.readBytes())
    }
}

fun main() {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    val scheduler = DesktopScheduler(scope)
    val controller = SaatController(DesktopFileStore.default(), scheduler)
    scheduler.onFire = controller::onFired
    controller.rescheduleAll()
    val platform = DesktopPlatform()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Saat",
            icon = androidx.compose.ui.res.painterResource("saat.png"),
            state = rememberWindowState(width = 440.dp, height = 860.dp),
        ) {
            SaatApp(controller, platform)
        }

        val ringing by controller.ringing.collectAsState()
        val settings by controller.settings.collectAsState()
        ringing?.let { info ->
            Window(
                // İşlem sorulu alarm pencere kapatılarak susturulamaz: kapatmak ertelemek sayılır.
                onCloseRequest = { if (info.mathChallenge) controller.snooze() else controller.dismiss() },
                title = "Saat — " + t(info.label),
                icon = androidx.compose.ui.res.painterResource("saat.png"),
                alwaysOnTop = true,
                state = remember(info) { androidx.compose.ui.window.WindowState(width = 420.dp, height = 680.dp) },
            ) {
                RingScreen(info, settings, rememberRingImage(controller), controller::now, controller::snooze, controller::dismiss)
            }
            LaunchedEffect(info) {
                val until = System.currentTimeMillis() + settings.ringMinutes * 60_000L
                while (System.currentTimeMillis() < until) {
                    kotlinx.coroutines.withContext(Dispatchers.IO) { AlarmTone.playOnce() }
                }
                controller.dismiss()
            }
        }
    }
}
