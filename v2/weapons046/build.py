"""Compile narrowly scoped tested overlay on hash-verified 0.3.45, preserving all other bytes."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib, os, subprocess, sys
base,libs,ecj,external,out=map(lambda p:Path(p).resolve(),sys.argv[1:6])
root=Path(__file__).resolve().parents[2];v=root/'v2'
assert hashlib.sha256(ecj.read_bytes()).hexdigest()=='97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e'
assert hashlib.sha256(base.read_bytes()).hexdigest()=='47cc8b63ed86b5f46d3b18f58cfdf540ac4014cae60c2029f55942883432b8ea'
groups={v/'hud':"PactCharacterMana PactEnergyWire PactStatus PactWire Pact PactJobCombat PactAurora PactGearCatalog PactGearCombat PactGearGTargets PactGearFxPlan PactGearAffixes PactStaffSpell PactStaffMagic PactStaffClient PactCinematicGearFx PactNova PactIndex PactTreeBalance PactTreeScreen",
        v/'hud038/src':"Royal Profile34 Desk PactOverlay Strip33 Guide32 SkillGlyph SkillGlyphRaster SkillGlyphArt045"}
sources=[p/(n+'.java') for p,names in groups.items() for n in names.split()]
allowed=tuple(p.stem for p in sources)
assert len(allowed)==len(set(allowed)) and all(p.is_file() for p in sources)
out.mkdir(parents=True,exist_ok=False)
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file()
jars=[p for p in sorted(libs.rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools','server-'))]
jars.extend(p for p in sorted(external.rglob('*.jar')) if not p.name.lower().startswith('isekai-'))
cp=os.pathsep.join(map(str,[base,forge,*jars]))
def compile(dest,rows,classpath):
 dest.mkdir()
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',classpath,'-d',str(dest),*map(str,rows)],check=True)
classes=out/'classes';compile(classes,sources,cp)
def permitted(n):return n.startswith('vn/isekai/') and n.endswith('.class') and n.split('/')[-1].split('$')[0].removesuffix('.class') in allowed
overlay={p.relative_to(classes).as_posix():p.read_bytes() for p in classes.rglob('*.class')}
assert all(permitted(n) for n in overlay) and all('vn/isekai/'+n+'.class' in overlay for n in allowed)
candidate=out/'candidate.jar'
with ZipFile(base) as a,ZipFile(candidate,'w',ZIP_DEFLATED,compresslevel=3) as b:
 for i in a.infolist():b.writestr(i,overlay.pop(i.filename) if i.filename in overlay else a.read(i.filename))
 for n,d in overlay.items():b.writestr(n,d)
with ZipFile(base) as a,ZipFile(candidate) as b:
 assert b.testzip() is None and set(a.namelist())<=set(b.namelist()) and len(b.namelist())==len(set(b.namelist()))
 changed=[n for n in a.namelist() if a.read(n)!=b.read(n)]+list(set(b.namelist())-set(a.namelist()))
 assert changed and all(permitted(n) for n in changed) and not any('NativeQA' in n or 'ForgeCheck' in n for n in set(b.namelist())-set(a.namelist()))
 print('WEAPONS046 OVERLAY PASS',len(changed),'unchanged non-target bytes',flush=True)
testcp=os.pathsep.join([str(candidate),cp]);test=out/'test'
pure="WeaponIdentity045Check StaffIdentity045Check StaffSpellCheck GearCatalogCheck GearSkill0328Check GearBalance0331Check CinematicIdentity0331Check CinematicGear0329Check GearIdentity0331Check GearOrdinaryFxCheck PactEnergyWireCheck PactMobXpCheck PactTowerXpCheck PactBossPartyHpCheck PactWildBalanceCheck".split()
native="PactEnergyForgeCheck PactMobXpForgeCheck PactTowerXpForgeCheck PactBossPartyHpForgeCheck".split()
compile(test,[v/'tests'/(n+'.java') for n in pure+native]+[v/'hudnext'/'SkillGlyphCheck.java'],testcp)
for n in pure+['SkillGlyphCheck']:
 subprocess.run(['java','-Xmx512m','-ea','-cp',os.pathsep.join([str(test),testcp]),'vn.isekai.'+n],check=True)
for name,tests in [('energy',native[:1]),('xp',native[1:])]:
 with ZipFile(candidate) as a,ZipFile(out/(name+'-qa.jar'),'w',ZIP_DEFLATED,compresslevel=3) as b:
  for n in a.infolist():b.writestr(n,a.read(n.filename))
  for prefix in tests:
   for n in test.rglob(prefix+'*.class'):b.write(n,n.relative_to(test).as_posix())
