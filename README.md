<div align="center">

<img src="logo/saat-logo.svg" width="128" alt="Saat">

# Saat · ATS Clock

**A clean, open-source clock that works completely offline.**

Alarms · Stopwatch · Timer · World clock · Focus timer

[![Release](https://img.shields.io/github/v/release/ardatugrasesliorgtr/atsclock?style=for-the-badge&color=E5534B&label=release)](https://github.com/ardatugrasesliorgtr/atsclock/releases)
[![Android 5.0+](https://img.shields.io/badge/Android-5.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock-1.0.0.apk)
[![Linux beta](https://img.shields.io/badge/Linux-beta-FCC624?style=for-the-badge&logo=linux&logoColor=black)](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock_1.0.0-beta1_all.deb)
[![License GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-1F1E1D?style=for-the-badge)](LICENSE)

[![Kotlin](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose](https://img.shields.io/badge/Compose-Multiplatform-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
![No ads](https://img.shields.io/badge/ads-none-2EA043?style=flat-square)
![No tracking](https://img.shields.io/badge/tracking-none-2EA043?style=flat-square)
![Offline](https://img.shields.io/badge/internet-not%20needed-2EA043?style=flat-square)

**English** · [Türkçe](README.tr.md) · [Français](README.fr.md) · [Español](README.es.md) · [Deutsch](README.de.md)

</div>

---

## 📸 Screenshots

<table>
<tr>
<td align="center"><img src="docs/screenshots/alarm.png" width="220" alt="Alarms"><br><sub><b>Alarms</b></sub></td>
<td align="center"><img src="docs/screenshots/stopwatch.png" width="220" alt="Stopwatch"><br><sub><b>Stopwatch</b></sub></td>
<td align="center"><img src="docs/screenshots/timer.png" width="220" alt="Timer"><br><sub><b>Timer</b></sub></td>
</tr>
<tr>
<td align="center"><img src="docs/screenshots/world.png" width="220" alt="World clock"><br><sub><b>World clock</b></sub></td>
<td align="center"><img src="docs/screenshots/focus.png" width="220" alt="Focus"><br><sub><b>Focus</b></sub></td>
<td align="center"><img src="docs/screenshots/ring.png" width="220" alt="Alarm ringing"><br><sub><b>Alarm ringing</b></sub></td>
</tr>
</table>

<p align="center"><img src="docs/screenshots/tablet.png" width="760" alt="Tablet"><br><sub>Tablet & landscape: the menu moves to the side automatically.</sub></p>

## ✨ Features

- ⏰ **Alarms**: repeat days, ringtone, vibration, background photo while ringing, snooze
- 🧮 **Math to dismiss** (optional, per alarm): snooze always works without it
- 🔁 **"Turn on again tomorrow"**: switch an alarm off for one day without forgetting it
- ⏱️ **Stopwatch** with laps · ⏳ **Timer**, down to a single second
- 🌍 **World clock** · 🎯 **Focus timer** (Pomodoro, hidden by default)
- 🧩 **Home screen widgets** (Android): digital and analog, colors, transparency, dial styles
- 🎨 **Themes**: System, Dark, AMOLED black, Light + accent colors
- 🌐 **5 languages**, 12/24-hour clock, tablet and landscape layouts

> 🔒 **No internet permission. No ads. No tracking. No account.** Nothing leaves your device.

<p align="center"><img src="docs/screenshots/widgets.png" width="260" alt="Widget settings"><br><sub><b>Widget settings</b></sub></p>

## ⬇️ Download

| Platform | Status | Download |
|---|---|---|
| Android 5.0+ | ✅ Stable | [ats-clock-1.0.0.apk](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock-1.0.0.apk) |
| Debian, Ubuntu, Pardus<br><sub>amd64 · arm64</sub> | 🧪 Beta | [ats-clock_1.0.0-beta1_all.deb](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock_1.0.0-beta1_all.deb) |
| Other Linux distributions | ⏳ Not ready yet | — |
| Windows | ⏳ Not ready yet | — |
| iOS | ⏳ Not ready yet | — |

All versions: [Releases](https://github.com/ardatugrasesliorgtr/atsclock/releases)

### 🤖 Android

1. Download the APK on your phone and open it. Android may ask you to allow installing apps from this source.
2. On first launch, the app walks you through the permissions alarms need (notifications, exact alarms, battery optimization).

> [!NOTE]
> This build is signed with a development key. A future version may require uninstalling first; alarms and settings would then be reset.

### 🐧 Debian / Ubuntu / Pardus (beta)

Download the package and install it with apt. It uses your system's Java 17 or newer, which apt installs if missing.

```bash
sudo apt install ./ats-clock_1.0.0-beta1_all.deb
```

> [!IMPORTANT]
> Beta: on desktop, alarms only ring while the app is open.

## 🛠️ Building from source

Kotlin Multiplatform + Compose Multiplatform: one code base for Android and desktop. JDK 17+ and the Android SDK are needed; Android Studio is not.

```bash
./gradlew :composeApp:assembleDebug        # Android APK
./gradlew :composeApp:run                  # run on desktop
./gradlew :composeApp:desktopTest          # tests
packaging/linux-deb.sh                     # ats-clock_<version>_all.deb
```

Every push to GitHub builds the APK, the .deb and a Windows .msi in GitHub Actions.

📘 [Developer notes (Turkish)](docs/GELISTIRICI.md)

> [!NOTE]
> Translations: French, Spanish and German have not yet been reviewed by native speakers. Corrections are welcome.

## ☕ Support

Saat is free and will stay free. If it is useful to you, you can support the developer:

<a href="https://buymeacoffee.com/ardatugrasesli"><img src="https://img.shields.io/badge/Buy%20me%20a%20coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy me a coffee"></a>

## 👤 Developer

Made with ❤️ by Arda Tuğra SESLİ.

- 📧 Email: [ardatugrasesli@proton.me](mailto:ardatugrasesli@proton.me)
- 🌐 Website: [ardatugrasesli.org.tr/apps/clock](https://ardatugrasesli.org.tr/apps/clock)

## 📄 License

[GPL-3.0-or-later](LICENSE) © 2026 Arda Tuğra SESLİ
