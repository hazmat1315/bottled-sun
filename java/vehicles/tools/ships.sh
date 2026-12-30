#!/usr/bin/env bash
# Repaints the ships after a change to client/ShipModel.java: builds the mod, asks the models for their texture layout,
# paints it and draws previews. Usage: tools/ships.sh [folder for the previews]. Then run build.sh again.
set -euo pipefail
MOD="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LIBS="${HALDENSUB_LIBS:-$(dirname "$MOD")/client/libraries}"
WORK="$(mktemp -d)"; trap 'rm -rf "$WORK"' EXIT
SHOW="${1:-$WORK}"; mkdir -p "$SHOW" "$WORK/c" "$WORK/dump"
CP="$(find "$LIBS/net/neoforged/neoforge" -name '*.jar' | tr '\n' ':')$(find "$LIBS" -name '*.jar' ! -name '*-slim.jar' ! -path '*/net/neoforged/neoforge/*' | tr '\n' ':')"
HALDENSUB_OUT="$WORK/mod.jar" "$MOD/build.sh"
javac -proc:none -nowarn -cp "$WORK/mod.jar:$CP" -d "$WORK/c" "$MOD/tools/ModelDump.java"
(cd "$WORK" && java -cp "$WORK/c:$WORK/mod.jar:$CP" ModelDump "$WORK/dump" >/dev/null)
python3 "$MOD/tools/ships.py" "$WORK/dump"
T="$MOD/src/main/resources/assets/haldensub/textures/entity"
if [ $# -gt 0 ]; then
  cp "$WORK/dump/"*.txt "$SHOW/"
  python3 "$MOD/tools/preview.py" "$WORK/dump/shuttle.txt" "$T/shuttle.png" "$SHOW/shuttle.png" shuttle &
  python3 "$MOD/tools/preview.py" "$WORK/dump/hauler.txt" "$T/hauler.png" "$SHOW/hauler.png" hauler &
  python3 "$MOD/tools/preview.py" "$WORK/dump/submarine.txt" "$T/submarine_copper.png" "$SHOW/submarine.png" & wait
  python3 -c 'import sys; from PIL import Image
d = sys.argv[1]; p = [Image.open(f"{d}/{n}.png") for n in ("shuttle", "hauler", "submarine")]; s = Image.new("RGB", (p[0].width, sum(i.height for i in p))); y = 0
for i in p: s.paste(i, (0, y)); y += i.height
s.save(f"{d}/ships.png")' "$SHOW"
fi
