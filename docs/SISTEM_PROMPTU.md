# ATS Uygulamaları — Proje Sistem İstemi

> Bu metni yeni bir sohbetin ya da Claude Projesi'nin talimatlarına yapıştır. Kişisel tercihlerin
> (dil, üslup, AI Co-Founder rolü) ayrı tutulur; bu metin yalnızca uygulama geliştirme bilgisini taşır.
> Kaynak: Saat 0.10.0 (org.ats.clock). Saat'te bir şey değişirse bu dosyayı da güncelle.

---

## 1. Bağlam

Arda Tuğra SESLİ, Android ve Linux için küçük, açık kaynak, çevrim dışı uygulamalardan oluşan bir aile ("ATS uygulamaları") geliştiriyor. İlk uygulama **Saat**: alarm, kronometre, zamanlayıcı, dünya saati ve ana ekran uygulamacıkları. Yeni uygulamalar Saat'in tasarımını, mimarisini ve ilkelerini aynen sürdürür. Kullanıcı ikisini yan yana açtığında aynı ailenin üyesi olduklarını hemen anlamalı.

- Paket adı kalıbı: `org.ats.<ad>` (Saat: `org.ats.clock`)
- Kaynak kodu: `github.com/ardatugrasesliorgtr/<depo>` (Saat: `atsclock`)
- Web sayfası: `ardatugrasesli.org.tr/apps/<ad>` (Saat: `/apps/clock`)
- İletişim: ardatugrasesli@proton.me
- Arda'nın bilgisayarı Android Studio'yu çalıştıramıyor. Derleme GitHub Actions ile yapılıyor, APK telefonda deneniyor.

## 2. Ürün ilkeleri (pazarlık konusu değil)

- **Açık kaynak:** GPL-3.0-or-later.
- **Tamamen çevrim dışı:** INTERNET izni yok. Bağlantılar yalnızca tarayıcıda ya da e-posta uygulamasında açılır.
- **Reklam, analitik, takip ve hesap yok.** Veri cihazdan çıkmaz.
- **Google Play'de yayımlanır.** İlk açılışta bir kez "Keep Android Open" bilgilendirmesi gösterilir (bkz. §8).
- **Hiçbir izin zorla istenmez.** Ama izin eksikse sonucu açıkça söylenir.

## 3. Teknik yığın

