import os,sys,subprocess as sp,shutil,zipfile,uuid,time,hashlib
from pathlib import Path as P
sys.path.insert(0,'v2/visual0331')
from client_qa import launcher,waitfor,FORGE
mode=sys.argv[1];solo=mode=='solo'
root=P('work/client').resolve();server=P('work/qa/Server').resolve();out=P('work/evidence').resolve();out.mkdir()
game=root/'overrides'
for d in (game,server):
 for f in P('work/deps').glob('*.jar'):shutil.copy2(f,d/'mods'/f.name)
jar=game/'mods/Isekai-0.3.41.jar'
assert jar.read_bytes()==(server/'mods'/jar.name).read_bytes()
print('ACTUAL JAR',hashlib.sha256(jar.read_bytes()).hexdigest())
lib=root/'libraries';forge=lib/'net/minecraftforge/forge'/FORGE/('forge-'+FORGE+'-client.jar')
cp=os.pathsep.join(map(str,[jar,forge,*[x for x in lib.rglob('*.jar') if not any(t in x.name for t in ('-slim','-extra','installertools'))]]))
sp.run(['javac','-proc:none','-cp',cp,'-d','work/classes','checks/Observe.java','checks/LiveTicks.java'],check=True)
with zipfile.ZipFile(server/'mods'/jar.name,'a') as z:z.write('work/classes/vn/isekai/LiveTicks.class','vn/isekai/LiveTicks.class')
with zipfile.ZipFile(jar,'a') as z:
 for f in P('work/classes').rglob('Observe*.class'):z.write(f,f.relative_to('work/classes').as_posix())
(game/'options.txt').write_text('version:3465\nfullscreen:false\npauseOnLostFocus:false\nrenderDistance:5\nsimulationDistance:5\nmaxFps:40\nenableVsync:false\nguiScale:2\nsoundCategory_master:0.0\nsoundCategory_music:0.0\nonboardAccessibility:false\nskipMultiplayerWarning:true\njoinedFirstServer:true\ntutorialStep:none\n')
(server/'eula.txt').write_text('eula=true\n')
(server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=29649\nonline-mode=false\nenforce-secure-profile=false\nlevel-name=Sample\nlevel-seed=19305\nlevel-type=minecraft:flat\ngenerate-structures=false\ngamemode=survival\nview-distance=5\nsimulation-distance=5\ndifficulty=normal\nspawn-protection=0\n')
procs=[];screens={};files=[]
def start(argv,d,name,env=None):
 files.append(name)
 p=sp.Popen(argv,cwd=d,env=env,stdin=sp.PIPE,stdout=open('work/'+name,'w'),stderr=sp.STDOUT,text=True);procs.append(p);return p
def log(n):return P('work/'+n).read_text(errors='replace')
def cmd(c):sv.stdin.write(c+'\n');sv.stdin.flush()
def boot(name):
 p=start(['java','-Xmx3G','-XX:ActiveProcessorCount=3',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],server,name)
 waitfor(lambda:'Done (' in log(name),450,'world boot',(p,));return p
def stop():
 cmd('stop');assert sv.wait(timeout=150)==0
def connect(i,name):
 d=game if i==0 else root/'secondary'
 env=dict(os.environ,DISPLAY=':'+str(94+i),LIBGL_ALWAYS_SOFTWARE='1',LP_NUM_THREADS='2',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5')
 if i not in screens:screens[i]=start(['Xvfb',env['DISPLAY'],'-screen','0','1280x720x24','-ac','-nolisten','tcp'],d,'display'+str(i))
 args=[x for x in launcher(root,d) if not x.startswith('-Disekai.')]
 user=['ShieldQA','OtherQA'][i];args[args.index('--username')+1]=user;args[args.index('--uuid')+1]=uuid.uuid3(uuid.NAMESPACE_DNS,user).hex
 if solo:
  j=args.index('--quickPlayMultiplayer');args[j:j+2]=['--quickPlaySingleplayer','Sample']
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
 waitfor(lambda:'OBS READY' in log(name),75 if solo else 235,'login '+name,(cl,))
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
try:
 sv=boot('server')
 cmd('gamerule doDaylightCycle false');cmd('time set noon');cmd('gamerule doImmediateRespawn true')
 if solo:
  stop();shutil.copytree(server/'Sample',game/'saves/Sample')
  a=connect(0,'solo')
  waitfor(lambda:'OBS FPS' in log('solo'),240,'world frames',(a,))
  assert 'Starting integrated minecraft server' in log('solo')
 else:
  shutil.copytree(game,root/'secondary')
  a=connect(0,'first');b=connect(1,'second')
  assert all(x+' joined the game' in log('server') for x in ['ShieldQA','OtherQA'])
  cmd('kill OtherQA');time.sleep(12);cmd('give OtherQA minecraft:diamond 7');cmd('save-all flush')
  time.sleep(5)
  cmd('execute as OtherQA if entity @s[nbt={Inventory:[{id:"minecraft:diamond",Count:7b}]}] run say QA_STORED')
  waitfor(lambda:'QA_STORED' in log('server'),30,'stored inventory',(a,b,sv))
  for i in range(90):
   time.sleep(20)
   assert all(x.poll()==None for x in [a,b,sv]) and 'left the game' not in log('server')
  stop()
  for cl in (a,b):
   if cl.poll()==None:cl.terminate();cl.wait(timeout=45)
  sv=boot('restart');b=connect(1,'rejoined')
  cmd('execute as OtherQA if entity @s[nbt={Inventory:[{id:"minecraft:diamond",Count:7b}]}] run say QA_PRESERVED')
  waitfor(lambda:'QA_PRESERVED' in log('restart'),30,'inventory after restart',(b,sv))
  print('RESPAWN AND RESTART INVENTORY PASS')
  stop()
finally:
 for p in reversed(procs):
  if p.poll()==None:p.terminate()
 for p in reversed(procs):
  try:p.wait(timeout=15)
  except sp.TimeoutExpired:p.kill()
 for f in files:
  lines=log(f).splitlines()
  for index,line in enumerate(lines):
   if 'Caused by:' in line and 'NullPointerException' in line:
    print('CLIENT FAULT',f,line[:320],[frame.strip()[:150] for frame in lines[index+1:index+6] if frame.strip().startswith('at ')])
    break
  data=[s.split('OBS ')[-1] for s in lines if 'OBS ' in s]
  (out/(f+'.txt')).write_text('\n'.join(data))
  print(f,'screens',[s for s in data if s.startswith(('SCREEN ','LABEL ','BUTTON '))][-16:])
  if f=='server':print('SESSION',data)
  stats=[s for s in data if s.startswith("SAMPLE ")];print(f,"network",stats[:1],stats[-1:])
  print(f,len(data),[s[:106] for s in data if 'FPS' in s][:2],data[-1:] if data else [s[:120] for s in lines if any(y in s for y in ['ERROR','Exception','lost connection','joined the game'])][-4:])
