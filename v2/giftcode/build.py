"""Build Giftcode 3.0 classes on exact official 0.3.21; package.py versions the output."""
from pathlib import Path
import sys,zipfile,hashlib,os,tempfile,subprocess
root=Path(__file__).resolve().parents[2]
base,server,client,ecj,out=map(lambda s:Path(s).resolve(),sys.argv[1:6])
assert hashlib.sha256(base.read_bytes()).hexdigest()=="2c3e8ddf857bdd4098d3b3af5804d4c4d67e0f0ed5ad50f513261761ea13d868"
mods=client/'overrides/mods';libs=client/'libraries'
forge=list(libs.rglob('forge-1.20.1-47.4.28-client.jar'));assert len(forge)==1
jars=[base,*forge]+[f for d in (libs,server/'libraries') for f in sorted(d.rglob('*.jar')) if f not in forge and not any(t in f.name for t in ('-slim','-extra','server-','installertools'))]+[f for f in mods.glob('*.jar') if not f.name.lower().startswith('isekai-')]
names='PactGiftConfig PactGiftJournal PactGift PactGiftItems PactGift3 PactGiftUi PactGiftScreen PactWire PactIndex PactAtlas'.split()
with tempfile.TemporaryDirectory() as tmp:
 d=Path(tmp)
 src=[root/'v2/hud'/(n+'.java') for n in names]
 tests=[root/'v2/tests'/(n+'.java') for n in ('Gift3ConfigCheck','Gift3JournalCheck','Gift3UiCheck')]
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,jars)),'-d',tmp,*map(str,src+tests)],check=True)
 for name in ('Gift3ConfigCheck','Gift3JournalCheck','Gift3UiCheck'):
  subprocess.run(['java','-cp',tmp,'vn.isekai.'+name],check=True)
 files={str(p.relative_to(d)).replace(os.sep,'/'):p for p in d.rglob('*.class') if not p.name.startswith('Gift3')}
 out.parent.mkdir(parents=True,exist_ok=True)
 with zipfile.ZipFile(base) as z,zipfile.ZipFile(out,'x',zipfile.ZIP_DEFLATED,compresslevel=2) as new:
  for info in z.infolist():
   if info.filename not in files:new.writestr(info,z.read(info.filename))
  for name,p in files.items():new.write(p,name)
 with zipfile.ZipFile(out) as z:
  assert not any('/Gift3' in n for n in z.namelist()) and z.testzip() is None
 print('GIFT3 SOURCE BUILD PASS',len(files),'classes',hashlib.sha256(out.read_bytes()).hexdigest())
