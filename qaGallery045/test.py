import os,sys,subprocess as sp,shutil,zipfile,uuid,time,hashlib
from pathlib import Path as P
sys.path.insert(0,'v2/visual0331')
from client_qa import launcher,waitfor,FORGE
mode=sys.argv[1];solo=mode=='solo';count=5 if mode=='five' else 4 if mode=='four' else 2
root=P('work/client').resolve();server=P('work/qa/Server').resolve();out=P('work/evidence').resolve();out.mkdir()
game=root/'overrides'
for d in (game,server):
 for f in P('work/deps').glob('*.jar'):shutil.copy2(f,d/'mods'/f.name)
jar=game/'mods/Isekai-0.3.45.jar'
assert jar.read_bytes()==(server/'mods'/jar.name).read_bytes()
print('ACTUAL JAR',hashlib.sha256(jar.read_bytes()).hexdigest())
lib=root/'libraries';forge=lib/'net/minecraftforge/forge'/FORGE/('forge-'+FORGE+'-client.jar')
cp=os.pathsep.join(map(str,[jar,forge,*[x for x in lib.rglob('*.jar') if not any(t in x.name for t in ('-slim','-extra','installertools'))]]))
import struct,zlib
def block(k,b):return struct.pack('>I',len(b))+k+b+struct.pack('>I',zlib.crc32(k+b))
folder=server/'config/isekai-previews';folder.mkdir(parents=True,exist_ok=True)
for i in range(1,73):
 raw=(b'\x00'+bytes([i,0,127])*256)*256
 (folder/f'{i}.png').write_bytes(bytes.fromhex("89504e470d0a1a0a")+block(b'IHDR',struct.pack('>IIBBBBB',256,256,8,2,0,0,0))+block(b'IDAT',zlib.compress(raw))+block(b'IEND',b''))
sp.run(['javac','-proc:none','-d','work/motioncheck','v2/hud/MotionClip.java','qaGallery044/MotionClipCheck.java'],check=True)
sp.run(['java','-ea','-cp','work/motioncheck','vn.isekai.MotionClipCheck','work/fixture.igm'],check=True)
motion=server/'config/isekai-motion';motion.mkdir(exist_ok=True)
IDS=(1,2,3,5,6,8,9,10,12,13,14,15,16,17,18,19,20,21,22,24,26,27,28,29,31,32,33,35,36,37,38,39,40,41,42,43,45,46,48,49,50,53,54,55,58,59,60,61,62,63,64,65,66,68,69,70,71,72)
for i in IDS[1:]:shutil.copyfile('work/fixture.igm',motion/f'{i}.igm')
sp.run(['java','-ea','-cp','work/motioncheck','vn.isekai.MotionClipCheck','work/large.igm','large'],check=True)
assert P('work/large.igm').stat().st_size>1024*1024
shutil.copyfile('work/large.igm',motion/'58.igm')
assert sum(f.stat().st_size for f in motion.glob('*.igm'))<128*1024*1024
sp.run(['javac','-proc:none','-cp',cp,'-d','work/classes','qaGallery044/GalleryTransferCheck.java','netqa/Observe.java','netqa/delay/LiveTicks.java','qaGallery044/MotionProbe.java'],check=True)
sp.run(['java','-cp',os.pathsep.join([str(P('work/classes').resolve()),cp]),'vn.isekai.GalleryTransferCheck'],check=True)
with zipfile.ZipFile(server/'mods'/jar.name,'a') as z:z.write('work/classes/vn/isekai/LiveTicks.class','vn/isekai/LiveTicks.class')
with zipfile.ZipFile(jar,'a') as z:
 for f in P('work/classes').rglob('Observe*.class'):z.write(f,f.relative_to('work/classes').as_posix())
 for f in P('work/classes').rglob('MotionProbe*.class'):z.write(f,f.relative_to('work/classes').as_posix())
