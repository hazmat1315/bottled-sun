#!/bin/bash
cd "$(dirname "$0")/.."; for d in ${@:-easy hard impossible medium:off medium}; do C=true; case $d in *:off) C=false;; esac; echo "{\"difficulty\":\"${d%:off}\",\"combat\":$C}" > overrides/config/bottledsun_difficulty.json
echo "######## $d: $(tools/boot.sh)"; sleep 14; grep -hE "\[ERROR|difficulty|DUMP" server/logs/kubejs/server.log | cut -c1-260 | head -6; mkdir -p dumps/$d; cp server/kubejs/dump_*.json dumps/$d/; python3 tools/gates.py | grep -v unmodelled; cp tiers.json dumps/$d/; done; echo "{\"difficulty\":\"medium\"}" > overrides/config/bottledsun_difficulty.json
