"""Build tightly scoped energy/Mana overlay on exact release and native test-only copy."""
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
import hashlib,os,subprocess,sys
base,libs,ecj,external,out=map(lambda p:Path(p).resolve(),sys.argv[1:6])
root=Path(__file__).resolve().parents[2];v=root/'v2'
assert hashlib.sha256(ecj.read_bytes()).hexdigest()=="97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e"
groups={v/'hud':"PactCharacterMana PactEnergyWire PactStatus PactWire Pact PactJobCombat PactAurora PactNova PactIndex PactTreeBalance PactTreeScreen",
        v/'hud038/src':"Royal Profile34 Desk PactOverlay Strip33"}
sources=[p/(n+'.java') for p,names in groups.items() for n in names.split()]
allowed=tuple(p.stem for p in sources)
out.mkdir(parents=True,exist_ok=False);classes=out/'classes';classes.mkdir()
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file()
jars=[p for p in sorted(libs.rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools','server-'))]
jars.extend(p for p in sorted(external.rglob('*.jar')) if not p.name.lower().startswith('isekai-'))
cp=os.pathsep.join(map(str,[base,forge,*jars]))
def compile(dest,rows,classpath):
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',classpath,'-d',str(dest),*map(str,rows)],check=True)
compile(classes,sources,cp)
def permit(n):
 return n.startswith('vn/isekai/') and n.endswith('.class') and n.split('/')[-1].split('$')[0].removesuffix('.class') in allowed
overlay={p.relative_to(classes).as_posix():p.read_bytes() for p in classes.rglob('*.class')}
assert all(permit(n) for n in overlay) and all('vn/isekai/'+n+'.class' in overlay for n in allowed)
candidate=out/'candidate.jar'
with ZipFile(base) as src,ZipFile(candidate,'w',ZIP_DEFLATED,compresslevel=3) as dst:
 for n in src.infolist():dst.writestr(n,overlay.pop(n.filename) if n.filename in overlay else src.read(n.filename))
 for n,b in overlay.items():dst.writestr(n,b)
with ZipFile(base) as src,ZipFile(candidate) as dst:
 assert dst.testzip() is None and len(dst.namelist())==len(set(dst.namelist()))
 changed=[n for n in src.namelist() if src.getinfo(n).CRC!=dst.getinfo(n).CRC]+list(set(dst.namelist())-set(src.namelist()))
 assert changed and all(permit(n) for n in changed),changed
 print('ENERGY OVERLAY PASS',len(changed),flush=True)
test=out/'test';test.mkdir();testcp=os.pathsep.join([str(candidate),cp])
compile(test,[v/'tests'/'PactEnergyWireCheck.java',v/'tests'/'PactEnergyForgeCheck.java'],testcp)
subprocess.run(['java','-ea','-cp',os.pathsep.join([str(test),testcp]),'vn.isekai.PactEnergyWireCheck'],check=True)
qa=out/'qa.jar'
with ZipFile(candidate) as src,ZipFile(qa,'w',ZIP_DEFLATED,compresslevel=3) as dst:
 for n in src.infolist():dst.writestr(n,src.read(n.filename))
 for p in test.rglob('PactEnergyForgeCheck*.class'):dst.write(p,p.relative_to(test).as_posix())
