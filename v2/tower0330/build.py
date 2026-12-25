"""Overlay reviewed Tower 3.0 classes on the exact official 0.3.29 JAR."""
import sys,subprocess,os,zipfile,hashlib,json
from pathlib import Path
root=Path(__file__).resolve().parents[2]
base,server,client,ecj,out,deps=map(lambda p:Path(p).resolve(),sys.argv[1:7])
assert hashlib.sha256(base.read_bytes()).hexdigest()=='70002065b58b5b226567690d30958bab67ce5e30797aa8a4701cc8b200ac42d2'
forge=client/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file()
libs=[base,forge]+[deps/d['name'] for d in json.loads((root/'v2/gear0328/dependencies.json').read_text())]+[f for d in (client/'libraries',server/'libraries',server/'mods',client/'overrides/mods',client/'mods') for f in sorted(d.rglob('*.jar')) if 'isekai-' not in f.name.lower() and not any(s in f.name for s in ('-slim','-extra','server-','installertools'))]
cp=os.pathsep.join(str(f.resolve()) for f in dict.fromkeys(libs))
out.mkdir(parents=True,exist_ok=False);classes=out/'classes';classes.mkdir()
names=(root/'v2/tower0330/sources.txt').read_text().split();assert len(names)==len(set(names))
files=[root/'v2/hud'/(n+'.java') for n in names]
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*map(str,files)],check=True)
# Apply exactly one reviewed eligibility hook to the official baseline class.
# All other core methods and classes must remain as before.
asms=sorted((client/'libraries/org/ow2/asm/asm').glob('*/asm-*.jar'))
assert asms,'Forge ASM library missing'
asm=asms[-1];tool=out/'admission-tool';tool.mkdir()
subprocess.run(['javac','-encoding','UTF-8','-cp',str(asm),'-d',str(tool),str(root/'v2/tower0330/PatchTowerAdmission.java')],check=True)
klass=classes/'vn/isekai/Isekai.class'
assert not klass.exists()
with zipfile.ZipFile(base) as b:klass.write_bytes(b.read('vn/isekai/Isekai.class'))
subprocess.run(['java','-cp',os.pathsep.join(map(str,[tool,asm])),'PatchTowerAdmission',str(klass)],check=True)
overlay={f.relative_to(classes).as_posix():f.read_bytes() for f in classes.rglob('*.class')}
assert overlay and all(n.startswith('vn/isekai/') for n in overlay)
def replaced(name):return name.startswith('vn/isekai/') and name.endswith('.class') and name.split('/')[-1].split('$')[0].removesuffix('.class') in names
with zipfile.ZipFile(base) as src:
 toml=src.read('META-INF/mods.toml');assert toml.count(b'version="0.3.29"')==2
 overlay['META-INF/mods.toml']=toml.replace(b'version="0.3.29"',b'version="0.3.30"')
 # Optional merged mixin config; only explicit reviewed entries, never change other resource schemas.
 cfg=root/'v2/tower0330/mixin-additions.json'
 if cfg.exists():
  meta=json.loads(src.read('isekai.structures.mixins.json'))
  for key,values in json.loads(cfg.read_text()).items():
   assert key in ('mixins','client')
   for name in values:
    assert ('vn/isekai/mixin/'+name+'.class') in overlay and name not in meta[key]
    meta[key].append(name)
  overlay['isekai.structures.mixins.json']=json.dumps(meta,separators=(',',':')).encode()
 resources=root/'v2/tower0330/resources'
 for f in resources.rglob('*'):
  if f.is_file():overlay[f.relative_to(resources).as_posix()]=f.read_bytes()
 target=out/'logic.jar'
 with zipfile.ZipFile(target,'w',zipfile.ZIP_DEFLATED,compresslevel=3) as dst:
  for info in src.infolist():
   if info.filename not in overlay and not replaced(info.filename):dst.writestr(info,src.read(info.filename))
  for n,b in sorted(overlay.items()):dst.writestr(n,b)
logic=target;target=out/'Isekai-0.3.30-preview.jar'
# Optional bytecode patch implementation explicitly listed by reviewed owner.
patch=root/'v2/tower0330/patch_core.py'
if patch.exists():
 subprocess.run([sys.executable,str(patch),str(logic),str(target)],check=True)
else:
 logic.replace(target)
with zipfile.ZipFile(target) as z:
 assert z.testzip() is None and len(z.namelist())==len(set(z.namelist()))
 assert not any(n.startswith('vn/isekai/') and ('0329Check' in n or 'ForgeCheck' in n or 'ClientQA' in n) for n in z.namelist())
print('TOWER0330 BUILD PASS',hashlib.sha256(target.read_bytes()).hexdigest(),len(overlay),flush=True)
