#!/usr/bin/env bash
# Run from repo root after building the candidate. Only operate on a fresh, local QA copy.
set -euo pipefail
old=$(realpath "${1:?directory with verified 0.3.18 release directory}")
base=$(realpath work/run/Server)
new=$(realpath output/V2/Isekai-0.3.19.jar)
dir=$(mktemp -d "$PWD/output/legacy.XXXXXX")
echo "$dir"
# Verify the published release manifest and require the exact server archive.
(cd "$old"; sha256sum -c SHA256.txt; grep -Eq '^[0-9a-f]{64}  Isekai-0\.3\.18-Server\.zip$' SHA256.txt)
unzip -q "$old/Isekai-0.3.18-Server.zip" 'Server/*' -d "$dir"
s=$dir/Server
cp -r "$base"/{libraries,run.sh,eula.txt,user_jvm_args.txt,server.properties} "$s/"
grep -qx 'server-ip=127.0.0.1' "$s/server.properties"
grep -qx 'level-name=qa-341-only' "$s/server.properties"
sed -i 's/^server-port=.*/server-port=29645/' "$s/server.properties"
test ! -e "$s/qa-341-only"
jar=$s/mods/Isekai-0.3.18.jar
cp="$jar:$(echo "$s"/mods/rpgleveling-*.jar):$(echo "$s"/libraries/net/minecraftforge/forge/*/*-server.jar):$(find "$s/libraries" -name '*.jar'|paste -sd:)"
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -cp "$cp" -d "$dir/classes" v2/tests/legacy/Legacy033.java
inject(){
 python3 - "$jar" "$dir/classes" <<'PY'
import zipfile,sys
from pathlib import Path
compiled=Path(sys.argv[2])/'vn/isekai'
files=sorted(compiled.glob('Legacy033*.class'))
assert any(p.name=='Legacy033.class' for p in files)
with zipfile.ZipFile(sys.argv[1],'a') as z:
 for file in files:
  name='vn/isekai/'+file.name
  assert name not in z.namelist(),name
  z.write(file,name)
PY
}
boot(){
 local mode=$1 log="$dir/$1.log"
 mkfifo "$dir/$mode.input"
 exec 5<>"$dir/$mode.input"
 (cd "$s"; ISEKAI_LEGACY_QA="$mode" timeout 480 bash run.sh nogui) <&5 >"$log" 2>&1 &
 local pid=$!
 echo "LEGACY MIGRATION BOOT $mode pid=$pid"
 for i in {1..420}; do
  if grep -Eq 'LEGACY033 (seed|upgrade|restart|FAIL) ' "$log" || ! kill -0 "$pid" 2>/dev/null; then break; fi
  if (( i % 30 == 0 )); then
   echo "LEGACY MIGRATION BOOT $mode waiting ${i}s"
   tail -5 "$log" || true
  fi
  sleep 1
 done
 echo stop >&5
 local rc=0
 wait "$pid" || rc=$?
 exec 5>&-
 if (( rc != 0 )) || ! grep -Fq "LEGACY033 $mode FLOOR 1075 LEVEL 85 PASS" "$log"; then
  echo "LEGACY MIGRATION BOOT $mode failed exit=$rc"
  tail -200 "$log"
  return 1
 fi
 grep -F "LEGACY033 $mode FLOOR 1075 LEVEL 85 PASS" "$log"
 grep -F "LEGACY033 GEAR $mode 5 ITEMS PASS" "$log"
 grep -F "LEGACY033 DURABILITY G $mode PASS" "$log"
 grep -F "LEGACY033 UNASSESSED RELIC $mode PASS" "$log"
 grep -F "LEGACY033 NAMED GEAR $mode PASS" "$log"
 grep -F "LEGACY0316 TRANSFORMED GEAR AND QUESTS $mode PASS" "$log"
 grep -F "LEGACY0316 RECEIPT $mode PASS" "$log"
}
inject
boot seed
mv "$s/qa-341-only" "$dir/original"
cp -r "$dir/original" "$s/qa-341-only"
mv "$jar" "$dir/seed.jar"
jar=$s/mods/Isekai-0.3.19.jar
cp "$new" "$jar"
cp "$base"/mods/*champions*.jar "$s/mods/"

inject
boot upgrade
boot restart
