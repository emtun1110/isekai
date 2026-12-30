"""Actual graphical Forge survival movement through physically generated Tân làng.
Only the start placement, constructed fixture village and tool grant are synthetic.
All subsequent movement uses native input/collision; no teleport on the route.
"""
from pathlib import Path
import os,sys,subprocess as sp,shutil,zipfile,time,uuid
from hashlib import sha256
assert os.environ.get('GITHUB_ACTIONS')=='true'
assert os.environ.get('GITHUB_REF')=='refs/heads/qa/ultimate-major-0.3.49'
root=Path.cwd();duo=os.environ.get('ISEKAI_WALK_DUO')=='1'
server=root/'work/qa/Server';client=root/'work/client';game=client/'overrides'
out=root/'work/evidence';out.mkdir()
sys.path.insert(0,str(root/'v2/visual0331'))
from client_qa import launcher,waitfor,FORGE
name='Isekai-'+os.environ['ISEKAI_QA_BASE']+'.jar'
a=server/'mods'/name;b=game/'mods'/name
assert a.read_bytes()==b.read_bytes()==(root/'work/exact.jar').read_bytes()
print('EXACT MAYA WALK',sha256(a.read_bytes()).hexdigest(),flush=True)
for d in (a.parent,b.parent):
 for f in (root/'work/deps').glob('*.jar'):
  if not (d/f.name).exists():shutil.copy2(f,d/f.name)
forge=client/'libraries/net/minecraftforge/forge'/FORGE/('forge-'+FORGE+'-client.jar')
cp=os.pathsep.join(map(str,[a,forge,*[x for x in (client/'libraries').rglob('*.jar') if not any(t in x.name for t in ('-slim','-extra','installertools'))]]))
classes=root/'work/maya-walk';classes.mkdir()
sp.run(['java','-jar',str(root/'work/ecj.jar'),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),'qa/ultimate/MayaWalkServer.java','qa/ultimate/MayaWalkClient.java'],check=True)
for dst,glob in ((a,'MayaWalkServer*.class'),(b,'MayaWalkClient*.class')):
 with zipfile.ZipFile(dst,'a') as z:
  for f in classes.rglob(glob):
   n=f.relative_to(classes).as_posix();assert n not in z.namelist();z.write(f,n)
assert not (server/'WalkWorld').exists()
(server/'eula.txt').write_text('eula=true\n')
(server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=29649\nonline-mode=false\nenforce-secure-profile=false\nlevel-name=WalkWorld\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=normal\ngamemode=survival\nview-distance=5\nsimulation-distance=5\n')
(game/'options.txt').write_text('version:3465\nfullscreen:false\npauseOnLostFocus:false\nrenderDistance:5\nsimulationDistance:5\nmaxFps:30\nenableVsync:false\nguiScale:2\nsoundCategory_master:0.0\nsoundCategory_music:0.0\nonboardAccessibility:false\nskipMultiplayerWarning:true\njoinedFirstServer:true\ntutorialStep:none\n')
procs=[]
def start(argv,work,log,env=None):
 with (root/'work'/log).open('w') as f:
  p=sp.Popen(argv,cwd=work,env=env,stdin=sp.PIPE,stdout=f,stderr=sp.STDOUT,text=True)
 procs.append(p);return p
def s_log():return (root/'work/maya-walk-server.log').read_text(errors='replace')
try:
 sv=start(['java','-Disekai.ultimateWalkServer=true','-Disekai.ultimateWalkDuo='+str(duo).lower(),'-Xmx3G','-XX:ActiveProcessorCount=3',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],server,'maya-walk-server.log')
 waitfor(lambda:'Done (' in s_log(),450,'village world boot',(sv,))
 sv.stdin.write('gamerule doDaylightCycle false\ntime set midnight\nweather rain\n');sv.stdin.flush()
 owner_client=None
 env=dict(os.environ,LIBGL_ALWAYS_SOFTWARE='1',ALSOFT_DRIVERS='null')
 if duo:
  helper=client/'helper';shutil.copytree(game,helper)
  cmd=[x for x in launcher(client,game) if not x.startswith('-Disekai.')]
  owner_client=start(cmd,game,'maya-walk-owner.log',env)
  waitfor(lambda:'ShieldQA joined the game' in s_log(),480,'actual owner login',(sv,owner_client))
  cmd=[x for x in launcher(client,helper) if not x.startswith('-Disekai.')]
  cmd[cmd.index('--username')+1]='OtherQA';cmd[cmd.index('--uuid')+1]=uuid.uuid3(uuid.NAMESPACE_DNS,'OtherQA').hex
  cmd[1:1]=['-Disekai.ultimateWalkPlan='+str(server/'walk-plan.tsv')]
  cl=start(cmd,helper,'maya-walk-client.log',env)
  waitfor(lambda:'MAYA WALK SITE 4' in s_log(),480,'actual helper begins',(sv,cl,owner_client))
  owner_client.terminate();owner_client.wait(timeout=25)
  waitfor(lambda:'ShieldQA lost connection' in s_log(),45,'actual owner disconnect',(sv,cl))
 else:
  cmd=[x for x in launcher(client,game) if not x.startswith('-Disekai.')]
  cmd[1:1]=['-Disekai.ultimateWalkPlan='+str(server/'walk-plan.tsv')]
  cl=start(cmd,game,'maya-walk-client.log',env)
 def done():
  s=s_log()
  if duo:s='\n'.join(x for x in s.splitlines() if 'ShieldQA lost connection' not in x)
  assert not any(x in s for x in ('AssertionError','Exception in server tick loop','Crash report saved to','lost connection')),s[-3000:]
  return 'MAYA WALK PASS' in s
 waitfor(done,800,'real survival walk',(sv,cl))
 sv.stdin.write('stop\n');sv.stdin.flush();assert sv.wait(timeout=150)==0
 assert 'All dimensions are saved' in s_log()
finally:
 for p in reversed(procs):
  if p.poll() is None:p.terminate()
 for p in reversed(procs):
  try:p.wait(timeout=15)
  except sp.TimeoutExpired:p.kill();p.wait()
 if (root/'work/maya-walk-server.log').exists():
  evidence='\n'.join(x for x in s_log().splitlines() if any(y in x for y in ('MAYA WALK','AssertionError','Exception in server tick loop','weather','time to')))
  print(evidence[-5000:],flush=True)
  (out/'maya-walk.txt').write_text(evidence)
