#!/usr/bin/env bash
# Use only an explicitly isolated local server, no real world and no public port.
set -euo pipefail
root="$(cd "$(dirname "$0")/../../.." && pwd)"
server="$(realpath "${1:?isolated Forge 47.4.28 Server path required}")"
probe="$(realpath "${2:?built probe jar required}")"
log="$(realpath -m "${3:?log path required}")"
cd "$server"
grep -qx 'server-ip=127.0.0.1' server.properties
grep -qx 'server-port=25819' server.properties
grep -qx 'level-name=qa-b2-tower' server.properties
test ! -e qa-b2-tower
if compgen -G 'mods/Isekai-*.jar' >/dev/null; then
  printf 'Remove the original ISEKAI jar from the private fixture first.\n' >&2
  exit 1
fi
install -m600 "$probe" mods/Isekai-0.1.13-Tower-Probe.jar
tmp="$(mktemp -d)"
mkfifo "$tmp/input"
exec 3<>"$tmp/input"
bash run.sh nogui <&3 > "$log" 2>&1 &
pid=$!
cleanup() {
  if kill -0 "$pid" 2>/dev/null; then
    printf 'stop\n' >&3
    for _ in $(seq 1 30); do kill -0 "$pid" 2>/dev/null || break; sleep 1; done
    kill -TERM "$pid" 2>/dev/null || true
    wait "$pid" || true
  fi
  rm -rf "$tmp"
  rm -f mods/Isekai-0.1.13-Tower-Probe.jar
}
trap cleanup EXIT
for _ in $(seq 1 150); do
  if grep -q 'TOWER DIVERSITY FORGE FAIL' "$log"; then
    tail -100 "$log" >&2
    exit 1
  fi
  if grep -q 'TOWER DIVERSITY FORGE PASS' "$log"; then
    grep 'TOWER DIVERSITY FORGE PASS' "$log"
    exit 0
  fi
  kill -0 "$pid" 2>/dev/null || break
  sleep 2
done
tail -100 "$log" >&2
exit 1
