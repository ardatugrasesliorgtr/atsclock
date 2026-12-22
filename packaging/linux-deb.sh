#!/usr/bin/env bash
# Mimariden bağımsız (all) Debian paketi: ats-clock_<sürüm>_all.deb
# İçinde Java yok; sistemin Java 17+'sını kullanır. Jar'da amd64 ve arm64 grafik kitaplığı var.
# Debian 12+, Ubuntu 22.04+, Pardus ve türevlerinde çalışır.
# Kullanım: packaging/linux-deb.sh   (isteğe bağlı: GRADLE_ARGS="--offline")
# Ön sürüm: DEB_VERSION="1.0.0~beta1" packaging/linux-deb.sh
#   Paket sürümü 1.0.0~beta1 olur (apt, kararlı 1.0.0'ı daha yeni sayar);
#   dosya adı ats-clock_1.0.0-beta1_all.deb (GitHub "~" karakterini sevmez).
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT"
VER=$(grep -m1 'val appVersion' composeApp/build.gradle.kts | sed 's/.*"\(.*\)".*/\1/')
DEBVER=${DEB_VERSION:-$VER}
FILEVER=${DEBVER//\~/-}
OUT=composeApp/build/deb-all
PKG="$OUT/ats-clock_${FILEVER}_all"

./gradlew -q ${GRADLE_ARGS:-} -Psaat.target=linux-all :composeApp:packageUberJarForCurrentOS
JAR=$(ls -t composeApp/build/compose/jars/*.jar | head -1)
LIST=$(unzip -l "$JAR")
for lib in libskiko-linux-x64.so libskiko-linux-arm64.so; do
    grep -q "$lib" <<<"$LIST" || { echo "Jar'da $lib yok" >&2; exit 1; }
done

rm -rf "$OUT" && mkdir -p "$PKG/DEBIAN"
install -Dm644 "$JAR" "$PKG/usr/share/ats-clock/ats-clock.jar"
install -Dm755 packaging/linux/ats-clock "$PKG/usr/bin/ats-clock"
install -Dm644 packaging/linux/org.ats.clock.desktop "$PKG/usr/share/applications/org.ats.clock.desktop"
install -Dm644 packaging/linux/org.ats.clock.metainfo.xml "$PKG/usr/share/metainfo/org.ats.clock.metainfo.xml"
mkdir -p "$PKG/usr/share/man/man1" && gzip -9n < packaging/linux/ats-clock.1 > "$PKG/usr/share/man/man1/ats-clock.1.gz"
install -Dm644 packaging/saat.png "$PKG/usr/share/icons/hicolor/256x256/apps/org.ats.clock.png"
install -Dm644 logo/saat-logo.svg "$PKG/usr/share/icons/hicolor/scalable/apps/org.ats.clock.svg"

DOC="$PKG/usr/share/doc/ats-clock"
mkdir -p "$DOC"
cat > "$DOC/copyright" <<EOT
Format: https://www.debian.org/doc/packaging-manuals/copyright-format/1.0/
Upstream-Name: ats-clock
Upstream-Contact: Arda Tuğra SESLİ <ardatugrasesli@proton.me>
Source: https://github.com/ardatugrasesliorgtr/atsclock

Files: *
Copyright: 2026 Arda Tuğra SESLİ
License: GPL-3+
 On Debian systems, the full text of the GNU General Public License
 version 3 can be found in /usr/share/common-licenses/GPL-3.
EOT
printf 'ats-clock (%s) stable; urgency=medium\n\n  * Sürüm %s.\n\n -- Arda Tuğra SESLİ <ardatugrasesli@proton.me>  %s\n' \
    "$DEBVER" "$DEBVER" "$(date -R)" | gzip -9n > "$DOC/changelog.gz"

SIZE=$(du -sk --exclude=DEBIAN "$PKG" | cut -f1)
cat > "$PKG/DEBIAN/control" <<EOT
Package: ats-clock
Version: $DEBVER
Architecture: all
Maintainer: Arda Tuğra SESLİ <ardatugrasesli@proton.me>
Installed-Size: $SIZE
Depends: default-jre (>= 2:1.17) | openjdk-25-jre | openjdk-21-jre | openjdk-17-jre
Section: utils
Priority: optional
Homepage: https://ardatugrasesli.org.tr/apps/clock
Description: Açık kaynak, çevrim dışı saat uygulaması
 Alarm, zamanlayıcı, kronometre, dünya saati ve çalışma sayacı.
 Reklamsız, takipsiz; internet gerektirmez.
 .
 Open-source, offline clock app: alarms, timer, stopwatch, world clock
 and focus timer. No ads, no tracking.
EOT

dpkg-deb --root-owner-group -Zxz --build "$PKG" "$OUT/ats-clock_${FILEVER}_all.deb" >/dev/null
echo "$OUT/ats-clock_${FILEVER}_all.deb"
