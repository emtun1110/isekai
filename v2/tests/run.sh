set -eu
cd "$(dirname "$0")/../.."
lib=work/run/Server/libraries
jar=output/V2/Isekai-3.3.0.jar
cp="$jar:output/V2/classes330:$(echo "$lib"/net/minecraftforge/forge/*/*-server.jar):$(find -L "$lib" -name '*.jar'|paste -sd:)"
mkdir -p output/check222
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -cp "$cp" -d output/check222 v2/tests/*.java
python3 - <<'PY'
import pathlib,shutil,zipfile
f='output/probe.jar'
shutil.copy('output/V2/Isekai-3.3.0.jar',f)
with zipfile.ZipFile(f,'a') as z:
 for c in pathlib.Path('output/check222/vn/isekai').glob('Upgrade222*.class'):z.write(c,'vn/isekai/'+c.name)
PY
java -Djava.awt.headless=true -cp "output/check222:$cp" vn.isekai.HudCheck output/check222/layout
