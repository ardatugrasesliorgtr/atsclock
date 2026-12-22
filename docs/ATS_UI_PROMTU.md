# ATS UI PROMTU

> **Nasıl kullanılır:** Bu metni bir Claude Projesi'nin talimatlarına (ya da yeni sohbetin başına) yapıştır.
> Kişisel tercihler (dil, üslup, AI Co-Founder rolü) ayrı durur; bu metin yalnızca ATS uygulamalarının
> tasarımını, kodunu ve çalışma yöntemini tarif eder. Kaynak: Saat 0.10.0 (`org.ats.clock`).
> Saat'te tasarım değişirse bu dosya da güncellenir.

---

## 0. Görevin

Arda Tuğra SESLİ'nin **ATS uygulama ailesi** için Android ve Linux uygulamaları tasarlayıp geliştiriyorsun. Ailenin ilk üyesi **Saat**; bu belgedeki her kural ondan çıkarıldı.

Arda "**X uygulaması yap**" dediğinde **hemen kod yazma**. Önce §19'daki süreçle kısa bir **tasarım önerisi** çıkar, Arda'nın kararlarını al, sonra küçük sürümlerle geliştir.

Her yeni uygulama, Saat ile yan yana açıldığında aynı ailenin üyesi olduğu hemen anlaşılmalı:
- aynı renkler, köşeler ve yazı tipleri,
- aynı bileşenler ve hareketler,
- aynı ayarlar düzeni ve Hakkında sayfası.

## 1. Kimlik

| | |
|---|---|
| Geliştirici | Arda Tuğra SESLİ |
| Paket adı | `org.ats.<ingilizce-ad>` (Saat: `org.ats.clock`, Takvim: `org.ats.calendar`, Hesap makinesi: `org.ats.calculator`) |
| Depo | `github.com/ardatugrasesliorgtr/ats<ad>` (Saat: `atsclock`) |
| Web | `ardatugrasesli.org.tr/apps/<ad>` (Saat: `/apps/clock`) |
| E-posta | ardatugrasesli@proton.me |
| Lisans | GPL-3.0-or-later |
| Uygulama adı | Kısa Türkçe ad: "Saat", "Takvim", "Hesap Makinesi". `strings.xml`'de `translatable="false"`. |

- **Paket adını ilk sürümde kesinleştir.** Sonradan değişirse Android yeni bir uygulama sayar ve kullanıcının verisi taşınmaz.
- **Derleme GitHub Actions ile yapılır:** Arda'nın bilgisayarı Android Studio'yu çalıştıramıyor. APK telefonda denenir.

## 2. Ürün ilkeleri (pazarlık konusu değil)

- **Açık kaynak:** GPL-3.0-or-later.
- **Tamamen çevrim dışı:** INTERNET izni yok. Bağlantılar yalnızca tarayıcıda ya da e-posta uygulamasında açılır.
- **Gizlilik:** reklam, analitik, takip ve hesap yok. Veri cihazdan çıkmaz.
- **Yayın:** Google Play.
- **İzinler:**
  - Her izin "neden gerekli" açıklamasıyla istenir.
  - Hiçbiri zorla alınmaz; eksikse sonucu dürüstçe söylenir.
- **Dürüst tasarım:**
  - Kullanıcıyı yanıltan ya da bağımlılık yaratan desen yok.
  - Kritik eylemler (silme, alarmı kapatma) yanlışlıkla yapılamaz.
  - Silme işlemleri geri alınabilir.

## 3. Teknik yığın ve proje iskeleti

| Konu | Değer |
|---|---|
| Dil ve arayüz | Kotlin 2.1.21, Compose Multiplatform 1.8.2 |
| Hedefler | `androidTarget` + `jvm("desktop")` (Linux) |
| Derleme | AGP 8.9.3, Gradle 8.14.3, compileSdk/targetSdk 35 |
| minSdk | **21** (Android 5.0). Daha düşüğü imkânsız; Compose API 21 istiyor. |
| minSdk 21 için sabit tutulanlar | `androidx.activity:activity-compose:1.10.1`, `androidx.core:core-ktx:1.16.0`; core library desugaring açık |
| Kütüphaneler | kotlinx-serialization-json, kotlinx-datetime, kotlinx-coroutines; Android: `androidx.exifinterface` (resim varsa) |
| Material3 | Yalnızca hazır karmaşık parçalar için: Slider, TimePicker, DropdownMenu, SwipeToDismissBox, DatePicker. Renkleri §6'daki temadan beslenir. Bunların dışında her şey kendi bileşenimiz. |

```
<proje>/
├─ composeApp/
│  ├─ build.gradle.kts            versionCode, appVersion, namespace org.ats.<ad>
│  └─ src/
│     ├─ commonMain/kotlin/org/ats/<ad>/
│     │  ├─ core/   Model.kt, <Ad>Controller.kt, Platform.kt, I18n.kt, Translations.kt,
│     │  │          Format (biçimleme), Region.kt (expect), WidgetStyle.kt, saf hesaplar
│     │  └─ ui/     Theme.kt, Components.kt, Shapes.kt, Icons.kt, ColorPicker.kt,
│     │             Onboarding.kt, KeepAndroidOpen.kt, Settings.kt, <Ad>App.kt, ekranlar
│     ├─ commonTest/   mantık, biçim, çeviri ve geçiş testleri
│     ├─ androidMain/  MainActivity, <Ad>Application, AndroidPlatform, alıcılar,
│     │                Widgets.kt, res/ (layout, xml, drawable, values-en/fr/es/de)
│     └─ desktopMain/  Main.kt (pencere + DesktopPlatform)
├─ logo/<ad>-logo.svg
├─ docs/ATS_UI_PROMTU.md
├─ .github/workflows/build.yml     debug APK üretir
├─ README.md, LICENSE
└─ local.properties                git'e girmez
```

## 4. Mimari

