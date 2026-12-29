"""Compile narrow XP overlay on the hash-checked 0.3.42 release. No world changes."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib, os, subprocess, sys
base, libs, ecj, external, out = map(lambda p: Path(p).resolve(), sys.argv[1:6])
root=Path(__file__).resolve().parents[2]; v=root/'v2'
assert hashlib.sha256(ecj.read_bytes()).hexdigest()=='97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e'
out.mkdir(parents=True,exist_ok=False)
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file()
jars=[p for p in sorted(libs.rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools','-server.jar','server-'))]
jars.extend(p for p in sorted(external.rglob('*.jar')) if not p.name.lower().startswith('isekai-'))
cp=os.pathsep.join(map(str,[base,forge,*jars]))
def compile(dest,files,classpath):
 dest.mkdir()
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',classpath,'-d',str(dest),*map(str,files)],check=True)
classes=out/'classes'
names=('PactWild','PactMobXp','PactTowerXp','PactTowerXpModel','PactBossScale','PactWildBalance')
compile(classes,[v/'hud'/(n+'.java') for n in names],cp)
def is_allowed(n):
 return n=='vn/isekai/Titan.class' or (n.startswith('vn/isekai/') and n.endswith('.class') and n.split('/')[-1].split('$')[0].removesuffix('.class') in names)
files={p.relative_to(classes).as_posix():p.read_bytes() for p in classes.rglob('*.class')}
assert files and all(is_allowed(n) for n in files) and all('vn/isekai/'+n+'.class' in files for n in names)
# Use real 0.3.42 Titan bytecode. Patch only its pool method, not boss AI or Life.
asm=[p for p in jars if p.name.startswith(('asm-','asm-tree-'))]
assert asm
patch=out/'patch';compile(patch,[v/'PatchBossPartyHp043.java'],os.pathsep.join(map(str,asm)))
titan=patch/'Titan.class'
with ZipFile(base) as src:titan.write_bytes(src.read('vn/isekai/Titan.class'))
subprocess.run(['java','-cp',os.pathsep.join(map(str,[patch,*asm])),'PatchBossPartyHp043',str(titan)],check=True)
files['vn/isekai/Titan.class']=titan.read_bytes()

candidate=out/'candidate.jar'
with ZipFile(base) as src,ZipFile(candidate,'w',ZIP_DEFLATED,compresslevel=3) as dest:
 for n in src.infolist():dest.writestr(n,files.pop(n.filename) if n.filename in files else src.read(n.filename))
 for n,b in files.items():dest.writestr(n,b)
with ZipFile(base) as src,ZipFile(candidate) as dest:
 assert dest.testzip() is None and len(dest.namelist())==len(set(dest.namelist()))
 changed=[n for n in src.namelist() if src.getinfo(n).CRC!=dest.getinfo(n).CRC]+list(set(dest.namelist())-set(src.namelist()))
 assert changed and all(is_allowed(n) for n in changed),changed
 print('MOB XP OVERLAY PASS',len(changed),'only XP classes, spawn balance and boss HP scale/dispatch; existing progression unchanged',flush=True)
testcp=os.pathsep.join([str(candidate),cp])
test=out/'test';compile(test,[v/'tests'/n for n in ('PactMobXpCheck.java','PactMobXpForgeCheck.java','PactTowerXpCheck.java','PactTowerXpForgeCheck.java','PactBossPartyHpCheck.java','PactBossPartyHpForgeCheck.java','PactWildBalanceCheck.java')],testcp)
for n in ('PactMobXpCheck','PactTowerXpCheck','PactBossPartyHpCheck','PactWildBalanceCheck'):
 subprocess.run(['java','-ea','-cp',os.pathsep.join([str(test),testcp]),'vn.isekai.'+n],check=True)
# Native QA class in a disposable copy ONLY.
qa=out/'qa.jar'
with ZipFile(candidate) as src,ZipFile(qa,'w',ZIP_DEFLATED,compresslevel=3) as dest:
 for n in src.infolist():dest.writestr(n,src.read(n.filename))
 for prefix in ('PactMobXpForgeCheck','PactTowerXpForgeCheck','PactBossPartyHpForgeCheck'):
  for n in test.rglob(prefix+'*.class'):dest.write(n,n.relative_to(test).as_posix())
