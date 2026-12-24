"""Local exact-public-0.3.22 overlay. Test classes are excluded from candidate."""
from pathlib import Path
import sys,zipfile,hashlib,os,subprocess
root=Path(__file__).resolve().parents[2]
base,server,client,ecj,out=map(lambda s:Path(s).resolve(),sys.argv[1:6])
subprocess.run([sys.executable,str(root/'v2/treasure/check_chest_geometry.py')],check=True)
assert hashlib.sha256(base.read_bytes()).hexdigest()=="ccd93b3d45cc1414f878f0d545d3263a5312718314c903f7db65bd0d552c19ee"
out.mkdir(parents=True,exist_ok=True);classes=out/'classes';classes.mkdir(exist_ok=True)
forge=client/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file()
jars=[base,forge]+[f for d in (client/'libraries',server/'libraries',server/'mods',client/'overrides/mods',client/'mods') for f in sorted(d.rglob('*.jar')) if 'isekai-' not in f.name.lower() and not any(s in f.name for s in ('-slim','-extra','server-','installertools'))]
cp=os.pathsep.join(str(f.resolve()) for f in dict.fromkeys(jars))
(out/'cp').write_text(cp)
names='TreasureRules TreasureConfig TreasureLedger TreasureItems TreasureSourceRules TreasureToken PactTreasure TreasureGift TreasureNet TreasurePersistence TreasureLayout TreasureScreen TreasureDrops TreasureQuest PactGearIdentity PactAppraisal PactGiftConfig PactGiftItems PactGift3 PactWire PactFrontier PactWild PactSaga'.split()
tests='TreasureRulesCheck TreasureConfigCheck TreasureLedgerCheck TreasureSourceCheck TreasureGiftCheck TreasureLayoutCheck TreasureNativeForgeCheck TreasureServerForgeCheck TreasureTowerForgeCheck TreasureQuestForgeCheck TreasureDropsForgeCheck TreasureRestartForgeCheck TreasureUpgradeForgeCheck'.split()
src=[root/'v2/hud'/(n+'.java') for n in names]+[root/'v2/tests'/(n+'.java') for n in tests]
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*map(str,src)],check=True)
for name in tests[:6]:subprocess.run(['java','-cp',str(classes),'vn.isekai.'+name],check=True)
with zipfile.ZipFile(base) as z:
 (classes/'vn/isekai/Guild.class').write_bytes(z.read('vn/isekai/Guild.class'))
# Compile ASM injection itself with ECJ so runtime JRE does not need javac.
patch=out/'patch';patch.mkdir(exist_ok=True)
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',cp,'-d',str(patch),str(root/'v2/treasure/PatchQuest0323.java')],check=True)
subprocess.run(['java','-cp',str(patch)+os.pathsep+cp,'PatchQuest0323',str(classes/'vn/isekai/Guild.class')],check=True)
assets=root/'v2/treasure/resources'
resources={f.relative_to(assets).as_posix():f for f in assets.rglob('*') if f.is_file()}
for qa in (False,True):
 target=out/('Isekai-Treasure-qa.jar' if qa else 'Isekai-Treasure-candidate.jar')
 files={f.relative_to(classes).as_posix():f for f in classes.rglob('*.class') if qa or not any(f.name.startswith(t) for t in tests)}
 files.update(resources)
 with zipfile.ZipFile(base) as z,zipfile.ZipFile(target,'w',zipfile.ZIP_DEFLATED,compresslevel=2) as new:
  for info in z.infolist():
   if info.filename not in files:
    payload=z.read(info.filename)
    if info.filename=="META-INF/mods.toml":
     assert payload.count(b'version="0.3.22"')==2
     payload=payload.replace(b'version="0.3.22"',b'version="0.3.23"')
    new.writestr(info,payload)
  for n,f in files.items():new.write(f,n)
 with zipfile.ZipFile(target) as z:assert z.testzip() is None
 print('TREASURE BUILD',target,hashlib.sha256(target.read_bytes()).hexdigest(),flush=True)
