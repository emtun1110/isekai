set -eu
python3 v2/build5.py
(cd out && sha256sum -c SHA256.txt)
python3 - <<'PY'
from pathlib import Path
import hashlib,base64,zipfile,io
for side in ('client','server','both'):
 bat=Path('out/CAP-NHAT-'+side.upper()+'.bat').read_bytes()
 assert bat.splitlines()[1]==f'::ISEKAI {side} 8.1'.encode()
 raw=base64.b64decode(b''.join(l[7:] for l in bat.splitlines() if l.startswith(b'::DATA ')),validate=True)
 assert bat.count(hashlib.sha256(raw).hexdigest().upper().encode())==2
 with zipfile.ZipFile(io.BytesIO(raw)) as z:
  assert z.testzip() is None
  data=bat.split(b'::DATA ')[0]+raw+b''.join(z.read(f) for f in z.namelist() if not f.endswith('.jpg'))
  for token in ('PrivateAssetSync','privateAccess','OfflineAccess','PrivateTunnel','PrivateAccessConfig','OfflineSetup','private-model','private037','clientInvite','manageHost','Ngoại trang riêng','mã mời','Model riêng','syncPrivateAssets'):
   assert token.lower().encode() not in data.lower(),(side,token)
  print(side,'private features absent')
 if side=='client':Path('app.zip').write_bytes(raw)
 assert Path('app.zip').read_bytes()==raw
PY
java -jar work/ecj.jar -17 -encoding UTF-8 -warn:none -proc:none -cp app.zip -d tests qa8/*.java qa6/{PlannerTest,RestartHandoffCheck,Preview}.java qa7/ManualStartupTest.java v2/UpdaterUi42Check.java
for t in HubTest Check ManualStartupTest RestartHandoffCheck PlannerTest UpdaterUi42Check Preview; do
 java -Djava.awt.headless=true -cp app.zip:tests "$t" photos
done
