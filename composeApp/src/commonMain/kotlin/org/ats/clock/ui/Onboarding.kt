package org.ats.clock.ui

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.border
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.ats.clock.core.PermissionItem
import kotlinx.coroutines.delay

private data class Feature(val glyph: Glyph, val title: String, val text: String)

private val features = listOf(
    Feature(Glyph.Code, "Açık kaynak", "Kodu herkese açık. İstediğin gibi incele, değiştir, paylaş."),
    Feature(Glyph.Offline, "Tamamen çevrim dışı", "İnternet izni yok. Hiçbir veri cihazından çıkmaz."),
    Feature(Glyph.Shield, "Reklamsız, takipsiz", "Hesap yok, analitik yok, reklam yok."),
    Feature(Glyph.Palette, "Sana göre", "Tema, renk, sekmeler, sesler: hepsini özelleştir."),
)

/** İlk açılış: 1) animasyonlu tanıtım, 2) alarmın güvenilir çalması için izinler. */
@Composable
fun Onboarding(onDone: () -> Unit) {
    val c = LocalSaat.current
    val hasPermissions = rememberPermissions().isNotEmpty()
    var step by rememberSaveable { mutableIntStateOf(0) }
    val last = if (hasPermissions) 1 else 0

    Column(
        Modifier.fillMaxSize().background(c.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (slideInHorizontally { it / 3 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 3 } + fadeOut())
            },
            modifier = Modifier.weight(1f),
        ) { s ->
            if (s == 0) Welcome() else PermissionsStep()
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (last > 0) {
                (0..last).forEach { i ->
                    Box(
                        Modifier.padding(end = 6.dp).height(8.dp).width(if (i == step) 24.dp else 8.dp)
                            .clip(CircleShape).background(if (i == step) c.accent else c.surfaceHigh)
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            PillButton(
                if (step < last) "Devam" else "Başla", filled = true,
                onClick = { if (step < last) step++ else onDone() },
                modifier = Modifier.width(160.dp),
            )
        }
    }
}

@Composable
private fun Welcome() {
    val c = LocalSaat.current
    // Zil sallanması: her 2.4 sn'de bir kısa titreşim.
    val wobble by rememberInfiniteTransition().animateFloat(
        initialValue = 0f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2400
                0f at 0; -14f at 80; 14f at 160; -10f at 240; 10f at 320; -4f at 400; 0f at 480
            },
            RepeatMode.Restart,
        ),
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(24.dp))
        Box(Modifier.size(84.dp).clip(CircleShape).background(c.surface), contentAlignment = Alignment.Center) {
            Icon(Glyph.Alarm, c.accent, Modifier.rotate(wobble), size = 44.dp)
        }
        Spacer(Modifier.height(24.dp))
        Appear(0) { Txt("Saat'e hoş geldin", Type.title, c.text) }
        Spacer(Modifier.height(8.dp))
        Appear(1) { Txt("Sade, güvenilir ve tamamen senin.", Type.body, c.muted) }
        Spacer(Modifier.height(28.dp))
        features.forEachIndexed { i, f ->
            Appear(i + 2) {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(18.dp))
                        .background(c.surface).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(c.surfaceHigh), contentAlignment = Alignment.Center) {
                        Icon(f.glyph, c.accent, size = 24.dp)
                    }
                    Column(Modifier.padding(start = 14.dp)) {
                        Txt(f.title, Type.body.copy(fontSize = 18.sp), c.text)
                        Txt(f.text, Type.small, c.muted)
                    }
                }
            }
        }
    }
}

/** Sırayla, aşağıdan kayarak beliren öğe. */
@Composable
private fun Appear(index: Int, content: @Composable () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(120L * index)
        progress.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow))
    }
    Box(Modifier.graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        translationY = (1f - progress.value) * 40.dp.toPx()
    }) { content() }
}

@Composable
internal fun PermissionsStep() {
    val c = LocalSaat.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(24.dp))
        Box(Modifier.size(84.dp).clip(CircleShape).background(c.surface), contentAlignment = Alignment.Center) {
            Icon(Glyph.Shield, c.accent, size = 40.dp)
        }
        Spacer(Modifier.height(24.dp))
        Appear(0) { Txt("Alarm her koşulda çalsın", Type.title.copy(fontSize = 32.sp), c.text) }
        Spacer(Modifier.height(8.dp))
        Appear(1) {
            Txt("Bunları sonra Ayarlar → İzinler'den de açabilirsin.", Type.body, c.muted)
        }
        Spacer(Modifier.height(16.dp))
        val perms = rememberPermissions()
        Appear(2) { PermissionWarning(missing = perms.count { it.granted == false }) }
        Spacer(Modifier.height(16.dp))
        Appear(3) { PermissionList(perms) }
    }
}

/** Ekrana her dönüldüğünde (ör. sistem ayarlarından) güncel izin durumunu okur. */
@Composable
fun rememberPermissions(): List<PermissionItem> {
    val platform = LocalPlatform.current
    val tick by platform.refreshTick.collectAsState()
    return remember(tick) { platform.permissions() }
}

@Composable
fun PermissionList(items: List<PermissionItem>) {
    val c = LocalSaat.current
    val platform = LocalPlatform.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { item ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.surface).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Txt(item.title, Type.body, c.text)
                    Txt(item.description, Type.small, c.muted)
                }
                if (item.granted == true) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(c.surfaceHigh), contentAlignment = Alignment.Center) {
                        Icon(Glyph.Check, c.accent, size = 22.dp)
                    }
                } else {
                    PillButton(
                        if (item.granted == null) "Aç" else "İzin ver", filled = item.granted == false,
                        onClick = { platform.requestPermission(item.id) },
                    )
                }
            }
        }
    }
}

/** İzinler eksikse açık bir uyarı; hepsi verildiyse kısa bir onay. */
@Composable
private fun PermissionWarning(missing: Int) {
    val c = LocalSaat.current
    val shape = RoundedCornerShape(Radius.large)
    val ok = missing == 0
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (ok) c.surface else c.tertiary)
            .border(1.dp, if (ok) c.outline else c.tertiary, shape)
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(if (ok) Glyph.Check else Glyph.Info, if (ok) c.accent else c.onTertiary, size = 24.dp)
        Column(Modifier.padding(start = 12.dp)) {
            Txt(
                if (ok) "Her şey hazır" else "İzin vermezsen alarm doğru çalışmayabilir",
                Type.body.copy(fontWeight = FontWeight.SemiBold), if (ok) c.text else c.onTertiary,
            )
            Txt(
                if (ok) "Alarmlar zamanında ve tam ekran çalacak."
                else "Eksik izinlerle alarm gecikebilir, ekran açılmayabilir ya da hiç çalmayabilir. Aşağıdaki izinleri vermeni öneririz.",
                Type.small, if (ok) c.muted else c.onTertiary,
            )
        }
    }
}
