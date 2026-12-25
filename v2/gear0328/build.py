"""Build only the reviewed overlay against exact official .27, preserve all other classes."""
import sys,subprocess,os,zipfile,hashlib
from pathlib import Path
root=Path(__file__).resolve().parents[2]
base,server,client,ecj,out=map(lambda p:Path(p).resolve(),sys.argv[1:6])
assert hashlib.sha256(base.read_bytes()).hexdigest()=='051ae98c99b56b7aa802dcfef56e0b0860a4b0309e492dc380d50dcd10447b2e'
forge=client/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file(),forge
libs=[base,forge]+[f for d in (client/'libraries',server/'libraries',server/'mods',client/'overrides/mods',client/'mods') for f in sorted(d.rglob('*.jar')) if 'isekai-' not in f.name.lower() and not any(s in f.name for s in ('-slim','-extra','server-','installertools'))]
cp=os.pathsep.join(str(f.resolve()) for f in dict.fromkeys(libs))
out.mkdir(parents=True,exist_ok=False)
classes=out/'classes';classes.mkdir()
names=(root/'v2/gear0328/sources.txt').read_text().split()
assert len(names)==len(set(names))
files=[root/'v2/hud'/(n+'.java') for n in names]
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*map(str,files)],check=True)
overlays={f.relative_to(classes).as_posix():f.read_bytes() for f in classes.rglob('*.class')}
assert overlays and all(n.startswith('vn/isekai/') for n in overlays)
def replaced(name):return name.startswith('vn/isekai/') and name.endswith('.class') and name.split('/')[-1].split('$')[0].removesuffix('.class') in names
resources=root/'v2/gear0328/resources'
for f in resources.rglob('*'):
 if f.is_file():overlays[f.relative_to(resources).as_posix()]=f.read_bytes()
temp=out/'logic.jar'
with zipfile.ZipFile(base) as src:
 toml=src.read('META-INF/mods.toml');assert toml.count(b'version="0.3.27"')==2
 overlays['META-INF/mods.toml']=toml.replace(b'version="0.3.27"',b'version="0.3.28"')
 with zipfile.ZipFile(temp,'w',zipfile.ZIP_DEFLATED,compresslevel=3) as dst:
  for info in src.infolist():
   if info.filename not in overlays and not replaced(info.filename):dst.writestr(info,src.read(info.filename))
  for n,b in sorted(overlays.items()):dst.writestr(n,b)
target=out/'Isekai-0.3.28-preview.jar'
# pose script checks exact geometry/model structure and only rewrites hand transformations
subprocess.run([sys.executable,str(root/'v2/pose/pose0328.py'),str(temp),str(target)],check=True)
with zipfile.ZipFile(target) as z:
 assert z.testzip() is None and len(z.namelist())==len(set(z.namelist()))
 assert not any(n.startswith('vn/isekai/') and ('0328Check' in n or 'ForgeCheck' in n or 'ClientQA' in n) for n in z.namelist())
print('ISEKAI0328 BUILD PASS',hashlib.sha256(target.read_bytes()).hexdigest(),len(overlays),'overlaid class/resources',flush=True)
