import os,sys,shutil,time,uuid,zipfile,subprocess as sp
from pathlib import Path as P
sys.path.insert(0,'v2/visual0331')
from client_qa import launcher,waitfor,FORGE
s=P('work/qa/Server').resolve();root=P('work/client').resolve();out=P('evidence').resolve()
a=root/'overrides';b=root/'other'
for d in [s,a]:
 for j in P('work/deps').glob('*.jar'):shutil.copy2(j,d/'mods'/j.name)
jar=s/'mods/Isekai-0.3.37.jar'
here=P('v2/private037')
files=[str(here.parent/(n+'.java')) for n in ['Update','Pair','Launcher','Sky','PrivateAssetSync']]+[str(here/(n+'.java')) for n in ['OfflineAccess','PrivateTunnel','PrivateAccessConfig','OfflineSetup','PrivateGatewayFixture']]
fixture=here/'PrivateGatewayFixture.java'
fixture.write_text(fixture.read_text().replace('Files.writeString(dest,h.invite(name).encode());','Files.writeString(dest,h.invite(name).encode());Files.writeString(Path.of("other.key"),h.invite("OtherQA").encode());').replace('29650','Integer.parseInt(a[3])'))
def run(*args):sp.run(args,check=True)
run('javac','-encoding','UTF-8','-d','work/classes',*files)
libs=root/'libraries'
forge=libs/'net/minecraftforge/forge'/FORGE/('forge-'+FORGE+'-client.jar')
cp=os.pathsep.join(map(str,[jar,forge,*[j for j in libs.rglob('*.jar') if not any(t in j.name for t in ['-extra','-slim','installertools'])]]))
run('javac','-proc:none','-cp',cp,'-d','work/probe','qa/WearProbe.java')
with zipfile.ZipFile(jar,'a') as z:z.write('work/probe/vn/isekai/WearProbe.class','vn/isekai/WearProbe.class')
(s/'config').mkdir(exist_ok=True)
(s/'defaultconfigs').mkdir(exist_ok=True)
shutil.copy('qa/lock.toml',s/'defaultconfigs/yes_steve_model-server.toml')
header=P('v2/hud/PactCosmeticPrivateProfile.java').read_text().split('String HEADER="')[1].split('"')[0].replace('\\t','\t')
(s/'config/isekai-cosmetics-private.tsv').write_text(header+'\n'+P('v2/private035/catalog.tsv').read_text().strip()+'\n')
(s/'eula.txt').write_text('eula=true\n')
(s/'server.properties').write_text('server-ip=\nserver-port=29649\nonline-mode=false\nwhite-list=false\nenforce-whitelist=false\nenforce-secure-profile=false\nlevel-name=world\nlevel-type=minecraft:flat\ngenerate-structures=false\ngamemode=survival\nview-distance=4\nsimulation-distance=4\ndifficulty=peaceful\n')
(a/'config').mkdir(exist_ok=True)
shutil.copy('qa/visual.toml',a/'config/yes_steve_model-client.toml')
(a/'options.txt').write_text('version:3465\nfullscreen:false\npauseOnLostFocus:false\nrenderDistance:4\nsimulationDistance:5\ngraphicsMode:0\nmaxFps:15\nenableVsync:false\nguiScale:2\nsoundCategory_master:0.0\nsoundCategory_music:0.0\nonboardAccessibility:false\nskipMultiplayerWarning:true\njoinedFirstServer:true\ntutorialStep:none\n')
for file in (a/'mods').glob('ysm-*.jar'):file.unlink()
(a/'config/fml.toml').write_text('earlyWindowControl=false'+chr(10))
shutil.copytree(a,b)
fx=['java','-cp','work/classes','PrivateGatewayFixture']
run(*fx,'setup',s.parent,'first.key')
def start(args,d,name,env=None):return sp.Popen(args,cwd=d,env=env,stdin=sp.PIPE,stdout=open('work/'+name,'w'),stderr=sp.STDOUT,text=True)
def log(n):return P('work/'+n).read_text(errors='replace')
sv=start(['java','-Xmx2500M','-XX:ActiveProcessorCount=3',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],s,'server')
def cmd(c):sv.stdin.write(c+'\n');sv.stdin.flush()
names=['ShieldQA','OtherQA'];clients=[];envs=[]
def ui(i,*args):return sp.check_output(args,env=envs[i],text=True,timeout=20)
def snap(i,n):ui(i,'import','-window','root',str(out/(names[i]+n+'.png')))
def stage(key):
 (s/'test-stage').write_text(key)
 waitfor(lambda:'WEAR PASS '+key in log('server') or 'WEAR FAIL' in log('server'),25,key,(sv,*clients))
 assert 'WEAR PASS '+key in log('server')
 time.sleep(4)
