"""Compile the selected Tower upgrade sources on an exact verified official game JAR.
Usage: build.py base.jar client/libraries ecj.jar modsdir outputdir sha256
Never modifies the baseline or packages QA classes in production.
"""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib, json, os, subprocess, sys
base, libs, ecj, external, out = map(lambda p:Path(p).resolve(),sys.argv[1:6])
expected=sys.argv[6]
root=Path(__file__).resolve().parents[2]; v=root/'v2'
sha=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
assert sha(base)==expected and sha(ecj)=='97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e'
out.mkdir(parents=True,exist_ok=False)
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file()
jars=[p for p in sorted(libs.rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools','-server.jar','server-'))]
clientmods=libs.parent/'overrides/mods'
seen={p.name for p in jars}
for folder in (clientmods,external):
 for p in sorted(folder.rglob('*.jar')):
  if not p.name.lower().startswith('isekai-') and p.name not in seen:jars.append(p);seen.add(p.name)
cp=os.pathsep.join(map(str,[base,forge,*jars]))
def compile(dest,files,class_path):
 dest.mkdir()
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',class_path,'-d',str(dest),*map(str,files)],check=True)
# Explicit allowlist, never compile the whole old source tree over a newer binary.
sources=[root/s for s in (v/'boss051/sources.txt').read_text().splitlines() if s and not s.startswith('#')]
assert len(set(sources))==len(sources) and all(s.is_file() and s.suffix=='.java' for s in sources)
classes=out/'classes';compile(classes,sources,cp)
names={p.stem for p in sources}
def allowed(n):
 return n.endswith('.class') and n.startswith('vn/isekai/') and Path(n).stem.split('$')[0] in names
overlay={p.relative_to(classes).as_posix():p.read_bytes() for p in classes.rglob('*.class')}
assert overlay and all(allowed(n) for n in overlay)
# Boss model assets are original generated files plus one explicitly named mixin.
resources=v/'bossmodel051/assets'
if resources.exists():
 for p in resources.rglob('*'):
  if p.is_file():
   n=p.relative_to(resources.parent).as_posix()
   assert n.startswith('assets/isekai/') and n.endswith('.png'),n
   overlay[n]=p.read_bytes()
with ZipFile(base) as src:
 # Apply the exact call-site compatibility hooks to incoming official legacy
 # HUD bytecode after compiling modern client/server classes.
 legacy=v/'bosshud051/PatchLegacy.java'
 if legacy.exists():
  import tempfile
  with tempfile.TemporaryDirectory(dir=out) as tmp:
   tmp=Path(tmp);patchclasses=tmp/'patcher';inputs=tmp/'bytecode'
   asm=[p for p in jars if p.name.startswith(('asm-','asm-tree-')) and p.name.endswith('.jar')]
   core=[p for p in asm if p.name.startswith('asm-') and not p.name.startswith(('asm-tree-','asm-commons-','asm-analysis-','asm-util-'))]
   tree=[p for p in asm if p.name.startswith('asm-tree-')]
   assert core and tree
   asmcp=os.pathsep.join(map(str,[core[-1],tree[-1]]))
   compile(patchclasses,[legacy],asmcp)
   for n in ('vn/isekai/Overlay.class','vn/isekai/SmartPanel.class'):
    path=inputs/n;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(src.read(n))
   subprocess.run(['java','-cp',os.pathsep.join([str(patchclasses),asmcp]),'PatchLegacy',str(inputs)],check=True)
   for n in ('vn/isekai/Overlay.class','vn/isekai/SmartPanel.class'):overlay[n]=(inputs/n).read_bytes()
 if 'PactBossSkinCueMixin' in names:
  name='isekai.structures.mixins.json';conf=json.loads(src.read(name))
  assert conf['package']=='vn.isekai.mixin'
  for mixin in ('PactBossSkinCueMixin','PactBossSkinRenderMixin'):
   if mixin in names and mixin not in conf['client']:conf['client'].append(mixin)
  overlay[name]=json.dumps(conf,separators=(',',':')).encode()
 approved=set(overlay)
 candidate=out/'candidate.jar'
 with ZipFile(candidate,'w',ZIP_DEFLATED,compresslevel=3) as dest:
  for e in src.infolist():dest.writestr(e,overlay.pop(e.filename) if e.filename in overlay else src.read(e.filename))
  for n,b in overlay.items():dest.writestr(n,b)
with ZipFile(base) as src,ZipFile(candidate) as dest:
 assert dest.testzip() is None and len(dest.namelist())==len(set(dest.namelist()))
 assert set(src.namelist())<=set(dest.namelist())
 changed={n for n in src.namelist() if src.read(n)!=dest.read(n)}|(set(dest.namelist())-set(src.namelist()))
 assert changed<=approved
 assert not any('ForgeCheck' in n or 'NativeQA' in n or n.endswith('SkinPlanCheck.class') for n in changed)
 print('INTEGRATED TOWER OVERLAY PASS',len(changed),'entries; all other bytes preserved',flush=True)
# Test source list explicitly covers changes + regressions; test classes only in test/QA JAR.
rows=[]
for line in (v/'boss051/tests.txt').read_text().splitlines():
 if line and not line.startswith('#'):
  kind,path,classname=line.split()
  rows.append((kind,root/path,classname))
testcp=os.pathsep.join([str(candidate),cp]);test=out/'test'
compile(test,[r[1] for r in rows],testcp)
for kind,path,classname in rows:
 if kind=='pure':subprocess.run(['java','-ea','-Xmx512m','-cp',os.pathsep.join([str(test),testcp]),classname],check=True)
with ZipFile(candidate) as src,ZipFile(out/'qa.jar','w',ZIP_DEFLATED,compresslevel=3) as dest:
 for e in src.infolist():dest.writestr(e,src.read(e.filename))
 for kind,path,classname in rows:
  if kind=='native':
   prefix=classname.replace('.','/')
   for p in test.rglob(classname.rsplit('.',1)[1]+'*.class'):
    n=p.relative_to(test).as_posix()
    if n.startswith(prefix):dest.write(p,n)
print('INTEGRATED TOWER QA BUILD PASS',sha(candidate),flush=True)
