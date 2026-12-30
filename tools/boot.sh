#!/bin/bash
# boot test server, wait for ready
cd "$(dirname "$0")/../server"
[ -f srv.pid ] && kill $(cat srv.pid) 2>/dev/null && sleep 8; ../tools/sync.sh
rm -rf world run.log
setsid java @user_jvm_args.txt @libraries/net/neoforged/neoforge/21.1.269/unix_args.txt nogui > run.log 2>&1 < /dev/null &
echo $! > srv.pid
for i in $(seq 1 220); do sleep 4; grep -qE "Done [(]" run.log && { echo READY; exit; }; kill -0 $(cat srv.pid) 2>/dev/null || { echo DIED; exit 1; }; done; echo TIMEOUT