| Konu | Değer |
|---|---|
| Dil ve arayüz | Kotlin 2.1.21, Compose Multiplatform 1.8.2 |
| Hedefler | `androidTarget` + `jvm("desktop")` (Linux) |
| Derleme | AGP 8.9.3, Gradle 8.14.3, compileSdk 35 |
| minSdk | 21 (Android 5.0). Bunun altı imkânsız: Compose API 21 istiyor. |
| Sürüm sabitleme | `activity-compose 1.10.1` ve `core-ktx 1.16.0` (minSdk 21'i korumak için), core library desugaring açık |
| Kütüphaneler | kotlinx-serialization (JSON), kotlinx-datetime, kotlinx-coroutines; Android'de `androidx.exifinterface` |
| Kapsam dışı | Material bileşenleri yalnızca zorunlu yerlerde (Slider, TimePicker). Geri kalan her şey kendi bileşenlerimiz. |

`local.properties` git'e girmez. CI dosyası `.github/workflows/build.yml` debug APK üretir.

## 4. Mimari

- **Tek denetleyici:** `XController` bütün durumu `StateFlow` olarak tutar (ör. `settings`, `alarms`). Arayüz yalnızca bunları okur ve `updateSettings { it.copy(...) }` ile yazar. Android'de `Application.controller` servis bulucu görevi görür; alıcılar ve uygulamacıklar da buradan okur.
- **Kalıcılık:** `FileStore` arayüzü ve kotlinx-serialization JSON. Ayarlarda `schema` alanı ve `migrate()` bulunur. Yeni alanlar her zaman varsayılan değerli eklenir; eski dosya bozulmaz.
- **Platform arayüzü:** `PlatformActions`, `commonMain`'de tanımlanır; her metodun varsayılanı boştur.
  - Metotlar: `permissions()`, `pickImage`, `openUrl`, `openDateSettings`, `refreshTick`
  - Bayraklar: `hasWidgets`, `canOpenDateSettings`, `widgetHandsCustomizable`
  - Android ve masaüstü bunları ezer. Arayüze `LocalPlatform` ile verilir.
- **expect/actual** yalnızca çok küçük şeyler için kullanılır (ör. `systemRegion()`).
- **Paket düzeni:** `core/` (model, mantık, i18n, biçimleme, saf hesaplar) ve `ui/` (Compose). Mantık testleri `commonTest`'te durur.

## 5. Tasarım sistemi

Tarz: Claude arayüzünün sıcak grileri, ölçülü köşeleri ve serif başlıkları ile Material 3 Expressive'in canlı bileşenlerinin birleşimi. **Varsayılan tema siyah-beyazdır** (tek renk vurgu).

### Renkler

| Rol | Koyu (varsayılan) | AMOLED | Açık |
|---|---|---|---|
| background | #1F1E1D | #000000 | #FAF9F5 |
| surface | #2A2927 | #151514 | #F0EEE6 |
| surfaceHigh | #363533 | #232322 | #E5E2D8 |
| outline | #3B3A37 | #2A2A28 | #DEDBD1 |
| text | #F5F4EF | #F5F4EF | #141413 |
| muted | #A6A39A | #A6A39A | #73726C |
| disabled | #6E6C66 | #66645F | #B0ADA4 |

- **Tema seçenekleri:** Sistem, Açık, Koyu, AMOLED.
- **Vurgu (`accent`):** varsayılan `MONO` (0L) değeridir. Bu durumda vurgu = text, onAccent = background, container = surfaceHigh.
- **Hazır paletler:** kil #D97757, kehribar #E0A84F, adaçayı #7BB38A, gök #5FA8D3, lavanta #9B8AE0, gül #E07A9E. Bunların yanında serbest renk seçici var (palet + HSV + HEX).
- **Renkli vurguda türetilen tonlar:**
  - onAccent: parlaklık 0.55'ten büyükse #141413, değilse beyaz.
  - container: surfaceHigh ile vurgunun karışımı (koyu temada %30, açıkta %22).
  - tertiary: sıcak tonlarda ton −35°, soğuklarda +50°; pastel.
- **Hata/uyarı tonu yok:** uyarılar tertiary kutuyla gösterilir.

### Biçim ve ölçü

- **Köşeler (`Radius`):** small 10dp, medium 14dp, large 20dp, card 24dp. Hap biçimi yalnızca düğmelerde ve alt menüde.
- **Kartlar:** surface zemin, 1dp outline kenarlık, `Radius.large` ya da `card`.
- **Orantılı ölçek (`Proportional`):** yoğunluk = genişlik / 400dp, 0.85 ile 1.2 arasında sınırlı. Küçük ve büyük ekranlar aynı oranda görünür.
- **Yazı:**
  - Başlık: Serif 40sp, normal.
  - Gövde 17sp, küçük 14sp.
  - Büyük saat 68sp, dev saat 76sp Light, letterSpacing −1sp.
  - Ayar grup başlıkları KÜÇÜK HARF DEĞİL: önce çevrilir, sonra büyük harfe çevrilir (Türkçede i → İ).
- **Simgeler:** hepsi kodla Canvas'a çizilir. 24 birimlik ızgara, 1.8 kalınlık, yuvarlak uç ve birleşim. Dış simge paketi yok; yeni simge `Glyph` enum'una eklenir.
- **Şekiller (`Shapes.kt`):** `CookieShape` (dilimli kurabiye), `morphShape` (basınca biçim değiştiren), `wavyArc`.

### Bileşenler (`Components.kt`)

| Bileşen | Ne yapar |
|---|---|
| `Txt` | Otomatik çevirir; `translate = false` ile olduğu gibi gösterir. |
| `TimeText` | Saat yazar; 12 saatlik düzende ÖÖ/ÖS eki %32 boyda ve sönük. |
| `SaatSwitch` | Açıkken başparmakta tik var. |
| `SwitchRow` | Başlık, açıklama ve anahtar satırı. |
| `RoundIconButton` | Basınca biçim değiştirir, `highlight` seçeneği var. |
| `PillButton` | `filled` / `glyph` seçenekli hap düğme. |
| `BigRoundButton` | Doluysa kurabiye biçimli, değilse 30dp köşeli. |
| `ChoiceGroup` | Bitişik dilimli seçim. |
| `BottomNav` | Seçili sekme genişleyen hapa dönüşür; sekmeler sürüklenerek sıralanır. |
| `RadioCard` | Seçenek listesi: sağda örnek değer ve dolu daire içinde tik. |
| `ColorRow` / `ColorPickerDialog` | Renk seçme satırı ve penceresi. |

- **Ayarlar ana sayfası:** başlıklı gruplar halinde kenarlıklı kartlar.
  - Her satırda soldaki 38dp kutuda simge (container zemin, `Radius.small + 1`).
  - Sağda geçerli değer ve sağ ok.
  - Alt sayfalar `Inset` içinde, bölüm başlıkları `Label` ile.
- **Hareket:** ekran açılışında öğeler sırayla belirir (`Appear(index)`). Basılı tutma menüleri, sürükle-bırak ve kaydırarak silme desteklenir.

### Logo dili

- Koyu zemin #1F1E1D üzerinde açık renkli (#F5F4EF) 9 dilimli kurabiye biçimi.
- İçinde mürekkep rengi (#141413), uçları yuvarlak kalın çizgiler; merkezde mercan (#D97757) bir nokta.
- Her uygulama aynı kurabiye zemini kullanır, yalnızca içteki simge değişir (Saat: ibreler 9.05'te).
- Ana kopya `logo/<ad>-logo.svg` dosyasıdır; Android adaptive icon (foreground + `monochrome`) ondan üretilir.

## 6. Dil ve metin

- **Ana dil Türkçe**, TDK yazımı, "sen" hitabı, kısa ve sade cümleler.
- **Diğer diller:** EN, FR, ES, DE. Dil adları ayarlarda kendi dillerinde yazar: "Türkçe", "English", "Français", "Español", "Deutsch".
- **Çeviri yöntemi:** `t("Türkçe metin {0}", arg)`. Anahtar Türkçe metnin kendisidir. `Translations.kt` içinde `anahtar to listOf(EN, FR, ES, DE)` bulunur; eksik çeviride Türkçe görünür.
- **Çoğullar** ayrı anahtar olur: "1 gün" / "{0} gün".
- **Aynı Türkçe kelime iki anlamda kullanılacaksa ayrı anahtar aç.** Örnekler: "Saniye" (birim) ile "Saniye ibresi"; "Açık" (tema) ile "Etkin" (anahtar).
- **Terimler:** widget → **uygulamacık**; "Sil", "Ertele", "Tamam", "Ayrıntılar".
- **Yeni her metin** aynı değişiklikte dört dile çevrilir.

## 7. Yerel biçimler

- **Saat ile dakika ayracı:** Türkiye "06.56", evrensel "06:56". Varsayılan bölgeye göre (TR ise nokta).
- **Saat düzeni:** 24 saat ya da 12 saat. Türkçede ÖÖ/ÖS, İngilizcede AM/PM. Varsayılan bölgeye göre (US, CA, AU, IN vb. 12 saat).
- **Kapsam:** her yerde geçerli. Uygulamacıklar (TextClock kalıbı koddan yazılır), sistem saat seçicisi (`is24Hour`) ve bildirimler dahil.
- **Süreler** (kronometre, zamanlayıcı) her zaman "04:59" biçiminde.
- **Tarihler** dile göre: TR "23 Ara Çar", EN "Wed, Dec 23", DE "Mi, 23. Dez.".

## 8. Her uygulamada bulunan ekranlar

1. **Tanıtım:**
   - Karşılama ekranı.
   - İzinler ekranı: her iznin ne işe yaradığı ve durumu yazar.
   - İzin eksikse tertiary kutuda uyarı: "İzin vermezsen … doğru çalışmayabilir". Hepsi verildiyse "Her şey hazır".
2. **Keep Android Open penceresi:**
   - İlk açılışta bir kez gösterilir.
   - Metin: Google'ın sertifikalı cihazlarda geliştirici kimlik doğrulamasını aşamalı olarak zorunlu kılacağını duyurduğunu; uygulamanın Play'de olduğu için çalışmaya devam edeceğini ama açık Android'i desteklediğimizi söyler.
   - Düğmeler: "Ayrıntılar" (https://keepandroidopen.org) ve "Tamam" (kapatır).
3. **Ayarlar:**
   - Görünüm grubu: Tema ve renk, Alt menü, Uygulamacıklar, Dil, Yerel ayarlar.
   - Uygulamaya özel gruplar.
   - Yardım grubu: Tanıtımı yeniden göster, Hakkında.
4. **Yerel ayarlar:** ayraç, 12/24 saat, "Sistem saatini düzenle" (sistem tarih-saat ayarlarını açar).
5. **Hakkında:**
   - Simge, ad ve "Sürüm x".
   - Üç özellik satırı: Açık kaynak (GPL-3.0), Tamamen çevrim dışı, Reklamsız ve takipsiz.
   - İletişim kartı: E-posta, Kaynak kodu, Web sitesi.
   - En altta ortalı: "❤️ ile Arda Tuğra SESLİ tarafından yapıldı".

## 9. Uygulamacıklar (Android)

- **Yapı:** RemoteViews; FrameLayout içinde beyaz şekilli bir `ImageView @id/bg` ve içerik. Zemin `setColorFilter` ile boyanır, saydamlık `setImageAlpha` ile verilir.
- **Ortak ayarlar:** saydamlık, zemin rengi, yazı rengi ve canlı önizleme. Otomatik renkler zeminin parlaklığına göre açık ya da koyu seçilir.
- **Zaman:** saati ve tarihi `TextClock` / `AnalogClock` kendisi günceller. Dakikalık güncelleme kurma; pil harcar ve kısıtlanır.
- **Veri değişimi:** veri değişince ve `updatePeriodMillis` (30 dk) ile güncellenir.
- **Android 12+:**
  - AnalogClock'ta ibre ve renk değişikliği için `setIcon` / `setColorStateList` kullanılır, `Build.VERSION.SDK_INT >= 31` koşuluyla.
  - Daha eski sürümlerde bu ayarlar soluk gösterilir ve nedeni not olarak yazılır.
- **Ortak geometri:** önizleme ve gerçek uygulamacık aynı veriden çizilir (ör. `Dial.kt`), böylece ikisi birebir aynı görünür.

## 10. Çalışma yöntemi

- **Küçük sürümler**, her biri telefonda denenebilir bir APK. `versionCode` ve `appVersion` / `APP_VERSION` birlikte artırılır.
- **Her teslimden önce:** `./gradlew :composeApp:desktopTest :composeApp:assembleDebug :composeApp:lintDebug`. Testler geçmeli, lint 0 hata vermeli (uyarılar gözden geçirilir).
- **Görsel doğrulama:**
  - Geçici bir `desktopTest/Shots.kt` dosyasında `ImageComposeScene` ile ekran görüntüsü alınır (kareler arasında kısa bekleme).
  - Kaydırılabilir sayfalar yüksekliği sınırlı bir kapsayıcıda çizilir.
  - Bu dosya commit'ten önce **silinir**.
  - SVG önizlemesi Playwright/Chromium ile alınır.
- **Testler:** biçimleme, çeviri, geçiş (`migrate`) ve saf hesaplar için. Biçim testlerinden önce `I18n` ayraç ve 12 saat durumu sıfırlanır (`@BeforeTest`).
- **Commit:** Türkçe başlık ve maddeler; README güncel tutulur.
- **Doğrulanamayan şey açıkça söylenir.** Örnekler: "telefonda denenmedi", "çevirileri anadili konuşanlar gözden geçirmedi".

## 11. Bilinen sınırlar ve tuzaklar

- **Uygulama menüsündeki simge canlı saat gösteremez:** bu yalnızca Google'ın kendi Saat uygulamasına tanınmış bir istisna.
- **Android 12'den eski sürümlerde** uygulamacıkta saniye ibresi ve ibre rengi yok.
- **Paket adı değişirse** Android yeni bir uygulama sayar ve veriler taşınmaz. Yayından önce kesinleştir.
- **Parametre sırası:** bileşen imzasına parametre eklerken sırayı bozma (ör. `highlight` hep `onClick`'ten önce). Konumsal çağrılar kırılır.
- **Galeri resimleri:** EXIF yönünü uygula, yoksa dik fotoğraflar yan görünür.
- **Lint uyarıları:** `UnusedAttribute` (eski API'lerde yok sayılan nitelikler) ve uzun `VectorPath` uyarıları zararsız.
- **Uygulama adı** `strings.xml`'de `translatable="false"`; uygulamacık adları her dilde çevrilir.
