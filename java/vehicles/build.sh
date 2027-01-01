#!/usr/bin/env bash
# Builds Halden Vehicles with plain javac against the jars of an installed NeoForge 21.1.269 client.
# Needs a Java 21 JDK. Settings, all optional:
#   HALDENSUB_LIBS  folder with the client's libraries (default: ../client/libraries)
#   HALDENSUB_OUT   jar to write (default: ../halden/haldensub-1.2.0.jar)
#   HALDENSUB_MODS  folder with the pack's mods, for Sable (default: ../mods)
#   JAVAC, JAR      the tools to use
# No such jars around? Use Gradle instead: gradle build
set -euo pipefail
MOD="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PACK="$(dirname "$(dirname "$MOD")")"
LIBS="${HALDENSUB_LIBS:-$PACK/client/libraries}"
OUT="${HALDENSUB_OUT:-$PACK/halden/haldensub-1.2.0.jar}"
JAVAC="${JAVAC:-javac}"; JAR="${JAR:-jar}"
[ -d "$LIBS/net/neoforged/neoforge" ] || { echo "No NeoForge jars in $LIBS (set HALDENSUB_LIBS)" >&2; exit 1; }
# the "slim" client jar is the obfuscated original; everything else is wanted
# and NeoForge's patched classes must come before the plain ones
CP="$(find "$LIBS/net/neoforged/neoforge" -name '*.jar' | LC_ALL=C sort | tr '\n' ':')$(find "$LIBS" -name '*.jar' ! -name '*-slim.jar' ! -path '*/net/neoforged/neoforge/*' | LC_ALL=C sort | tr '\n' ':')"
WORK="$(mktemp -d)"; trap 'rm -rf "$WORK"' EXIT
# Sable is only needed to compile DryHull, and comes from the pack's own mods folder
SABLE="$(ls "${HALDENSUB_MODS:-$PACK/mods}"/sable-neoforge-*.jar 2>/dev/null | head -1)"
[ -n "$SABLE" ] || { echo "No sable-neoforge jar (set HALDENSUB_MODS to a folder with the pack's mods)" >&2; exit 1; }
mkdir -p "$WORK/sable"; (cd "$WORK/sable" && unzip -qo "$(realpath "$SABLE")" && for j in META-INF/jarjar/*.jar; do unzip -qo "$j" -d . -x 'META-INF/*'; done)
CP="$CP$WORK/sable"
mkdir -p "$WORK/classes" "$(dirname "$OUT")"
find "$MOD/src/main/java" -name '*.java' | LC_ALL=C sort > "$WORK/sources"
"$JAVAC" --release 21 -encoding UTF-8 -proc:none -Xlint:all,-classfile,-processing,-serial,-this-escape,-path -cp "$CP" -d "$WORK/classes" @"$WORK/sources"
cp -r "$MOD/src/main/resources/." "$WORK/classes/"
printf 'Implementation-Title: Halden Vehicles\nImplementation-Version: 1.2.0\nImplementation-Vendor: Halden Works\n' > "$WORK/manifest"
"$JAR" --create --file "$WORK/mod.jar" --manifest "$WORK/manifest" --date 2026-12-31T00:00:00Z -C "$WORK/classes" .
mv "$WORK/mod.jar" "$OUT"
echo "built $OUT"
