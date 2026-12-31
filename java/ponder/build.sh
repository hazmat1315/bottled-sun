#!/usr/bin/env bash
# Builds Halden Works Ponders with plain javac against jars that are already on disk. Never starts the game.
# Needs a Java 21 JDK, python3 and nbtlib. Settings, all optional:
#   HALDENPONDER_LIBS  folder with the client's libraries (default: ../client/libraries)
#   HALDENPONDER_OUT   jar to write (default: ../overrides/mods/haldenponder-1.0.0.jar)
#   JAVAC, JAR         the tools to use
# Create carries the Ponder library inside itself. It is unpacked into build/libs, which can be deleted at any time.
set -euo pipefail
MOD="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PACK="$(dirname "$(dirname "$MOD")")"
LIBS="${HALDENPONDER_LIBS:-$PACK/client/libraries}"
OUT="${HALDENPONDER_OUT:-$PACK/overrides/mods/haldenponder-1.0.0.jar}"
JAVAC="${JAVAC:-javac}"; JAR="${JAR:-jar}"
[ -d "$LIBS/net/neoforged/neoforge" ] || { echo "No NeoForge jars in $LIBS (set HALDENPONDER_LIBS)" >&2; exit 1; }
CREATE="$(ls "$PACK"/mods/create-1.21.1-*.jar | head -1)"
mkdir -p "$MOD/build/libs"
unzip -qoj "$CREATE" 'META-INF/jarjar/*.jar' -d "$MOD/build/libs"
# NeoForge's patched classes must come before the plain ones, and the "slim" jar is the obfuscated original
CP="$(find "$LIBS/net/neoforged/neoforge" -name '*.jar' | LC_ALL=C sort | tr '\n' ':')$(find "$LIBS" -name '*.jar' ! -name '*-slim.jar' ! -path '*/net/neoforged/neoforge/*' | LC_ALL=C sort | tr '\n' ':')$(ls "$MOD"/build/libs/*.jar | tr '\n' ':')$CREATE"
WORK="$(mktemp -d)"; trap 'rm -rf "$WORK"' EXIT
mkdir -p "$WORK/classes" "$(dirname "$OUT")"
python3 "$MOD/tools/schematics.py"; python3 "$MOD/tools/schematics_mek.py"
find "$MOD/src/main/java" -name '*.java' | LC_ALL=C sort > "$WORK/sources"
"$JAVAC" --release 21 -encoding UTF-8 -proc:none -Xlint:all,-classfile,-processing,-serial,-this-escape,-path -cp "$CP" -d "$WORK/classes" @"$WORK/sources"
cp -r "$MOD/src/main/resources/." "$WORK/classes/"
printf 'Implementation-Title: Halden Works Ponders\nImplementation-Version: 1.0.0\nImplementation-Vendor: Halden Works\n' > "$WORK/manifest"
"$JAR" --create --file "$WORK/mod.jar" --manifest "$WORK/manifest" --date 2026-12-31T00:00:00Z -C "$WORK/classes" .
mv "$WORK/mod.jar" "$OUT"
echo "built $OUT"
