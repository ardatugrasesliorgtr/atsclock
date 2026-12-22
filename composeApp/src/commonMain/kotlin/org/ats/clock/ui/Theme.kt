package org.ats.clock.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.ats.clock.core.AppSettings
import org.ats.clock.core.ThemeMode
import org.ats.clock.core.MONO_ACCENT
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

/** Uygulamanın kendi renk seti. Tüm ekranlar buradan okur; tema eklemek = yeni bir SaatColors. */
data class SaatColors(
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val outline: Color,
    val text: Color,
    val muted: Color,
    val disabled: Color,
    val accent: Color,
    val onAccent: Color,
    val isDark: Boolean,
    /** Tonal kap: vurgu renginin yüzeye karışmış hali (simge kutuları, ikincil düğmeler). */
    val container: Color,
    val onContainer: Color,
    /** İkincil vurgu ("+" düğmesi gibi). */
    val tertiary: Color,
    val onTertiary: Color,
    val mono: Boolean,
)

/** İlki siyah-beyaz; ikincisi Claude'un kil turuncusuna yakın sıcak bir ton. */
val AccentChoices = listOf(
    MONO_ACCENT,
    0xFFD97757, // kil
    0xFFE0A84F, // kehribar
    0xFF7BB38A, // adaçayı
    0xFF5FA8D3, // gök
    0xFF9B8AE0, // lavanta
    0xFFE07A9E, // gül
)

/** Köşe yuvarlaklıkları: hap yerine yumuşak kare (Claude arayüzündeki gibi). */
object Radius {
    val small = 10.dp
    val medium = 14.dp
    val large = 20.dp
    val card = 24.dp
}

/** Nötr, hafif sıcak gri tabanlar. */
private data class Base(
    val background: Color, val surface: Color, val surfaceHigh: Color, val outline: Color,
    val text: Color, val muted: Color, val disabled: Color,
)

private val DarkBase = Base(
    background = Color(0xFF1F1E1D), surface = Color(0xFF2A2927), surfaceHigh = Color(0xFF363533),
    outline = Color(0xFF3B3A37), text = Color(0xFFF5F4EF), muted = Color(0xFFA6A39A), disabled = Color(0xFF6E6C66),
)
private val AmoledBase = Base(
    background = Color.Black, surface = Color(0xFF151514), surfaceHigh = Color(0xFF232322),
    outline = Color(0xFF2A2A28), text = Color(0xFFF5F4EF), muted = Color(0xFFA6A39A), disabled = Color(0xFF66645F),
)
private val LightBase = Base(
    background = Color(0xFFFAF9F5), surface = Color(0xFFF0EEE6), surfaceHigh = Color(0xFFE5E2D8),
    outline = Color(0xFFDEDBD1), text = Color(0xFF141413), muted = Color(0xFF73726C), disabled = Color(0xFFB0ADA4),
)

fun saatColors(settings: AppSettings, systemDark: Boolean): SaatColors {
    val base = when (settings.theme) {
        ThemeMode.LIGHT -> LightBase
        ThemeMode.AMOLED -> AmoledBase
        ThemeMode.DARK -> DarkBase
        ThemeMode.SYSTEM -> if (systemDark) DarkBase else LightBase
    }
    val dark = base !== LightBase
    if (settings.accent == MONO_ACCENT) {
        return SaatColors(
            base.background, base.surface, base.surfaceHigh, base.outline, base.text, base.muted, base.disabled,
            accent = base.text, onAccent = base.background, isDark = dark,
            container = base.surfaceHigh, onContainer = base.text,
            tertiary = base.text, onTertiary = base.background, mono = true,
        )
    }
    val seed = Color(settings.accent)
    val (h, _, _) = seed.hsl()
    // İkincil vurgu: soğuk renklerde tonu 50° ileri (mor → pembe), sıcaklarda 35° geri (kil → gül).
    val tHue = if (h < 90f || h > 320f) (h + 325f) % 360f else (h + 50f) % 360f
    return SaatColors(
        base.background, base.surface, base.surfaceHigh, base.outline, base.text, base.muted, base.disabled,
        accent = seed,
        onAccent = if (seed.luminance() > 0.55f) Color(0xFF141413) else Color.White,
        isDark = dark,
        container = lerp(base.surfaceHigh, seed, if (dark) 0.30f else 0.22f),
        onContainer = base.text,
        tertiary = if (dark) hsl(tHue, 0.75f, 0.80f) else hsl(tHue, 0.85f, 0.86f),
        onTertiary = if (dark) hsl(tHue, 0.6f, 0.18f) else hsl(tHue, 0.6f, 0.25f),
        mono = false,
    )
}

