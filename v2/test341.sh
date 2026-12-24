#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
server="$(realpath "${1:?Forge test server directory required}")"
archive="$(realpath "${2:?probe jar required}")"
# Refuse a partial test-only jar; every production class/resource must be
# present byte-exact before we start a real server.
python3 - "$root/output/V2/Isekai-0.3.20.jar" "$archive" <<'PYVERIFY'
import sys,zipfile
with zipfile.ZipFile(sys.argv[1]) as production, zipfile.ZipFile(sys.argv[2]) as probe:
    names=production.namelist()
    assert 'META-INF/mods.toml' in names and len(names)>4000
    assert len(probe.namelist())==len(set(probe.namelist()))
    assert set(names)<=set(probe.namelist()) and all(production.read(k)==probe.read(k) for k in names), 'partial or altered production probe'
    print('EXACT NATIVE PROBE PASS',len(names),'production entries')
PYVERIFY
grep -qx 'server-ip=127.0.0.1' "$server/server.properties"
grep -qx 'level-name=qa-341-only' "$server/server.properties"
if [[ "${3:-}" == "--skill-tree" ]]; then
  grep -Eq '^[[:space:]]*maxLevel[[:space:]]*=[[:space:]]*500[[:space:]]*$' "$server/config/rpgleveling/player.toml" || {
    echo 'Skill tree tests require the server pack config/rpgleveling/player.toml (maxLevel = 500).' >&2
    exit 1
  }
