package app.saat.ui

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
import app.saat.core.AppSettings
import app.saat.core.ThemeMode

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
)

val AccentChoices = listOf(
    0xFFE8664A, // mercan
    0xFFE0A84F, // kehribar
    0xFF7BB38A, // adaçayı
    0xFF5FA8D3, // gök
    0xFF9B8AE0, // lavanta
    0xFFE07A9E, // gül
    0xFFECE6DA, // krem
)

fun saatColors(settings: AppSettings, systemDark: Boolean): SaatColors {
    val accent = Color(settings.accent)
    val onAccent = if (accent.luminance() > 0.55f) Color(0xFF14110E) else Color(0xFFFFFFFF)
    return when (settings.theme) {
        ThemeMode.LIGHT -> light(accent, onAccent)
        ThemeMode.AMOLED -> dark(accent, onAccent, Color.Black)
        ThemeMode.DARK -> dark(accent, onAccent, Color(0xFF0A0A0C))
        ThemeMode.SYSTEM -> if (systemDark) dark(accent, onAccent, Color(0xFF0A0A0C)) else light(accent, onAccent)
    }
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

private fun dark(accent: Color, onAccent: Color, bg: Color) = SaatColors(
    background = bg,
    surface = Color(0xFF141416),
    surfaceHigh = Color(0xFF26262A),
    outline = Color(0xFF242427),
    text = Color(0xFFF3EDE4),
    muted = Color(0xFF8C8A86),
    disabled = Color(0xFF6A6966),
    accent = accent,
    onAccent = onAccent,
    isDark = true,
)

private fun light(accent: Color, onAccent: Color) = SaatColors(
    background = Color(0xFFF6F2EA),
    surface = Color(0xFFECE7DD),
    surfaceHigh = Color(0xFFDDD6CA),
    outline = Color(0xFFDAD3C7),
    text = Color(0xFF1A1714),
    muted = Color(0xFF6F6A63),
    disabled = Color(0xFFA29C93),
    accent = accent,
    onAccent = onAccent,
    isDark = false,
)

val LocalSaat = staticCompositionLocalOf { dark(Color(0xFFE8664A), Color.White, Color(0xFF0A0A0C)) }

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
        val widthDp = constraints.maxWidth / base.density
        val factor = if (constraints.hasBoundedWidth) (widthDp / 400f).coerceIn(0.85f, 1.2f) else 1f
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
            if (!glow) return@drawBehind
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
