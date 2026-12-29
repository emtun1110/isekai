import os,sys,subprocess as sp,shutil,zipfile,uuid,time,hashlib
from pathlib import Path as P
sys.path.insert(0,'v2/visual0331')
from client_qa import launcher,waitfor,FORGE
mode=sys.argv[1];solo=False;count=5 if mode=='five' else 2
root=P('work/client').resolve();server=P('work/qa/Server').resolve();out=P('work/evidence').resolve();out.mkdir()
game=root/'overrides'
for d in (game,server):
 for f in P('work/deps').glob('*.jar'):shutil.copy2(f,d/'mods'/f.name)
jar=game/'mods/Isekai-0.3.41.jar'
assert jar.read_bytes()==(server/'mods'/jar.name).read_bytes()
print('ACTUAL JAR',hashlib.sha256(jar.read_bytes()).hexdigest())
lib=root/'libraries';forge=lib/'net/minecraftforge/forge'/FORGE/('forge-'+FORGE+'-client.jar')
cp=os.pathsep.join(map(str,[jar,forge,*[x for x in lib.rglob('*.jar') if not any(t in x.name for t in ('-slim','-extra','installertools'))]]))
sp.run(['javac','-proc:none','-cp',cp,'-d','work/classes','netqa/Observe.java','netqa/LiveTicks.java'],check=True)
with zipfile.ZipFile(server/'mods'/jar.name,'a') as z:z.write('work/classes/vn/isekai/LiveTicks.class','vn/isekai/LiveTicks.class')
with zipfile.ZipFile(jar,'a') as z:
 for f in P('work/classes').rglob('Observe*.class'):z.write(f,f.relative_to('work/classes').as_posix())
