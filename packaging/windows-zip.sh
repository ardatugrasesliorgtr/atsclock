#!/usr/bin/env bash
# Linux'ta Windows için kurulumsuz (taşınabilir) Saat paketi üretir.
# jpackage Windows kurucusunu (.msi/.exe) yalnızca Windows'ta yapabildiği için yol şu:
#   1) Windows grafik kitaplığıyla tek parça jar derlenir,
#   2) Windows için Temurin JRE (Adoptium) yanına konur,
#   3) çift tıklanınca açan Saat.vbs / Saat.bat eklenir ve zip'lenir.
# Kullanım: packaging/windows-zip.sh <Temurin JRE windows x64 zip yolu>
# JRE: https://adoptium.net (OpenJDK21U-jre_x64_windows_hotspot_*.zip)
set -euo pipefail
JRE_ZIP=${1:?"Temurin JRE zip yolu gerekli"}
ROOT=$(cd "$(dirname "$0")/.." && pwd)
VER=$(grep -m1 'val appVersion' "$ROOT/composeApp/build.gradle.kts" | sed 's/.*"\(.*\)".*/\1/')
OUT="$ROOT/composeApp/build/windows"
NAME="Saat-$VER-windows-x64"

cd "$ROOT"
# İsteğe bağlı ek Gradle seçenekleri: GRADLE_ARGS="--offline" packaging/windows-zip.sh ...
./gradlew -q ${GRADLE_ARGS:-} -Psaat.target=windows :composeApp:packageUberJarForCurrentOS
JAR=$(ls -t composeApp/build/compose/jars/*.jar | head -1)
LIST=$(unzip -l "$JAR")
grep -q 'skiko-windows-x64.dll' <<<"$LIST" || { echo "Jar'da Windows Skiko kitaplığı yok" >&2; exit 1; }

rm -rf "$OUT" && mkdir -p "$OUT/$NAME/app"
cp "$JAR" "$OUT/$NAME/app/saat.jar"
cp packaging/saat.ico "$OUT/$NAME/app/saat.ico"
unzip -q "$JRE_ZIP" -d "$OUT/jre-tmp"
mv "$OUT"/jre-tmp/*/ "$OUT/$NAME/runtime"
rm -rf "$OUT/jre-tmp"

# Konsol penceresi açmadan başlatır.
printf '%s\r\n' \
  'Set sh = CreateObject("WScript.Shell")' \
  'dir = CreateObject("Scripting.FileSystemObject").GetParentFolderName(WScript.ScriptFullName)' \
  'sh.Run """" & dir & "\runtime\bin\javaw.exe"" -jar """ & dir & "\app\saat.jar""", 0, False' \
  > "$OUT/$NAME/Saat.vbs"
printf '%s\r\n' '@echo off' 'start "" "%~dp0runtime\bin\javaw.exe" -jar "%~dp0app\saat.jar"' > "$OUT/$NAME/Saat.bat"
printf '%s\r\n' \
  "Saat $VER - Windows (kurulumsuz)" '' \
  'Açmak için: Saat.vbs dosyasına çift tıklayın (ya da Saat.bat).' \
  'Klasörü istediğiniz yere taşıyabilirsiniz; kurulum gerekmez.' \
  'Verileriniz: %APPDATA%\Saat' '' \
  'Not: Alarmlar yalnızca uygulama açıkken çalar.' \
  'Kaynak kodu: github.com/ardatugrasesliorgtr/atsclock (GPL-3.0)' \
  'Java çalışma ortamı: Eclipse Temurin (GPLv2 + Classpath Exception), runtime klasöründe.' \
  > "$OUT/$NAME/BENIOKU.txt"
cp LICENSE "$OUT/$NAME/LICENSE.txt"

(cd "$OUT" && rm -f "$NAME.zip" && zip -qr9 "$NAME.zip" "$NAME")
echo "$OUT/$NAME.zip"
