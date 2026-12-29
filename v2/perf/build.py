"""Build the approved performance patch on the hash-verified 0.3.41 binary."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib, os, subprocess, sys
base, libs, ecj, external, out = map(lambda p: Path(p).resolve(), sys.argv[1:6])
assert hashlib.sha256(ecj.read_bytes()).hexdigest() == '97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e'
root=Path(__file__).resolve().parents[2]; v=root/'v2'
# Each class is authorized either by the passed stability QA or by the four-part scope.
groups={v/'hud':'PactBossFocus PactBossFxPlan PactBossFxClient PactCareerVisualClient PactCareerMeshPlan PactCareerMeshRenderer',v/'hud036/src':'Wheel40'}
sources=[p/(n+'.java') for p, names in groups.items() for n in names.split()]
allowed=tuple(p.stem for p in sources)
assert len(allowed)==len(set(allowed)) and all(p.is_file() for p in sources)
out.mkdir(parents=True,exist_ok=False); classes=out/'classes'; classes.mkdir()
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file(),forge
jars=[p for p in sorted(libs.rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools','-server.jar','server-'))]
jars.extend(p for p in sorted(external.rglob('*.jar')) if not p.name.lower().startswith('isekai-'))
cp=os.pathsep.join(map(str,[base,forge,*jars])); tests=[v/'hud038/SkillUpgradeViewCheck.java',v/'tests/JobSkillsAtlasCheck.java',v/'hud038/MenuFrameCheck.java',v/'hudnext/SkillGlyphCheck.java',v/'tests/BossFxPlanCheck.java',v/'tests/BossMotionPlanCheck.java',v/'tests/StaffSpellCheck.java',v/'tests/Gift3UiCheck.java']
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*map(str,[*sources,*tests])],check=True)
for test in tests:
 subprocess.run(['java','-ea','-cp',os.pathsep.join([str(classes),cp]),'vn.isekai.'+test.stem],check=True)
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
 assert all(a.read(n)==b.read(n) for n in a.namelist() if not permitted(n))
 assert a.read('vn/isekai/PactCosmeticServer.class')==b.read('vn/isekai/PactCosmeticServer.class')
 assert changed and all(permitted(n) for n in changed)
 assert not any('/gui/cosmetics/' in n or n.endswith('.ysm') or 'NativeQA' in n for n in changed)
 print('CODE OVERLAY PASS',len(changed),flush=True)
code.replace(candidate)
print('CANDIDATE',hashlib.sha256(candidate.read_bytes()).hexdigest())
