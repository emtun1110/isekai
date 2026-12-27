from client_qa import launcher,waitfor,FORGE
from pathlib import Path
import subprocess as sp, os,sys,time,shutil,base64
mode=sys.argv[1]
game=Path('work/client/overrides').resolve()
server=Path('work/qa/Server').resolve()
out=Path('evidence').resolve()
cfg=game/'config'
defs=list(Path('v2/client-defaults').glob('*.properties'))
assert len(defs)==6
def verify(label):
 for f in defs:
  b=(cfg/f.name).read_bytes()
  (out/(label+'-'+f.name)).write_bytes(b)
  def pairs(data):return dict(l.split('=',1) for l in data.decode('latin1').splitlines() if '=' in l and not l.startswith('#'))
  real,goal=pairs(b),pairs(f.read_bytes())
  assert goal.items() <= real.items()
  print(label,f.name,len(goal),'differences',[(k,v,real.get(k)) for k,v in goal.items() if real.get(k)!=v])
verify('pack')
for j in Path('work/deps').glob('*.jar'):
 for d in [game,server]:shutil.copy2(j,d/'mods'/j.name)
bat=Path('staging/CAP-NHAT-CLIENT.bat').read_bytes()
Path('updater.jar').write_bytes(base64.b64decode(b''.join(l[7:] for l in bat.splitlines() if l.startswith(b'::DATA '))))
for f in defs:(cfg/f.name).write_text('mode=999\ncustom=false\n')
Path('Apply.java').write_text('import java.nio.file.*; class Apply{public static void main(String[] a)throws Exception{Update.clientDefaults(Path.of(a[0]).toRealPath());}}')
sp.run(['javac','-cp','updater.jar','Apply.java'],check=True)
sp.run(['java','-cp','.:updater.jar','Apply',game],check=True)
for f in defs:assert (cfg/f.name).read_bytes().splitlines()==f.read_bytes().splitlines()
verify('updated')
(game/'options.txt').write_text('version:3465\nfullscreen:false\npauseOnLostFocus:false\nrenderDistance:5\nsimulationDistance:5\ngraphicsMode:0\nmaxFps:15\nenableVsync:false\nguiScale:2\nsoundCategory_master:0.0\nsoundCategory_music:0.0\nonboardAccessibility:false\nskipMultiplayerWarning:true\njoinedFirstServer:true\ntutorialStep:none\n')
(server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=29649\nonline-mode=false\nenforce-secure-profile=false\nlevel-name=TestWorld\nlevel-type=minecraft:flat\ngenerate-structures=false\ngamemode=survival\nview-distance=5\nsimulation-distance=5\ndifficulty=peaceful\n')
(server/'eula.txt').write_text('eula=true\n')
env=dict(os.environ,DISPLAY=':91',LIBGL_ALWAYS_SOFTWARE='1',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5')
def start(cmd,cwd,name):
 return sp.Popen(cmd,cwd=cwd,env=env,stdin=sp.PIPE,stdout=(out/name).open('w'),stderr=sp.STDOUT,text=True)
def logs(n):return (out/n).read_text(errors='replace')
x=start(['Xvfb',':91','-screen','0','1280x720x24','-ac','-nolisten','tcp'],game,'x.log')
sv=start(['java','-Xmx2G','-XX:ActiveProcessorCount=3',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],server,'server.log')
waitfor(lambda:'Done (' in logs('server.log'),430,'server ready',(sv,))
import uuid
games=[game,game.parent/'second']
shutil.copytree(game,games[1],ignore=shutil.ignore_patterns('ISEKAI-config-original'))
cfg=games[1]/'config'
for f in defs:(cfg/f.name).write_text('mode=2\nsize=2\nside=left\ncustom=false\npin=3\n')
bat=Path('staging/CAP-NHAT-BOTH.bat').read_bytes()
Path('both.jar').write_bytes(base64.b64decode(b''.join(l[7:] for l in bat.splitlines() if l.startswith(b'::DATA '))))
sp.run(['java','-cp','.:both.jar','Apply',games[1]],check=True)
verify('second-updated')
sp.run(['javac','-d','.','v2/visual0331/Observe.java'],check=True)
Path("manifest").write_text("Premain-Class: Observe\n")
sp.run(['jar','cfm','observer.jar','manifest','Observe.class'],check=True)
names=['ShieldQA','IslandQA']
envs=[dict(env,DISPLAY=':'+str(i),LP_NUM_THREADS='2') for i in [91,92]]
clients=[]
def spawn(i,args,log):
 return sp.Popen(args,cwd=games[i],env=envs[i],stdout=(out/log).open('w'),stderr=sp.STDOUT)
y=spawn(1,['Xvfb',':92','-screen','0','1280x720x24','-ac','-nolisten','tcp'],'y.log')
def checkplayers():
 n=len(logs('server.log'))
 sv.stdin.write('list\n');sv.stdin.flush()
 waitfor(lambda:any(all(k in l for k in names) for l in logs('server.log')[n:].splitlines()),30,'two simultaneous players',(sv,*clients))
 print('ONLINE',next(l for l in logs('server.log')[n:].splitlines() if all(k in l for k in names)))
def run(i,*args):
 return sp.check_output(args,env=envs[i],text=True,timeout=15)
def shot(i,s):
 run(i,'import','-window','root',str(out/(names[i]+'-'+s+'.png')))
import hashlib
def fingerprint(g):
 return {f.name:hashlib.sha256((g/'config'/f.name).read_bytes()).hexdigest() for f in defs}
orig=[fingerprint(g) for g in games]
baseline={}
close='''from Xlib import X,display,protocol
import sys
d=display.Display()
w=d.create_resource_object('window',int(sys.argv[1]))
ev=protocol.event.ClientMessage(window=w,client_type=d.intern_atom("WM_PROTOCOLS"),data=(32,[d.intern_atom("WM_DELETE_WINDOW"),X.CurrentTime,0,0,0]))
w.send_event(ev,event_mask=0)
d.sync()
'''
try:
 for epoch in (1,2):
  tag='-run'+str(epoch)
  offset=len(logs('server.log'))
  clients.clear()
  for i,g in enumerate(games):
   (g/'inspect.now').unlink(missing_ok=True)
   print('BEFORE',tag,names[i],fingerprint(g)==orig[i])
  for i,g in enumerate(games):
   cmd=[a for a in launcher(game.parent,g) if not a.startswith('-Disekai.')]
   cmd[cmd.index('--username')+1]=names[i]
   cmd[cmd.index('--uuid')+1]=uuid.uuid3(uuid.NAMESPACE_DNS,names[i]).hex
   cmd.insert(1,'-javaagent:'+str(Path("observer.jar").resolve()))
   clients.append(spawn(i,cmd,names[i]+tag+'.log'))
   waitfor(lambda:names[i]+' joined the game' in logs('server.log')[offset:] and 'Time from main menu to in-game' in logs(names[i]+tag+'.log'),500,'login '+names[i],(sv,*clients))
   print('IN GAME',names[i])
  checkplayers()
  time.sleep(15)
  for i in range(2):
   w=run(i,'xdotool','search','--onlyvisible','--name','Minecraft').splitlines()[-1]
   run(i,'xdotool','windowfocus','--sync',w)
   shot(i,tag+'hud')
   run(i,'xdotool','keydown','Tab')
  time.sleep(3)
  for i in range(2):
   shot(i,tag+'tab')
   run(i,'xdotool','keyup','Tab')
   run(i,'xdotool','key','--delay','200','n')
  time.sleep(6)
  for i in range(2):
   shot(i,tag+'menu')
   run(i,'xdotool','key','Escape')
   (games[i]/'inspect.now').touch()
  time.sleep(8)
  checkplayers()
  for i,g in enumerate(games):
   cfg=g/'config'
   verify(names[i]+tag)
   data=logs(names[i]+tag+'.log')
   lines=[l.split('INSPECT ')[-1] for l in data.splitlines() if 'INSPECT ' in l]
   if epoch==1: baseline[i]=lines
   else: assert baseline[i]==lines
   print('VALUES',names[i],lines)
   assert len(lines)==7 and 'Plan count=59 matches=true' in lines
   assert all((g/'ISEKAI-config-original'/f.name).read_text().startswith('mode=2\n' if i else 'mode=999\n') for f in defs)
   assert not any('ERROR' in l and 'isekai-' in l and '.properties' in l for l in data.splitlines())
  print('DUAL PASS')
  for i in range(2):
   w=run(i,'xdotool','search','--onlyvisible','--name','Minecraft').splitlines()[-1]
   run(i,'/usr/bin/python3','-c',close,w)
  for i,cl in enumerate(clients):
   code=cl.wait(timeout=120)
   print('EXIT',tag,names[i],cl.pid,code)
   assert code==0
  waitfor(lambda:all(n+' left the game' in logs('server.log')[offset:] for n in names),60,'both left',(sv,))
  pos=len(logs('server.log'))
  sv.stdin.write('list\n');sv.stdin.flush()
  waitfor(lambda:'There are 0 of a max' in logs('server.log')[pos:],30,'empty server',(sv,))
  print('EMPTY',tag,sv.pid)
  for i,g in enumerate(games):
   cfg=g/'config'
   verify(names[i]+tag+'-closed')
   print('AFTER CLOSE',tag,names[i],fingerprint(g)==orig[i])
 print('RECONNECT PASS')
finally:
 for cl in clients:
  if cl.poll()==None:cl.terminate()
 if sv.poll()==None:sv.communicate('stop\n',timeout=100)
 x.terminate();y.terminate()
