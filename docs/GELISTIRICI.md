# Geliştirici notları

## Mimari

Kotlin Multiplatform + Compose Multiplatform: arayüz ve mantık tek kod tabanında.

```
composeApp/src/
  commonMain/   ortak: model, alarm hesabı, SaatController, tüm ekranlar
  androidMain/  AlarmManager, çalma servisi, kilit ekranı, uygulamacıklar
  desktopMain/  masaüstü penceresi, uygulama içi zamanlayıcı, alarm sesi
  commonTest/   alarm hesabı testleri
packaging/      Linux .deb ve Windows zip betikleri, simgeler
```

## Paketler

- `packaging/linux-deb.sh`: `ats-clock_<sürüm>_all.deb`. İçinde Java yok; sistemin Java 17+'sını
  kullanır, amd64 ve arm64'te çalışır. Ön sürüm için `DEB_VERSION="1.0.0~beta1"`.
- `packaging/windows-zip.sh <Temurin JRE zip>`: kurulumsuz Windows paketi (henüz denenmedi).
- Windows .msi yalnızca Windows'ta derlenir (`./gradlew :composeApp:packageMsi`); CI bunu yapar.

## Bilinen sınırlamalar

- Masaüstünde alarm yalnızca uygulama açıkken çalar.
- Android APK geliştirme anahtarıyla imzalı; yayın anahtarına geçince bir kez kaldırıp kurmak gerekir.
- Fransızca, İspanyolca, Almanca çeviriler ana dili bu diller olan biri tarafından gözden geçirilmedi.

## Logo

`logo/saat-logo.svg`: 9 dilimli kurabiye biçimli kadran, ibreler 9.05'te. Android simgesi aynı çizimden
üretilir (`res/drawable/ic_launcher_*.xml`); Android 13+ temalı simge desteklenir.

Paket adı: `org.ats.clock` · Linux paketi: `ats-clock`

## Tasarım

Tasarım sistemi ve kuralları: [ATS_UI_PROMTU.md](ATS_UI_PROMTU.md) · Yapılacaklar: [YAPILACAKLAR.md](YAPILACAKLAR.md)
