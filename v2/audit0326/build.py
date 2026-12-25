"""Build 0.3.26 from precisely the previously published JAR; overlay only reviewed source classes."""
from pathlib import Path
import hashlib,os,sys,subprocess,zipfile
root=Path(__file__).resolve().parents[2]
base,server,client,ecj,out=map(lambda p:Path(p).resolve(),sys.argv[1:6])
EXPECTED='bbd123089da038e20f3e9e43fd9b734a86801a3cd29be07d63c759185feafc4d'
assert hashlib.sha256(base.read_bytes()).hexdigest()==EXPECTED
assert hashlib.sha256((server/'mods/Isekai-0.3.25.jar').read_bytes()).hexdigest()==EXPECTED
forge=client/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file()
libs=[base,forge]+[f for d in (client/'libraries',server/'libraries',server/'mods',client/'overrides/mods',client/'mods') for f in sorted(d.rglob('*.jar')) if 'isekai-' not in f.name.lower() and not any(s in f.name for s in ('-slim','-extra','server-','installertools'))]
cp=os.pathsep.join(str(f.resolve()) for f in dict.fromkeys(libs))
out.mkdir(parents=True,exist_ok=False)
classes=out/'classes';classes.mkdir()
names=[s.strip() for s in (root/'v2/audit0326/sources.txt').read_text().splitlines() if s.strip()]
assert len(names)==len(set(names)) and names
source=[root/'v2/hud'/(n+'.java') for n in names]
assert all(p.is_file() for p in source)
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*map(str,source)],check=True)
files={f.relative_to(classes).as_posix():f.read_bytes() for f in classes.rglob('*.class')}
assert files and all(n.startswith('vn/isekai/') for n in files)
target=out/'Isekai-0.3.26-preview.jar'
changed=set(names)
def replaced(name):
 return name.startswith('vn/isekai/') and name.endswith('.class') and name.split('/')[-1].split('$')[0].removesuffix('.class') in changed
with zipfile.ZipFile(base) as src:
 # One pinned legacy Guild.kill call is redirected to the reviewed allocation logic.
 # This binary-only class has no current source. Require exactly one patch target.
 asm=[f for f in libs if f.name.startswith(('asm-','asm-tree-')) and f.name.endswith('.jar')]
 assert asm
 asmcp=os.pathsep.join(map(str,asm))
 patchdir=out/'patch';patchdir.mkdir()
 guild=patchdir/'Guild.class';guild.write_bytes(src.read('vn/isekai/Guild.class'))
 subprocess.run(['javac','-cp',asmcp,'-d',str(patchdir),str(root/'v2/PatchWildAscension0326.java')],check=True)
 subprocess.run(['java','-cp',os.pathsep.join([str(patchdir),asmcp]),'PatchWildAscension0326',str(guild)],check=True)
 files['vn/isekai/Guild.class']=guild.read_bytes()
 toml=src.read('META-INF/mods.toml');assert toml.count(b'version="0.3.25"')==2
 files['META-INF/mods.toml']=toml.replace(b'version="0.3.25"',b'version="0.3.26"')
 with zipfile.ZipFile(target,'w',zipfile.ZIP_DEFLATED,compresslevel=3) as dst:
  for info in src.infolist():
   if info.filename not in files and not replaced(info.filename):dst.writestr(info,src.read(info.filename))
  for n,data in sorted(files.items()):dst.writestr(n,data)
with zipfile.ZipFile(target) as z:
 assert z.testzip() is None
 assert len(z.namelist())==len(set(z.namelist()))
 assert not any(n.startswith('vn/isekai/') and ('Audit0326' in n or '0326Check' in n or 'ForgeCheck' in n) for n in z.namelist())
print('AUDIT0326 BUILD PASS',hashlib.sha256(target.read_bytes()).hexdigest(),len(files),'overlaid classes/resources',flush=True)