(game/'options.txt').write_text('version:3465\nfullscreen:false\npauseOnLostFocus:false\nrenderDistance:5\nsimulationDistance:5\nmaxFps:40\nenableVsync:false\nguiScale:2\nsoundCategory_master:0.0\nsoundCategory_music:0.0\nonboardAccessibility:false\nskipMultiplayerWarning:true\njoinedFirstServer:true\ntutorialStep:none\n')
(server/'eula.txt').write_text('eula=true\n')
(server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=29649\nonline-mode=false\nenforce-secure-profile=false\nlevel-name=Sample\nlevel-seed=19305\nlevel-type=minecraft:flat\ngenerate-structures=false\ngamemode=survival\nview-distance=5\nsimulation-distance=5\ndifficulty=normal\nspawn-protection=0\n')
procs=[];screens={};files=[]
def start(argv,d,name,env=None):
 files.append(name)
 if count==5 and name!="server" and len(os.sched_getaffinity(0))>=4:argv=["nice","-n","8","taskset","-c",",".join(map(str,sorted(os.sched_getaffinity(0))[1:]))]+argv
 p=sp.Popen(argv,cwd=d,env=env,stdin=sp.PIPE,stdout=open('work/'+name,'w'),stderr=sp.STDOUT,text=True);procs.append(p);return p
def log(n):return P('work/'+n).read_text(errors='replace')
def cmd(c):sv.stdin.write(c+'\n');sv.stdin.flush()
def boot(name):
 p=start(['java','-Dcheck.players='+str(count),'-Xms1536M','-Xmx3G','-XX:+UseG1GC','-XX:MaxGCPauseMillis=30','-XX:ActiveProcessorCount=3',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],server,name)
 waitfor(lambda:'Done (' in log(name),450,'world boot',(p,));return p
def stop():
 cmd('stop');assert sv.wait(timeout=150)==0
def connect(i,name):
 d=game if i==0 else root/('secondary'+str(i))
 env=dict(os.environ,DISPLAY=':'+str(94+i),LIBGL_ALWAYS_SOFTWARE='1',LP_NUM_THREADS='1',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5')
 if i not in screens:screens[i]=start(['Xvfb',env['DISPLAY'],'-screen','0','1280x720x24','-ac','-nolisten','tcp'],d,'display'+str(i))
 args=[x for x in launcher(root,d) if not x.startswith('-Disekai.')]
 user=users[i];args[args.index('--username')+1]=user;args[args.index('--uuid')+1]=uuid.uuid3(uuid.NAMESPACE_DNS,user).hex
 if solo:
  j=args.index('--quickPlayMultiplayer');args[j:j+2]=['--quickPlaySingleplayer','Sample']
 if mode=='delay':args=[x.replace('127.0.0.1:29649','127.0.0.1:29679') for x in args]
 if count==5:args[1:1]=['-XX:+UseStringDeduplication','-XX:MinHeapFreeRatio=10','-XX:MaxHeapFreeRatio=20','-XX:G1PeriodicGCInterval=5000']
 cl=start(args,d,name,env)
 def ui(*a):return sp.check_output(['xdotool',*a],env=env,text=True,timeout=20)
 def key(k):ui('keydown',k);time.sleep(.88);ui('keyup',k)
 if solo:
  for attempt in range(65):
   time.sleep(3)
   logtext=log(name)
   if 'OBS READY' in logtext or cl.poll()!=None:break
   state=logtext.split('OBS SCREEN ')[-1]
   scene=state.splitlines()[0] if state else ''
   if scene=='TitleScreen' and attempt>22:
    for entry in state.splitlines():
     if 'OBS BUTTON Singleplayer ' in entry:
      x,y=map(int,entry.split()[-2:]);ui('mousemove',str(2*x+40),str(2*y+16),'click','1');time.sleep(2)
   if scene=='SelectWorldScreen' and attempt>22:
    ui('mousemove','640','135','click','--repeat','2','--delay','80','1');time.sleep(2)
   if 'experimental' in state.lower() and 'OBS BUTTON Proceed ' in state:
    entry=next(l for l in state.splitlines() if 'OBS BUTTON Proceed ' in l)
    x,y=map(int,entry.split()[-2:]);ui('mousemove',str(2*x+30),str(2*y+16),'click','1');time.sleep(3)
 waitfor(lambda:'OBS READY' in log(name),480,'login '+name,(cl,))
 win=ui('search','--onlyvisible','--name','Minecraft').splitlines()[-1];ui('windowfocus','--sync',win)
 key('n');waitfor(lambda:'OBS HOME' in log(name),45,'home '+name,(cl,))
 shutil.copy2(d/'samples/home.png',out/(name+'.png'))
 time.sleep(2)
 key('Escape');time.sleep(3)
 history=[x.split('OBS SCREEN ')[1] for x in log(name).splitlines() if 'OBS SCREEN ' in x]
 print('AFTER HOLD',name,history[-6:],flush=True)
 assert history[history.index("PactAtlas"):] == ["PactAtlas","NONE"],history[-6:]
 assert 'OBS OPEN ECHO' not in log(name),'open hotkey typed into query'
 waitfor(lambda:'OBS CLOSED' in log(name),15,'exit '+name,(cl,))
 print('REAL MENU PASS',name,flush=True)
 return cl
users=['ShieldQA','OtherQA','StoneQA','WindQA','StarQA']
try:
 sv=boot('server')
 cmd('gamerule doDaylightCycle false');cmd('time set noon');cmd('gamerule doImmediateRespawn true')
 if mode=='delay':
  proxy=start(['python','netqa/latency.py'],'.','latency')
  waitfor(lambda:'READY' in log('latency'),10,'loopback delay',(proxy,))
 for i in range(1,count):shutil.copytree(game,root/('secondary'+str(i)))
 players=[]
 for i in range(count):
  players.append(connect(i,users[i]))
  assert 'left the game' not in log('server')
 # Clients already exclude this logical CPU. Keep the simulation thread on it
 # to avoid competing with software rendering during cross-dimension loads.
 cpus=sorted(os.sched_getaffinity(0))
 if count==5 and len(cpus)>=4:
  threads=[]
  for d in P('/proc/'+str(sv.pid)+'/task').iterdir():
   try:
    if (d/'comm').read_text().strip()=='Server thread':threads.append(int(d.name))
   except FileNotFoundError:pass
  thread,=threads
  os.sched_setaffinity(thread,{cpus[0]})
  print('Simulation CPU',os.sched_getaffinity(thread))
 cmd('list')
 assert all(x+' joined the game' in log('server') for x in users[:count])
 cmd('give OtherQA minecraft:diamond 7')
 cmd('save-all flush')
 cmd('execute as OtherQA if entity @s[nbt={Inventory:[{id:"minecraft:diamond",Count:7b}]}] run say QA_STORED')
 waitfor(lambda:'QA_STORED' in log('server'),40,'stored inventory',(*players,sv))
 for step in range(8):
  for i in range(count):
   env=dict(os.environ,DISPLAY=':'+str(94+i))
   sp.run(['xdotool','key','n'],env=env,check=True)
  time.sleep(3)
  for i in range(count):
   env=dict(os.environ,DISPLAY=':'+str(94+i))
   sp.run(['xdotool','key','Escape'],env=env,check=True)
  time.sleep(19)
  assert 'left the game' not in log('server')
 waitfor(lambda:'OBS TPS=' in log('server'),45,'real tick samples',(*players,sv))
 (server/'start-qa').touch()
 waitfor(lambda:'OBS COMBAT PASS' in log('server') or 'left the game' in log('server'),650,'eight arena windows',(*players,sv))
 assert 'OBS COMBAT PASS' in log('server') and 'left the game' not in log('server')
 stop()
 import re
 menu,arena=log('server').split('OBS BOSS START',1)
 for label,part, minimum in [('menu',menu,2),('boss',arena,8)]:
  rows=[tuple(map(float,m)) for m in re.findall(r'OBS TPS=([0-9.]+) p95=([0-9.]+) p99=([0-9.]+)',part)]
  print('PERFORMANCE',label,rows)
  assert len(rows)>=minimum and all(t>=19.9 and p<40 for t,p,_ in rows),label+' outside budget'
finally:
 for p in reversed(procs):
  if p.poll()==None:p.terminate()
 for p in reversed(procs):
  try:p.wait(timeout=15)
  except sp.TimeoutExpired:p.kill()
 for f in files:
  lines=log(f).splitlines()
  data=[s.split('OBS ')[-1] for s in lines if 'OBS ' in s]
  (out/(f+'.txt')).write_text('\n'.join(data))
  print(f,'screens',[s for s in data if s.startswith(('SCREEN ','LABEL ','BUTTON '))][-16:])
  if f=='server':print('SESSION',data);print([s[:155] for s in lines if any(y in s for y in ['LiveTicks','Exception','AssertionError','lost connection'])][-12:])
  stats=[s for s in data if s.startswith("SAMPLE ")];print(f,"network",stats[:1],stats[-1:])
  print(f,len(data),[s[:106] for s in data if 'FPS' in s][:2],data[-1:] if data else [s[:120] for s in lines if any(y in s for y in ['ERROR','Exception','lost connection','joined the game'])][-4:])
