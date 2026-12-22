package app.saat.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.rotate
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.saat.core.AppSettings
import app.saat.core.Format
import app.saat.core.RingInfo
import app.saat.core.SaatController
import kotlinx.coroutines.delay
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** Çalma ekranı için hazır renk geçişleri ("g0".."g5"). */
internal val RingGradients = listOf(
    listOf(Color(0xFF2A1410), Color(0xFF0A0A0C)), // akşam közü
    listOf(Color(0xFF0F2233), Color(0xFF07090D)), // gece mavisi
    listOf(Color(0xFF3A2A12), Color(0xFF120D08)), // gün doğumu
    listOf(Color(0xFF14261B), Color(0xFF070B08)), // orman
    listOf(Color(0xFF241A33), Color(0xFF0B0910)), // lavanta
    listOf(Color(0xFF4A2518), Color(0xFF1B1730), Color(0xFF07070B)), // şafak
)

/**
 * Alarm çalarken gösterilen ekran (Android kilit ekranı, Linux açılır penceresi, ayarlardaki önizleme).
 * Bilerek: Ertele büyük ve göz önünde; Kapat küçük ve sönük. Yarı uykulu biri yanlışlıkla
 * alarmı tamamen kapatıp uyumaya devam etmesin.
 */
@Composable
fun RingScreen(
    info: RingInfo,
    settings: AppSettings,
    image: ImageBitmap?,
    now: () -> Long,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit,
) {
    SaatTheme(settings) {
        val c = LocalSaat.current
        var t by remember { mutableLongStateOf(now()) }
        LaunchedEffect(Unit) { while (true) { t = now(); delay(1_000) } }
        val local = Instant.fromEpochMilliseconds(t).toLocalDateTime(TimeZone.currentSystemDefault())
        val bg = settings.ringBackground
        // Resim ya da geçiş varsa metin her zaman açık renk olsun.
        val onBg = if (bg == "none") c.text else Color(0xFFF3EDE4)
        val onBgMuted = if (bg == "none") c.muted else Color(0xB3F3EDE4)
        val canSnooze = info.key != SaatController.TIMER_KEY

        val pulse by rememberInfiniteTransition().animateFloat(
            initialValue = 1f, targetValue = 1.06f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        )

        // Expressive: Ertele düğmesi yavaşça dönen çiçek şekli.
        val cookie = remember { CookieShape(lobes = 12, depth = 0.05f) }
        val spin by rememberInfiniteTransition().animateFloat(
            0f, 360f, infiniteRepeatable(tween(20_000, easing = LinearEasing)),
        )
        Box(Modifier.fillMaxSize().background(c.background)) {
            when {
                bg == "image" && image != null -> {
                    Image(image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    Box(Modifier.fillMaxSize().background(Color(0x73000000))) // okunabilirlik için karartma
                }
                bg.startsWith("g") -> {
                    val colors = RingGradients.getOrNull(bg.drop(1).toIntOrNull() ?: -1)
                    if (colors != null) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colors)))
                }
            }
            Column(
                Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 24.dp)) {
                    Txt(Format.time(local.hour, local.minute), Type.hugeTime.copy(fontSize = 84.sp), onBg)
                    Txt(info.label, Type.body.copy(fontSize = 22.sp), onBgMuted)
                }

                if (canSnooze) {
                    Box(
                        Modifier.scale(pulse).size(200.dp)
                            .rotate(if (c.expressive) spin else 0f)
                            .clip(if (c.expressive) cookie else CircleShape).background(c.accent)
                            .clickable(role = Role.Button, onClick = onSnooze),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.rotate(if (c.expressive) -spin else 0f)) {
                            Txt("Ertele", TextStyle(fontSize = 32.sp, fontWeight = FontWeight.SemiBold), c.onAccent)
                            Txt("${settings.snoozeMinutes} dakika", TextStyle(fontSize = 16.sp), c.onAccent.copy(alpha = 0.8f))
                        }
                    }
                } else {
                    // Zamanlayıcıda erteleme yok; Kapat tek ve ana düğme.
                    PillButton("Kapat", filled = true, onClick = onDismiss, modifier = Modifier.width(240.dp))
                }

                if (canSnooze) {
                    Txt(
                        "Alarmı kapat",
                        TextStyle(fontSize = 15.sp),
                        onBgMuted.copy(alpha = 0.55f),
                        Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onDismiss)
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    )
                } else {
                    Spacer(Modifier.height(44.dp))
                }
            }
        }
    }
}

/** Ayarlardaki arka plan resmini yükler; resim değişince yeniden okur. */
@Composable
fun rememberRingImage(controller: SaatController): ImageBitmap? {
    val version by controller.ringImageVersion.collectAsState()
    val settings by controller.settings.collectAsState()
    return remember(version, settings.ringBackground) {
        if (settings.ringBackground == "image") controller.ringImage()?.let(::decodeImage) else null
    }
}
