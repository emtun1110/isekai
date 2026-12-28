"""Real Forge regression on disposable 0.3.30 -> 0.3.32 test worlds."""
import sys,zipfile,os,subprocess,threading,shutil,uuid,tempfile,time
from pathlib import Path
root=Path(__file__).resolve().parents[2]
candidate,server,client,ecj,logs,deps=map(lambda s:Path(s).resolve(),sys.argv[1:7])
import json,hashlib
external=json.loads((root/"v2/gear0328/dependencies.json").read_text())
for entry in external: assert hashlib.sha256((deps/entry["name"]).read_bytes()).hexdigest()==entry["sha256"]
mods=server/'mods';old=mods/('Isekai-'+os.environ.get('ISEKAI_QA_BASE','0.3.30')+'.jar');target=mods/'Isekai-0.3.32.jar'
assert old.is_file() and not target.exists()
logs.mkdir(parents=True,exist_ok=True)
forge=server/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-server.jar'
libraries=[forge]+[deps/e['name'] for e in external]+[p for d in (server/'libraries',client/'libraries',mods,client/'overrides/mods') for p in sorted(d.rglob('*.jar')) if 'isekai-' not in p.name.lower() and not any(x in p.name for x in ('-slim','-extra','installertools'))]
world='audit0326-'+uuid.uuid4().hex
properties=server/'server.properties';original=properties.read_bytes()
jvm=server/'user_jvm_args.txt';originalJvm=jvm.read_bytes()
def settings(suffix):
 settings={'server-ip':'127.0.0.1','server-port':'29652','level-name':world+'-'+suffix,'level-seed':'19305','online-mode':'false','view-distance':'3','simulation-distance':'3'}
 properties.write_text('\n'.join(s for s in original.decode().splitlines() if s.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
def compile(dest,base,files):
 dest.mkdir()
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,[base,*libraries])),'-d',str(dest),*map(str,files)],check=True)
def overlay(base,dest,classes):
 shutil.copy2(base,dest)
 with zipfile.ZipFile(dest,'a',zipfile.ZIP_DEFLATED) as z:
  for f in classes.rglob('*.class'):z.write(f,f.relative_to(classes).as_posix())
def boot(label,env,markers):
 # Only retry an evidenced pre-start stall. Restore an exact snapshot of the
 # disposable test world between attempts. Never retry failed assertions,
 # crashes, or a stall after server startup/QA begins.
 level=next(s.split('=',1)[1] for s in properties.read_text().splitlines() if s.startswith('level-name='))
 assert level.startswith(world+'-') and '/' not in level and '\\' not in level
 folder=server/level
 with tempfile.TemporaryDirectory(prefix='boot-snapshot-',dir=logs.parent) as snapshot:
  backup=Path(snapshot)/'world'
  if folder.exists():shutil.copytree(folder,backup)
  for attempt in range(1,4):
   success,preboot=boot_once(label,env,markers,attempt)
   if success:return
   if not preboot or attempt==3:raise AssertionError((label,'startup retry exhausted' if preboot else 'actual test failed'))
   print('AUDIT0326 PRE-START STALL RETRY',label,attempt,'thread dump preserved',flush=True)
   if folder.exists():shutil.rmtree(folder)
   if backup.exists():shutil.copytree(backup,folder)
