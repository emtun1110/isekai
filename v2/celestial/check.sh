#!/usr/bin/env bash
# Run from repository root. Use a fresh unpacked 0.3.20 Server with installed Forge and accepted EULA.
set -euo pipefail
root=$PWD
ecj=$(realpath "${2:?ECJ jar}")
cd "${1:?isolated server directory}"
grep -qx 'server-ip=127.0.0.1' server.properties
grep -qx 'level-name=celestialQA' server.properties
grep -qx 'eula=true' eula.txt
jarfile=mods/Isekai-0.3.20.jar
temp=$(mktemp -d)
cp "$jarfile" "$temp/base.jar"
trap 'cp "$temp/base.jar" "$jarfile"' EXIT
cp="$jarfile:$(echo libraries/net/minecraftforge/forge/*/*-server.jar):$(find libraries -name '*.jar'|paste -sd:)"
java -jar "$ecj" -17 -proc:none -encoding UTF-8 -cp "$cp" -d "$temp/classes" "$root"/v2/celestial/Audit.java "$root"/v2/hud/CelestialForge.java
mkdir -p "$temp/classes/vn/isekai"
cp "$root/v2/celestial/items.tsv" "$temp/classes/vn/isekai/celestial.tsv"
jar uf "$jarfile" -C "$temp/classes" .
python3 - <<'PY'
import subprocess
p=subprocess.Popen(['java','@user_jvm_args.txt','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True)
passed=saved=False
with open('celestial.log','w',1) as f:
 for x in p.stdout:
  f.write(x)
  if 'CF PASS' in x:
   passed=True
   p.stdin.write('stop\n')
   p.stdin.flush()
  if 'All dimensions are saved' in x:saved=True
if p.wait()!=0 or not (passed and saved):raise SystemExit('Check celestial.log')
PY