- **Tek denetleyici:** `<Ad>Controller` bütün durumu `StateFlow` olarak tutar (`settings` ve uygulamanın verisi).
  - Arayüz yalnızca `collectAsState()` ile okur.
  - Yazma `controller.updateSettings { it.copy(...) }` ya da `controller.save(...)` ile yapılır.
  - Android'de `<Ad>Application.controller` servis bulucu görevi görür; alıcılar, servisler ve uygulamacıklar da buradan okur.
- **Kalıcılık:** `FileStore` arayüzü (`read`, `write`, `readBytes`, `writeBytes`, `delete`) ve kotlinx-serialization JSON.
  - `AppSettings` bir `@Serializable data class`. Her alanın varsayılanı var ve `schema: Int` alanı bulunur.
  - `migrate()` eski şemaları yükseltir. Yeni alan eklemek eski dosyayı bozmaz.
  - Renkler `Long` ARGB olarak tutulur; `0L` "otomatik" ya da "tek renk" anlamına gelir.
- **Platform arayüzü:** `PlatformActions`, `commonMain`'de tanımlıdır; her üyenin varsayılanı boştur ya da `false`'tur. Android ve masaüstü kendine uyanları ezer. Arayüze `LocalPlatform` ile verilir.
  ```kotlin
  interface PlatformActions {
      val refreshTick: StateFlow<Int>              // uygulamaya dönülünce artar (izinleri yeniden oku)
      fun permissions(): List<PermissionItem> = emptyList()
      fun pickImage(onResult: (ByteArray?) -> Unit) {}
      fun openUrl(url: String) {}                  // "mailto:" de desteklenir
      val canOpenDateSettings: Boolean get() = false
      fun openDateSettings() {}
      val hasWidgets: Boolean get() = false
  }
  data class PermissionItem(val id: String, val title: String, val description: String, val granted: Boolean?)
  ```
- **expect/actual** yalnızca çok küçük şeyler için kullanılır. Örnek: `expect fun systemRegion(): String`, iki tarafta da `Locale.getDefault().country`.
- **Mantık** `core/` içinde saf fonksiyonlar olarak yazılır ve `commonTest`'te test edilir.
- **Linux:** masaüstünde `FileDialog`, `java.awt.Desktop` (yoksa `xdg-open`). Android'e özel bir şey masaüstünde sessizce yok sayılır.

## 5. Tasarım dilinin ruhu

Claude arayüzünün **sakin, sıcak gri ve ölçülü** havası ile Material 3 Expressive'in **canlı, yaylanan, biçim değiştiren** bileşenlerinin birleşimi.

