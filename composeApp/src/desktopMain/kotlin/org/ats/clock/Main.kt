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

/** XDG kurallarına uygun veri klasörü: ~/.local/share/saat */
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
            val base = System.getenv("XDG_DATA_HOME")?.takeIf { it.isNotBlank() }
                ?: (System.getProperty("user.home") + "/.local/share")
            return DesktopFileStore(File(base, "saat"))
        }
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

/** Linux'ta izin sistemi yok; resim için masaüstünün dosya seçicisi açılır. */
class DesktopPlatform : PlatformActions {
    override val refreshTick: StateFlow<Int> = MutableStateFlow(0)
    override fun openUrl(url: String) {
        runCatching {
            val d = java.awt.Desktop.getDesktop()
            if (url.startsWith("mailto:")) d.mail(java.net.URI(url)) else d.browse(java.net.URI(url))
        }.onFailure {
            // Masaüstü API'si yoksa (bazı Linux masaüstleri) xdg-open dene.
            runCatching { ProcessBuilder("xdg-open", url).start() }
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
            state = rememberWindowState(width = 440.dp, height = 860.dp),
        ) {
            SaatApp(controller, platform)
        }

        val ringing by controller.ringing.collectAsState()
        val settings by controller.settings.collectAsState()
        ringing?.let { info ->
            Window(
                onCloseRequest = controller::dismiss,
                title = "Saat — " + t(info.label),
                alwaysOnTop = true,
                state = remember(info) { androidx.compose.ui.window.WindowState(width = 400.dp, height = 560.dp) },
            ) {
                RingScreen(info, settings, rememberRingImage(controller), controller::now, controller::snooze, controller::dismiss)
            }
            LaunchedEffect(info) {
                val until = System.currentTimeMillis() + settings.ringMinutes * 60_000L
                while (System.currentTimeMillis() < until) {
                    Toolkit.getDefaultToolkit().beep()
                    delay(1_000)
                }
                controller.dismiss()
            }
        }
    }
}
