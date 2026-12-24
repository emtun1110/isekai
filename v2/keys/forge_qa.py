"""Exact old-to-new dedicated Forge migration, real chest and existing gameplay regression."""
import sys,zipfile,os,subprocess,threading,time,shutil,uuid,tempfile
from pathlib import Path
root=Path(__file__).resolve().parents[2]
candidate,qa,server,client,ecj,logs=map(lambda s:Path(s).resolve(),sys.argv[1:7])
mods=server/'mods';old=mods/'Isekai-0.3.23.jar';target=mods/'Isekai-0.3.24.jar'
assert old.is_file() and not target.exists() and not (server/'world').exists()
logs.mkdir(parents=True,exist_ok=True)
forge=server/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-server.jar'
libraries=[forge]+[p for d in (server/'libraries',client/'libraries',mods,client/'overrides/mods') for p in sorted(d.rglob('*.jar')) if 'isekai-' not in p.name.lower() and not any(x in p.name for x in ('-slim','-extra','installertools'))]
world="treasure-ci-"+uuid.uuid4().hex
properties=server/'server.properties';settings={'server-ip':'127.0.0.1','server-port':'29643','level-name':world,'level-seed':'19305','online-mode':'false','view-distance':'3','simulation-distance':'3'}
properties.write_text('\n'.join(s for s in properties.read_text().splitlines() if s.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
(server/'eula.txt').write_text('eula=true\n');(server/'user_jvm_args.txt').write_text('-Xms768M\n-Xmx4G\n-XX:ActiveProcessorCount=4\n')
def compile(dest,base,files):
 dest.mkdir()
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,[base,*libraries])),'-d',str(dest),*map(str,files)],check=True)
def overlay(base,dest,classes=()):
 shutil.copy2(base,dest)
 with zipfile.ZipFile(dest,'a',zipfile.ZIP_DEFLATED) as z:
  for d in classes:
   for f in d.rglob('*.class'):z.write(f,f.relative_to(d).as_posix())
def boot(label,env,markers):
 p=subprocess.Popen(['java','@user_jvm_args.txt','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,env=dict(os.environ,**env),stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,bufsize=1)
 timer=threading.Timer(420,p.kill);timer.start(); seen=set()
 try:
  with (logs/(label+'.log')).open('w') as f:
   for line in p.stdout:
    f.write(line);f.flush()
    for marker in markers:
     if marker in line:seen.add(marker)
    # Stop after all required assertions and startup completion, not before.
    if len(seen)==len(markers):
     if p.poll() is None:p.stdin.write('stop\n');p.stdin.flush()
     seen.add('stop-sent')
  assert p.wait()==0,label
  content=(logs/(label+'.log')).read_text(errors='replace')
  for m in [*markers,'All dimensions are saved']:assert m in content,m
  assert 'FORGE FAIL' not in content and 'RESTART FAIL' not in content and 'AssertionError' not in content,label
  print('TREASURE CI NATIVE',label,'PASS',flush=True)
 finally:
  timer.cancel()
  if p.poll() is None:p.kill()
reg='JobSkillsForgeCheck SkillBindingForgeCheck CareerCombatForgeCheck Upgrade222Evolution ShadowDashForgeCheck ShadowMarkForgeCheck Gift3ForgeCheck Gift3LegacyPendingCheck AppraisalForgeCheck AppraisalRecoveryForgeCheck AppraisalShopForgeCheck AppraisalTypedForgeCheck ConversionForgeCheck CuttingEconomyForgeCheck DailyShop341Check GearAffixForgeCheck GearAffixForgeCheckSpecial GearCooldownForgeCheck GearCraftingForgeCheck GearCuttingForgeCheck GearFreeCastForgeCheck GearFusionForgeCheck GearPreservationForgeCheck GearStationsForgeCheck PartyJobForgeCheck TowerIdentity0320ForgeCheck'.split()
newmarkers=['TREASURE NATIVE ITEMS FORGE PASS 424','TREASURE SERVER FORGE PASS','TREASURE TOWER FORGE PASS','TREASURE QUEST FORGE PASS','TREASURE DROPS FORGE PASS']
oldmarkers=['JOB SKILLS FORGE PASS','SKILL BINDING FORGE PASS','CAREER 31 KITS 310 REAL CASTS PASS','GIFT3 FORGE PASS','GIFT3 LEGACY PENDING PASS','CELESTIAL NATIVE FORGE PASS','CF PASS','GEAR FREE CAST FORGE PASS','CONVERSION ECONOMY FORGE PASS','APPRAISAL SHOP FORGE PASS','APPRAISAL RECOVERY FORGE PASS','GEAR PRESERVATION FORGE PASS','GEAR DURABILITY FORGE PASS','GEAR COOLDOWN FORGE PASS','GEAR CRAFT PRESERVATION FORGE PASS','GEAR CUTTING PRESERVATION FORGE PASS','GEAR FUSION PRESERVATION FORGE PASS','SPECIAL NATIVE PROJECTILE FORGE PASS','SPECIAL NATIVE DAMAGE FORGE PASS']
with tempfile.TemporaryDirectory() as tmp:
 d=Path(tmp);base=d/'official.jar';shutil.copy2(old,base)
 oldqa=d/'oldqa';compile(oldqa,base,[root/'v2/tests/Gift3RestartCheck.java'])
 # First create real .22 player files and receipt records, then load them in .23.
 for phase in ('write','read'):
  overlay(base,old,[oldqa]);boot('prior-'+phase,{'ISEKAI_GIFT_PHASE':phase},['GIFT3 RESTART '+phase.upper()+' PASS'])
 old.unlink()
 r=d/'reg';compile(r,candidate,[root/'v2/tests'/(name+'.java') for name in reg]+[root/'v2/celestial/NativeCombatForgeCheck.java',root/'v2/celestial/Audit.java'])
 for phase in ('write','read','recheck'):
  overlay(qa,target,[r] if phase=='write' else [])
  env={'ISEKAI_TREASURE_PHASE':phase}
  markers=[*newmarkers,'TREASURE RESTART '+phase.upper()+' PASS']
  if phase=='write':env['ISEKAI_TREASURE_UPGRADE']='1';markers+=oldmarkers+['TREASURE UPGRADE FORGE PASS']
  boot('new-'+phase,env,markers)
 target.unlink(missing_ok=True)