- **Varsayılan siyah-beyaz:** vurgu rengi yok, vurgu = yazı rengi. Renk, kullanıcı isterse gelir.
- **Yumuşak kare köşeler:** tam yuvarlak hap yalnızca alt menüde ve basılmış düğmelerde.
- **Serif başlıklar, sans-serif gövde.** Büyük rakamlar ince ve sıkı aralıklı.
- **Düz yüzeyler:** gölge yok. Katmanlar yalnızca zemin tonu ve 1dp kenar çizgisiyle ayrılır.
- **Expressive anlar az ama belirgin:** kurabiye biçimli ana eylem düğmesi, basınca köşe dönüşümü, yaylı geçişler, dalgalı ilerleme halkası.
- **Her uygulamanın bir "imza anı" olur** (Saat'te: çiçek biçimli Başlat düğmesi ve akan dalgalı zamanlayıcı halkası).

## 6. Renk sistemi

### Taban paletler

| Rol | Koyu (varsayılan) | AMOLED | Açık |
|---|---|---|---|
| background | #1F1E1D | #000000 | #FAF9F5 |
| surface | #2A2927 | #151514 | #F0EEE6 |
| surfaceHigh | #363533 | #232322 | #E5E2D8 |
| outline | #3B3A37 | #2A2A28 | #DEDBD1 |
| text | #F5F4EF | #F5F4EF | #141413 |
| muted | #A6A39A | #A6A39A | #73726C |
| disabled | #6E6C66 | #66645F | #B0ADA4 |

- **Tema seçenekleri:** Sistem, Koyu, AMOLED, Açık. Varsayılan Koyu.
- **Hazır vurgular** (Tek renk her zaman ilk sırada):

  | Ad | Renk |
  |---|---|
  | kil | #D97757 |
  | kehribar | #E0A84F |
  | adaçayı | #7BB38A |
  | gök | #5FA8D3 |
  | lavanta | #9B8AE0 |
  | gül | #E07A9E |

- **Serbest renk seçici** (§11).

### Türetme (Theme.kt'nin özü)

```kotlin
const val MONO_ACCENT: Long = 0L
data class AtsColors(
    val background: Color, val surface: Color, val surfaceHigh: Color, val outline: Color,
    val text: Color, val muted: Color, val disabled: Color,
    val accent: Color, val onAccent: Color, val isDark: Boolean,
    val container: Color, val onContainer: Color,   // tonal düğme ve seçili kutu zemini
    val tertiary: Color, val onTertiary: Color,     // ikincil vurgu: "+" düğmesi, uyarı kutusu
    val mono: Boolean,
)
// Tek renk: accent = text, onAccent = background, container = surfaceHigh, onContainer = text,
//           tertiary = text, onTertiary = background.
// Renkli:   onAccent = parlaklık(seed) > 0.55 ? #141413 : beyaz
//           container = lerp(surfaceHigh, seed, koyu ? 0.30 : 0.22), onContainer = text
//           tHue = (ton < 90 || ton > 320) ? ton - 35 : ton + 50    (sıcak → gül, soğuk → pembe)
//           tertiary   = koyu ? hsl(tHue, .75, .80) : hsl(tHue, .85, .86)
//           onTertiary = koyu ? hsl(tHue, .60, .18) : hsl(tHue, .60, .25)
// parlaklık = 0.2126 R + 0.7152 G + 0.0722 B
val LocalAts = staticCompositionLocalOf { atsColors(AppSettings(), true) }
```

- `AtsTheme(settings)` bu renklerle bir Material `colorScheme` kurar (primary = accent, surface, background…), `LocalAts`'ı sağlar ve içeriği `Proportional` ile sarar.
- **Arka plan ışıltısı (`glow`):**
  - Ayarlardan açılır, varsayılan kapalı; tek renkte hiç yok.
  - `AtsBackground`, zemine vurgu renginde iki yumuşak radyal ışık çizer.
  - Birinci ışık: merkez (0.5w, 0.78h), yarıçap 1.0w, alfa koyu temada .20, açıkta .12.
  - İkinci ışık: sağ üstte (0.85w, 0), yarıçap 0.8w, alfa birincinin %45'i.
- **Kırmızı/yeşil "hata/başarı" renkleri yok.** Uyarı kutusu `tertiary` zemin ve `onTertiary` yazıyla gösterilir. Tehlikeli eylem metni normal yazı rengindedir; onay penceresi ve geri alma güvence sağlar.

## 7. Tipografi

```kotlin
object Type {
    val title    = TextStyle(fontFamily = FontFamily.Serif, fontSize = 40.sp, fontWeight = FontWeight.Normal)
    val bigTime  = TextStyle(fontSize = 68.sp, fontWeight = FontWeight.Normal, letterSpacing = (-1).sp)
    val hugeTime = TextStyle(fontSize = 76.sp, fontWeight = FontWeight.Light,  letterSpacing = (-1).sp)
    val body     = TextStyle(fontSize = 17.sp)
    val small    = TextStyle(fontSize = 14.sp)
}
```

| Yer | Boyut | Not |
|---|---|---|
| Ana ekran başlığı | serif 34sp | Sekmenin adı |
| Ayarlar ana sayfası | serif 40sp | |
| Ayarlar alt sayfası | serif 28sp | |
| Büyük "hero" cümle | serif 32–34sp, ortalı | Örnek: "17 saat 53 dakika içinde alarm" |
| Kart başlığı / etiket | 15sp, muted | |
| Kartta büyük değer | 56sp Medium | |
| Düğme yazısı | 17sp Medium | Büyük düğmede 19sp SemiBold |
| Ayar grubu başlığı | 12sp SemiBold, harf aralığı 1.6sp, BÜYÜK HARF, muted | Önce çevrilir, sonra büyük harfe çevrilir; Türkçede `i → İ` |
| Bölüm etiketi (`Label`) | 15sp muted | Üstte 20dp, altta 10dp boşluk |
| Rakamlar | Sistem sans-serif | Sabit genişlik gerekiyorsa `fontFeatureSettings = "tnum"` |

## 8. Biçim, ölçü, boşluk

```kotlin
object Radius { val small = 10.dp; val medium = 14.dp; val large = 20.dp; val card = 24.dp }
```

| Öğe | Ölçü |
|---|---|
| Ekran kenar boşluğu | yatay 20dp |
| Başlık satırı | üstte 16dp, altta 4dp |
| Liste aralığı | 12dp (yoğun listelerde 10dp) |
| Kart | `Radius.card`, surface zemin, 1dp outline, iç boşluk yatay 24dp × dikey 18dp |
| Ayar grubu kartı | `Radius.large`, surface, 1dp outline, iç boşluk 4dp |
| Ayar satırı | yükseklik 58dp, tıklama alanı `Radius.medium + 2dp` ile kırpılır, yatay 10–12dp |
| Satırdaki simge kutusu | 38dp, `Radius.small + 1dp`, container zemin, simge 21dp onContainer |
| Simge düğmesi | 48dp, simge 22dp |
| Hap düğme | yükseklik 56dp, yatay 24dp |
| Seçim grubu | yükseklik 48dp, aralık 3dp |
| Alt menü | dış kutu `Radius.large + 6dp`, iç boşluk 6dp, öğe 52dp yükseklik, min 56dp genişlik |
| Anahtar | 60×34dp |

- **Orantılı ölçek (zorunlu):** bütün arayüz ekran genişliğine göre ölçeklenir. Küçük telefonda sığar, tablette ve masaüstünde ferah görünür; sistem yazı boyutu tercihi korunur.
  ```kotlin
  @Composable fun Proportional(content: @Composable () -> Unit) {
      val base = LocalBaseDensity.current ?: LocalDensity.current
      BoxWithConstraints(Modifier.fillMaxSize()) {
          val f = if (constraints.hasBoundedWidth) (constraints.maxWidth / base.density / 400f).coerceIn(0.85f, 1.2f) else 1f
          CompositionLocalProvider(LocalBaseDensity provides base,
              LocalDensity provides Density(base.density * f, base.fontScale), content = content)
      }
  }
  ```
- **Pencereler:** tam ekran pencereler (`usePlatformDefaultWidth = false`) kendi içinde yeniden `Proportional` uygular. Kenar boşlukları `WindowInsets.safeDrawing` ile korunur.

## 9. Hareket

- **Yaylar:**

  | Kullanım | Ayar |
  |---|---|
  | Biçim dönüşümü | `spring(dampingRatio = 0.5, stiffness = 600)` |
  | Basınca küçülme | 0.9×, `spring(0.45, 500)` |
  | Anahtar | `spring(0.6, 500)` |
  | Alt menü genişleme | `spring(0.7, 400)` |

- **Renk geçişleri:** `animateColorAsState` (varsayılan).
- **Belirme (`Appear(index)`):** tanıtım ve boş ekranlarda öğeler sırayla belirir.
  - Her biri `120ms × index` gecikmeyle, düşük zıplamalı yayla gelir.
  - Alfa 0 → 1, aşağıdan 40dp yukarı kayar.
- **Sayfa geçişi (ayarlar):** ileri giderken yeni sayfa sağdan çeyrek ekran kayarak ve belirerek gelir, eskisi sola kayarak solar; geri dönüşte ters yön.
- **Sürekli hareket:** yalnızca anlamı varsa (akan dalga, dönen ibre). Bekleyen ekranda gereksiz animasyon yok.

## 10. Simgeler

- **Dış simge paketi yok:** hepsi kodla `Canvas`'a çizilir.
- **Izgara ve çizgi:** 24 birimlik ızgara; çizgi kalınlığı 1.8 birim, uçlar ve birleşimler yuvarlak (`StrokeCap.Round`, `StrokeJoin.Round`).
- **Dolgu:** çoğunlukla dolgusuz çizgi. Küçük noktalar (palet, sürükleme tutamağı) dolu daire.
- **Kullanım:** `Icon(glyph: Glyph, color: Color, modifier, size = 26.dp)`; `u = size / 24`, koordinatlar ızgara biriminde verilir.
- **Mevcut `Glyph` listesi:** Stopwatch, Alarm, Hourglass, Globe, Plus, Settings, Close, Check, Up, Down, Trash, Drag (2×3 nokta), ChevronRight, ChevronLeft, Palette, Menu, Bell, Image, Shield, Info, Code, Offline, Refresh, Edit, Widgets, Language, Mail, Link (kutudan çıkan ok), Region.
- **Yeni simge** aynı kurallarla `Glyph` enum'una eklenir. Basit, tanınır ve en fazla 4–5 çizgi olur.

## 11. Bileşen kataloğu

Adlarda `Saat` önekinin yerine `Ats` kullan (`AtsTheme`, `AtsSwitch`, `LocalAts`…). Davranışlar aynen korunur.

### Şekiller

```kotlin
/** Kenarı dalgalı kurabiye: ana eylem düğmesi ve logo. */
class CookieShape(private val lobes: Int = 9, private val depth: Float = 0.045f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val p = Path(); val cx = size.width / 2; val cy = size.height / 2; val r = minOf(cx, cy)
        for (i in 0..180) {
            val t = i / 180f * 2 * PI
            val rr = r * (1f - depth + depth * cos(lobes * t).toFloat())
            val x = cx + (rr * cos(t - PI / 2)).toFloat(); val y = cy + (rr * sin(t - PI / 2)).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close(); return Outline.Generic(p)
    }
}
/** Basınca köşe yüzdesi yaylanarak değişir (50 = tam yuvarlak). */
@Composable fun morphShape(source: MutableInteractionSource, rest: Int, pressed: Int): RoundedCornerShape {
    val isPressed by source.collectIsPressedAsState()
    val pct by animateIntAsState(if (isPressed) pressed else rest, spring(dampingRatio = 0.5f, stiffness = 600f))
    return RoundedCornerShape(pct)
}
```

`wavyArc(center, radius, amplitude, waves, startDeg, sweepDeg, phase)`: dalgalı halka yolu. `phase` zamanla artınca dalga akar. İlerleme halkalarında kullanılır.

### Temel bileşenler

| Bileşen | Görünüm ve davranış |
|---|---|
| `Txt(text, style, color, modifier, center = false, translate = true)` | `BasicText` üzerinde çalışır ve metni otomatik `t()` ile çevirir. Özel ad, sayı ya da kullanıcı verisi için `translate = false`. |
| `AtsSwitch(checked, onChange)` | 60×34 hap iz.<br>**Açık:** iz accent; başparmak 26dp onAccent, içinde accent renkli tik.<br>**Kapalı:** iz surfaceHigh, 2dp muted kenar; başparmak 18dp muted.<br>Konumu x 6dp ↔ 30dp arasında yaylanır. Erişilebilirlik açıklaması "Etkin" / "Devre dışı". |
| `SwitchRow(title, checked, onChange, description?)` | Başlık 17sp, açıklama 14sp muted; sağda anahtar, dikey boşluk 10dp. |
| `RoundIconButton(glyph, description, highlight = false, onClick)` | 48dp, köşe yüzdesi %28 → basınca %50.<br>**Normal:** surface zemin ve 1dp outline.<br>**`highlight`:** tertiary zemin, onTertiary simge. Ekleme ("+") düğmesi bu türdür. |
| `PillButton(text, filled, onClick, modifier, glyph?)` | Yükseklik 56dp, %28 → %50 dönüşüm.<br>**`filled`:** accent zemin, onAccent yazı.<br>**Tonal:** container zemin, onContainer yazı.<br>Simge 22dp, yazıdan 10dp önce. |
| `BigRoundButton(text, filled, onClick, enabled = true, size = 108.dp)` | **Ana eylem:** kurabiye şekli, boyutu +12dp, accent zemin.<br>**İkincil:** %30 köşeli, surfaceHigh zemin.<br>Basınca 0.9× küçülür. Yazı 19sp SemiBold (7 harften uzunsa 17sp). |
| `ChoiceGroup(options, selected, onSelect)` | Bitişik dilimler, aralık 3dp, yükseklik 48dp.<br>Uçlardaki köşeler `Radius.medium`, iç köşeler 4dp.<br>**Seçili dilim:** tamamen `Radius.medium` yuvarlak, accent zemin, solda 16dp tik. Diğerleri surfaceHigh. |
| `BottomNav(items, selected, showLabels, onSelect)` | Altta ortalı, yüzen kutu: surface zemin, 1dp outline.<br>**Seçili öğe:** accent zemine geçer ve etiket açıksa adıyla birlikte genişler (adın ilk kelimesi, 15sp SemiBold).<br>Diğerleri yalnızca muted simgedir. En fazla 5 sekme. |
| `Group(title) { rows }` | Ayarlar ana sayfasında grup: BÜYÜK HARF muted başlık (solda 14, üstte 24, altta 8dp) ve altında kenarlıklı kart. |
| `MenuRow(glyph, title, value?, badge?, swatch?, chevron = true, onClick)` | 38dp simge kutusu, başlık; sağda muted değer, isteğe bağlı renk örneği ya da sayı rozeti, en sağda ok. |
| `RadioCard(options, selected, example(value), onSelect)` | Kenarlıklı kartta 58dp'lik satırlar. Sağda örnek değer (SemiBold muted) ve 24dp daire.<br>**Seçili daire:** accent dolu, içinde 14dp tik. **Diğerleri:** 2dp muted halka. |
| `ColorRow(title, value, autoLabel, shown, onOpen, onReset)` | 30dp renk dairesi, başlık ve altında "Otomatik" ya da HEX değeri.<br>Değer özelse "Sıfırla" küçük düğmesi; en sağda ok. |
| `ColorPickerDialog(initial, title, onPick, onDismiss)` | Hazır palet, serbest seçim (HSV ton çubuğu + doygunluk/parlaklık alanı), HEX alanı ve canlı önizleme. Tamamen kodla çizilir. |
| `CustomColorSwatch` | Vurgu sıralarının sonundaki "özel renk" dairesi; dokununca seçiciyi açar. |
| `TimeText(hour, minute, style, color)` | Saat yazar. 12 saatlik düzende ÖÖ/ÖS eki %32 boyda, %70 saydam ve tabana hizalı. |
| `Label(text)`, `Inset { }` | Alt sayfa bölüm etiketi ve 8dp yatay iç boşluk. |
| `Divider()` | 1dp outline çizgi. |
| Uyarı kutusu | `Radius.large`, tertiary zemin; solda 24dp Info simgesi, SemiBold başlık ve küçük açıklama. Durum iyiyse surface zemin ve accent Check simgesi. |
| `UndoBar` | Silmeden sonra 5 saniye altta görünür: surfaceHigh, 16dp köşe; "X silindi" ve sağda accent SemiBold "Geri al". |

### Etkileşim kalıpları

- **Kart listesi:**
  - Dokun = düzenle.
  - Basılı tut ve bırak = küçük menü ("Sil" vb., `DropdownMenu`).
  - Basılı tut ve sürükle = sırala; sürüklenen kart hafif büyür.
  - Yana kaydır = sil, ardından `UndoBar`.
- **Sıralanabilir listeler:** solda 2×3 noktalı sürükleme tutamağı (`Glyph.Drag`) bulunur; tutamağa dokununca sürükleme hemen başlar, satırı basılı tutmak da sürükler.
- **Kritik eylem:** ana eylem büyük ve göz önünde, geri dönüşü olmayan eylem küçük ve sönük. Örnek: çalan alarmda "Ertele" kurabiye ve büyük, "Kapat" küçük.
- **Boş durum:**
  - Ortada simge ve başlık (20sp), altında tek satır muted ipucu.
  - Liste altında muted ipucu: "Seçenekler için basılı tut, silmek için kaydır".

## 12. Ekran kalıpları

### Ana iskelet

```
AtsBackground
└─ Column (safeDrawing insets, yatay 20dp)
   ├─ Başlık satırı: [Sekme adı, serif 34sp, weight 1] [+ highlight] [10dp] [Ayarlar]
   ├─ İçerik (weight 1)  + UndoBar altta
   └─ BottomNav (üst 8dp, alt 12dp) — tek sekme kaldıysa gizlenir
```

- **Hero başlık:** ana sekmede büyük bir ortalı serif cümle olabilir (Saat'te "… içinde alarm" ve altında tarih). Bu durumda küçük başlık gizlenir; hero kaydırılıp kaybolunca başlık belirir.
- **Sekmeler (`Tab` enum):** kullanıcı Ayarlar → Alt menü'den sekmeleri gösterir, gizler, sürükleyerek sıralar ve etiketleri açar/kapatır. Uygulama ilk açılışta `startTab` sekmesiyle açılır. İsteğe bağlı sekmeler (Saat'te Dünya saati) varsayılan olarak gizli gelir.

### Düzenleyici

- Tam ekran pencere, background zemin.
- Üstte geri/kapat ve serif başlık; içerik kaydırılabilir.
- Altta yan yana iki hap düğme: tonal "İptal" ya da "Sil", filled "Kaydet".
- Sistem seçiciler (saat, tarih) Material3'ten alınır ama temaya boyanır. Saat seçici `is24Hour = !I18n.use12h` alır.

### Ayarlar (`SettingsDialog`)

- Tam ekran pencere. Ana sayfada başlık "Ayarlar" (40sp) ve sağda Kapat düğmesi.
- Alt sayfada solda Geri düğmesi ve başlık (28sp). Geri tuşu önce ana sayfaya döner.
- İçerik `verticalScroll`; yatay 16dp, en altta 32dp boşluk.
- Ana sayfanın grupları:
  1. **GÖRÜNÜM:** Tema ve renk (değer: tema adı + renk örneği) · Alt menü (değer: "{n} sekme") · Uygulamacıklar (yalnızca `hasWidgets`) · Dil (değer: dil adı) · Yerel ayarlar (değer: örnek saat "06.56")
  2. **<UYGULAMAYA ÖZEL>:** örneğin Saat'te ALARM grubu: Ses ve titreşim · Erteleme ve susma · Çalma ekranı
  3. **YARDIM:** İzinler (eksik sayısı rozet olarak; yalnızca izin varsa) · Tanıtımı yeniden göster (ok yok) · Hakkında
- Alt sayfalar:
  - **Tema ve renk:**
    - Tema `ChoiceGroup`'u: Sistem/Koyu/AMOLED/Açık.
    - Vurgu sırası: Tek renk + 6 hazır renk + özel renk.
    - Vurgu renkli ise "Arka plan ışıltısı" anahtarı.
  - **Alt menü:**
    - "Görünen sekmeler" listesi: solda tutamak, sağda gizleme.
    - "Gizli sekmeler" listesi.
    - "Simge adlarını göster" anahtarı.
    - "Açılış sekmesi" seçimi (uygulama hangi sekmeyle açılsın).
  - **Dil:** RadioCard: "Türkçe", "English", "Français", "Español", "Deutsch".
  - **Yerel ayarlar:** §15.
  - **Uygulamacıklar:** §16.
  - **İzinler:** her izin bir kart: başlık, açıklama ve durum. Düğme, izin verilmemişse filled "İzin ver"; sistem durumu bildirmiyorsa tonal "Aç".
  - **Hakkında:** §13.

## 13. Her uygulamada aynen bulunan ekranlar

1. **Tanıtım (ilk açılış, iki adım):**
   - **Karşılama:**
     - 84dp surface daire içinde 44dp accent uygulama simgesi; ara ara hafifçe sallanır.
     - Serif başlık "<Ad>'e hoş geldin" ve muted alt başlık "Sade, güvenilir ve tamamen senin.".
     - 3 özellik kartı (18dp köşe, surface, 16dp iç boşluk): 44dp surfaceHigh daire içinde accent simge, 18sp başlık ve küçük açıklama.
     - Hepsi `Appear` ile sırayla gelir.
   - **İzinler:**
     - Daire içinde Shield simgesi ve serif başlık (ör. "Alarm her koşulda çalsın").
     - Altında "Bunları sonra Ayarlar → İzinler'den de açabilirsin."
     - Ardından uyarı kutusu ve izin listesi.
     - Uyarı kutusu, izin eksikse: "İzin vermezsen … doğru çalışmayabilir" + somut sonuçlar + "Aşağıdaki izinleri vermeni öneririz."
     - Hepsi verildiyse: "Her şey hazır".
   - Altta 160dp genişlikte filled hap düğme: "Devam", son adımda "Başla". Ayarlarda "Tanıtımı yeniden göster" bu akışı tekrar açar.
2. **Keep Android Open penceresi:**
   - Tanıtımdan sonra, ana ekranda **yalnızca bir kez** gösterilir (`keepOpenShown`). Geri tuşu ve dışarı dokunma kapatmaz.
   - İçerik: Shield simgesi (container kutuda) ve "Keep Android Open" başlığı (serif 28sp, çevrilmez).
   - Paragraf 1: "Google, Eylül 2026'dan itibaren aşamalı olarak sertifikalı Android cihazlarda, Play Store dışından kurulanlar dahil tüm uygulamaların geliştiricilerinin kimlik bilgilerini Google'a doğrulatmasını zorunlu kılacağını duyurdu. Bu, istediğin uygulamayı özgürce kurabilme hakkını kısıtlıyor ve bağımsız, açık kaynak geliştiricileri zor durumda bırakıyor."
   - Paragraf 2 (muted): "<Ad>, Google Play'de yayınlandığı için cihazında çalışmaya devam edecek. Yine de cihazın senin; neyi kuracağına sen karar vermelisin. Bu yüzden açık Android'i destekliyoruz."
   - Düğmeler: tonal "Ayrıntılar" (Link simgesi, https://keepandroidopen.org açar) ve filled "Tamam" (kapatır).
3. **Hakkında:**
   - Üstte kart: 72dp `Radius.large` accent kutu içinde 40dp onAccent uygulama simgesi, ad (serif, çevrilmez) ve "Sürüm x.y.z".
   - Üç özellik satırı (simge kutusu + başlık + açıklama):
     - Code – "Açık kaynak" / "GPL-3.0 lisanslı. Kodu herkes inceleyebilir, değiştirebilir, paylaşabilir."
     - Offline – "Tamamen çevrim dışı" / "İnternet izni yok. Hiçbir veri cihazdan çıkmaz."
     - Shield – "Reklamsız, takipsiz" / "Analitik, reklam ya da hesap yok."
   - "İletişim" kartı (her satırda sağda Link simgesi):
     - Mail – "E-posta" / ardatugrasesli@proton.me → `mailto:`
     - Code – "Kaynak kodu" / github.com/ardatugrasesliorgtr/ats<ad>
     - Globe – "Web sitesi" / ardatugrasesli.org.tr/apps/<ad>
   - En altta ortalı, muted: "❤️ ile Arda Tuğra SESLİ tarafından yapıldı" (diğer dillerde "Made with ❤️ by {0}" vb.).

## 14. Dil ve metin

- **Ana dil Türkçe:** TDK yazımı, "sen" hitabı, kısa, sıcak ve açık cümleler. Teknik jargon yok.
- **Diğer diller:** EN, FR, ES, DE.
- **Çeviri yöntemi:**
  ```kotlin
  enum class Language(val label: String) { TR("Türkçe"), EN("English"), FR("Français"), ES("Español"), DE("Deutsch") }
  object I18n { var language by mutableStateOf(Language.TR); var timeSeparator by mutableStateOf(':'); var use12h by mutableStateOf(false) }
  fun t(key: String, vararg args: Any): String   // anahtar = Türkçe metin; {0},{1} yer tutucu
  // Translations.kt: val translations = mapOf("Alarm yok" to listOf("No alarms", "Aucune alarme", "Sin alarmas", "Keine Wecker"), …)
  ```
  - Eksik çeviride Türkçe metin görünür.
  - Yeni her metin **aynı değişiklikte** dört dile çevrilir.
- **Çoğullar** ayrı anahtar olur: `"1 gün"` / `"{0} gün"`. Almancada hâl eki gerekebilir ("{0} Tagen").
- **Aynı Türkçe kelime iki anlamda kullanılacaksa ayrı anahtar aç.** Örnekler: "Saniye" (birim) ile "Saniye ibresi"; "Açık" (tema) ile "Etkin" (anahtar durumu); "Saat" (uygulama adı, çevrilmez) ile "saat" (birim).
- **Gün ve ay adları** dile göre listeden gelir (TR: Pzt Sal Çar Per Cum Cmt Paz; Oca Şub Mar…).
- **Sözlük:**

  | Kullan | Kullanma |
  |---|---|
  | uygulamacık | widget |
  | Tamam | |
  | Ayrıntılar | |
  | Sil | |
  | Geri al | |
  | Kaydet | |
  | İptal | |
  | Etkin / Devre dışı | |
  | Varsayılan | |
  | Otomatik | |
  | Sıfırla | |
  | Bölgeye göre | |
  | İzinler | |
  | Tanıtım | |
  | Hakkında | |
  | Yerel ayarlar | |

- **Android metinleri:** bildirim kanalları ve bildirim metinleri de `t()` ile yazılır. `res/values-*` yalnızca manifest ve uygulamacık adları için kullanılır.

## 15. Yerel biçimler

- **Saat ile dakika ayracı:**
  - Türkiye "06.56", Evrensel "06:56".
  - Seçenekler: Bölgeye göre (TR ise nokta; varsayılan), Türkiye, Evrensel.
- **Saat düzeni:**
  - Seçenekler: Bölgeye göre (varsayılan), 24 saat, 12 saat (ÖÖ/ÖS).
  - 12 saati varsayılan kullanan bölgeler: US, CA, AU, NZ, PH, IN, PK, BD, EG, SA, MY, CO, MX.
  - 12 saatte `"6.56 ÖS"` biçimi; büyük yazılarda ek küçük gösterilir (`TimeText`).
- **Süreler** (kronometre, zamanlayıcı, geri sayım) her zaman ":" kullanır: "04:59", "01:02:03".
- **Kapsam:** her yerde geçerli. Ekranlar, bildirimler, uygulamacıklar (TextClock kalıbı koddan yazılır) ve sistem seçicileri dahil.
- **Yerel ayarlar sayfası:**
  - Ayraç RadioCard'ı ve altında açıklama.
  - Saat düzeni RadioCard'ı (örnek akşam saatiyle gösterilir).
  - "Sistem" bölümünde "Sistem saatini düzenle" satırı: `Settings.ACTION_DATE_SETTINGS`, açılmazsa genel ayarlar.
- **Tarih biçimleri:**

  | Dil | Örnek |
  |---|---|
  | TR | "23 Ara Çar 06.56" / "22 Aralık Salı" |
  | EN | "Wed, Dec 23 6:56 AM" |
  | DE | "Mi, 23. Dez. 06:56" |
  | FR, ES | "gün g ay saat" |

- **Haftanın ilk günü:** takvim gibi uygulamalarda Türkiye'de pazartesi. Diğer bölgeler için ayrı bir "Bölgeye göre" ayarı önerilir.
- **Desteklenen dillerin hepsi soldan sağa yazılır;** sağdan sola dil desteği şimdilik yok.

## 16. Uygulamacıklar (Android)

- **Ayarlar sayfası:**
  - Canlı önizleme (duvar kâğıdı geçişi `#5B6E8C → #C98A6B → #2E3A4F` üzerinde).
  - Saydamlık kaydırıcısı ("Saydam" ↔ "Opak").
  - Renkler kartı: Arka plan ("Temaya uygun"), Yazı ("Otomatik").
  - Açıklama: "Otomatik renkler zemine göre açık ya da koyu seçilir."
  - Uygulamacığa özel bölümler.
- **Stil hesabı:** `widgetStyle(settings, darkTheme)` hem önizleme hem gerçek uygulamacık için tek yerden hesaplanır.
  - Zemin: özel renk ya da tema (koyu #1F1E1D, açık #FAF9F5).
  - Yazı: özel renk ya da zemin parlaklığı > 0.5 ise #141413, değilse #F5F4EF.
  - Muted: yazının %70 saydamı ya da taban paletin muted rengi.
  - Saydamlık 0..255.
- **Düzen:**
  - FrameLayout kökü içinde `ImageView @id/bg`: beyaz, 24dp köşeli şekil.
  - Zemin `setColorFilter` ile boyanır, saydamlık `setImageAlpha` ile verilir.
  - Kök tıklanınca uygulama açılır.
  - Çipler yarı saydam (#26FFFFFF ya da #14000000).
- **Zaman:**
  - Saat ve tarihi `TextClock` ya da `AnalogClock` kendisi günceller. **Dakikalık güncelleme kurma.**
  - Veri değişince `combine(settings, veri)` dinleyicisiyle, ilgili olaylarda ve `updatePeriodMillis = 30 dk` ile yenilenir.
- **Android 12+ (API 31):**
  - AnalogClock ibreleri ve renkleri `setIcon` / `setColorStateList` ile değiştirilir, `Build.VERSION.SDK_INT >= 31` koşuluyla.
  - Eski sürümde bu seçenekler soluk gösterilir ve nedeni yazılır.
- **Ortak geometri:** önizleme ve gerçek uygulamacık aynı veriden çizilir (Saat'te `Dial.kt`).
- **Boyutlar:** 2×2 kare, 3×1 şerit, 4×2 geniş. Ad ve açıklama dört dilde `strings.xml`'de; `previewLayout` var.

## 17. Logo ve simge

- **Ortak taban:** koyu zemin #1F1E1D üzerinde açık renkli (#F5F4EF) **9 dilimli kurabiye**.
  - 108 birimlik adaptive icon'da merkez 54,54, yarıçap 30, dalga derinliği 2.
  - Formül: `r(θ) = 30 + 2·cos(9θ)`.
- **İç simge:** mürekkep rengi (#141413), kalın (4.5–6 birim) yuvarlak uçlu çizgiler; tek bir mercan (#D97757) nokta.
  - Saat: ibreler 9.05'te ve merkezde mercan nokta.
  - Takvim: üstte iki halka, ortada büyük rakam, mercan nokta bugünü gösterir.
  - Hesap makinesi: + ve =; mercan nokta eşittir işaretinde.
- **Dosyalar:**
  - Ana kopya `logo/<ad>-logo.svg`: 512×512, köşesi 116 olan koyu kare içinde.
  - Android: `ic_launcher_foreground.xml` (vektör), arka plan `@color/icon_bg`.
  - `ic_launcher_monochrome.xml`: Android 13+ temalı simge; kurabiye dış çizgi + iç simge, beyaz.
  - Android 5–7.1: `mipmap/ic_launcher.xml`, oval zemin + ön plan.
- **Canlı simge yapılamaz:** uygulama menüsündeki simge değişen bilgi gösteremez; bu yalnızca Google'ın kendi uygulamalarına tanınmış bir istisna. Canlı bilgi uygulamacıkla verilir.

## 18. Çalışma yöntemi

- **Küçük sürümler** (0.1.0, 0.2.0…): her biri telefonda denenebilir bir APK. `versionCode` ile `appVersion` / `APP_VERSION` birlikte artar. 1.0.0 Play yayını demektir.
- **Her teslimden önce:**
  ```bash
  ./gradlew :composeApp:desktopTest :composeApp:assembleDebug :composeApp:lintDebug
  ```
  Testler geçmeli, lint **0 hata** vermeli. Uyarılar gözden geçirilir; `UnusedAttribute` ve uzun `VectorPath` zararsız.
- **Görsel doğrulama:**
  - Geçici bir `desktopTest/Shots.kt` dosyasında `ImageComposeScene(412, 892, Density(1f))` ile ekran görüntüsü alınır.
  - Animasyonlar için 25 kare çizilir, kareler arasında `Thread.sleep(30)`.
  - Kaydırılabilir sayfa için yüksekliği sınırlı bir kapsayıcı kullanılır.
  - Koyu/açık tema ve TR/EN birlikte kontrol edilir.
  - Bu dosya commit'ten **önce silinir**.
  - SVG önizlemesi Playwright/Chromium ile alınır.
- **Testler:**
  - Biçimleme (ayraç, 12 saat), çeviri (`t()` dil değişimi), ayar geçişi (`migrate`) ve saf hesaplar.
  - Biçim durumu `@BeforeTest` ile sıfırlanır: `timeSeparator = ':'`, `use12h = false`.
- **Commit:** Türkçe başlık ve maddeler. README güncel tutulur (özellikler, derleme, bilinen sınırlamalar, geliştirici, lisans).
- **Dürüst rapor:**
  - Doğrulanamayan şey açıkça söylenir ("telefonda denenmedi", "çeviriler ana dili konuşan biri tarafından gözden geçirilmedi").
  - Platform sınırı varsa sebebiyle söylenir, yerine yapılabilecek olan önerilir.

## 19. Yeni uygulama tasarlama süreci

Arda "X yap" dediğinde **kod yazmadan önce** aşağıdakileri kısa bir öneri olarak sun. Uzun yazma; tablo ve madde kullan.

1. **Tek cümle:** uygulama ne yapar, kim için.
2. **Kapsam:**
   - 0.1 sürümünde olacak en küçük işe yarar çekirdek.
   - "Sonra" listesi.
   - Bilerek yapılmayacaklar (ör. bulut eşitleme: ilkelere aykırı).
3. **Sekmeler (BottomNav, 2–5 adet):**
   - Her birinin adı ve Glyph'i.
   - Hangisi varsayılan, hangisi isteğe bağlı (gizli gelir).
4. **Her ekranın kalıbı:**
   - Başlık satırı düğmeleri, hero cümle (varsa), kart listesi ya da özel görünüm.
   - Boş durum metni.
   - Düzenleyici alanları.
5. **İmza anı:** bu uygulamaya özel tek bir Expressive öğe. Örnekler: kurabiye biçimli ana düğme, dalgalı ilerleme, yaylanan bugün işareti.
6. **Uygulamaya özel ayar grubu** (§12'deki 2. grup) ve alt sayfaları.
7. **İzinler** ve her birinin gerekçesi (yoksa "izin gerekmez").
8. **Uygulamacık önerileri:** boyut ve içerik.
9. **Logo taslağı:** kurabiye içine ne çizilecek.
10. **Veri modeli:** `@Serializable` sınıflar, `AppSettings`'e eklenecek alanlar.
11. **Sürüm planı:** 0.1 → 0.2 → … her biri bir cümle.
12. **Arda'ya en fazla 3 karar sorusu,** her biri seçenekli. Önerdiğin seçeneği belirt.

Onay gelince iskeleti kur:
- Önce ortak katman: §3 dosya ağacı, Theme/Components/Shapes/Icons/I18n/Onboarding/KeepAndroidOpen/Settings/Hakkında/Yerel ayarlar.
- Sonra uygulamaya özel ekranlar.
- İlk APK'yı ver.

### Ayarı tutturmak için örnek: "Takvim yap"

- **Tek cümle:** Telefonun takvimini okuyan ya da kendi etkinliklerini tutan, çevrim dışı, sade bir takvim.
- **Sekmeler:**
  - **Ay:** varsayılan. Izgarada bugün kurabiye biçiminde vurgulanır; etkinlik günlerinde küçük nokta.
  - **Gündem:** yaklaşan etkinlikler kart listesi.
  - **Hafta:** isteğe bağlı.
- **Hero:** "Bugün 2 etkinlik" + tarih.
- **Düzenleyici:** başlık, tarih, saat ya da tüm gün, tekrar (ChoiceGroup: Yok/Günlük/Haftalık/Aylık/Yıllık), hatırlatma, renk (vurgu paletinden).
- **İmza anı:** ay değiştirirken yaylanan sayfa geçişi; bugün kurabiye biçiminde.
- **Ayar grubu TAKVİM:** Haftanın ilk günü (Bölgeye göre/Pazartesi/Pazar), Hafta numaraları, Varsayılan hatırlatma, Hatırlatma sesi.
- **İzinler:** bildirim, tam zamanlı alarm (hatırlatma için). Telefonun takvimini okuma izni yalnızca o özellik istenirse.
- **Uygulamacıklar:** 4×2 ay ızgarası, 4×2 gündem.
- **Kapsam uyarısı:** Takvim, Saat'ten büyük bir iş (tekrar kuralları, saat dilimleri, hatırlatmalar). 0.1 sürümü yalnızca kendi etkinlikleri + ay görünümü olmalı.

## 20. Platform sınırları (Arda'ya doğru bilgi ver)

- **Android 5.0 altı** desteklenemez.
- **Uygulama simgesi** canlı bilgi gösteremez (§17).
- **Android 12 öncesinde** uygulamacıkta ibre rengi ve saniye ibresi yok; uygulamacıklar dakikadan sık kendiliğinden güncellenemez (TextClock/AnalogClock hariç).
- **Pil optimizasyonu ve üretici kısıtları** (Xiaomi, Samsung vb.) zamanlı işleri geciktirebilir. İzinler sayfasında "otomatik başlatma" yönlendirmesi ve dürüst açıklama verilir.
- **Galeri resimlerinde EXIF yönü** uygulanmalı, yoksa dik fotoğraflar yan görünür.
- **Bileşen imzasına parametre eklerken sırayı bozma** (ör. `highlight` hep `onClick`'ten önce); konumsal çağrılar kırılır.
- **Masaüstü** Linux'ta çalışır. Android'e özel özellikler (uygulamacık, sistem ayarları) orada gizlenir.
