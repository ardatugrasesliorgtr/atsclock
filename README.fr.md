<div align="center">

<img src="logo/saat-logo.svg" width="128" alt="Saat">

# Saat · ATS Clock

**Une horloge simple et open source qui fonctionne entièrement hors ligne.**

Alarmes · Chronomètre · Minuteur · Horloge mondiale · Minuteur de concentration

[![Release](https://img.shields.io/github/v/release/ardatugrasesliorgtr/atsclock?style=for-the-badge&color=E5534B&label=release)](https://github.com/ardatugrasesliorgtr/atsclock/releases)
[![Android 5.0+](https://img.shields.io/badge/Android-5.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock-1.0.0.apk)
[![Linux beta](https://img.shields.io/badge/Linux-beta-FCC624?style=for-the-badge&logo=linux&logoColor=black)](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock_1.0.0-beta1_all.deb)
[![License GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-1F1E1D?style=for-the-badge)](LICENSE)

[![Kotlin](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose](https://img.shields.io/badge/Compose-Multiplatform-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
![No ads](https://img.shields.io/badge/ads-none-2EA043?style=flat-square)
![No tracking](https://img.shields.io/badge/tracking-none-2EA043?style=flat-square)
![Offline](https://img.shields.io/badge/internet-not%20needed-2EA043?style=flat-square)

[English](README.md) · [Türkçe](README.tr.md) · **Français** · [Español](README.es.md) · [Deutsch](README.de.md)

</div>

---

## 📸 Captures d'écran

<table>
<tr>
<td align="center"><img src="docs/screenshots/alarm.png" width="220" alt="Alarmes"><br><sub><b>Alarmes</b></sub></td>
<td align="center"><img src="docs/screenshots/stopwatch.png" width="220" alt="Chronomètre"><br><sub><b>Chronomètre</b></sub></td>
<td align="center"><img src="docs/screenshots/timer.png" width="220" alt="Minuteur"><br><sub><b>Minuteur</b></sub></td>
</tr>
<tr>
<td align="center"><img src="docs/screenshots/world.png" width="220" alt="Horloge mondiale"><br><sub><b>Horloge mondiale</b></sub></td>
<td align="center"><img src="docs/screenshots/focus.png" width="220" alt="Concentration"><br><sub><b>Concentration</b></sub></td>
<td align="center"><img src="docs/screenshots/ring.png" width="220" alt="Alarme qui sonne"><br><sub><b>Alarme qui sonne</b></sub></td>
</tr>
</table>

<p align="center"><img src="docs/screenshots/tablet.png" width="760" alt="Tablet"><br><sub>Tablette et paysage : le menu passe automatiquement sur le côté.</sub></p>

## ✨ Fonctionnalités

- ⏰ **Alarmes** : jours de répétition, sonnerie, vibration, photo d'arrière-plan pendant la sonnerie, report
- 🧮 **Calcul pour arrêter** (facultatif, par alarme) : le report fonctionne toujours sans calcul
- 🔁 **« Réactiver demain »** : désactivez une alarme pour un jour sans l'oublier
- ⏱️ **Chronomètre** avec tours · ⏳ **Minuteur**, jusqu'à une seule seconde
- 🌍 **Horloge mondiale** · 🎯 **Minuteur de concentration** (Pomodoro, masqué par défaut)
- 🧩 **Widgets d'écran d'accueil** (Android) : numérique et analogique, couleurs, transparence, cadrans
- 🎨 **Thèmes** : Système, Sombre, Noir AMOLED, Clair + couleurs d'accent
- 🌐 **5 langues**, format 12/24 h, mises en page tablette et paysage

> 🔒 **Aucune permission Internet. Pas de publicité. Pas de pistage. Pas de compte.** Rien ne quitte votre appareil.

<p align="center"><img src="docs/screenshots/widgets.png" width="260" alt="Réglages des widgets"><br><sub><b>Réglages des widgets</b></sub></p>

## ⬇️ Télécharger

| Plateforme | État | Télécharger |
|---|---|---|
| Android 5.0+ | ✅ Stable | [ats-clock-1.0.0.apk](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock-1.0.0.apk) |
| Debian, Ubuntu, Pardus<br><sub>amd64 · arm64</sub> | 🧪 Bêta | [ats-clock_1.0.0-beta1_all.deb](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock_1.0.0-beta1_all.deb) |
| Autres distributions Linux | ⏳ Pas encore prêt | — |
| Windows | ⏳ Pas encore prêt | — |
| iOS | ⏳ Pas encore prêt | — |

Toutes les versions : [Releases](https://github.com/ardatugrasesliorgtr/atsclock/releases)

### 🤖 Android

1. Téléchargez l'APK sur votre téléphone et ouvrez-le. Android peut vous demander d'autoriser l'installation depuis cette source.
2. Au premier lancement, l'application vous guide pour les autorisations nécessaires aux alarmes (notifications, alarmes exactes, optimisation de la batterie).

> [!NOTE]
> Cette version est signée avec une clé de développement. Une version future pourrait nécessiter une désinstallation préalable ; les alarmes et réglages seraient alors réinitialisés.

### 🐧 Debian / Ubuntu / Pardus (bêta)

Téléchargez le paquet et installez-le avec apt. Il utilise le Java 17 ou plus récent du système, qu'apt installe s'il manque.

```bash
sudo apt install ./ats-clock_1.0.0-beta1_all.deb
```

> [!IMPORTANT]
> Bêta : sur ordinateur, les alarmes ne sonnent que lorsque l'application est ouverte.

## 🛠️ Compiler depuis les sources

Kotlin Multiplatform + Compose Multiplatform : une seule base de code pour Android et l'ordinateur. Il faut le JDK 17+ et le SDK Android ; Android Studio n'est pas nécessaire.

```bash
./gradlew :composeApp:assembleDebug        # APK Android
./gradlew :composeApp:run                  # lancer sur ordinateur
./gradlew :composeApp:desktopTest          # tests
packaging/linux-deb.sh                     # ats-clock_<version>_all.deb
```

Chaque envoi sur GitHub produit l'APK, le .deb et un .msi Windows avec GitHub Actions.

📘 [Notes de développement (en turc)](docs/GELISTIRICI.md)

> [!NOTE]
> Traductions : le français, l'espagnol et l'allemand n'ont pas encore été relus par des locuteurs natifs. Les corrections sont les bienvenues.

## ☕ Soutenir

Saat est gratuit et le restera. S'il vous est utile, vous pouvez soutenir le développeur :

<a href="https://buymeacoffee.com/ardatugrasesli"><img src="https://img.shields.io/badge/Offrez--moi%20un%20café-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Offrez-moi un café"></a>

## 👤 Développeur

Fait avec ❤️ par Arda Tuğra SESLİ.

- 📧 E-mail: [ardatugrasesli@proton.me](mailto:ardatugrasesli@proton.me)
- 🌐 Site web: [ardatugrasesli.org.tr/apps/clock](https://ardatugrasesli.org.tr/apps/clock)

## 📄 Licence

[GPL-3.0-or-later](LICENSE) © 2026 Arda Tuğra SESLİ
