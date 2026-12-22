<div align="center">

<img src="logo/saat-logo.svg" width="128" alt="Saat">

# Saat · ATS Clock

**Sade, açık kaynak ve tamamen çevrim dışı çalışan saat uygulaması.**

Alarm · Kronometre · Zamanlayıcı · Dünya saati · Çalışma sayacı

[![Release](https://img.shields.io/github/v/release/ardatugrasesliorgtr/atsclock?style=for-the-badge&color=E5534B&label=release)](https://github.com/ardatugrasesliorgtr/atsclock/releases)
[![Android 5.0+](https://img.shields.io/badge/Android-5.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock-1.0.0.apk)
[![Linux beta](https://img.shields.io/badge/Linux-beta-FCC624?style=for-the-badge&logo=linux&logoColor=black)](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock_1.0.0-beta1_all.deb)
[![License GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-1F1E1D?style=for-the-badge)](LICENSE)

[![Kotlin](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose](https://img.shields.io/badge/Compose-Multiplatform-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
![No ads](https://img.shields.io/badge/ads-none-2EA043?style=flat-square)
![No tracking](https://img.shields.io/badge/tracking-none-2EA043?style=flat-square)
![Offline](https://img.shields.io/badge/internet-not%20needed-2EA043?style=flat-square)

[English](README.md) · **Türkçe** · [Français](README.fr.md) · [Español](README.es.md) · [Deutsch](README.de.md)

</div>

---

## 📸 Ekran görüntüleri

<table>
<tr>
<td align="center"><img src="docs/screenshots/alarm.png" width="220" alt="Alarmlar"><br><sub><b>Alarmlar</b></sub></td>
<td align="center"><img src="docs/screenshots/stopwatch.png" width="220" alt="Kronometre"><br><sub><b>Kronometre</b></sub></td>
<td align="center"><img src="docs/screenshots/timer.png" width="220" alt="Zamanlayıcı"><br><sub><b>Zamanlayıcı</b></sub></td>
</tr>
<tr>
<td align="center"><img src="docs/screenshots/world.png" width="220" alt="Dünya saati"><br><sub><b>Dünya saati</b></sub></td>
<td align="center"><img src="docs/screenshots/focus.png" width="220" alt="Çalışma"><br><sub><b>Çalışma</b></sub></td>
<td align="center"><img src="docs/screenshots/ring.png" width="220" alt="Alarm çalıyor"><br><sub><b>Alarm çalıyor</b></sub></td>
</tr>
</table>

<p align="center"><img src="docs/screenshots/tablet.png" width="760" alt="Tablet"><br><sub>Tablet ve yatay ekran: menü kendiliğinden yana geçer.</sub></p>

## ✨ Özellikler

- ⏰ **Alarm**: tekrar günleri, zil sesi, titreşim, çalarken arka plan fotoğrafı, erteleme
- 🧮 **Kapatmak için işlem sorusu** (isteğe bağlı, alarm başına): Ertele her zaman sorusuz çalışır
- 🔁 **"Yarın için yeniden aç"**: alarmı bir günlüğüne kapat, unutma
- ⏱️ Turlu **kronometre** · ⏳ 1 saniyeye kadar **zamanlayıcı**
- 🌍 **Dünya saati** · 🎯 **Çalışma sayacı** (Pomodoro, varsayılan gizli)
- 🧩 **Ana ekran uygulamacıkları** (Android): dijital ve analog, renk, saydamlık, kadran stilleri
- 🎨 **Tema**: Sistem, Koyu, AMOLED siyah, Açık + vurgu renkleri
- 🌐 **5 dil**, 12/24 saat biçimi, tablet ve yatay ekran düzeni

> 🔒 **İnternet izni yok. Reklam yok. Takip yok. Hesap yok.** Hiçbir veri cihazından çıkmaz.

<p align="center"><img src="docs/screenshots/widgets.png" width="260" alt="Uygulamacık ayarları"><br><sub><b>Uygulamacık ayarları</b></sub></p>

## ⬇️ İndir

| Platform | Durum | İndir |
|---|---|---|
| Android 5.0+ | ✅ Kararlı | [ats-clock-1.0.0.apk](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock-1.0.0.apk) |
| Debian, Ubuntu, Pardus<br><sub>amd64 · arm64</sub> | 🧪 Beta | [ats-clock_1.0.0-beta1_all.deb](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock_1.0.0-beta1_all.deb) |
| Diğer Linux dağıtımları | ⏳ Henüz hazır değil | — |
| Windows | ⏳ Henüz hazır değil | — |
| iOS | ⏳ Henüz hazır değil | — |

Tüm sürümler: [Releases](https://github.com/ardatugrasesliorgtr/atsclock/releases)

### 🤖 Android

1. APK'yi telefonuna indirip aç. Android bu kaynaktan uygulama kurmaya izin vermeni isteyebilir.
2. İlk açılışta uygulama, alarmların çalışması için gereken izinleri (bildirim, tam zamanlı alarm, pil optimizasyonu) adım adım gösterir.

> [!NOTE]
> Bu sürüm geliştirme anahtarıyla imzalı. İleriki bir sürümde önce kaldırıp yeniden kurmak gerekebilir; bu durumda alarmlar ve ayarlar sıfırlanır.

### 🐧 Debian / Ubuntu / Pardus (beta)

Paketi indirip apt ile kur. Sistemdeki Java 17 veya üstünü kullanır; yoksa apt kendisi kurar.

```bash
sudo apt install ./ats-clock_1.0.0-beta1_all.deb
```

> [!IMPORTANT]
> Beta: masaüstünde alarm yalnızca uygulama açıkken çalar.

## 🛠️ Kaynaktan derleme

Kotlin Multiplatform + Compose Multiplatform: Android ve masaüstü için tek kod tabanı. JDK 17+ ve Android SDK gerekir; Android Studio gerekmez.

```bash
./gradlew :composeApp:assembleDebug        # Android APK
./gradlew :composeApp:run                  # masaüstünde çalıştır
./gradlew :composeApp:desktopTest          # testler
packaging/linux-deb.sh                     # ats-clock_<sürüm>_all.deb
```

GitHub'a her gönderimde Actions APK, .deb ve Windows .msi üretir.

📘 [Geliştirici notları](docs/GELISTIRICI.md)

> [!NOTE]
> Çeviriler: Fransızca, İspanyolca ve Almanca henüz ana dili bu diller olan biri tarafından gözden geçirilmedi. Düzeltmelere açığız.

## ☕ Destek ol

Saat ücretsiz ve öyle kalacak. İşine yaradıysa geliştiriciye destek olabilirsin:

<a href="https://buymeacoffee.com/ardatugrasesli"><img src="https://img.shields.io/badge/Bir%20kahve%20ısmarla-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Bir kahve ısmarla"></a>

## 👤 Geliştirici

❤️ ile Arda Tuğra SESLİ tarafından yapıldı.

- 📧 E-posta: [ardatugrasesli@proton.me](mailto:ardatugrasesli@proton.me)
- 🌐 Web sitesi: [ardatugrasesli.org.tr/apps/clock](https://ardatugrasesli.org.tr/apps/clock)

## 📄 Lisans

[GPL-3.0-or-later](LICENSE) © 2026 Arda Tuğra SESLİ
