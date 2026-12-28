"""Private-mode code overlay only, never model payload, on exact official .34."""
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
import hashlib,sys,os,subprocess
base,libs,ecj,out=map(lambda x:Path(x).resolve(),sys.argv[1:5])
root=Path(__file__).resolve().parents[1];here=Path(__file__).resolve().parent
assert hashlib.sha256(base.read_bytes()).hexdigest()=="453da10c91486d691b7e37d3601478b479505682d604b921a7c22aed04f57482"
assert hashlib.sha256(ecj.read_bytes()).hexdigest()=="97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e"
out.mkdir(parents=True,exist_ok=False);classes=out/'classes';classes.mkdir()
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
jars=[p for p in sorted(libs.rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools'))]
if len(sys.argv)>5:jars.extend(Path(sys.argv[5]).resolve().glob('*.jar'))
cp=os.pathsep.join(map(str,[base,forge,*jars]))
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),str(root/'hud/PactCosmeticServer.java'),str(root/'hud/PactCosmeticPrivateProfile.java')],check=True)
overlay={p.relative_to(classes).as_posix():p.read_bytes() for p in classes.rglob('*.class')}
overlay['META-INF/isekai-private-model-catalog.tsv']=(here/'catalog.tsv').read_bytes()
dest=out/'Isekai-Private035-QA.jar'
with ZipFile(base) as a,ZipFile(dest,'w',ZIP_DEFLATED,compresslevel=3) as b:
 for k in a.infolist():
  if k.filename not in overlay:b.writestr(k,a.read(k.filename))
 for k,v in sorted(overlay.items()):b.writestr(k,v)
with ZipFile(base) as a,ZipFile(dest) as b:
 assert b.testzip() is None and len(b.namelist())==len(set(b.namelist()))
 for n in a.namelist():
  if n not in overlay:assert a.getinfo(n).CRC==b.getinfo(n).CRC,n
 assert not any('/gui/cosmetics/' in n or n.endswith('.ysm') or 'PrivateYsmForgeCheck' in n for n in b.namelist())
 print('PRIVATE 035 CODE-ONLY OVERLAY PASS',hashlib.sha256(dest.read_bytes()).hexdigest())