fi
cd "$server"
test ! -e mods/Isekai-3.4.0.jar
test ! -e mods/Isekai-0.3.1.jar
test ! -e mods/Isekai-0.3.2.jar
test ! -e mods/Isekai-0.3.3.jar
test ! -e mods/Isekai-0.3.5.jar
test ! -e mods/Isekai-0.3.4.jar
test ! -e mods/Isekai-0.3.8.jar
test ! -e mods/Isekai-0.3.9.jar
test ! -e mods/Isekai-0.3.10.jar
test ! -e mods/Isekai-0.3.11.jar
test ! -e mods/Isekai-0.3.12.jar
test ! -e mods/Isekai-0.3.13.jar
test ! -e mods/Isekai-0.3.14.jar
test ! -e mods/Isekai-0.3.15.jar
test ! -e mods/Isekai-0.3.16.jar
test ! -e mods/Isekai-0.3.17.jar
test ! -e mods/Isekai-0.3.18.jar
test ! -e mods/Isekai-0.3.19.jar
test ! -e mods/Isekai-0.3.20.jar
probe=mods/Isekai-0.3.20-probe.jar
cp "$archive" "$probe"
tmp="$(mktemp -d)"
mkfifo "$tmp/input"
exec 3<>"$tmp/input"
bash run.sh nogui <&3 > "$root/output/forge341.log" 2>&1 &
pid=$!
failed() {
  grep -Eq 'SPECIAL ITEM FORGE FAIL|SPECIAL NATIVE PROJECTILE FORGE FAIL|SPECIAL NATIVE DAMAGE FORGE FAIL|TOWER IDENTITY 0320 FAIL|APPRAISAL TYPED FORGE FAIL|WILD EXPANDED FORGE FAIL|LEGACY WORKSHOP ROMAN FORGE FAIL|TOWER315 FAIL|CUTTING ECONOMY FORGE FAIL|APPRAISAL ZERO VALUE LOCK FORGE FAIL|TOWER ROUTE BOUNDARY FAIL|TOWER TRAINING BOUNDARY FAIL|CONVERSION ECONOMY FORGE FAIL|PARTY JOB UNIQUENESS FORGE FAIL|GEAR AFFIX FORGE FAIL|GEAR COOLDOWN FORGE FAIL|GEAR FREE CAST FORGE FAIL|TOWER MANA FORGE FAIL|APPRAISAL FORGE TRANSACTION FAIL|APPRAISAL SHOP FORGE FAIL|APPRAISAL RECOVERY FORGE FAIL|ROUND RETRY FORGE FAIL|MOB LEVEL FORGE FAIL|VAN MAY TRAVEL FORGE FAIL|TOWER DIVERSITY FORGE FAIL|PARTY MAP PING TARGET FORGE FAIL|UPGRADE300 FAIL|HOME RETURN FORGE FAIL|JOB SKILLS FORGE FAIL|MENU RECEIPT FORGE FAIL|SHADOW ULTIMATE 120T FORGE FAIL|EQUIPMENT DETAIL FORGE FAIL|MAY DAO NPC FORGE FAIL|(SKILL )?TREE .*FORGE FAIL' "$root/output/forge341.log" || grep -Eq 'Encountered an unexpected exception|Failed to start the minecraft server|Failed to load datapacks' "$root/output/forge341.log"
}
cleanup() {
  local result=$?
  if kill -0 "$pid" 2>/dev/null; then
    printf 'stop\n' >&3
    for _ in $(seq 1 30); do kill -0 "$pid" 2>/dev/null || break; sleep 1; done
    kill -TERM "$pid" 2>/dev/null || true
  fi
  wait "$pid" || result=1
  if failed; then result=1; fi
  if [[ ${ISEKAI_CHAMPIONS_QA:-0} == 1 ]] && ! grep -Fq 'PHASE3 CHAMPIONS PASS' "$root/output/forge341.log"; then
    echo "Missing Champions integration result" >&2
    result=1
  fi
  rm -rf "$tmp"
  rm -f "$probe"
  exit "$result"
}
trap cleanup EXIT
tree_pass() {
  if [[ "${3:-}" != "--skill-tree" ]]; then return 0; fi
  local marker
  while IFS= read -r marker; do
    grep -Fq "$marker" "$root/output/forge341.log" || return 1
  done < "$root/v2/tests/skill-tree-forge-markers.txt"
}
audit15_pass() {
  local marker
  for marker in 'GEAR PRESERVATION FORGE PASS smithing=51 blocked=119 legacy=170 repair=9 + salvage' 'APPRAISAL CORRELATED PREACK CLOSE FORGE PASS' 'WILD NATIVE CONVERSION FORGE PASS' 'WILD FIXED SPELL DAMAGE FORGE PASS' 'CONVERSION ECONOMY FORGE PASS' 'TOWER315 PASS' 'TOWER315 EDGE PASS' 'TOWER315 MIXED SQUAD PASS' 'GEAR STATIONS FORGE PASS' 'GEAR CRAFT PRESERVATION FORGE PASS' 'GEAR CUTTING PRESERVATION FORGE PASS' 'GEAR FUSION PRESERVATION FORGE PASS' 'WILD CONTRIBUTION RELOAD FORGE PASS 4 ELIGIBLE CONTRIBUTORS EXACT XP' 'TOWER ROUTE BOUNDARY PASS' 'TOWER ROUTE HISTORICAL PASS' 'TOWER TRAINING BOUNDARY PASS' 'CUTTING ECONOMY FORGE PASS' 'CUTTING ORDINARY QUOTES PASS' 'CUTTING PRIOR GRAPH PASS' 'APPRAISAL ZERO VALUE LOCK FORGE PASS' 'GEAR VISUAL ROOM ISOLATION FORGE PASS TWO ROOMS OVERWORLD FPS CONCEAL G AND IMPACT' 'GEAR FREE CAST FORGE PASS 104 CATALOG 96 ACTUAL HIT 80 FREE MISS 16 LOCK REJECT CHARGE WALL NO MANA NO PROJECTILE NO SPAM 5 VIEWERS FPS CONCEAL REAL SHIELD GUARD THROTTLE 12 REGISTERED AUDIO'; do
    grep -Fq "$marker" "$root/output/forge341.log" || return 1
  done
  if [[ "${ISEKAI_TEST_RESTART:-}" != read ]]; then grep -Fq "GIFT RELOAD CONSOLE FORGE PASS" "$root/output/forge341.log" && grep -Fq "AUCTION OFFLINE ESCROW FORGE PASS" "$root/output/forge341.log" && grep -Fq "CAREER FREE CAST FORGE PASS" "$root/output/forge341.log" && grep -Fq "ROMAN GEAR FORGE PASS 22 TIERS EXACT NBT OLD LORE" "$root/output/forge341.log" || return 1; fi
}
audit20_pass() {
  grep -Fq 'LEGACY WORKSHOP ROMAN FORGE PASS 32 BLADE QUEUES 48 OLD LORE EXACT NBT CUSTOM PRESERVED' "$root/output/forge341.log" &&
  grep -Fq 'WILD EXPANDED FORGE PASS' "$root/output/forge341.log" &&
  grep -Fq 'WILD EXPANDED OWNERSHIP RELOAD GUARDS PASS' "$root/output/forge341.log" &&
  grep -Fq 'APPRAISAL TYPED FORGE PASS REAL PAID TWO-STEP EXACT PRICE NBT REPLAY CROSS-PLAYER IDEMPOTENT LOCK' "$root/output/forge341.log" || return 1
  grep -Fq 'SPECIAL ITEM FORGE PASS' "$root/output/forge341.log" || return 1
  grep -Fq 'SPECIAL NATIVE PROJECTILE FORGE PASS' "$root/output/forge341.log" || return 1
  grep -Fq 'SPECIAL NATIVE DAMAGE FORGE PASS' "$root/output/forge341.log" || return 1
  case "${ISEKAI_TEST_RESTART:-}" in write|read|seal) grep -Fq "TOWER IDENTITY 0320 PASS ${ISEKAI_TEST_RESTART}" "$root/output/forge341.log";; *) return 0;; esac
}
for _ in $(seq 1 180); do
  if failed; then tail -60 "$root/output/forge341.log"; exit 1; fi
  if [[ "${ISEKAI_TEST_RESTART:-}" == read ]] && grep -q "RESTART021 DISK PASS" "$root/output/forge341.log" && grep -q "MOB LEVEL FORGE PASS" "$root/output/forge341.log" && grep -q "BOSS VISUAL PREDICATE FORGE PASS" "$root/output/forge341.log" && grep -q "ROUND RETRY FORGE PASS" "$root/output/forge341.log" && grep -q "PARTY JOB UNIQUENESS FORGE PASS" "$root/output/forge341.log" && grep -q "GEAR AFFIX FORGE PASS" "$root/output/forge341.log" && grep -q "GEAR COOLDOWN FORGE PASS" "$root/output/forge341.log" && grep -q "GEAR DURABILITY FORGE PASS" "$root/output/forge341.log" && grep -q "TOWER MANA FORGE PASS" "$root/output/forge341.log" && grep -q "APPRAISAL FORGE TRANSACTION PASS" "$root/output/forge341.log" && grep -q "APPRAISAL SHOP FORGE PASS" "$root/output/forge341.log" && grep -q "APPRAISAL RECOVERY FORGE PASS" "$root/output/forge341.log" && audit15_pass && audit20_pass; then
    if [[ "${ISEKAI_REQUIRE_CHAPTERS:-0}" == 1 ]] && ! grep -q "FULL CHAPTER RESTART PASS 140" "$root/output/forge341.log"; then
      sleep 1
      continue
    fi
    echo "RESTART021 DISK PASS"
    exit 0
  fi
  if [[ "${ISEKAI_TEST_RESTART:-}" == write ]] && ! grep -q "ARENA LOAD PASS" "$root/output/forge341.log"; then sleep 2; continue; fi
  if grep -q 'PARTY JOB UNIQUENESS FORGE PASS' "$root/output/forge341.log" && grep -q 'GEAR AFFIX FORGE PASS' "$root/output/forge341.log" && grep -q 'GEAR COOLDOWN FORGE PASS' "$root/output/forge341.log" && grep -q 'GEAR DURABILITY FORGE PASS' "$root/output/forge341.log" && grep -q 'TOWER MANA FORGE PASS' "$root/output/forge341.log" && grep -q 'APPRAISAL FORGE TRANSACTION PASS' "$root/output/forge341.log" && grep -q 'APPRAISAL SHOP FORGE PASS' "$root/output/forge341.log" && grep -q 'APPRAISAL RECOVERY FORGE PASS' "$root/output/forge341.log" && grep -q 'BOSS VISUAL PREDICATE FORGE PASS' "$root/output/forge341.log" && grep -q 'ROUND RETRY FORGE PASS' "$root/output/forge341.log" && grep -q 'MOB LEVEL FORGE PASS' "$root/output/forge341.log" && grep -q 'NEBULA PASS'  "$root/output/forge341.log" && grep -q 'SKY PANTHEON FORGE PASS' "$root/output/forge341.log" && grep -q 'SKY REGIONS FORGE PASS' "$root/output/forge341.log" && grep -q 'SKY MIGRATION PASS' "$root/output/forge341.log" && grep -q 'VAN MAY TRAVEL FORGE PASS' "$root/output/forge341.log" && grep -q 'PARTY MAP PING TARGET FORGE PASS' "$root/output/forge341.log" && grep -q 'UPGRADE300 PASS' "$root/output/forge341.log" && grep -q 'MAY DAO NPC FORGE PASS' "$root/output/forge341.log" && grep -q 'HOME RETURN FORGE PASS' "$root/output/forge341.log" && grep -q 'JOB SKILLS FORGE PASS' "$root/output/forge341.log" && grep -q 'EQUIPMENT DETAIL FORGE PASS' "$root/output/forge341.log" && grep -q 'ATLAS SHOP 90 FORGE MAIL PASS' "$root/output/forge341.log" && grep -q 'TOWER DIVERSITY FORGE PASS' "$root/output/forge341.log" && grep -q 'MENU RECEIPT FORGE PASS' "$root/output/forge341.log" && grep -q 'SHADOW ULTIMATE 120T FORGE PASS' "$root/output/forge341.log" && grep -q 'SHADOW DASH FORGE PASS' "$root/output/forge341.log" && grep -q 'SHADOW MARK FORGE PASS' "$root/output/forge341.log" && tree_pass "$@" && audit15_pass && audit20_pass; then
    for marker in "WORKSHOP FUSION WINGS AURA PASS" "PHASE2 100x100 FIVE SEATS PASS" "PHASE2 FIVE CHAPTERS NBT PASS cases=140" "PHASE2 PANTHEON 401 BOSSES 125 CHAPTER PHASES EDGE CLEANUP PASS" "PHASE2 15x15 FIVE SEATS PASS"; do
      grep -F "$marker" "$root/output/forge341.log"
    done
    for gate in TOWER\ DIVERSITY\ FORGE ATLAS\ SHOP\ 90\ FORGE\ MAIL MAY\ DAO\ NPC\ FORGE BALANCE012 LIFE011 FRONTIER010 HARBOR008 FEATURE007 TOWER\ MENU\ FORGE VALE004 BLOOM003 BOSS310 ASCENT320 RESCUE321 RETURN330 CHECKPOINT340 MAIL342 AWAKE330 LUCK300 FORGE300 STORE310 DAILY341 ATTEND350 ORBIT360 PRICE370 ALBUM372 RESUME372; do
      grep "$gate PASS" "$root/output/forge341.log"
    done
    exit 0
  fi
  kill -0 "$pid" 2>/dev/null || break
  sleep 2
done
tail -60 "$root/output/forge341.log"
exit 1
