"""Compile the approved QA overlay using the exact official 0.3.39 binary."""
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
import hashlib,os,subprocess,sys
base,libs,ecj,out=map(lambda p:Path(p).resolve(),sys.argv[1:5])
assert hashlib.sha256(ecj.read_bytes()).hexdigest()=="97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e"
here=Path(__file__).resolve().parent;src=here.parent/'hud038'
out.mkdir(parents=True,exist_ok=False);classes=out/'classes';classes.mkdir()
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
jars=[p for p in sorted(libs.rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools','-server.jar','server-'))]
jars.extend(p for p in Path("work/rpg").rglob("*.jar") if not p.name.lower().startswith("isekai-"))
cp=os.pathsep.join(map(str,[base,forge,*jars]))
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*[str(src/'src'/n) for n in ('PactAtlas.java','Royal.java','Desk.java','Studio32.java')],*[str(here.parent/'hud'/n) for n in ('PactKeys.java','PactWire.java')],str(src/'src/SkillUpgradeView.java'),str(src/'SkillUpgradeViewCheck.java'),str(here.parent/'tests/JobSkillsAtlasCheck.java')],check=True)
for test in ['SkillUpgradeViewCheck','JobSkillsAtlasCheck']:
 subprocess.run(['java','-cp',os.pathsep.join([str(classes),cp]),'vn.isekai.'+test],check=True)
overlay={p.relative_to(classes).as_posix():p.read_bytes() for p in (classes/'vn/isekai').glob('*.class') if p.name.startswith(('PactAtlas','SkillUpgradeView','Royal','Desk','Studio32','PactWire','PactKeys')) and not p.name.startswith('SkillUpgradeViewCheck')}
assert {'vn/isekai/PactAtlas.class','vn/isekai/SkillUpgradeView.class'}<=set(overlay)
with ZipFile(base) as a,ZipFile(out/'Isekai-SKILLS039.jar','w',ZIP_DEFLATED,compresslevel=3) as b:
 for n in a.infolist():
  b.writestr(n,overlay.pop(n.filename) if n.filename in overlay else a.read(n.filename))
 for n,v in overlay.items():b.writestr(n,v)
with ZipFile(base) as a,ZipFile(out/'Isekai-SKILLS039.jar') as b:
 assert b.testzip() is None and len(b.namelist())==len(set(b.namelist()))
 changed=[n for n in a.namelist() if a.getinfo(n).CRC!=b.getinfo(n).CRC]+list(set(b.namelist())-set(a.namelist()))
 assert changed and all(n.startswith(tuple('vn/isekai/'+n for n in ('PactAtlas','SkillUpgradeView','Royal','Desk','Studio32','PactWire','PactKeys'))) for n in changed)
 assert not any('/gui/cosmetics/' in n or n.endswith('.ysm') or n.endswith('SkillUpgradeViewCheck.class') for n in b.namelist())
 print('SKILLS039 STABILITY PASS',changed,flush=True)
