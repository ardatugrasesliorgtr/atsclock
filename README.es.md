<div align="center">

<img src="logo/saat-logo.svg" width="128" alt="Saat">

# Saat · ATS Clock

**Un reloj sencillo y de código abierto que funciona totalmente sin conexión.**

Alarmas · Cronómetro · Temporizador · Reloj mundial · Temporizador de estudio

[![Release](https://img.shields.io/github/v/release/ardatugrasesliorgtr/atsclock?style=for-the-badge&color=E5534B&label=release)](https://github.com/ardatugrasesliorgtr/atsclock/releases)
[![Android 5.0+](https://img.shields.io/badge/Android-5.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock-1.0.0.apk)
[![Linux beta](https://img.shields.io/badge/Linux-beta-FCC624?style=for-the-badge&logo=linux&logoColor=black)](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock_1.0.0-beta1_all.deb)
[![License GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-1F1E1D?style=for-the-badge)](LICENSE)

[![Kotlin](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose](https://img.shields.io/badge/Compose-Multiplatform-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
![No ads](https://img.shields.io/badge/ads-none-2EA043?style=flat-square)
![No tracking](https://img.shields.io/badge/tracking-none-2EA043?style=flat-square)
![Offline](https://img.shields.io/badge/internet-not%20needed-2EA043?style=flat-square)

[English](README.md) · [Türkçe](README.tr.md) · [Français](README.fr.md) · **Español** · [Deutsch](README.de.md)

</div>

---

## 📸 Capturas de pantalla

<table>
<tr>
<td align="center"><img src="docs/screenshots/alarm.png" width="220" alt="Alarmas"><br><sub><b>Alarmas</b></sub></td>
<td align="center"><img src="docs/screenshots/stopwatch.png" width="220" alt="Cronómetro"><br><sub><b>Cronómetro</b></sub></td>
<td align="center"><img src="docs/screenshots/timer.png" width="220" alt="Temporizador"><br><sub><b>Temporizador</b></sub></td>
</tr>
<tr>
<td align="center"><img src="docs/screenshots/world.png" width="220" alt="Reloj mundial"><br><sub><b>Reloj mundial</b></sub></td>
<td align="center"><img src="docs/screenshots/focus.png" width="220" alt="Estudio"><br><sub><b>Estudio</b></sub></td>
<td align="center"><img src="docs/screenshots/ring.png" width="220" alt="Alarma sonando"><br><sub><b>Alarma sonando</b></sub></td>
</tr>
</table>

<p align="center"><img src="docs/screenshots/tablet.png" width="760" alt="Tablet"><br><sub>Tableta y horizontal: el menú pasa automáticamente al lateral.</sub></p>

## ✨ Funciones

- ⏰ **Alarmas**: días de repetición, tono, vibración, foto de fondo mientras suena, posponer
- 🧮 **Operación para apagar** (opcional, por alarma): posponer siempre funciona sin ella
- 🔁 **«Volver a activar mañana»**: desactiva una alarma un día sin olvidarla
- ⏱️ **Cronómetro** con vueltas · ⏳ **Temporizador**, hasta un solo segundo
- 🌍 **Reloj mundial** · 🎯 **Temporizador de estudio** (Pomodoro, oculto por defecto)
- 🧩 **Widgets de pantalla de inicio** (Android): digital y analógico, colores, transparencia, esferas
- 🎨 **Temas**: Sistema, Oscuro, Negro AMOLED, Claro + colores de acento
- 🌐 **5 idiomas**, formato de 12/24 h, diseños para tableta y horizontal

> 🔒 **Sin permiso de Internet. Sin anuncios. Sin rastreo. Sin cuenta.** Nada sale de tu dispositivo.

<p align="center"><img src="docs/screenshots/widgets.png" width="260" alt="Ajustes de widgets"><br><sub><b>Ajustes de widgets</b></sub></p>

## ⬇️ Descargar

| Plataforma | Estado | Descargar |
|---|---|---|
| Android 5.0+ | ✅ Estable | [ats-clock-1.0.0.apk](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock-1.0.0.apk) |
| Debian, Ubuntu, Pardus<br><sub>amd64 · arm64</sub> | 🧪 Beta | [ats-clock_1.0.0-beta1_all.deb](https://github.com/ardatugrasesliorgtr/atsclock/releases/download/v1.0.0/ats-clock_1.0.0-beta1_all.deb) |
| Otras distribuciones Linux | ⏳ Aún no disponible | — |
| Windows | ⏳ Aún no disponible | — |
| iOS | ⏳ Aún no disponible | — |

Todas las versiones: [Releases](https://github.com/ardatugrasesliorgtr/atsclock/releases)

### 🤖 Android

1. Descarga el APK en tu teléfono y ábrelo. Android puede pedirte que permitas instalar aplicaciones de este origen.
2. En el primer inicio, la aplicación te guía por los permisos que necesitan las alarmas (notificaciones, alarmas exactas, optimización de batería).

> [!NOTE]
> Esta versión está firmada con una clave de desarrollo. Una versión futura podría requerir desinstalar primero; en ese caso, las alarmas y los ajustes se restablecerían.

### 🐧 Debian / Ubuntu / Pardus (beta)

Descarga el paquete e instálalo con apt. Usa el Java 17 o posterior del sistema, que apt instala si falta.

```bash
sudo apt install ./ats-clock_1.0.0-beta1_all.deb
```

> [!IMPORTANT]
> Beta: en el escritorio, las alarmas solo suenan con la aplicación abierta.

## 🛠️ Compilar desde el código fuente

Kotlin Multiplatform + Compose Multiplatform: un solo código para Android y escritorio. Se necesita JDK 17+ y el SDK de Android; Android Studio no es necesario.

```bash
./gradlew :composeApp:assembleDebug        # APK de Android
./gradlew :composeApp:run                  # ejecutar en escritorio
./gradlew :composeApp:desktopTest          # pruebas
packaging/linux-deb.sh                     # ats-clock_<versión>_all.deb
```

Cada envío a GitHub genera el APK, el .deb y un .msi de Windows con GitHub Actions.

📘 [Notas de desarrollo (en turco)](docs/GELISTIRICI.md)

> [!NOTE]
> Traducciones: el francés, el español y el alemán aún no han sido revisados por hablantes nativos. Se agradecen las correcciones.

## ☕ Apoyar

Saat es gratuito y lo seguirá siendo. Si te resulta útil, puedes apoyar al desarrollador:

<a href="https://buymeacoffee.com/ardatugrasesli"><img src="https://img.shields.io/badge/Invítame%20a%20un%20café-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Invítame a un café"></a>

## 👤 Desarrollador

Hecho con ❤️ por Arda Tuğra SESLİ.

- 📧 Correo: [ardatugrasesli@proton.me](mailto:ardatugrasesli@proton.me)
- 🌐 Sitio web: [ardatugrasesli.org.tr/apps/clock](https://ardatugrasesli.org.tr/apps/clock)

## 📄 Licencia

[GPL-3.0-or-later](LICENSE) © 2026 Arda Tuğra SESLİ
