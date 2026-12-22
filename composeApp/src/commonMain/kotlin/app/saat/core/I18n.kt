package app.saat.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.Serializable

/** Uygulama dilleri. Türkçe asıl dildir; diğerleri [Translations] tablosundan gelir. */
@Serializable
enum class Language(val label: String) {
    TR("Türkçe"), EN("English"), FR("Français"), ES("Español"), DE("Deutsch"),
}

object I18n {
    /** Compose durumu: değişince ekranlar kendiliğinden yeniden çizilir. */
    var language by mutableStateOf(Language.TR)

    /** Saat ile dakika arasındaki işaret: "." (Türkiye) ya da ":" (evrensel). */
    var timeSeparator by mutableStateOf(':')

    fun apply(s: AppSettings, region: String = systemRegion()) {
        language = s.language
        timeSeparator = separatorFor(s.timeStyle, region)
    }

    fun separatorFor(style: TimeStyle, region: String): Char = when (style) {
        TimeStyle.TURKEY -> '.'
        TimeStyle.UNIVERSAL -> ':'
        TimeStyle.AUTO -> if (region.equals("TR", ignoreCase = true)) '.' else ':'
    }
}

/**
 * Çeviri: anahtar Türkçe metnin kendisidir (gettext gibi), böylece kod okunur kalır.
 * {0}, {1}… yer tutucuları [args] ile doldurulur. Çevirisi olmayan metin Türkçe kalır.
 */
fun t(key: String, vararg args: Any): String {
    val lang = I18n.language
    var s = if (lang == Language.TR) key else Translations.table[key]?.getOrNull(lang.ordinal - 1) ?: key
    args.forEachIndexed { i, a -> s = s.replace("{$i}", a.toString()) }
    return s
}
