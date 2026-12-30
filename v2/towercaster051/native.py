"""Dedicated continuation of failed Tower native fixtures on exact combined QA."""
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
    if not stop and ('AssertionError' in line or 'FORGE FAIL' in line or 'MIGRATION FAIL' in line or 'LEGACY MAIL FAIL' in line or 'RESTART FAIL' in line):
     if p.poll() is None:p.stdin.write('stop\n');p.stdin.flush()
     stop=True
  code=p.wait()
  content=path.read_text(errors='replace')
  failures=['FORGE FAIL','MIGRATION FAIL','RESTART FAIL','AssertionError','LEGACY MAIL FAIL','Crash report saved to','Exception in server tick loop']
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
with tempfile.TemporaryDirectory() as tmp:
 d=Path(tmp);base=d/'official.jar';shutil.copy2(old,base)
 (server/'eula.txt').write_text('eula=true\n');jvm.write_text('-Xms768M\n-Xmx3G\n-XX:ActiveProcessorCount=4\n')
 try:
  for entry in external:
   assert not (mods/entry['name']).exists()
   shutil.copy2(deps/entry['name'],mods/entry['name'])
  old.unlink()
  tower=d/'tower';compile(tower,candidate,[root/'v2/tests/tower/TowerDiversityForgeCheck.java'])
  settings('tower');overlay(candidate,target,tower)
  boot('tower-high-depth',{},['TOWER ENDLESS CADENCE 0326 FORGE PASS','TOWER DIVERSITY FORGE PASS'])
  reconnect=d/'reconnect';compile(reconnect,candidate,[root/'v2/tests/tower/TowerReconnectForgeCheck.java'])
  settings('boss-reconnect');overlay(candidate,target,reconnect)
  oldargs=jvm.read_bytes()
  try:
   jvm.write_bytes(oldargs+b'-Disekai.reconnectQA=true\n')
   boot('boss-reconnect',{},['TOWER RECONNECT FORGE PASS'])
  finally:jvm.write_bytes(oldargs)
  defeat=d/'defeat';compile(defeat,candidate,[root/'v2/tests/tower/TowerDefeatLogoutForgeCheck.java'])
  # Reopen the disposable boss world so the defeat/logout test also exercises startup cleanup.
  overlay(candidate,target,defeat)
  oldargs=jvm.read_bytes()
  try:
   jvm.write_bytes(oldargs+b'-Disekai.defeatLogoutQA=fixed\n')
   boot('boss-defeat-logout',{},['DEFEAT LOGOUT FORGE PASS'])
  finally:jvm.write_bytes(oldargs)
  mutant=d/'mutant';compile(mutant,candidate,[root/'v2/gear0328/Mutants0328ForgeCheck.java',root/'v2/gear0328/Mutants0328Check.java'])
  settings('mutants');overlay(candidate,target,mutant)
  boot('mutants',{},['MUTANTS0328 FULL FORGE PASS'])
 finally:
  target.unlink(missing_ok=True);shutil.copy2(base,old);properties.write_bytes(original);jvm.write_bytes(originalJvm)
  for entry in external:(mods/entry['name']).unlink(missing_ok=True)
 print('TOWER CASTER AND FOLLOWING FIXTURES PASS')
