"""One exact baseline/candidate trial: 5 minutes warmup, 10 minutes measured.
The paired workflow uses same runner, same renderer, seed and settings.
CI software OpenGL is not evidence of physical GPU FPS.
"""
import os,sys,subprocess as sp,shutil,zipfile,time
from pathlib import Path as P
from hashlib import sha256
assert os.environ.get('GITHUB_ACTIONS')=='true'
assert os.environ.get('GITHUB_REF')=='refs/heads/qa/ultimate-major-0.3.49'
scene,which=sys.argv[1:];assert scene in ('island','menu','tower','boss') and which in ('A','B')
sys.path.insert(0,'v2/visual0331')
from client_qa import launcher,waitfor,FORGE
root=P.cwd();client=(root/'work/client').resolve();server=(root/'work/qa/Server').resolve();game=client/'overrides'
out=(root/'work/evidence').resolve();out.mkdir()
jar=next((game/'mods').glob('Isekai-*.jar'));sj=server/'mods'/jar.name
assert jar.read_bytes()==sj.read_bytes()==(root/'work/exact.jar').read_bytes()
print('MATCHED INPUT',scene,which,jar.name,sha256(jar.read_bytes()).hexdigest(),flush=True)
for d in (jar.parent,sj.parent):
 for f in (root/'work/deps').glob('*.jar'):
  if not (d/f.name).exists():shutil.copy2(f,d/f.name)
forge=client/'libraries/net/minecraftforge/forge'/FORGE/('forge-'+FORGE+'-client.jar')
cp=os.pathsep.join(map(str,[jar,forge,*[x for x in (client/'libraries').rglob('*.jar') if not any(t in x.name for t in ('-slim','-extra','installertools'))]]))
classes=root/'work/matched-classes';classes.mkdir()
sp.run(['java','-jar',str(root/'work/ecj.jar'),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),'qa/ultimate/MatchedPerfServer.java','qa/ultimate/MatchedPerfClient.java'],check=True)
for dst,glob in ((sj,'MatchedPerfServer*.class'),(jar,'MatchedPerfClient*.class')):
 with zipfile.ZipFile(dst,'a') as z:
  for f in classes.rglob(glob):
   n=f.relative_to(classes).as_posix();assert n not in z.namelist();z.write(f,n)
assert not (server/'Sample').exists()
(server/'eula.txt').write_text('eula=true\n')
(server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=29649\nonline-mode=false\nenforce-secure-profile=false\nlevel-name=Sample\nlevel-seed=19305\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=normal\ngamemode=survival\nspawn-protection=0\nview-distance=5\nsimulation-distance=5\n')
(game/'options.txt').write_text('version:3465\nfullscreen:false\npauseOnLostFocus:false\nrenderDistance:5\nsimulationDistance:5\nmaxFps:260\nenableVsync:false\nguiScale:2\nsoundCategory_master:0.0\nsoundCategory_music:0.0\nonboardAccessibility:false\nskipMultiplayerWarning:true\njoinedFirstServer:true\ntutorialStep:none\n')
procs=[];metadata=[]
def note(s):
 metadata.append(s);print(s,flush=True)
note('MATCHED SETTINGS launch JDK17 Forge '+FORGE+' seed=19305 view=5 simulation=5 1280x720 maxFPS=260 vsync=false')
note('MATCHED INPUT '+scene+' '+which+' '+jar.name+' '+sha256((root/'work/exact.jar').read_bytes()).hexdigest())
cpu=next((x.split(':',1)[1].strip() for x in P('/proc/cpuinfo').read_text().splitlines() if x.startswith('model name')),'unknown')
note('MATCHED HOST '+cpu+' cores='+str(len(os.sched_getaffinity(0)))+' '+P('/proc/meminfo').read_text().splitlines()[0])
def start(argv,d,log,env=None):
 with (root/'work'/log).open('w') as f:p=sp.Popen(argv,cwd=d,env=env,stdin=sp.PIPE,stdout=f,stderr=sp.STDOUT,text=True)
 procs.append(p);return p
def log(n):return (root/'work'/n).read_text(errors='replace')
def check():
 assert all(p.poll() is None for p in procs)
 s=log('matched-server.log');c=log('matched-client.log')
 assert not any(x in s+c for x in ('AssertionError','Exception in server tick loop','Crash report saved to','lost connection')),s[-1000:]+c[-1000:]
 return c
try:
 t=time.monotonic()
 sv=start(['java','-Disekai.matchedScene='+scene,'-Xmx3G','-XX:ActiveProcessorCount=3',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],server,'matched-server.log')
 waitfor(lambda:'Done (' in log('matched-server.log'),450,'server boot',(sv,))
 note('MATCHED COLD serverSeconds '+str(time.monotonic()-t))
 sv.stdin.write('gamerule doDaylightCycle false\ntime set noon\nweather clear\n');sv.stdin.flush()
 args=[x for x in launcher(client,game) if not x.startswith('-Disekai.')]
 args[1:1]=['-Disekai.matchedScene='+scene]
 t=time.monotonic()
 cl=start(args,game,'matched-client.log',dict(os.environ,LIBGL_ALWAYS_SOFTWARE='1',LP_NUM_THREADS='2',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5'))
 waitfor(lambda:'MATCHED READY' in check(),480,'graphical scene',(sv,cl))
 note('MATCHED COLD clientSeconds '+str(time.monotonic()-t))
 if scene=='menu':
  def ui(*a):return sp.check_output(['xdotool',*a],text=True,timeout=20)
  win=ui('search','--onlyvisible','--name','Minecraft').splitlines()[-1];ui('windowfocus','--sync',win)
  end=time.monotonic()+950
  while 'MATCHED RESULT' not in check() and time.monotonic()<end:
   ui('key','n');time.sleep(10);ui('key','Escape');time.sleep(10)
  assert 'MATCHED RESULT' in check()
 else:waitfor(lambda:'MATCHED RESULT' in check(),960,'900s warm and measured',(sv,cl))
 if scene=='boss':
  rows=[x for x in log('matched-server.log').splitlines() if 'MATCHED BOSS' in x]
  assert len(rows)>=10 and 'paid=' in rows[-1],rows[-3:]
 sv.stdin.write('stop\n');sv.stdin.flush();assert sv.wait(timeout=150)==0
finally:
 for p in reversed(procs):
  if p.poll() is None:p.terminate()
 for p in reversed(procs):
  try:p.wait(timeout=15)
  except sp.TimeoutExpired:p.kill();p.wait()
 evidence=list(metadata)
 for n in ('matched-server.log','matched-client.log'):
  if (root/'work'/n).exists():evidence.extend(x for x in log(n).splitlines() if 'MATCHED ' in x or 'AssertionError' in x)
 print('\n'.join(evidence)[-8000:],flush=True)
 (out/f'{scene}-{which}.txt').write_text('\n'.join(evidence))
