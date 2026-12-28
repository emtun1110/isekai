"""Code-only overlay on checked official 0.3.37. No resource or secret bundles."""
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
import hashlib,sys,os,subprocess
base,libs,ecj,out=map(lambda x:Path(x).resolve(),sys.argv[1:5])
root=Path(__file__).resolve().parents[1];here=Path(__file__).resolve().parent
assert hashlib.sha256(base.read_bytes()).hexdigest()=="e1bc49fe72ba8eb7ca1b612d1bd60829992f7234b75832dfb2a646a7056d91bf"
assert hashlib.sha256(ecj.read_bytes()).hexdigest()=="97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e"
out.mkdir(parents=True,exist_ok=False);classes=out/'classes';classes.mkdir()
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
jars=[p for p in sorted(libs.rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools'))]
cp=os.pathsep.join(map(str,[base,forge,*jars]))
src=[root/'hud'/n for n in ['PactCosmeticScreen.java','PactCosmeticGallery.java']]
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*map(str,src)],check=True)
overlay={p.relative_to(classes).as_posix():p.read_bytes() for p in classes.rglob('*.class')}
dest=out/'Isekai-Public038.jar'
with ZipFile(base) as a,ZipFile(dest,'w',ZIP_DEFLATED,compresslevel=3) as b:
 for k in a.infolist():
  if k.filename not in overlay:b.writestr(k,a.read(k.filename))
 for k,v in sorted(overlay.items()):b.writestr(k,v)
with ZipFile(base) as a,ZipFile(dest) as b:
 assert b.testzip() is None and len(b.namelist())==len(set(b.namelist()))
 for n in a.namelist():
  if n not in overlay:assert a.getinfo(n).CRC==b.getinfo(n).CRC,n
 assert not any('/gui/cosmetics/' in n or n.endswith('.ysm') or 'PrivateTunnelCheck' in n or 'PrivateYsmForgeCheck' in n or n.endswith('.p12') for n in b.namelist())
 print('PUBLIC 038 CODE-ONLY OVERLAY PASS',hashlib.sha256(dest.read_bytes()).hexdigest(),flush=True)

