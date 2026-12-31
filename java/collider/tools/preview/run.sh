#!/usr/bin/env bash
# Draws the ring without the game: tools/preview/run.sh out_folder [whole near hall open night parts]
set -euo pipefail
M="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"; O="$1"; shift; W="$(mktemp -d)"; trap 'rm -rf "$W"' EXIT; mkdir -p "$O"
S="$M/src/main/java/works/halden/collider"
javac --release 21 -nowarn -d "$W" "$S/Kind.java" "$S/RingShape.java" "$S/client/RingMesh.java" "$M/tools/preview/RingPreview.java"
java -Xmx900m -cp "$W" RingPreview "$M/src/main/resources/assets/haldencollider/textures/block" "$O" "$@"
