"""Four actual graphical Forge clients in a controlled synthetic arena workload.

This test does NOT represent ordinary survival, human play, uncapped FPS, a
matched before/after performance benchmark, or a four-hour soak.
"""
import os, sys, subprocess as sp, shutil, zipfile, uuid, time, hashlib, re
from pathlib import Path as P
sys.path.insert(0,'v2/visual0331')
from client_qa import launcher,waitfor,FORGE
assert os.environ.get('GITHUB_ACTIONS')=='true'
assert os.environ.get('GITHUB_REF')=='refs/heads/qa/ultimate-major-0.3.49'
root=P('work/client').resolve()
server=P('work/qa/Server').resolve()
out=P('work/evidence').resolve()
out.mkdir()
game=root/'overrides'
assert not (server/'Sample').exists() and not (game/'saves').exists()
for d in (game,server):
 for f in P('work/deps').glob('*.jar'):shutil.copy2(f,d/'mods'/f.name)
jar=game/'mods'/('Isekai-'+os.environ['ISEKAI_QA_BASE']+'.jar')
serverjar=server/'mods'/jar.name
assert jar.read_bytes()==serverjar.read_bytes()==P('work/exact.jar').read_bytes()
print('EXACT CANDIDATE',hashlib.sha256(jar.read_bytes()).hexdigest(),flush=True)
lib=root/'libraries'
forge=lib/'net/minecraftforge/forge'/FORGE/('forge-'+FORGE+'-client.jar')
cp=os.pathsep.join(map(str,[jar,forge,*[x for x in lib.rglob('*.jar') if not any(t in x.name for t in ('-slim','-extra','installertools'))]]))
sp.run(['javac','-proc:none','-encoding','UTF-8','-cp',cp,'-d','work/classes','netqa/Observe.java','qa/ultimate/BossGroupTicks.java'],check=True)
for target,pattern in [(serverjar,'BossGroupTicks*.class'),(jar,'Observe*.class')]:
 with zipfile.ZipFile(target,'a') as z:
  for f in P('work/classes').rglob(pattern):
   name=f.relative_to('work/classes').as_posix()
   assert name not in z.namelist()
   z.write(f,name)
