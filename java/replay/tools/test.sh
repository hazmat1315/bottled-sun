#!/usr/bin/env bash
# Tests the recorder, the file and the picture without the game. Usage: tools/test.sh [preview.png]
set -euo pipefail
MOD="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"; PACK="$(dirname "$MOD")"
OUT="${1:-$PACK/shots/replay.png}"; WORK="${REPLAY_WORK:-$(mktemp -d)}"; mkdir -p "$WORK/classes"
CP="$(find "$PACK/client/libraries" \( -name 'joml*.jar' -o -name 'fastutil*.jar' -o -name 'gson*.jar' \) | tr '\n' ':')"
javac --release 21 -encoding UTF-8 -proc:none -cp "$CP" -d "$WORK/classes" "$MOD"/src/main/java/works/halden/replay/core/*.java "$MOD"/tools/{JarBook,Raster,TestReplay}.java
java -Xmx900m -Djava.awt.headless=true -cp "$CP$WORK/classes" TestReplay "$WORK/run" "$OUT" "$PACK/client/versions/1.21.1/1.21.1.jar" "$(ls "$PACK"/client/run/mods/create-1.21.1-*.jar | head -1)"
echo "work files in $WORK"
