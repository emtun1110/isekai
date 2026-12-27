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
(game/'options.txt').write_text('version:3465\nfullscreen:false\npauseOnLostFocus:false\nrenderDistance:5\nsimulationDistance:5\ngraphicsMode:0\nmaxFps:30\nenableVsync:false\nguiScale:2\nsoundCategory_master:0.0\nsoundCategory_music:0.0\nonboardAccessibility:false\nskipMultiplayerWarning:true\njoinedFirstServer:true\ntutorialStep:none\n')
(server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=29649\nonline-mode=false\nenforce-secure-profile=false\nlevel-name=TestWorld\nlevel-type=minecraft:flat\ngenerate-structures=false\ngamemode=survival\nview-distance=5\nsimulation-distance=5\ndifficulty=peaceful\n')
(server/'eula.txt').write_text('eula=true\n')
env=dict(os.environ,DISPLAY=':91',LIBGL_ALWAYS_SOFTWARE='1',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5')
def start(cmd,cwd,name):
 return sp.Popen(cmd,cwd=cwd,env=env,stdin=sp.PIPE,stdout=(out/name).open('w'),stderr=sp.STDOUT,text=True)
def logs(n):return (out/n).read_text(errors='replace')
x=start(['Xvfb',':91','-screen','0','1280x720x24','-ac','-nolisten','tcp'],game,'x.log')
sv=start(['java','-Xmx2G','-XX:ActiveProcessorCount=3',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],server,'server.log')
waitfor(lambda:'Done (' in logs('server.log'),430,'server ready',(sv,))
cmd=[a for a in launcher(game.parent,game) if not a.startswith('-Disekai.')]
if mode=='single':
 sv.communicate('stop\n',timeout=100)
 (game/'saves').mkdir(exist_ok=True)
 shutil.copytree(server/'TestWorld',game/'saves/TestWorld')
 i=cmd.index('--quickPlayMultiplayer')
 cmd[i:i+2]=['--quickPlaySingleplayer','TestWorld']
mon=start(['inotifywait','-mq','-e','access,modify','--format','%f %e',cfg],game,'events.log')
sp.run(['javac','-d','.','v2/visual0331/Observe.java'],check=True)
Path("manifest").write_text("Premain-Class: Observe\n")
sp.run(['jar','cfm','observer.jar','manifest','Observe.class'],check=True)
cmd.insert(1,'-javaagent:'+str(Path("observer.jar").resolve()))
cl=start(cmd,game,'client.log')
def shot(n):
 sp.run(['import','-window','root',out/(n+'.png')],env=env,timeout=15)
try:
 def key(k):
  sp.run(['xdotool','key','--clearmodifiers','--delay','180',k],env=env)
 def focus():
  w=sp.check_output(['xdotool','search','--onlyvisible','--name','Minecraft'],env=env,text=True).splitlines()[-1]
  sp.run(['xdotool','windowfocus','--sync',w],env=env,timeout=8)
 def ready():return 'Time from main menu to in-game' in logs('client.log') or 'Loaded 88 advancements' in logs('client.log')
 for i in range(70):
  if ready():break
  assert cl.poll()==None
  time.sleep(5)
  if i in (20,30,40,50) and not ready():
   shot('load'+str(i))
   print(logs('client.log')[-550:])
   if mode=='single' and 'Starting integrated server' not in logs('client.log'):
    focus();key('Tab');key('Return')
 assert ready()
 print('LOGIN PASS',mode)
 time.sleep(20)
 focus()
 shot(mode)
 for k in ['n','alt+v','apostrophe']:
  key(k);time.sleep(5);shot(k);key('Escape');time.sleep(3)
 print('NATURAL READS',sorted(set(l for l in logs('events.log').splitlines() if l.startswith('isekai-'))))
 (game/'inspect.now').touch()
 time.sleep(6)
 print('RUNTIME', [l for l in logs('client.log').splitlines() if 'INSPECT ' in l])
 mon.terminate();mon.wait()
 print('CONFIG ACCESS',sorted(set(l for l in logs('events.log').splitlines() if l.startswith('isekai-'))))
 verify('loaded')
 print('SESSION',mode,[l[:180] for l in logs('client.log').splitlines() if any(k in l for k in ['Starting integrated','joined the game','Connecting to','Loaded 0 advancements','world load','Loaded 1 advancements'])][-10:])
 print('CONFIG ERRORS',[l[:180] for l in logs('client.log').splitlines() if '.properties' in l and 'ERROR' in l][-6:])
 sp.run(['xdotool','key','Escape'],env=env)
 time.sleep(3);shot('pause')
finally:
 if cl.poll()==None:shot('final');cl.terminate()
 if sv.poll()==None:sv.communicate('stop\n',timeout=100)
 x.terminate()
