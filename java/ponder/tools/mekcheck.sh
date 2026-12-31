#!/usr/bin/env bash
# Two slower tests for the Mekanism scenes. Run tools/check.sh first, because this uses what it built.
#   tools/mekcheck.sh form [schematic...]   asks Mekanism itself whether the big structures in our schematics would form, and says why not
#   tools/mekcheck.sh lab                   puts down every Mekanism block in every state, ticks, saves and loads it, and prints whatever throws
set -euo pipefail
unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS || true
MOD="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"; PACK="$(dirname "$MOD")"; B="$MOD/build"; H="$MOD/tools/harness"
CP="$(python3 - "$PACK/client/libraries" <<'P'
import glob, re, sys, collections
g = collections.defaultdict(list)
for p in glob.glob(sys.argv[1] + "/**/*.jar", recursive=True):
    if re.search(r"-slim\.jar|installertools|AutoRenaming|mergetool-[^/]*(?<!api)\.jar", p): continue
    m = re.search(r"libraries/(.+)/([^/]+)/[^/]+\.jar$", p); g[m[1]].append(([int(x) if x.isdigit() else 0 for x in re.split(r"[.\-]", m[2])], p))
print(":".join(sorted((p for v in g.values() for n, p in v if n == max(v)[0]), key=lambda p: ("/net/neoforged/neoforge/" not in p, p))))
P
)"
CP="$B/h:$B/mod:$CP:$(ls "$PACK"/mods/create-1.21.1-*.jar "$PACK"/mods/{ballistix,voltaic,titanium,dysoncubeproject,geckolib,Mekanism}*.jar "$PACK"/overrides/mods/haldencollider-*.jar "$B"/libs/*.jar | paste -sd:)"
what="${1:-form}"; shift || true
mkdir -p "$B/mk"; javac -proc:none -nowarn -Xlint:none -XDignore.symbol.file -cp "$CP" -d "$B/mk" "$H"/{MekForm,MekLab}.java 2>&1 | grep -v '^Note' || true
run() { java "-Xmx${HEAP:-1400m}" -Djava.awt.headless=true -javaagent:"$B/agent.jar=$B/at" -cp "$B/mk:$CP" "$@" > "$B/mekcheck.log" 2>&1 || { tail -30 "$B/mekcheck.log"; exit 1; }; }
if [ "$what" = lab ]; then run MekLab "$B/ids.txt"; grep -vE 'INFO|WARN|^\s+at ' "$B/mekcheck.log" | tail -30
else [ $# -gt 0 ] || set -- fusion_reactor/frame fusion_reactor/ignition sps/build dynamic_tank/build thermal_evaporation/tower fission_reactor/build boiler/build industrial_turbine/build induction_matrix/build
  run MekForm "$B/ids.txt" "$MOD/src/main/resources/assets/haldenponder/ponder" "$@"; grep -E '^FORM|^NOT|Exception' "$B/mekcheck.log"; fi
