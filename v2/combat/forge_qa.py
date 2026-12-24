"""Dedicated Forge integration checks. Only run in a disposable extracted pack."""
import os,sys,subprocess,tempfile,zipfile,threading,time,uuid
from pathlib import Path
here=Path(__file__).resolve().parents[1]/"celestial"
jar,server,client,ecj,log=map(lambda x:Path(x).resolve(),sys.argv[1:6])
assert (server/'forge-1.20.1-47.4.28-installer.jar').is_file()
assert (server/'mods/Isekai-0.3.24.jar').is_file()
assert not (server/'world').exists()
mods=server/'mods'; old=mods/'Isekai-0.3.24.jar'; target=mods/'Isekai-0.3.25.jar'
forge=server/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-server.jar'
libs=[jar,forge]+[p for d in (server/'libraries',client/'libraries',mods,client/'overrides/mods') for p in sorted(d.rglob('*.jar')) if 'isekai-' not in p.name.lower() and not any(x in p.name for x in ('-slim','-extra','installertools'))]
tests='AppraisalForgeCheck AppraisalRecoveryForgeCheck AppraisalShopForgeCheck AppraisalTypedForgeCheck ConversionForgeCheck CuttingEconomyForgeCheck DailyShop341Check GearAffixForgeCheck GearAffixForgeCheckSpecial GearCooldownForgeCheck GearCraftingForgeCheck GearCuttingForgeCheck GearFreeCastForgeCheck GearFusionForgeCheck GearPreservationForgeCheck GearStationsForgeCheck PartyJobForgeCheck TowerIdentity0320ForgeCheck GearNormalForgeCheck GearOrdinaryFxForgeCheck'.split()
markers=('CELESTIAL NATIVE FORGE PASS: 14 families','CF PASS','CONVERSION ECONOMY FORGE PASS','GEAR FREE CAST FORGE PASS 136 CATALOG 128 ACTUAL HIT','GEAR VISUAL ROOM ISOLATION FORGE PASS','GEAR PRESERVATION FORGE PASS','GEAR CRAFT PRESERVATION FORGE PASS','GEAR CUTTING PRESERVATION FORGE PASS','GEAR FUSION PRESERVATION FORGE PASS','GEAR COOLDOWN FORGE PASS','GEAR DURABILITY FORGE PASS','SPECIAL ITEM FORGE PASS','SPECIAL NATIVE PROJECTILE FORGE PASS','SPECIAL NATIVE DAMAGE FORGE PASS','APPRAISAL TYPED FORGE PASS','APPRAISAL RECOVERY FORGE PASS','APPRAISAL SHOP FORGE PASS','GEAR NORMAL LAUNCH FORGE PASS','GEAR ORDINARY FX FORGE PASS','APPRAISAL NATIVE RARITY PASS','APPRAISAL FORGE TRANSACTION PASS','GEAR AFFIX FORGE PASS','All dimensions are saved')
with tempfile.TemporaryDirectory() as td:
 p=Path(td); d=p/'classes';d.mkdir()
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,libs)),'-d',str(d),str(here/'NativeCombatForgeCheck.java'),str(here/'Audit.java'),*[str(here.parent/'tests'/(s+'.java')) for s in tests]],check=True)
 pure=p/'pure';pure.mkdir()
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,libs)),'-d',str(pure),str(here/'CombatProfileCheck.java'),str(here/'FxPreferencesCheck.java'),str(here/'WingMotionCheck.java'),str(here/'FxMotionCheck.java'),*[str(here.parent/'tests'/(s+'.java')) for s in ('GearVfxPlanCheck','GearVfxRobustCheck','GearCatalogCheck','GearNormalAimCheck','GearOrdinaryFxCheck','AppraisalMathCheck','GearImpactVisualCheck')]],check=True)
 for name in ('CombatProfileCheck','FxPreferencesCheck','WingMotionCheck','FxMotionCheck','GearVfxPlanCheck','GearVfxRobustCheck','GearCatalogCheck','GearNormalAimCheck','GearOrdinaryFxCheck','AppraisalMathCheck','GearImpactVisualCheck'):
  subprocess.run(['java','-cp',os.pathsep.join(map(str,[pure,*libs])),'vn.isekai.'+name],check=True)
 old.rename(p/old.name)
 try:
  target.write_bytes(jar.read_bytes())
  with zipfile.ZipFile(target,'a',zipfile.ZIP_DEFLATED) as z:
   for f in d.rglob('*.class'):z.write(f,f.relative_to(d))
  properties=server/'server.properties'
  settings={'server-ip':'127.0.0.1','server-port':'29642','level-name':'combat-ci-'+uuid.uuid4().hex,'level-seed':'19305','online-mode':'false','view-distance':'3','simulation-distance':'3'}
  properties.write_text('\n'.join(s for s in properties.read_text().splitlines() if s.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
  (server/'eula.txt').write_text('eula=true\n');(server/'user_jvm_args.txt').write_text('-Xms768M\n-Xmx4G\n-XX:ActiveProcessorCount=4\n')
  proc=subprocess.Popen(['java','@user_jvm_args.txt','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,bufsize=1)
  def stop():
   time.sleep(15)
   if proc.poll() is None:proc.stdin.write('stop\n');proc.stdin.flush()
  timer=threading.Timer(420,proc.kill);timer.start();started=False
  try:
   with log.open('w') as f:
    for line in proc.stdout:
     f.write(line);f.flush()
     if 'Done (' in line and not started:
      started=True;threading.Thread(target=stop,daemon=True).start()
   assert proc.wait()==0
  finally:
   timer.cancel()
   if proc.poll() is None:proc.kill()
  content=log.read_text()
  for marker in markers:assert marker in content,marker
  assert 'FORGE FAIL' not in content and 'AssertionError' not in content
  print('COMBAT DEDICATED FORGE PREVIEW GATE PASS')
 finally:
  target.unlink(missing_ok=True);(p/old.name).rename(old)
