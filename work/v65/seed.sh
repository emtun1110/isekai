set -e
cp=$(echo ../run/Server/libraries/net/minecraftforge/forge/*/*-server.jar):$(find ../run/Server/libraries -name '*.jar'|paste -sd:)
../j17/bin/java -jar ../ecj.jar -17 -proc:none -warn:none -cp "../run/b64.jar:$cp" -d seed tests/seed/Upgrade.java
python3 - <<'PY'
import shutil,zipfile,pathlib
shutil.copy('../run/b64.jar','../run/seed64.jar')
with zipfile.ZipFile('../run/seed64.jar','a') as z:
 for f in pathlib.Path("seed").rglob('*.class'):z.write(f,f.relative_to('seed'))
PY
