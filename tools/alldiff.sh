#!/bin/bash
cd "$(dirname "$0")/.."; for d in ${@:-easy hard impossible medium}; do tools/sync.sh; echo "{\"difficulty\":\"$d\"}" > server/config/bottledsun_difficulty.json
echo "######## $d: $(tools/boot.sh)"; sleep 14; grep -hE "\[ERROR|difficulty|DUMP" server/logs/kubejs/server.log | cut -c1-260 | head -6; mkdir -p dumps/$d; cp server/kubejs/dump_*.json dumps/$d/; python3 tools/gates.py | grep -v unmodelled; cp data/tiers.json dumps/$d/; done
