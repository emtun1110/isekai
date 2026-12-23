#!/usr/bin/env bash
# Simulate a late failure in another Forge listener, after the disk check.
set -euo pipefail
root=$(mktemp -d)
trap 'rm -rf "$root"' EXIT
mkdir -p "$root"/{v2,output,server/mods}
cp "$(dirname "$0")/../test341.sh" "$root/v2"
cd "$root"
touch probe.jar
printf 'server-ip=127.0.0.1\nlevel-name=qa-341-only\n' >server/server.properties
cat >server/run.sh <<'MOCK'
echo 'RESTART021 DISK PASS'
echo 'MOB LEVEL FORGE PASS'
echo 'ROUND RETRY FORGE PASS'
echo 'BOSS VISUAL PREDICATE FORGE PASS'
echo 'PARTY JOB UNIQUENESS FORGE PASS'
echo 'GEAR AFFIX FORGE PASS'
echo 'APPRAISAL FORGE TRANSACTION PASS'
read -r cmd
[[ $cmd == stop ]] || exit 3
case $MODE in
    fail) echo 'UPGRADE300 FAIL after checkpoint' ;;
    crash) exit 1 ;;
esac
MOCK
export ISEKAI_TEST_RESTART=read ISEKAI_CHAMPIONS_QA=0
MODE=ok bash v2/test341.sh server probe.jar
for mode in fail crash; do
    if MODE=$mode bash v2/test341.sh server probe.jar; then
        echo "Missed $mode" >&2
        exit 1
    fi
done
if ISEKAI_CHAMPIONS_QA=1 MODE=ok bash v2/test341.sh server probe.jar; then
    echo "Missing Champions result accepted" >&2
    exit 1
fi
echo "Restart exit handling PASS"
