#!/usr/bin/env bash
# Builds Halden Collider with plain javac against the jars of an installed NeoForge 21.1.269 client.
# Needs a Java 21 JDK. Settings, all optional:
#   HALDENCOLLIDER_LIBS  folder with the client's libraries (default: ../client/libraries)
#   HALDENCOLLIDER_OUT   jar to write (default: ../overrides/mods/haldencollider-1.0.0.jar)
#   JAVAC, JAR      the tools to use
#   HALDENCOLLIDER_JEI   the JEI jar, only needed to compile the recipe page (default: the one in ../mods)
set -euo pipefail
MOD="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PACK="$(dirname "$(dirname "$MOD")")"
LIBS="${HALDENCOLLIDER_LIBS:-$PACK/client/libraries}"
OUT="${HALDENCOLLIDER_OUT:-$PACK/overrides/mods/haldencollider-1.0.0.jar}"
JEI="${HALDENCOLLIDER_JEI:-$(find "$PACK/mods" "$PACK/overrides/mods" -name 'jei-*.jar' 2>/dev/null | head -1)}"
JAVAC="${JAVAC:-javac}"; JAR="${JAR:-jar}"
[ -d "$LIBS/net/neoforged/neoforge" ] || { echo "No NeoForge jars in $LIBS (set HALDENCOLLIDER_LIBS)" >&2; exit 1; }
# the "slim" client jar is the obfuscated original; everything else is wanted
# and NeoForge's patched classes must come before the plain ones
CP="$(find "$LIBS/net/neoforged/neoforge" -name '*.jar' | LC_ALL=C sort | tr '\n' ':')$(find "$LIBS" -name '*.jar' ! -name '*-slim.jar' ! -path '*/net/neoforged/neoforge/*' | LC_ALL=C sort | tr '\n' ':')$JEI"
[ -f "$JEI" ] || { echo "No JEI jar (set HALDENCOLLIDER_JEI)" >&2; exit 1; }
WORK="$(mktemp -d)"; trap 'rm -rf "$WORK"' EXIT
mkdir -p "$WORK/classes" "$(dirname "$OUT")"
find "$MOD/src/main/java" -name '*.java' | LC_ALL=C sort > "$WORK/sources"
"$JAVAC" --release 21 -encoding UTF-8 -proc:none -Xlint:all,-classfile,-processing,-serial,-this-escape,-path -cp "$CP" -d "$WORK/classes" @"$WORK/sources"
cp -r "$MOD/src/main/resources/." "$WORK/classes/"
printf 'Implementation-Title: Halden Collider\nImplementation-Version: 1.0.0\nImplementation-Vendor: Halden Works\n' > "$WORK/manifest"
"$JAR" --create --file "$WORK/mod.jar" --manifest "$WORK/manifest" --date 2026-12-31T00:00:00Z -C "$WORK/classes" .
mv "$WORK/mod.jar" "$OUT"
echo "built $OUT"
