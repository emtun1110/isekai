"""Actual Forge dedicated server + actual modded client over the exact TLS gateway.
Synthetic invitations only, no community model files or credentials in uploaded evidence.
"""
import json,os,re,shutil,socket,struct,subprocess,sys,time,uuid
from pathlib import Path
here=Path(__file__).resolve().parent
sys.path.insert(0,str(here.parent/'visual0331'))
from client_qa import launcher,waitfor,FORGE
candidate,server,root,ecj,out,deps=map(lambda x:Path(x).resolve(),sys.argv[1:7])
out.mkdir(parents=True,exist_ok=False)
server_root=server.parent
assert not (server/'world').exists()
classes=out/'classes';classes.mkdir()
files=[str(here.parent/(n+'.java')) for n in ['Update','Pair','Launcher','Sky','PrivateAssetSync']]+[str(here/(n+'.java')) for n in ['OfflineAccess','PrivateTunnel','PrivateAccessConfig','OfflineSetup','PrivateGatewayFixture']]
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-d',str(classes),*files],check=True)
def fixture(op,dest,**kw):return subprocess.Popen(['java','-cp',str(classes),'PrivateGatewayFixture',op,str(server_root),str(dest)],**kw)
def invoke(op,dest):
 p=fixture(op,dest);assert p.wait(timeout=90)==0
oldmods=server/'mods';(oldmods/'Isekai-0.3.36.jar').unlink();shutil.copy2(candidate,oldmods/'Isekai-0.3.37.jar')
for p in deps.glob('*.jar'):shutil.copy2(p,oldmods/p.name)
game=out/'client';mods=game/'mods';mods.mkdir(parents=True)
for p in (root/'overrides/mods').glob('*.jar'):
 if not p.name.startswith('Isekai-'):shutil.copy2(p,mods/p.name)
