"""Build the isolated UI correction on the hash-verified 0.3.50 binary."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib, os, subprocess, sys
base, libs, ecj, external, out = map(lambda p: Path(p).resolve(), sys.argv[1:6])
assert hashlib.sha256(ecj.read_bytes()).hexdigest() == '97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e'
root=Path(__file__).resolve().parents[2]; v=root/'v2'
groups={v/'hud':'PactWire PactBossHudData PactBossHudServer PactBossHudClient PactBossHudLegacy PactBossHudJade PactLayout',v/'hud038/src':'Royal PactOverlay'}
sources=[p/(n+'.java') for p, names in groups.items() for n in names.split()]
allowed=tuple(p.stem for p in sources)+('Overlay','SmartPanel')
assert len(allowed)==len(set(allowed)) and all(p.is_file() for p in sources)
out.mkdir(parents=True,exist_ok=False); classes=out/'classes'; classes.mkdir()
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file(),forge
jars=[p for p in sorted(libs.rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools','-server.jar','server-'))]
jars.extend(p for p in sorted(external.rglob('*.jar')) if not p.name.lower().startswith('isekai-'))
cp=os.pathsep.join(map(str,[base,forge,*jars])); tests=[v/'bosshud051'/'PactBossHudCheck.java']
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*map(str,[*sources,*tests])],check=True)
for test in tests:
 subprocess.run(['java','-ea','-cp',os.pathsep.join([str(classes),cp]),'vn.isekai.'+test.stem],check=True)
# Patch only the exact legacy display call sites, retaining all other bytecode.
with ZipFile(base) as z:
 for name in ('Overlay','SmartPanel'):
  n='vn/isekai/'+name+'.class';(classes/n).write_bytes(z.read(n))
patchclasses=out/'patch-classes';patchclasses.mkdir()
asm=[p for p in jars if p.name.startswith(('asm-9','asm-tree-9'))]
assert any(p.name.startswith('asm-9') for p in asm) and any(p.name.startswith('asm-tree-9') for p in asm)
asmcp=os.pathsep.join(map(str,asm))
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',asmcp,'-d',str(patchclasses),str(v/'bosshud051'/'PatchLegacy.java')],check=True)
subprocess.run(['java','-cp',os.pathsep.join([str(patchclasses),asmcp]),'PatchLegacy',str(classes)],check=True)
def permitted(n):
 return n.startswith('vn/isekai/') and n.endswith('.class') and n.split('/')[-1].split('$')[0].removesuffix('.class') in allowed
overlay={p.relative_to(classes).as_posix():p.read_bytes() for p in classes.rglob('*.class') if permitted(p.relative_to(classes).as_posix())}
assert all('vn/isekai/'+n+'.class' in overlay for n in allowed)
code=out/'code.jar'; candidate=out/'candidate.jar'
with ZipFile(base) as a, ZipFile(code,'w',ZIP_DEFLATED,compresslevel=3) as b:
 for n in a.infolist():b.writestr(n,overlay.pop(n.filename) if n.filename in overlay else a.read(n.filename))
 for n,data in overlay.items():b.writestr(n,data)
with ZipFile(base) as a, ZipFile(code) as b:
 assert b.testzip() is None and len(b.namelist())==len(set(b.namelist()))
 changed=[n for n in a.namelist() if a.getinfo(n).CRC!=b.getinfo(n).CRC]+list(set(b.namelist())-set(a.namelist()))
 assert changed and all(permitted(n) for n in changed)
 assert not any('/gui/cosmetics/' in n or n.endswith('.ysm') or 'NativeQA' in n for n in changed)
 print('CODE OVERLAY PASS',len(changed),flush=True)
code.replace(candidate)