(game/'options.txt').write_text('version:3465\nfullscreen:false\npauseOnLostFocus:false\nrenderDistance:5\nsimulationDistance:5\nmaxFps:40\nenableVsync:false\nguiScale:2\nsoundCategory_master:0.0\nsoundCategory_music:0.0\nonboardAccessibility:false\nskipMultiplayerWarning:true\njoinedFirstServer:true\ntutorialStep:none\n')
(server/'eula.txt').write_text('eula=true\n')
(server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=29649\nonline-mode=false\nenforce-secure-profile=false\nlevel-name=Sample\nlevel-seed=19305\nlevel-type=minecraft:flat\ngenerate-structures=false\ngamemode=survival\nview-distance=5\nsimulation-distance=5\ndifficulty=normal\nspawn-protection=0\n')
procs=[];screens={};files=[]
def start(argv,d,name,env=None):
 files.append(name)
 if count>=4 and name!="server" and len(os.sched_getaffinity(0))>=4:argv=["taskset","-c",",".join(map(str,sorted(os.sched_getaffinity(0))[1:]))]+argv
 p=sp.Popen(argv,cwd=d,env=env,stdin=sp.PIPE,stdout=open('work/'+name,'w'),stderr=sp.STDOUT,text=True);procs.append(p);return p
def log(n):return P('work/'+n).read_text(errors='replace')
def cmd(c):sv.stdin.write(c+'\n');sv.stdin.flush()
def boot(name):
 p=start(['java','-Dcheck.players='+str(count),('-Xmx2G' if count>=4 else '-Xmx3G'),'-XX:ActiveProcessorCount=3',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],server,name)
 waitfor(lambda:'Done (' in log(name),450,'world boot',(p,));return p
def stop():
 cmd('stop');assert sv.wait(timeout=150)==0
def connect(i,name):
 d=game if i==0 else root/('secondary'+str(i))
 env=dict(os.environ,DISPLAY=':'+str(94+i),LIBGL_ALWAYS_SOFTWARE='1',LP_NUM_THREADS='1',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5')
 if i not in screens:screens[i]=start(['Xvfb',env['DISPLAY'],'-screen','0','1280x720x24','-ac','-nolisten','tcp'],d,'display'+str(i))
 args=[x for x in launcher(root,d) if not x.startswith('-Disekai.')]
 args.insert(1,'-Disekai.captureTest=true')
 user=users[i];args[args.index('--username')+1]=user;args[args.index('--uuid')+1]=uuid.uuid3(uuid.NAMESPACE_DNS,user).hex
 if solo:
  j=args.index('--quickPlayMultiplayer');args[j:j+2]=['--quickPlaySingleplayer','Sample']
 if mode=='delay':args=[x.replace('127.0.0.1:29649','127.0.0.1:29679') for x in args]
 if count>=4:
  # Fit five actual graphical clients + dedicated server on the hosted runner.
  # This is a connection/sync workload, not a client FPS benchmark.
  args=[{'-Xms768M':'-Xms512M','-Xmx3G':'-Xmx2304M','-XX:ActiveProcessorCount=3':'-XX:ActiveProcessorCount=2'}.get(x,x) for x in args]
  args[1:1]=['-XX:+UseStringDeduplication','-XX:MinHeapFreeRatio=10','-XX:MaxHeapFreeRatio=20','-XX:G1PeriodicGCInterval=5000']
  print('GROUP memory before',name, P('/proc/meminfo').read_text().splitlines()[1:3],flush=True)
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
 if solo:
  stop();shutil.copytree(server/'Sample',game/'saves/Sample')
  shutil.copytree(folder,game/'config/isekai-previews',dirs_exist_ok=True);shutil.copytree(motion,game/'config/isekai-motion',dirs_exist_ok=True)
  cl=connect(0,'solo')
  waitfor(lambda:'ISEKAI portraits loaded=58' in log('solo') and 'MOTION PROBE FALLBACK 1' in log('solo'),150,'solo gallery',(cl,))
  assert 'Starting integrated minecraft server' in log('solo') and 'ISEKAI motion ready=57' in log('solo')
  assert 'ISEKAI motion playing id=58 frames=16' in log('solo')
  print('SOLO GALLERY PASS')
 else:
  if mode=='delay':
   proxy=start(['python','netqa/latency.py'],'.','latency')
   waitfor(lambda:'READY' in log('latency'),10,'loopback delay',(proxy,))
  if count>=4:
   p=game/'options.txt';p.write_text(p.read_text().replace('maxFps:40','maxFps:20'))
  for i in range(1,count):shutil.copytree(game,root/('secondary'+str(i)))
  players=[]
  for i in range(count):
   players.append(connect(i,users[i]))
   assert 'left the game' not in log('server')
  cmd('list')
  assert all(x+' joined the game' in log('server') for x in users[:count])
  cmd('give OtherQA minecraft:diamond 7')
  cmd('save-all flush')
  cmd('execute as OtherQA if entity @s[nbt={Inventory:[{id:"minecraft:diamond",Count:7b}]}] run say QA_STORED')
  waitfor(lambda:'QA_STORED' in log('server'),40,'stored inventory',(*players,sv))
  for step in range(8 if count>=4 else 4):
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
  for name in users[:count]:
   waitfor(lambda:'ISEKAI portraits loaded=58' in log(name),180 if count>=4 else 45,'all static portraits '+name,(*players,sv))
   assert 'cached=0 request=58' in log(name)
   print('ALL 58 READY',name)
   waitfor(lambda:'MOTION PROBE PLAY 58' in log(name) and 'MOTION PROBE RELEASE' in log(name) and 'MOTION PROBE FALLBACK 1' in log(name),90,'motion selected '+name,(*players,sv))
   assert 'ISEKAI motion downloaded id=58' in log(name)
   assert 'ISEKAI motion playing id=58 frames=16' in log(name)
   print('MOTION 16 FRAMES ON DEMAND PASS',name)
  assert 'ISEKAI motion ready=57' in log('server')
  for d in (game,*[root/('secondary'+str(i)) for i in range(1,count)]):
   assert (d/'isekai-motion-cache/58.igm').read_bytes()==P('work/large.igm').read_bytes()
   assert not (d/'isekai-motion-cache/36.igm').exists()
  print('MOTION UNSELECTED NOT DOWNLOADED PASS')
  print('LIVE GROUP PASS',count)
  if mode=='delay':
   proxy.terminate();proxy.wait(timeout=15)
   waitfor(lambda:all(x+' left the game' in log('server') for x in users[:2]),75,'lost link',(sv,))
   for cl in players:
    if cl.poll()==None:cl.terminate();cl.wait(timeout=30)
   proxy=start(['python','netqa/latency.py'],'.','second-link')
   waitfor(lambda:'READY' in log('second-link'),10,'second link',(proxy,))
   (root/'secondary1'/'isekai-preview-cache'/'0.rgb').write_bytes(b'corrupt')
   re=connect(1,'returned')
   cmd('execute as OtherQA if entity @s[nbt={Inventory:[{id:"minecraft:diamond",Count:7b}]}] run say QA_PRESERVED')
   waitfor(lambda:'QA_PRESERVED' in log('server'),30,'inventory after interrupted connection',(re,sv))
   waitfor(lambda:'ISEKAI portraits loaded=58' in log('returned'),45,'cache',(re,sv))
   assert 'cached=57 request=1' in log('returned')
   waitfor(lambda:'MOTION PROBE PLAY 58' in log('returned') and 'MOTION PROBE RELEASE' in log('returned') and 'MOTION PROBE FALLBACK 1' in log('returned'),90,'motion reconnect',(re,sv))
   assert 'ISEKAI motion cached id=58' in log('returned') and 'ISEKAI motion playing id=58 frames=16' in log('returned')
   print('MOTION CACHE RECONNECT PASS')
   print('DELAY AND CACHED RECONNECT PASS')
  stop()
finally:
 for p in reversed(procs):
  if p.poll()==None:p.terminate()
 for p in reversed(procs):
  try:p.wait(timeout=15)
  except sp.TimeoutExpired:p.kill()
 for f in files:
  lines=log(f).splitlines()
  print(f,[s[-135:] for s in lines if any(y in s for y in ['Portrait QA','ISEKAI portraits','Exception:','Caused by:','GallerySync','GalleryClient','FATAL'])][-7:])
  data=[s.split('OBS ')[-1] for s in lines if 'OBS ' in s]
  (out/(f+'.txt')).write_text('\n'.join(data))
  print(f,'screens',[s for s in data if s.startswith(('SCREEN ','LABEL ','BUTTON '))][-16:])
  if f=='server':print('SESSION',data)
  stats=[s for s in data if s.startswith("SAMPLE ")];print(f,"network",stats[:1],stats[-1:])
  print(f,len(data),[s[:106] for s in data if 'FPS' in s][:2],data[-1:] if data else [s[:120] for s in lines if any(y in s for y in ['ERROR','Exception','lost connection','joined the game'])][-4:])

