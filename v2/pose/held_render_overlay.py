"""Compile only the item renderer correction into an exact held resource candidate."""
from pathlib import Path
import hashlib,os,subprocess,sys,tempfile,zipfile
ROOT=Path(__file__).resolve().parents[2]
CLASSES={'vn/isekai/mixin/PactGearItemModelMixin.class','vn/isekai/PactGearModelClient.class'}
old,server,client,ecj,new=map(lambda p:Path(p).resolve(),sys.argv[1:6])
forge=client/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file() and not new.exists()
libs=[old,forge]+[p for d in (server/'libraries',client/'libraries',client/'overrides/mods',server/'mods') for p in sorted(d.rglob('*.jar')) if 'isekai-' not in p.name.lower() and not any(s in p.name for s in ('-slim','-extra','server-','installertools'))]
with tempfile.TemporaryDirectory() as td:
 p=Path(td)
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,dict.fromkeys(libs))),'-d',str(p),str(ROOT/'v2/hud/PactGearItemModelMixin.java'),str(ROOT/'v2/hud/PactGearModelClient.java')],check=True)
 assert {x.relative_to(p).as_posix() for x in p.rglob('*.class')}==CLASSES
 new.parent.mkdir(parents=True,exist_ok=True)
 with zipfile.ZipFile(old) as src,zipfile.ZipFile(new,'x',zipfile.ZIP_DEFLATED,compresslevel=4) as dst:
  assert CLASSES<=set(src.namelist())
  for info in src.infolist():dst.writestr(info,(p/info.filename).read_bytes() if info.filename in CLASSES else src.read(info.filename))
with zipfile.ZipFile(old) as a,zipfile.ZipFile(new) as b:
 assert set(a.namelist())==set(b.namelist()) and b.testzip() is None
 assert {n for n in a.namelist() if a.read(n)!=b.read(n)}==CLASSES
print('HELD RENDER ONLY PASS: trident mixin and client model selector only; all other entries identical',hashlib.sha256(new.read_bytes()).hexdigest())
