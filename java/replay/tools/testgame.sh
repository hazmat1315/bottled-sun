#!/usr/bin/env bash
# Checks the finished jar against the game's classes without starting the game.
set -euo pipefail
MOD="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"; PACK="$(dirname "$MOD")"; WORK="$(mktemp -d)"; trap 'rm -rf "$WORK"' EXIT
JARFILE="$PACK/overrides/mods/haldenreplay-1.0.0.jar"; L="$PACK/client/libraries"
# plain Minecraft first: NeoForge's own copy wants its loader running
CP="$(find "$L/net/minecraft" -name '*-srg.jar' -o -path '*net/minecraft*' -name '*-extra.jar' | tr '\n' ':')$(find "$L" -name '*.jar' ! -path '*/net/minecraft/*' | LC_ALL=C sort -Vr | tr '\n' ':')"
javac --release 21 -proc:none -cp "$JARFILE:$CP" -d "$WORK" "$MOD/tools/TestGame.java"
cd "$WORK"; java -Xmx700m -Djava.awt.headless=true -Xverify:all -cp "$WORK:$JARFILE:$CP" TestGame $(jar tf "$JARFILE" | grep '\.class$' | sed 's/\.class$//; s#/#.#g')
echo "client names in the shared half:"; (cd "$WORK" && jar xf "$JARFILE" && for c in works/halden/replay/*.class works/halden/replay/core/*.class; do javap -p -c -v "$c" 2>/dev/null | grep -E "net/minecraft/client|com/mojang/blaze3d|replay/client" && echo "  in $c"; done) || echo "  none"
