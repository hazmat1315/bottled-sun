#!/bin/bash
cd "$(dirname "$0")/.."; rm -rf server/kubejs/{startup_scripts,server_scripts,client_scripts,assets,data}
cp -r overrides/kubejs/* server/kubejs/; [ -d overrides/tacz ] && mkdir -p server/tacz && cp -r overrides/tacz/* server/tacz/; cp tools/dump.js server/kubejs/server_scripts/zz_dump.js
rm -rf server/config/ftbquests/quests; [ -d overrides/config ] && cp -r overrides/config/* server/config/
[ -d overrides/defaultconfigs ] && cp -r overrides/defaultconfigs/* server/defaultconfigs/ 2>/dev/null; true