(game/'options.txt').write_text('version:3465\nfullscreen:false\npauseOnLostFocus:false\nrenderDistance:5\nsimulationDistance:5\nmaxFps:20\nenableVsync:false\nguiScale:2\nsoundCategory_master:0.0\nsoundCategory_music:0.0\nonboardAccessibility:false\nskipMultiplayerWarning:true\njoinedFirstServer:true\ntutorialStep:none\n')
(server/'eula.txt').write_text('eula=true\n')
(server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=29649\nonline-mode=false\nenforce-secure-profile=false\nlevel-name=Sample\nlevel-seed=19305\nlevel-type=minecraft:flat\ngenerate-structures=false\ngamemode=survival\nview-distance=5\nsimulation-distance=5\ndifficulty=normal\nspawn-protection=0\n')
users=['ShieldQA','OtherQA','StoneQA','WindQA']
procs=[];files=[];clients=[]
cpus=sorted(os.sched_getaffinity(0))
def start(argv,d,name,env=None):
 files.append(name)
 if name!='server' and len(cpus)>=4:argv=['taskset','-c',','.join(map(str,cpus[1:]))]+argv
 with open('work/'+name,'w') as output:
  p=sp.Popen(argv,cwd=d,env=env,stdin=sp.PIPE,stdout=output,stderr=sp.STDOUT,text=True)
 procs.append(p);return p
def log(n):return P('work/'+n).read_text(errors='replace')
def healthy():
 s=log('server')
 assert not any(x in s for x in ('left the game','Exception in server tick loop','Crash report saved to','AssertionError')),s[-3000:]
 assert all(p.poll() is None for p in procs),[p.poll() for p in procs]
def cmd(c):sv.stdin.write(c+'\n');sv.stdin.flush()
def ui(i,*args):
 return sp.check_output(['xdotool',*args],env=dict(os.environ,DISPLAY=':'+str(94+i)),text=True,timeout=20)
def connect(i,name):
 d=game if i==0 else root/('secondary'+str(i))
 env=dict(os.environ,DISPLAY=':'+str(94+i),LIBGL_ALWAYS_SOFTWARE='1',LP_NUM_THREADS='1',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5',MALLOC_ARENA_MAX='2')
 xvfb=start(['Xvfb',env['DISPLAY'],'-screen','0','1280x720x24','-ac','-nolisten','tcp'],d,'display'+str(i),env)
 waitfor(lambda: P('/tmp/.X11-unix/X'+env['DISPLAY'][1:]).exists(),15,'xvfb socket',(xvfb,))
 args=[x for x in launcher(root,d) if not x.startswith('-Disekai.')]
 args=[{'-Xms768M':'-Xms512M','-Xmx3G':'-Xmx2304M','-XX:ActiveProcessorCount=3':'-XX:ActiveProcessorCount=2'}.get(x,x) for x in args]
 args[1:1]=['-Disekai.bossEvidence=true','-XX:+UseStringDeduplication','-XX:MinHeapFreeRatio=10','-XX:MaxHeapFreeRatio=20','-XX:G1PeriodicGCInterval=5000','-XX:ReservedCodeCacheSize=128m','-XX:G1PeriodicGCSystemLoadThreshold=0']
 args[args.index('--username')+1]=name
 args[args.index('--uuid')+1]=uuid.uuid3(uuid.NAMESPACE_DNS,name).hex
 print('GROUP memory before',name,P('/proc/meminfo').read_text().splitlines()[1:3],flush=True)
 cl=start(args,d,name,env);clients.append(cl)
 waitfor(lambda:'OBS READY' in log(name),480,'login '+name,tuple(procs))
 win=ui(i,'search','--onlyvisible','--name','Minecraft').splitlines()[-1]
 ui(i,'windowfocus','--sync',win)
 ui(i,'keydown','n');time.sleep(.88);ui(i,'keyup','n')
 waitfor(lambda:'OBS HOME' in log(name),45,'menu '+name,tuple(procs))
 shutil.copy2(d/'samples/home.png',out/(name+'.png'))
 ui(i,'key','Escape')
 waitfor(lambda:'OBS CLOSED' in log(name),30,'close '+name,tuple(procs))
 history=[x.split('OBS SCREEN ')[1] for x in log(name).splitlines() if 'OBS SCREEN ' in x]
 assert history[history.index('PactAtlas'):]==['PactAtlas','NONE'],history[-6:]
 assert 'OBS OPEN ECHO' not in log(name)
 print('REAL MENU PASS',name,flush=True)
 healthy()
try:
 sv=start(['java','-Xmx2G','-XX:ActiveProcessorCount=3',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],server,'server')
 waitfor(lambda:'Done (' in log('server'),450,'world boot',(sv,))
 cmd('gamerule doDaylightCycle false');cmd('time set noon');cmd('gamerule doImmediateRespawn true')
 for i in range(1,4):shutil.copytree(game,root/('secondary'+str(i)))
 for i,name in enumerate(users):connect(i,name)
 cmd('list')
 assert all(x+' joined the game' in log('server') for x in users)
 # Same four-client menu warmup as the gallery workload; eight real cycles.
 for step in range(8):
  for i in range(4):ui(i,'key','n')
  time.sleep(3)
  for i in range(4):ui(i,'key','Escape')
  time.sleep(19);healthy()
 waitfor(lambda:log('server').count('OBS TPS=')>=2,45,'menu samples',tuple(procs))
 (server/'start-qa').touch()
 started=time.monotonic()
 def combat_done():
  healthy()
  return 'OBS COMBAT PASS' in log('server')
 waitfor(combat_done,720,'entry and eight arena windows',tuple(procs))
 assert time.monotonic()-started>=470,'too short for a real boss session'
 # Verify each observer saw its loaded tower world and continued to tick.
 for name in users:
  tower=[x for x in log(name).splitlines() if 'OBS SAMPLE ' in x and 'level=' in x and x.split('level=',1)[1].split(' ',1)[0]=='isekai:tower']
  assert len(tower)>=30,'insufficient tower client samples '+name
  print('LIVE TOWER CLIENT',name,len(tower),tower[-1],flush=True)
  d=game if name==users[0] else root/('secondary'+str(users.index(name)))
  shots=list((d/'samples').glob('boss-warning-*.png'))
  assert shots,'missing actual server-driven warning screenshot '+name
  for shot in shots:shutil.copy2(shot,out/(name+'-'+shot.name))

 healthy()
 cmd('stop');assert sv.wait(timeout=150)==0
 s=log('server')
 assert 'All dimensions are saved' in s and 'AssertionError' not in s
 menu,entry=s.split('OBS ARENA ENTRY',1)
 entry,arena=entry.split('OBS BOSS START',1)
 assert entry.count('OBS SP NATIVE PASS')==4
 assert arena.count('OBS PARTY NATIVE PASS')==4
 transition=re.search(r'OBS ENTRY TPS=([0-9.]+) p95=([0-9.]+) p99=([0-9.]+) max=([0-9.]+)',entry)
 assert transition is not None,'entry measurement missing'
 print('ENTRY PERFORMANCE (separate cold transfer, not active boss)',transition.groups(),flush=True)
 for label,part,minimum in [('menu',menu,2),('boss',arena,8)]:
  rows=[tuple(map(float,m)) for m in re.findall(r'OBS TPS=([0-9.]+) p95=([0-9.]+) p99=([0-9.]+)',part)]
  print('PERFORMANCE',label,rows,flush=True)
  assert len(rows)>=minimum and all(t>=19.9 and p<40 for t,p,_ in rows),label+' outside 20 TPS / p95<40ms budget'
 print('FOUR GRAPHICAL CLIENT CONTROLLED BOSS PASS',flush=True)
finally:
 for p in reversed(procs):
  if p.poll() is None:p.terminate()
 for p in reversed(procs):
  try:p.wait(timeout=15)
  except sp.TimeoutExpired:p.kill();p.wait()
 for f in files:
  lines=log(f).splitlines()
  data=[s.split('OBS ')[-1] for s in lines if 'OBS ' in s]
  (out/(f+'.txt')).write_text('\n'.join(data))
  if f=='server':
   print('SESSION',data,flush=True)
   print([s[-200:] for s in lines if any(y in s for y in ('BossGroupTicks','Exception','AssertionError','lost connection'))][-15:],flush=True)
  else:
   stats=[s for s in data if s.startswith('SAMPLE ')]
   print(f,'network',stats[:1],stats[-1:],flush=True)
