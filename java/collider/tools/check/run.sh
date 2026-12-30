#!/usr/bin/env bash
# Runs the offline checks: ring walking and energy (RingCheck), then the whole machine in a pretend world (MachineCheck).
# Neither starts Minecraft. Needs what build.sh needs.
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"; MOD="$(dirname "$(dirname "$HERE")")"; PACK="$(dirname "$MOD")"
LIBS="${HALDENCOLLIDER_LIBS:-$PACK/client/libraries}"; W="$(mktemp -d)"; trap 'rm -rf "$W"' EXIT
JARS="$(find "$LIBS" -name 'guava-3*.jar' | sort | tail -1):$(find "$LIBS" -name 'failureaccess*.jar' | tail -1):$(find "$LIBS/net/neoforged/neoforge" -name '*.jar' | LC_ALL=C sort | tr '\n' ':')$(find "$LIBS" -name '*.jar' ! -name '*-slim.jar' ! -path '*/net/neoforged/neoforge/*' | LC_ALL=C sort | tr '\n' ':')"
HALDENCOLLIDER_OUT="$W/mod.jar" bash "$MOD/build.sh"
javac --release 21 -proc:none -nowarn -XDignore.symbol.file -cp "$W/mod.jar:$JARS" -d "$W/test" $(find "$HERE/works" -name '*.java')
cd "$W"
for c in RingCheck MachineCheck; do echo "== $c"; java -cp "$W/test:$W/mod.jar:$JARS" "works.halden.collider.$c"; done