try:
 waitfor(lambda:'Done (' in log('server') and 'TLS gateway active' in log('server'),450,'server',(sv,))
 for i,d in enumerate([a,b]):
  bridge=start([*fx,'bridge',s.parent,['first.key','other.key'][i],str(29650+i)],'.','bridge'+str(i))
  waitfor(lambda:'FIXTURE BRIDGE READY' in log('bridge'+str(i)),25,'bridge',(bridge,))
  env=dict(os.environ,DISPLAY=':'+str(91+i),LIBGL_ALWAYS_SOFTWARE='1',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5',LP_NUM_THREADS='2')
  envs.append(env)
  start(['Xvfb',env['DISPLAY'],'-screen','0','1280x720x24','-ac','-nolisten','tcp'],d,'x'+str(i))
  argv=[x.replace('127.0.0.1:29649','127.0.0.1:'+str(29650+i)) for x in launcher(root,d) if not x.startswith('-Disekai.')]
  argv[argv.index('--username')+1]=names[i];argv[argv.index('--uuid')+1]=uuid.uuid3(uuid.NAMESPACE_DNS,names[i]).hex
  time.sleep(3)
  clients.append(start(argv,d,names[i],env))
  waitfor(lambda:names[i]+' joined the game' in log('server') and 'Time from main menu to in-game' in log(names[i]),185,'login '+names[i],(sv,*clients))
  print('joined',names[i])
  win=ui(i,'xdotool','search','--onlyvisible','--name','Minecraft').splitlines()[-1]
  ui(i,'xdotool','windowfocus','--sync',win)
 for c in ['list','time set noon','weather clear','gamerule doDaylightCycle false','fill -9 120 -9 9 120 9 minecraft:smooth_stone','tp ShieldQA 0.5 121 0.5 0 0','tp OtherQA 0.5 121 4.5 180 10','clear @a']:cmd(c)
 time.sleep(15)
 stage('before')
 snap(1,'before');stage('buy');snap(1,'purchased')
 stage('wear')
 ui(0,'xdotool','key','F5');time.sleep(1);ui(0,'xdotool','key','F5')
 time.sleep(7);snap(0,'self');snap(1,'front')
 for angle,n in [(90,'side'),(180,'back'),(0,'again')]:
  cmd('tp ShieldQA 0.5 121 0.5 '+str(angle)+' 0');time.sleep(4);snap(1,n)
 cmd('list');stage('reset');snap(1,'reset')
finally:
 print("SERVER SUMMARY",log("server")[-1700:])
 for i,p in enumerate(clients):
  try:snap(i,'final')
  except:pass
  p.terminate()
 if sv.poll()==None:cmd('stop');sv.wait(timeout=90)
 for n in ['server',*names]:
  if P('work/'+n).exists():
   lines=log(n).splitlines()
   keep=[l[:240] for l in lines if any(k in l for k in ['WEAR ','joined the game','of a max','[YSM','yes_steve_model','ERROR','Exception','disconnect','rejected','login','kicked','mismatch','channel','joined the game','ysm-core','ysm/','YesSteveModel']) and not any(k in l.lower() for k in ['invite','token','secret','password','key='])]
   (out/(n+'.txt')).write_text('\n'.join(keep))
   print(n,*keep[-10:],sep='\n')
