# Saat

Açık kaynak, tamamen çevrim dışı saat uygulaması. Android 5.0 (API 21) ve üstü + Linux.

![Ekran](docs/ekran-linux.png)

- **Alarm** · **Kronometre** · **Zamanlayıcı**
- İnternet izni yok, reklam yok, takip yok.
- Tema (Sistem / Koyu / Siyah AMOLED / Açık) ve vurgu rengi seçimi.

## Mimari

Kotlin Multiplatform + Compose Multiplatform: arayüz ve mantık tek kod tabanında.

```
composeApp/src/
  commonMain/   ortak: model, alarm hesabı, SaatController, tüm ekranlar
  androidMain/  AlarmManager, çalma servisi, kilit ekranı, yeniden başlatma alıcısı
  desktopMain/  Linux penceresi, uygulama içi zamanlayıcı
  commonTest/   alarm hesabı testleri
```

## Derleme

Android Studio gerekmez. GitHub'a her gönderimde Actions APK, Linux .deb ve
Windows .msi üretir (**Actions → son çalışma → Artifacts**).

Yerelde (JDK 17+ ve Android SDK ile):

```bash
./gradlew :composeApp:assembleDebug     # APK
./gradlew :composeApp:run               # Linux'ta çalıştır
./gradlew :composeApp:desktopTest       # testler
./gradlew :composeApp:packageDeb        # Linux .deb (fakeroot gerekir)
./gradlew :composeApp:createDistributable  # Linux, kurulumsuz klasör
```

Windows kurucusu (.msi/.exe) yalnızca Windows'ta derlenir (`packageMsi`). Linux'ta
kurulumsuz Windows paketi için [Temurin JRE](https://adoptium.net) (Windows x64 zip)
indirip şunu çalıştırın:

```bash
packaging/windows-zip.sh OpenJDK21U-jre_x64_windows_hotspot_*.zip
```

## Bilinen sınırlamalar

- Masaüstünde (Linux, Windows) alarm yalnızca uygulama açıkken çalar.
- Fransızca, İspanyolca ve Almanca çeviriler henüz ana dili bu diller olan biri tarafından gözden geçirilmedi.

## Logo

`logo/saat-logo.svg`: 9 dilimli kurabiye biçimli kadran, ibreler 9.05'te. Android simgesi aynı çizimden
üretilir (`res/drawable/ic_launcher_*.xml`); Android 13+ temalı simge desteklenir.

Paket adı: `org.ats.clock`

## Geliştirici

❤️ ile Arda Tuğra SESLİ tarafından yapıldı.

- E-posta: ardatugrasesli@proton.me
- Kaynak kodu: https://github.com/ardatugrasesliorgtr/atsclock
- Web sitesi: https://ardatugrasesli.org.tr/apps/clock

## Lisans

GPL-3.0-or-later © 2026 Arda Tuğra SESLİ
