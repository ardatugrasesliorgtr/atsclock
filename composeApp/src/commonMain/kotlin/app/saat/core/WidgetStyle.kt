package app.saat.core

/**
 * Ana ekran widget'larının renkleri. Hem gerçek widget'lar (Android) hem de ayarlardaki
 * önizleme aynı hesabı kullanır.
 * [alpha]: arka plan opaklığı 0..255. [lightInk]: yazılar açık renkli mi (koyu zemin).
 */
data class WidgetStyle(val bg: Long, val alpha: Int, val text: Long, val muted: Long, val accent: Long, val lightInk: Boolean)

private fun luminance(argb: Long): Float {
    val r = ((argb shr 16) and 0xFF) / 255f
    val g = ((argb shr 8) and 0xFF) / 255f
    val b = (argb and 0xFF) / 255f
    return 0.2126f * r + 0.7152f * g + 0.0722f * b
}

fun widgetStyle(s: AppSettings, darkTheme: Boolean): WidgetStyle {
    val bg = if (s.widgetBg != 0L) s.widgetBg else if (darkTheme) 0xFF1F1E1D else 0xFFFAF9F5
    val bgIsLight = luminance(bg) > 0.5f
    val text = if (s.widgetText != 0L) s.widgetText else if (bgIsLight) 0xFF141413 else 0xFFF5F4EF
    val muted = if (s.widgetText != 0L) (s.widgetText and 0xFFFFFF) or 0xB3000000 else if (bgIsLight) 0xFF73726C else 0xFFA6A39A
    val accent = if (s.accent == MONO_ACCENT) text else s.accent
    return WidgetStyle(bg, s.widgetOpacity.coerceIn(0, 100) * 255 / 100, text, muted, accent, luminance(text) > 0.5f)
}
