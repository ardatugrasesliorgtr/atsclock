package org.ats.clock.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.runtime.mutableStateOf
import org.ats.clock.core.t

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
import org.ats.clock.core.AppSettings
import org.ats.clock.core.Format
import org.ats.clock.core.RingInfo
import org.ats.clock.core.SaatController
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
        val canSnooze = info.key > 0
        // İşlem sorusu: "Alarmı kapat"a basınca açılır; doğru cevapta alarm kapanır.
        var asking by remember { mutableStateOf(false) }
        val requestDismiss = { if (info.mathChallenge) asking = true else onDismiss() }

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
                    TimeText(local.hour, local.minute, Type.hugeTime.copy(fontSize = 84.sp), onBg)
                    Txt(info.label, Type.body.copy(fontSize = 22.sp), onBgMuted)
                }

                if (canSnooze) {
                    Box(
                        Modifier.scale(pulse).size(200.dp)
                            .rotate(spin)
                            .clip(cookie).background(c.accent)
                            .clickable(role = Role.Button, onClick = onSnooze),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.rotate(-spin)) {
                            Txt("Ertele", TextStyle(fontSize = 32.sp, fontWeight = FontWeight.SemiBold), c.onAccent)
                            Txt(t("{0} dakika", settings.snoozeMinutes), TextStyle(fontSize = 16.sp), c.onAccent.copy(alpha = 0.8f))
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
                        Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = requestDismiss)
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    )
                } else {
                    Spacer(Modifier.height(44.dp))
                }
            }
            if (asking) MathChallenge(onSolved = onDismiss, onCancel = { asking = false })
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

/** Basit toplama/çıkarma sorusu ve sayı tuş takımı. Klavye açılmaz; kilit ekranında da çalışır. */
@Composable
internal fun MathChallenge(onSolved: () -> Unit, onCancel: () -> Unit) {
    val c = LocalSaat.current
    fun newQuestion(): Pair<String, Int> {
        val a = (10..49).random(); val b = (2..29).random()
        return if ((0..1).random() == 0) "$a + $b" to a + b else "${maxOf(a, b)} − ${minOf(a, b)}" to maxOf(a, b) - minOf(a, b)
    }
    var q by remember { mutableStateOf(newQuestion()) }
    var input by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    Box(
        Modifier.fillMaxSize().background(Color(0xCC000000)).clickable(enabled = false) {},
        contentAlignment = Alignment.Center,
    ) {
        val shape = RoundedCornerShape(Radius.card)
        Column(
            Modifier.padding(24.dp).widthIn(max = 380.dp).fillMaxWidth().clip(shape).background(c.background)
                .border(1.dp, c.outline, shape).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Txt("Kapatmak için çöz", Type.body, c.muted)
            Txt("${q.first} =", Type.title.copy(fontSize = 36.sp), c.text, Modifier.padding(top = 6.dp), translate = false)
            Box(
                Modifier.padding(vertical = 12.dp).fillMaxWidth().height(64.dp).clip(RoundedCornerShape(Radius.large))
                    .background(c.surface).border(2.dp, if (wrong) c.tertiary else c.outline, RoundedCornerShape(Radius.large)),
                contentAlignment = Alignment.Center,
            ) {
                Txt(input.ifEmpty { "?" }, Type.bigTime.copy(fontSize = 36.sp), if (input.isEmpty()) c.disabled else c.text, translate = false)
            }
            if (wrong) Txt("Yanlış, yeni soru geldi", Type.small, c.muted, Modifier.padding(bottom = 8.dp))
            val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "⌫", "0", "✓")
            keys.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { k ->
                        val ok = k == "✓"
                        Box(
                            Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(Radius.large))
                                .background(if (ok) c.accent else c.surfaceHigh)
                                .clickable(role = Role.Button) {
                                    when (k) {
                                        "⌫" -> input = input.dropLast(1)
                                        "✓" -> if (input.toIntOrNull() == q.second) onSolved() else {
                                            wrong = true; input = ""; q = newQuestion()
                                        }
                                        else -> if (input.length < 3) { input += k; wrong = false }
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (ok) Icon(Glyph.Check, c.onAccent, size = 26.dp)
                            else Txt(k, TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Medium), c.text, translate = false)
                        }
                    }
                }
            }
            Txt(
                "Vazgeç", Type.body, c.muted,
                Modifier.padding(top = 8.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onCancel).padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
    }
}
