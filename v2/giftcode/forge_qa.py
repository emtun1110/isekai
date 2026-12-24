"""Run three actual dedicated Forge boots, then targeted native regression. Never use a real world."""
import sys,zipfile,tempfile,os,subprocess,threading,time,shutil,uuid
from pathlib import Path
root=Path(__file__).resolve().parents[2]
jar,server,client,ecj,logs=map(lambda s:Path(s).resolve(),sys.argv[1:6])
assert not (server/'world').exists()
mods=server/'mods';old=mods/'Isekai-0.3.21.jar';target=mods/'Isekai-0.3.22.jar'
forge=server/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-server.jar'
libs=[jar,forge]+[p for d in (server/'libraries',client/'libraries',mods) for p in sorted(d.rglob('*.jar')) if p!=old and not any(x in p.name for x in ('-slim','-extra','installertools'))]
gift='Gift3ForgeCheck Gift3RestartCheck Gift3LegacyPendingCheck'.split()
reg='AppraisalForgeCheck AppraisalRecoveryForgeCheck AppraisalShopForgeCheck AppraisalTypedForgeCheck ConversionForgeCheck CuttingEconomyForgeCheck DailyShop341Check GearAffixForgeCheck GearAffixForgeCheckSpecial GearCooldownForgeCheck GearCraftingForgeCheck GearCuttingForgeCheck GearFreeCastForgeCheck GearFusionForgeCheck GearPreservationForgeCheck GearStationsForgeCheck PartyJobForgeCheck TowerIdentity0320ForgeCheck'.split()
logs.mkdir(parents=True,exist_ok=True)
def compiled(dest,files):
 dest.mkdir();subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,libs)),'-d',str(dest),*map(str,files)],check=True)
def boot(phase,classes,regression=False):
 shutil.copy2(jar,target)
 with zipfile.ZipFile(target,'a',zipfile.ZIP_DEFLATED) as z:
  for d in classes:
   for f in d.rglob('*.class'):z.write(f,f.relative_to(d).as_posix())
 env=dict(os.environ,ISEKAI_GIFT_PHASE=phase)
 proc=subprocess.Popen(['java','@user_jvm_args.txt','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,env=env,stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,bufsize=1)
 def stop():
  time.sleep(14)
  if proc.poll() is None:proc.stdin.write('stop\n');proc.stdin.flush()
 timer=threading.Timer(420,proc.kill);timer.start();started=False
 try:
  log=logs/(phase+'.log')
  with log.open('w') as f:
   for line in proc.stdout:
    f.write(line);f.flush()
    if 'Done (' in line and not started:started=True;threading.Thread(target=stop,daemon=True).start()
  assert proc.wait()==0
  content=log.read_text(errors='replace')
  markers=['GIFT3 FORGE PASS','GIFT3 LEGACY PENDING PASS','GIFT3 RESTART '+phase.upper()+' PASS','All dimensions are saved']
  if regression:markers+=['CELESTIAL NATIVE FORGE PASS','CF PASS','GEAR FREE CAST FORGE PASS','CONVERSION ECONOMY FORGE PASS','APPRAISAL SHOP FORGE PASS','APPRAISAL RECOVERY FORGE PASS','GEAR PRESERVATION FORGE PASS','GEAR DURABILITY FORGE PASS','GEAR COOLDOWN FORGE PASS','GEAR CRAFT PRESERVATION FORGE PASS','GEAR CUTTING PRESERVATION FORGE PASS','GEAR FUSION PRESERVATION FORGE PASS','SPECIAL NATIVE PROJECTILE FORGE PASS','SPECIAL NATIVE DAMAGE FORGE PASS']
  for m in markers:assert m in content,m
  assert 'FORGE FAIL' not in content and 'GIFT3 LEGACY PENDING FAIL' not in content and 'GIFT3 RESTART FAIL' not in content and 'AssertionError' not in content
  print('GIFT3 NATIVE',phase,'PASS',len(markers),'markers',flush=True)
 finally:
  timer.cancel()
  if proc.poll() is None:proc.kill()
  target.unlink(missing_ok=True)
with tempfile.TemporaryDirectory() as tmp:
 t=Path(tmp);g=t/'gift';r=t/'reg'
 compiled(g,[root/'v2/tests'/(s+'.java') for s in gift])
 compiled(r,[root/'v2/tests'/(s+'.java') for s in reg]+[root/'v2/celestial/NativeCombatForgeCheck.java',root/'v2/celestial/Audit.java'])
 properties=server/'server.properties';settings={'server-ip':'127.0.0.1','server-port':'29642','level-name':'gift-ci-'+uuid.uuid4().hex,'level-seed':'19305','online-mode':'false'}
 properties.write_text('\n'.join(s for s in properties.read_text().splitlines() if s.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
 (server/'eula.txt').write_text('eula=true\n');(server/'user_jvm_args.txt').write_text('-Xms768M\n-Xmx4G\n-XX:ActiveProcessorCount=4\n')
 old.rename(t/old.name)
 try:
  boot('write',[g]);boot('read',[g]);boot('recheck',[g,r],True)
 finally:(t/old.name).rename(old)
print('GIFT3 FULL NATIVE RELEASE GATE PASS')
