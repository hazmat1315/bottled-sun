#!/usr/bin/env bash
# Tests everything, writes the lang file, builds the jar. Run this after every change to a scene.
#   tools/check.sh [part of a scene name]      with a name, only that scene is run and drawn
# It loads Minecraft's registries with the real Create, Ponder, Ballistix, Dyson and Halden Collider code in a plain JVM, then plays every scene tick by tick.
#   EVERY=30 tools/check.sh railgun            a picture every 30 ticks instead of one per text
#   HEAP=1200m tools/check.sh                  less memory, for when the game is running next to it. 1200m is enough
#   MISSING=bottledsun:intake tools/check.sh   pretends that block does not exist, and leaves the jar alone
#   MISSING=ae2 tools/check.sh                 pretends that whole mod is not installed
# No window, no server, no game. Pictures of every text go to build/preview. Takes about a minute and a half.
set -euo pipefail
MOD="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"; PACK="$(dirname "$MOD")"; L="$PACK/client/libraries"; H="$MOD/tools/harness"; B="$MOD/build"
unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS || true
LANGFILE="$MOD/src/main/resources/assets/haldenponder/lang/en_us.json"
mkdir -p "$B/h" "$B/ag" "$B/at" "$B/mod"
HALDENPONDER_OUT="$B/test.jar" "$MOD/build.sh"
rm -rf "$B/mod" "$B/h" "$B/dump"; mkdir -p "$B/mod" "$B/h" "$B/dump"; unzip -qo "$B/test.jar" -d "$B/mod"
python3 "$MOD/tools/ids.py" "$B/ids.txt"
# newest version of each library only, without the installer's tools (they carry old copies of things)
CP="$(python3 - "$L" <<'P'
import glob, re, sys, collections
g = collections.defaultdict(list)
for p in glob.glob(sys.argv[1] + "/**/*.jar", recursive=True):
    if re.search(r"-slim\.jar|installertools|AutoRenaming|mergetool-[^/]*(?<!api)\.jar", p): continue
    m = re.search(r"libraries/(.+)/([^/]+)/[^/]+\.jar$", p); g[m[1]].append(([int(x) if x.isdigit() else 0 for x in re.split(r"[.\-]", m[2])], p))
out = [p for v in g.values() for n, p in v if n == max(v)[0]]
print(":".join(sorted(out, key=lambda p: ("/net/neoforged/neoforge/" not in p, p))))
P
)"
MODS="$(ls "$PACK"/mods/create-1.21.1-*.jar "$PACK"/mods/{ballistix,voltaic,titanium,dysoncubeproject,geckolib,Mekanism,appliedenergistics2,guideme,sophisticatedcore,sophisticatedstorage,createaddition}*.jar "$PACK"/overrides/mods/{haldencollider,cc-tweaked}-*.jar "$B"/libs/*.jar)"
CP="$CP:$(echo "$MODS" | paste -sd:)"
rm -f "$B"/at/*; cp "$H"/at/*.cfg "$B/at/"
for j in $MODS "$L"/net/neoforged/neoforge/*/neoforge-*-universal.jar; do unzip -p "$j" META-INF/accesstransformer.cfg > "$B/at/$(basename "$j").cfg" 2>/dev/null || true; done
javac -proc:none -nowarn -XDignore.symbol.file -cp "$CP" -d "$B/ag" "$H/Agent.java" 2>&1 | grep -v '^Note' || true
printf 'Premain-Class: Agent\n' > "$B/m"; jar cfm "$B/agent.jar" "$B/m" -C "$B/ag" .
javac -proc:none -nowarn -Xlint:none -XDignore.symbol.file -cp "$B/mod:$CP" -d "$B/h" "$H"/{Harness,FakeLevel,SceneTest,AeDraw,MekLook}.java 2>&1 | grep -v '^Note' || true
java ${MEKDEBUG:+-Dmekdebug=1} "-Xmx${HEAP:-3g}" -Djava.awt.headless=true ${MISSING:+-Dmissing=$MISSING} ${EVERY:+-Devery=$EVERY} -javaagent:"$B/agent.jar=$B/at" -cp "$B/h:$B/mod:$CP" SceneTest "$B/ids.txt" "$MOD/src/main/resources" "$LANGFILE" "$B/dump" "$@" > "$B/check.log" 2>&1 || { grep -vE 'WARN|INFO|rotation: NaN' "$B/check.log" | tail -40; exit 1; }
grep -E '^(ok|BAD|lang|[0-9]+ scenes)' "$B/check.log"
[ -n "${MISSING:-}" ] && exit 0
rm -f "$B"/preview/*; python3 "$MOD/tools/preview.py" "$B/dump" "$B/preview"
"$MOD/build.sh"