def boot_once(label,env,markers,attempt):
 path=logs/(label+('.startup-retry-'+str(attempt) if attempt>1 else '')+'.log')
 p=subprocess.Popen(['java','@user_jvm_args.txt','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,env=dict(os.environ,**env),stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,bufsize=1)
 seen=set();stop=False;preboot_timeout=False;last=[time.monotonic()];ended=threading.Event()
 def dump():
  with (logs/(path.stem+'.threads.txt')).open('a') as out:
   print('JVM thread dump for',label,'attempt',attempt,flush=True,file=out)
   try:subprocess.run(['jcmd',str(p.pid),'Thread.print','-l'],stdout=out,stderr=subprocess.STDOUT,timeout=12,check=False)
   except (OSError,subprocess.TimeoutExpired) as exc:print(str(exc),file=out)
 def monitor():
  nonlocal preboot_timeout
  start=time.monotonic();dumped=False
  while not ended.wait(3) and p.poll() is None:
   idle=time.monotonic()-last[0]
   if idle>=65 and not dumped:
    dump();dumped=True
   if ('Done (' not in seen and not (seen & set(markers)) and idle>=100) or time.monotonic()-start>=420:
    preboot_timeout='Done (' not in seen and not (seen & set(markers))
    if not dumped:dump()
    if p.poll() is None:p.kill()
    return
 guard=threading.Thread(target=monitor,daemon=True);guard.start()
 try:
  with path.open('w') as f:
   for line in p.stdout:
    f.write(line);f.flush();last[0]=time.monotonic()
    for marker in ['Done (',*markers]:
     if marker in line:seen.add(marker)
    if not stop and len(seen)==len(markers)+1:
     if p.poll() is None:p.stdin.write('stop\n');p.stdin.flush()
     stop=True
    if not stop and ('AssertionError' in line or 'FORGE FAIL' in line or 'MIGRATION FAIL' in line or 'LEGACY MAIL FAIL' in line or 'RESTART FAIL' in line or 'TOWER DURABLE FAIL' in line or 'TOWER OBJECTIVE DURABLE FAIL' in line or 'TOWER DIRECTOR NATIVE FAIL' in line or 'TOWER3 BOSS FORGE FAIL' in line or 'TOWER SPECIAL REWARD FORGE FAIL' in line or 'TOWER REWARD OVERFLOW FAIL' in line):
     if p.poll() is None:p.stdin.write('stop\n');p.stdin.flush()
     stop=True
  code=p.wait()
  content=path.read_text(errors='replace')
  failures=['FORGE FAIL','MIGRATION FAIL','RESTART FAIL','AssertionError','LEGACY MAIL FAIL','Crash report saved to','Exception in server tick loop','TOWER DURABLE FAIL','TOWER OBJECTIVE DURABLE FAIL','TOWER DIRECTOR NATIVE FAIL','TOWER3 BOSS FORGE FAIL','TOWER SPECIAL REWARD FORGE FAIL','TOWER REWARD OVERFLOW FAIL']
  invalid=any(x in content for x in failures)
  success=code==0 and not invalid and all(m in content for m in [*markers,'All dimensions are saved'])
  if success:
   print('AUDIT0326 NATIVE',label,'PASS attempt',attempt,flush=True);return True,False
  if preboot_timeout and not invalid:
   print('AUDIT0326 WATCHDOG PRE-START',label,'attempt',attempt,'exit',code,flush=True);return False,True
  raise AssertionError((label,code,[m for m in markers if m not in content]))
 finally:
  ended.set()
  if p.poll() is None:p.kill()
  guard.join(timeout=15)
def files(names):
 return [root/'v2/tests'/(n+'.java') for n in names.split()]

mode=sys.argv[7]
assert mode in ('director','boss','durable','reward')
tower=root/'v2/tests/tower'
with tempfile.TemporaryDirectory() as tmp:
 d=Path(tmp);base=d/'official.jar';shutil.copy2(old,base)
 pure=d/'pure'
 testFiles={
 'director':[tower/'DirectorCheck.java',tower/'ObjectiveCheck.java',root/'v2/tests/SkyCampaignCheck.java',root/'v2/tests/TowerLayoutCheck.java'],
 'boss':[tower/'Tower3BossCheck.java',root/'v2/tests/PhaseOneCheck.java'],
 'durable':[],
 'reward':[root/'v2/tests/TowerSpecialRewardCheck.java']
 }[mode]
 if testFiles:
  compile(pure,candidate,testFiles)
  for f in testFiles:subprocess.run(['java','-cp',os.pathsep.join(map(str,[pure,candidate,*libraries])),'vn.isekai.'+f.stem],cwd=root,check=True)
 (server/'eula.txt').write_text('eula=true\n');jvm.write_text('-Xms768M\n-Xmx3G\n-XX:ActiveProcessorCount=4\n')
 try:
  for e in external:
   assert not (mods/e['name']).exists()
   shutil.copy2(deps/e['name'],mods/e['name'])
  old.unlink()
  q=d/'test'
  if mode=='director':
   compile(q,candidate,[tower/'DirectorForgeCheck.java',root/'v2/tests/Upgrade222Sky.java'])
   settings('director');overlay(candidate,target,q)
   boot('director-actual',{},['TOWER DIRECTOR NATIVE PASS','SKY PARTY 1-5 PASS','SKY REGIONS FORGE PASS'])
  elif mode=='boss':
   compile(q,candidate,[tower/'Tower3BossForgeCheck.java'])
   settings('boss');overlay(candidate,target,q)
   boot('boss-actual',{},['TOWER3 BOSS FORGE PASS','TOWER3 ROLE FORGE PASS'])
  elif mode=='reward':
   compile(q,candidate,[root/'v2/tests/TowerSpecialRewardForgeCheck.java'])
   settings('reward');overlay(candidate,target,q)
   boot('reward-actual',{},['TOWER SPECIAL REWARD FORGE PASS'])
   extra=d/'overflow';compile(extra,candidate,[root/'v2/tests/TowerRewardOverflowForgeCheck.java',root/'v2/tests/TowerSpecialRewardForgeCheck.java'])
   settings('reward-overflow');args=jvm.read_bytes()
   for phase,marker in (('seed','TOWER REWARD OVERFLOW SEED PASS'),('read','TOWER REWARD OVERFLOW RESTART PASS')):
    overlay(candidate,target,extra);jvm.write_bytes(args+f'-Disekai.rewardOverflow={phase}\n'.encode())
    boot('reward-overflow-'+phase,{},[marker])
  elif mode=='durable':
   compile(q,candidate,[tower/'TowerDurableRestartForgeCheck.java',tower/'TowerObjectiveDurableForgeCheck.java'])
   originalArgs=jvm.read_bytes()
   def stage(label,prop,value,marker):
    overlay(candidate,target,q);jvm.write_bytes(originalArgs+f'-D{prop}={value}\n'.encode())
    boot(label,{},[marker])
   settings('durable-boss')
   stage('durable-boss-seed','isekai.durableQA','seed','TOWER DURABLE SEED')
   stage('durable-boss-read','isekai.durableQA','read','TOWER DURABLE RESTART PASS')
   settings('durable-objective')
   stage('durable-objective-seed','isekai.objectiveDurableQA','seed','TOWER OBJECTIVE DURABLE SEED')
   stage('durable-objective-read','isekai.objectiveDurableQA','read','TOWER OBJECTIVE DURABLE RESTART PASS')
   # Corrupt only the disposable fixture journal, after server stopped, never real save.
   (server/(world+'-durable-objective')/'data'/'isekai-tower0330-live.dat').write_bytes(b'invalid-test-journal')
   stage('durable-objective-corrupt','isekai.objectiveDurableQA','corrupt','TOWER OBJECTIVE DURABLE CORRUPT PASS')
   assert 'Tower journal restore failed' in (logs/'durable-objective-corrupt.log').read_text(errors='replace')
 finally:
  target.unlink(missing_ok=True);shutil.copy2(base,old);properties.write_bytes(original);jvm.write_bytes(originalJvm)
  for e in external:(mods/e['name']).unlink(missing_ok=True)
 print('TOWER0330 NATIVE '+mode+' PASS',flush=True)
