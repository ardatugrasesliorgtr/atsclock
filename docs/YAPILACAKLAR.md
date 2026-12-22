# Saat — Yapılacaklar

Durum: **1.0.0 (kararlı) teslim edildi.** Aşağıdaki 1–11 maddeleri 1.0.0 ile birlikte yapıldı; yalnızca "Sonra" bölümü bekliyor.

## ✅ Büyük ekran (tablet, yatay, masaüstü)
1. **Otomatik düzen:** Ekran 600dp'den genişse ve yataysa menü alt yerine **solda, dikeyde ortalı** dikey şerit olur. Tasarım aynı, yalnızca yönü dikey. Ayar gerekmez.
2. **Kronometre ve zamanlayıcı:**
   - Yatayda iki sütun: solda kadran; sağda düğmeler ve turlar.
   - Dikeyde kadran ekran yüksekliğine göre küçülür; Tur/Başlat/Durdur düğmeleri **her zaman görünür** kalır. Tablette düğmelerin altta kalma hatası bununla düzelir.
3. **Alarm ve dünya saati listeleri:** geniş ekranda iki sütunlu ızgara ya da en fazla ~640dp genişlikte ortalı liste.
4. **Ayarlar ve alarm düzenleyici:** geniş ekranda ortada, en fazla ~600dp genişlikte.
5. **Kontrol:** telefon dikey/yatay, tablet dikey/yatay ve masaüstü penceresinin ekran görüntüleri.

## ✅ Özellikler
6. **Zamanlayıcı:** yalnızca saniyeyle kurulabilsin (1 saniye bile). Dakika zorunlu olmasın.
7. **Çalışma sayacı (Pomodoro):**
   - Varsayılan **gizli** sekme; Ayarlar → Alt menü'den açılır.
   - Çalışma ve mola süreleri ayarlanabilir; bugünkü toplam çalışma süresi gösterilir.
8. **Alarmı kapatmak için işlem sorusu:**
   - Alarm başına isteğe bağlı, varsayılan kapalı.
   - Basit toplama ve çıkarma.
   - "Ertele" her zaman sorusuz çalışır.
9. **"… için yeniden aç":** Bir alarm kapatılınca kartın altında bir düğme çıkar.
   - **Gün:**
     - Her gün çalan alarmda düğme "Yarın için yeniden aç" der.
     - Belirli günlerde çalan alarmda bir sonraki tekrar günü önerilir (Salı + Perşembe alarmı Salı kapatıldı → "Perşembe için yeniden aç").
     - Tek seferlik alarmda düğme "Yarın için yeniden aç" der.
   - **Dokununca:** Alarm o gün kendiliğinden açılacak şekilde ayarlanır. Kartta "Yarın 06.00'da yeniden açılacak" notu görünür.
   - **Düğme geçicidir:** Yalnızca alarm kapatıldığı anda görünür.
     - Düğmeye basılmadan uygulamadan çıkılırsa düğme kaybolur ve alarm kapalı kalır.
     - Düğme bir daha ancak bir alarm yeniden kapatıldığında çıkar.

## ✅ Hakkında ve bağış
10. **Hakkında:** en alta, imzanın üstüne ayet:
    > "Biz sizi Allah rızası için doyuruyoruz; sizden ne bir karşılık ne de bir teşekkür bekliyoruz." — Kur'an 76:9

    Diğer dillerde bilinen meallerden alınır (EN Sahih International, FR Hamidullah, ES Cortés, DE Bubenheim/Elyas). Arda yayından önce kontrol eder.
11. **Bağış:**
    - Ayarlar → Yardım grubuna "Geliştiriciyi destekle" düğmesi eklenir; dokununca tarayıcıda https://buymeacoffee.com/ardatugrasesli açılır.
    - Tüm sürümlerde görünür.
    - Play reddederse diye tek bir sabitle gizlenebilecek şekilde yazılır.

## Uygulama notları (1.0.0)
- Geniş ekran: genişlik ≥ 600dp ve genişlik > yükseklik ise menü solda dikey şerittir. `Proportional` artık genişliğe ve yüksekliğe birlikte bakar (400 × 720 temel).
- Listeler en fazla 720dp, ayarlar 640dp, alarm düzenleyici 600dp genişlikte ortalanır.
- Zamanlayıcı hatası: çark eski `onChange`/`value` kopyasını tutuyordu; `rememberUpdatedState` ile düzeldi.
- Yeniden açma: `Alarm.reopenOn` (ISO tarih). Zamanlama o günden başlar; çalınca alarm açılır ve alan silinir. Elle açınca iptal olur.
- İşlem sorusu açık alarmda bildirimdeki "Alarmı kapat" düğmesi gösterilmez; soru çalma ekranında çözülür.
- Çalışma sayacı zamanlayıcı anahtarı: `FOCUS_KEY = -1`. Bugünkü toplam `AppSettings.focusDay/focusTodayMs` içinde tutulur.
- Bağış satırı: `SHOW_SUPPORT` sabiti (`ui/Settings.kt`).

## Sonra (sırası gelince)
- F-Droid hazırlığı: `fastlane/metadata` (açıklamalar, ekran görüntüleri), sürüm etiketleri, bağış alanı.
- F-Droid sürümü için ayrı "Keep Android Open" metni: o sürümde "Play'de yayınlandığı için" cümlesi doğru değil.
- Play hazırlığı (18 yaş sonrası): gizlilik politikası sayfası, veri güvenliği formu, alarm izni beyanları, imza anahtarının yedeği.
- Kodu GitHub'a gönderme.
