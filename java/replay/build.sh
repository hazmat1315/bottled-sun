#!/usr/bin/env bash
# Builds Halden Works Replay with plain javac against the jars of an installed NeoForge 21.1.269 client.
# Needs a Java 21 JDK. Settings, all optional:
#   HALDENREPLAY_LIBS  folder with the client's libraries (default: ../client/libraries)
#   HALDENREPLAY_OUT   jar to write (default: ../overrides/mods/haldenreplay-1.0.0.jar)
#   JAVAC, JAR      the tools to use
set -euo pipefail
MOD="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PACK="$(dirname "$(dirname "$MOD")")"
LIBS="${HALDENREPLAY_LIBS:-$PACK/client/libraries}"
OUT="${HALDENREPLAY_OUT:-$PACK/overrides/mods/haldenreplay-1.0.0.jar}"
JAVAC="${JAVAC:-javac}"; JAR="${JAR:-jar}"
[ -d "$LIBS/net/neoforged/neoforge" ] || { echo "No NeoForge jars in $LIBS (set HALDENREPLAY_LIBS)" >&2; exit 1; }
# the "slim" client jar is the obfuscated original; everything else is wanted
# and NeoForge's patched classes must come before the plain ones
CP="$(find "$LIBS/net/neoforged/neoforge" -name '*.jar' | LC_ALL=C sort | tr '\n' ':')$(find "$LIBS" -name '*.jar' ! -name '*-slim.jar' ! -path '*/net/neoforged/neoforge/*' | LC_ALL=C sort | tr '\n' ':')"
WORK="$(mktemp -d)"; trap 'rm -rf "$WORK"' EXIT
mkdir -p "$WORK/classes" "$(dirname "$OUT")"
find "$MOD/src/main/java" -name '*.java' | LC_ALL=C sort > "$WORK/sources"
"$JAVAC" --release 21 -encoding UTF-8 -proc:none -Xlint:all,-classfile,-processing,-serial,-this-escape,-path -cp "$CP" -d "$WORK/classes" @"$WORK/sources"
cp -r "$MOD/src/main/resources/." "$WORK/classes/"
printf 'Implementation-Title: Halden Works Replay\nImplementation-Version: 1.0.0\nImplementation-Vendor: Halden Works\n' > "$WORK/manifest"
"$JAR" --create --file "$WORK/mod.jar" --manifest "$WORK/manifest" --date 2026-12-31T00:00:00Z -C "$WORK/classes" .
mv "$WORK/mod.jar" "$OUT"
echo "built $OUT"
