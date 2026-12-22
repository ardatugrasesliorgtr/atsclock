<div align="center">

<img src="logo/saat-logo.svg" width="128" alt="Saat">

# Saat · ATS Clock

**Eine schlichte Open-Source-Uhr, die komplett offline funktioniert.**

Wecker · Stoppuhr · Timer · Weltuhr · Lerntimer

[![Release](https://img.shields.io/github/v/release/ardatugrasesliorgtr/atsclock?style=for-the-badge&color=E5534B&label=release)](https://github.com/ardatugrasesliorgtr/atsclock/releases)
[![Android 5.0+](https://img.shields.io/badge/Android-5.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock-1.0.0.apk)
[![Linux beta](https://img.shields.io/badge/Linux-beta-FCC624?style=for-the-badge&logo=linux&logoColor=black)](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock_1.0.0-beta1_all.deb)
[![License GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-1F1E1D?style=for-the-badge)](LICENSE)

[![Kotlin](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose](https://img.shields.io/badge/Compose-Multiplatform-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
![No ads](https://img.shields.io/badge/ads-none-2EA043?style=flat-square)
![No tracking](https://img.shields.io/badge/tracking-none-2EA043?style=flat-square)
![Offline](https://img.shields.io/badge/internet-not%20needed-2EA043?style=flat-square)

[English](README.md) · [Türkçe](README.tr.md) · [Français](README.fr.md) · [Español](README.es.md) · **Deutsch**

</div>

---

## 📸 Bildschirmfotos

<table>
<tr>
<td align="center"><img src="docs/screenshots/alarm.png" width="220" alt="Wecker"><br><sub><b>Wecker</b></sub></td>
<td align="center"><img src="docs/screenshots/stopwatch.png" width="220" alt="Stoppuhr"><br><sub><b>Stoppuhr</b></sub></td>
<td align="center"><img src="docs/screenshots/timer.png" width="220" alt="Timer"><br><sub><b>Timer</b></sub></td>
</tr>
<tr>
<td align="center"><img src="docs/screenshots/world.png" width="220" alt="Weltuhr"><br><sub><b>Weltuhr</b></sub></td>
<td align="center"><img src="docs/screenshots/focus.png" width="220" alt="Lernen"><br><sub><b>Lernen</b></sub></td>
<td align="center"><img src="docs/screenshots/ring.png" width="220" alt="Wecker klingelt"><br><sub><b>Wecker klingelt</b></sub></td>
</tr>
</table>

<p align="center"><img src="docs/screenshots/tablet.png" width="760" alt="Tablet"><br><sub>Tablet und Querformat: Das Menü wandert automatisch an die Seite.</sub></p>

## ✨ Funktionen

- ⏰ **Wecker**: Wiederholungstage, Klingelton, Vibration, Hintergrundfoto beim Klingeln, Schlummern
- 🧮 **Rechenaufgabe zum Ausschalten** (optional, pro Wecker): Schlummern geht immer ohne
- 🔁 **„Morgen wieder einschalten“**: einen Wecker für einen Tag ausschalten, ohne ihn zu vergessen
- ⏱️ **Stoppuhr** mit Runden · ⏳ **Timer**, bis hinunter zu einer Sekunde
- 🌍 **Weltuhr** · 🎯 **Lerntimer** (Pomodoro, standardmäßig ausgeblendet)
- 🧩 **Startbildschirm-Widgets** (Android): digital und analog, Farben, Transparenz, Zifferblätter
- 🎨 **Designs**: System, Dunkel, AMOLED-Schwarz, Hell + Akzentfarben
- 🌐 **5 Sprachen**, 12/24-Stunden-Format, Layouts für Tablet und Querformat

> 🔒 **Keine Internetberechtigung. Keine Werbung. Kein Tracking. Kein Konto.** Nichts verlässt dein Gerät.

<p align="center"><img src="docs/screenshots/widgets.png" width="260" alt="Widget-Einstellungen"><br><sub><b>Widget-Einstellungen</b></sub></p>

## ⬇️ Herunterladen

| Plattform | Status | Download |
|---|---|---|
| Android 5.0+ | ✅ Stabil | [ats-clock-1.0.0.apk](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock-1.0.0.apk) |
| Debian, Ubuntu, Pardus<br><sub>amd64 · arm64</sub> | 🧪 Beta | [ats-clock_1.0.0-beta1_all.deb](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock_1.0.0-beta1_all.deb) |
| Andere Linux-Distributionen | ⏳ Noch nicht fertig | — |
| Windows | ⏳ Noch nicht fertig | — |
| iOS | ⏳ Noch nicht fertig | — |

Alle Versionen: [Releases](https://github.com/ardatugrasesliorgtr/atsclock/releases)

### 🤖 Android

1. Lade die APK auf dein Handy und öffne sie. Android fragt eventuell, ob Apps aus dieser Quelle installiert werden dürfen.
2. Beim ersten Start führt dich die App durch die Berechtigungen, die Wecker brauchen (Benachrichtigungen, exakte Wecker, Akkuoptimierung).

> [!NOTE]
> Diese Version ist mit einem Entwicklungsschlüssel signiert. Eine künftige Version muss eventuell neu installiert werden; Wecker und Einstellungen würden dann zurückgesetzt.

### 🐧 Debian / Ubuntu / Pardus (Beta)

Paket herunterladen und mit apt installieren. Es nutzt das Java 17 oder neuer des Systems, das apt bei Bedarf mitinstalliert.

```bash
sudo apt install ./ats-clock_1.0.0-beta1_all.deb
```

> [!IMPORTANT]
> Beta: Auf dem Desktop klingeln Wecker nur, solange die App geöffnet ist.

## 🛠️ Aus dem Quellcode bauen

Kotlin Multiplatform + Compose Multiplatform: eine Codebasis für Android und Desktop. Benötigt werden JDK 17+ und das Android SDK; Android Studio ist nicht nötig.

```bash
./gradlew :composeApp:assembleDebug        # Android-APK
./gradlew :composeApp:run                  # auf dem Desktop starten
./gradlew :composeApp:desktopTest          # Tests
packaging/linux-deb.sh                     # ats-clock_<version>_all.deb
```

Jeder Push zu GitHub baut in GitHub Actions die APK, das .deb und ein Windows-.msi.

📘 [Entwicklernotizen (auf Türkisch)](docs/GELISTIRICI.md)

> [!NOTE]
> Übersetzungen: Französisch, Spanisch und Deutsch wurden noch nicht von Muttersprachlern geprüft. Korrekturen sind willkommen.

## ☕ Unterstützen

Saat ist kostenlos und bleibt es. Wenn es dir nützt, kannst du den Entwickler unterstützen:

<a href="https://buymeacoffee.com/ardatugrasesli"><img src="https://img.shields.io/badge/Spendier%20mir%20einen%20Kaffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Spendier mir einen Kaffee"></a>

## 👤 Entwickler

Mit ❤️ gemacht von Arda Tuğra SESLİ.

- 📧 E-Mail: [ardatugrasesli@proton.me](mailto:ardatugrasesli@proton.me)
- 🌐 Website: [ardatugrasesli.org.tr/apps/clock](https://ardatugrasesli.org.tr/apps/clock)

## 📄 Lizenz

[GPL-3.0-or-later](LICENSE) © 2026 Arda Tuğra SESLİ