private fun Color.hsl(): Triple<Float, Float, Float> {
    val mx = maxOf(red, green, blue)
    val mn = minOf(red, green, blue)
    val l = (mx + mn) / 2f
    if (mx == mn) return Triple(0f, 0f, l)
    val d = mx - mn
    val s = if (l > 0.5f) d / (2f - mx - mn) else d / (mx + mn)
    val h = when (mx) {
        red -> ((green - blue) / d + (if (green < blue) 6f else 0f))
        green -> ((blue - red) / d + 2f)
        else -> ((red - green) / d + 4f)
    } * 60f
    return Triple(h, s, l)
}

private fun hsl(h: Float, s: Float, l: Float): Color {
    val c = (1f - kotlin.math.abs(2f * l - 1f)) * s
    val x = c * (1f - kotlin.math.abs((h / 60f) % 2f - 1f))
    val m = l - c / 2f
    val (r, g, b) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color((r + m).coerceIn(0f, 1f), (g + m).coerceIn(0f, 1f), (b + m).coerceIn(0f, 1f))
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

val LocalSaat = staticCompositionLocalOf { saatColors(AppSettings(), true) }

object Type {
    val title = TextStyle(fontFamily = FontFamily.Serif, fontSize = 40.sp, fontWeight = FontWeight.Normal)
    val bigTime = TextStyle(fontSize = 68.sp, fontWeight = FontWeight.Normal, letterSpacing = (-1).sp)
    val hugeTime = TextStyle(fontSize = 76.sp, fontWeight = FontWeight.Light, letterSpacing = (-1).sp)
    val body = TextStyle(fontSize = 17.sp)
    val small = TextStyle(fontSize = 14.sp)
}

@Composable
fun SaatTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val c = saatColors(settings, isSystemInDarkTheme())
    val scheme = if (c.isDark) {
        darkColorScheme(
            primary = c.accent, onPrimary = c.onAccent, background = c.background, surface = c.surface,
            onSurface = c.text, onBackground = c.text, surfaceVariant = c.surfaceHigh, onSurfaceVariant = c.muted,
            outline = c.muted, surfaceContainerHigh = c.surface, surfaceContainerHighest = c.surfaceHigh,
            primaryContainer = c.accent, onPrimaryContainer = c.onAccent,
            tertiaryContainer = c.accent, onTertiaryContainer = c.onAccent,
        )
    } else {
        lightColorScheme(
            primary = c.accent, onPrimary = c.onAccent, background = c.background, surface = c.surface,
            onSurface = c.text, onBackground = c.text, surfaceVariant = c.surfaceHigh, onSurfaceVariant = c.muted,
            outline = c.muted, surfaceContainerHigh = c.surface, surfaceContainerHighest = c.surfaceHigh,
            primaryContainer = c.accent, onPrimaryContainer = c.onAccent,
            tertiaryContainer = c.accent, onTertiaryContainer = c.onAccent,
        )
    }
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalSaat provides c, LocalGlow provides settings.glow) {
            Proportional(content)
        }
    }
}

private val LocalBaseDensity = staticCompositionLocalOf<Density?> { null }
val LocalGlow = staticCompositionLocalOf { true }

/**
 * Arayüzü ekran genişliğine göre orantılı ölçekler: 400 dp genişlik referans alınır,
 * küçük telefonda biraz küçülür, tablette/masaüstünde biraz büyür (0.85x–1.2x).
 * Kullanıcının sistem yazı boyutu tercihi korunur.
 */
@Composable
fun Proportional(content: @Composable () -> Unit) {
    val base = LocalBaseDensity.current ?: LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Hem genişliğe hem yüksekliğe bak: yatay ekranda (tablet, telefon yatay) yükseklik dar
        // olduğundan arayüz büyüyüp düğmeleri ekran dışına itmesin.
        val byWidth = if (constraints.hasBoundedWidth) constraints.maxWidth / base.density / 400f else 1f
        val byHeight = if (constraints.hasBoundedHeight) constraints.maxHeight / base.density / 720f else byWidth
        val factor = minOf(byWidth, byHeight).coerceIn(0.85f, 1.2f)
        CompositionLocalProvider(
            LocalBaseDensity provides base,
            LocalDensity provides Density(base.density * factor, base.fontScale),
            content = content,
        )
    }
}

/** Arka plan: düz renk + (açıksa) vurgu renginde yumuşak ışıltı. */
@Composable
fun SaatBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = LocalSaat.current
    val glow = LocalGlow.current
    val strength = if (c.isDark) 0.20f else 0.12f
    Box(
        modifier.fillMaxSize().background(c.background).drawBehind {
            if (!glow || c.mono) return@drawBehind
            drawRect(
                Brush.radialGradient(
                    listOf(c.accent.copy(alpha = strength), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.78f),
                    radius = size.width * 1.0f,
                )
            )
            drawRect(
                Brush.radialGradient(
                    listOf(c.accent.copy(alpha = strength * 0.45f), Color.Transparent),
                    center = Offset(size.width * 0.85f, 0f),
                    radius = size.width * 0.8f,
                )
            )
        }
    ) { content() }
}