for p in deps.glob('*.jar'):shutil.copy2(p,mods/p.name)
shutil.copy2(candidate,mods/'Isekai-0.3.37.jar')
conf=game/'config';conf.mkdir()
options='\n'.join(['version:3465','fullscreen:false','pauseOnLostFocus:false','renderDistance:4','simulationDistance:4','graphicsMode:0','maxFps:20','enableVsync:false','guiScale:2','soundCategory_master:0.0','skipMultiplayerWarning:true','joinedFirstServer:true','tutorialStep:none'])+'\n'
(game/'options.txt').write_text(options)
settings={'server-ip':'','server-port':'29649','online-mode':'false','white-list':'false','enforce-whitelist':'false','enforce-secure-profile':'false','level-name':'world','level-type':'minecraft:flat','generate-structures':'false','gamemode':'creative','view-distance':'3','simulation-distance':'3','difficulty':'peaceful'}
p=server/'server.properties';p.write_text('\n'.join(row for row in p.read_text().splitlines() if row.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
(server/'eula.txt').write_text('eula=true\n')
(server/'user_jvm_args.txt').write_text('-Xms768M\n-Xmx3G\n-XX:ActiveProcessorCount=3\n')
invite=out/'invite.private';oldinvite=out/'old.private';invoke('setup',invite)
props=dict(line.split('=',1) for line in p.read_text().splitlines() if '=' in line and not line.startswith('#'))
assert props['server-ip']=='127.0.0.1' and props['server-port']!='29649' and props['online-mode']=='false'
backend=int(props['server-port'])
def vi(n):
 b=bytearray()
 while True:
  t=n&127;n >>= 7;b.append(t|(128 if n else 0))
  if not n:return bytes(b)
def string(s):
 b=s.encode();return vi(len(b))+b
def packet(n,p):return vi(len(vi(n))+len(p))+vi(n)+p
def varint(s):
 n=0
 for bit in range(0,35,7):
  b=s.recv(1)
  if not b:raise EOFError()
  n|=(b[0]&127)<<bit
  if b[0]&128==0:return n
 raise ValueError("varint")
def read(s,n):
 b=bytearray()
 while len(b)<n:
  piece=s.recv(n-len(b))
  if not piece:raise EOFError()
  b.extend(piece)
 return bytes(b)
def raw(port,name):
 s=socket.create_connection(('127.0.0.1',port),timeout=12);s.settimeout(12)
 try:
  s.sendall(packet(0,vi(763)+string('127.0.0.1\x00FML3\x00')+struct.pack('>H',port)+vi(2))+packet(0,string(name)+b'\x00'))
  return read(s,varint(s))
 finally:s.close()
def denied(port,name):
 data=raw(port,name)
 assert data[:1]==b'\x00' and b'ISEKAI' in data,(data[:200],port,name)
def logs(path):return path.read_text(errors='replace')
def start_server(index):
 logfile=out/f'server{index}.log'
 h=logfile.open('w')
 p=subprocess.Popen(['java','@user_jvm_args.txt',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],cwd=server,stdin=subprocess.PIPE,stdout=h,stderr=subprocess.STDOUT,text=True)
 waitfor(lambda:'Done (' in logs(logfile) and 'TLS gateway active' in logs(logfile),480,'gateway server ready',(p,))
 time.sleep(10);return p,h,logfile
def run_cmd(p,cmd):
 p.stdin.write(cmd+'\n');p.stdin.flush()
def stop(sv,h):
 run_cmd(sv,'stop');assert sv.wait(timeout=90)==0;h.close()
def start_client(path,logname,display):
 (conf/'isekai-private-access-client.txt').write_text(path.read_text())
 args=launcher(root,game)
 args=[a.replace('127.0.0.1:29649','127.0.0.1:25567') for a in args if not a.startswith('-Disekai.')]
 env=dict(os.environ,DISPLAY=display,LIBGL_ALWAYS_SOFTWARE='1',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5')
 h=(out/logname).open('w');p=subprocess.Popen(args,cwd=game,env=env,stdout=h,stderr=subprocess.STDOUT)
 return p,h
xvfb=sv=cl=bridge=None;sh=ch=None
try:
 display=':'+str(90+os.getpid()%100)
 xvfb=subprocess.Popen(['Xvfb',display,'-screen','0','1280x720x24','-ac','-nolisten','tcp'],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL);time.sleep(2);assert xvfb.poll() is None
 sv,sh,slog=start_server(1)
 denied(backend,'ShieldQA');print('NATIVE DIRECT LOGIN DENIED',flush=True)
 bridge=fixture('bridge',invite,stdin=subprocess.PIPE,stdout=subprocess.PIPE,text=True)
 assert 'FIXTURE BRIDGE READY' in bridge.stdout.readline()
 denied(29650,'OtherQA');print('NATIVE AUTHENTICATED PEER NAME SPOOF DENIED',flush=True)
 bridge.stdin.close();assert bridge.wait(timeout=15)==0;bridge=None
 cl,ch=start_client(invite,'client1.log',display)
 waitfor(lambda:'ShieldQA joined the game' in logs(slog),420,'authorized actual client joined',(sv,cl,xvfb))
 run_cmd(sv,'give ShieldQA minecraft:diamond 3')
 waitfor(lambda:'Gave 3' in logs(slog),15,'inventory fixture',(sv,cl))
 print('NATIVE AUTHORIZED FORGE CLIENT JOINED',flush=True)
 cl.terminate();cl.wait(timeout=30);ch.close();cl=None;ch=None
 stop(sv,sh);sv=None;sh=None
 shutil.copy2(invite,oldinvite);invoke('rotate',invite)
 sv,sh,slog=start_server(2)
 bridge=fixture('bridge',oldinvite,stdin=subprocess.PIPE,stdout=subprocess.PIPE,text=True)
 assert 'FIXTURE BRIDGE READY' in bridge.stdout.readline()
 try:
  raw(29650,'ShieldQA');raise AssertionError('revoked credential forwarded')
 except (EOFError,ConnectionResetError,BrokenPipeError):pass
 bridge.stdin.close();assert bridge.wait(timeout=15)==0;bridge=None
 print('NATIVE REVOKED CREDENTIAL DENIED',flush=True)
 cl,ch=start_client(invite,'client2.log',display)
 waitfor(lambda:'ShieldQA joined the game' in logs(slog),420,'authorized actual client rejoined',(sv,cl,xvfb))
 run_cmd(sv,'data get entity ShieldQA Inventory')
 waitfor(lambda:'minecraft:diamond' in logs(slog),15,'old inventory survived restart',(sv,cl))
 print('NATIVE OFFLINE UUID AND INVENTORY RESTART PASS',flush=True)
 cl.terminate();cl.wait(timeout=30);ch.close();cl=None;ch=None
 stop(sv,sh);sv=None;sh=None
 print('PRIVATE GATEWAY FORGE PASS',flush=True)
finally:
 for p in [cl,bridge,sv,xvfb]:
  if p is not None and p.poll() is None:p.kill();p.wait(timeout=20)
 for h in [sh,ch]:
  if h is not None:h.close()
 # Credentials are synthetic, but still never include them as CI evidence.
 for p in [invite,oldinvite,conf/'isekai-private-access-client.txt']:
  p.unlink(missing_ok=True)
