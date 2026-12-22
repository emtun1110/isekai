import os,sys,subprocess as sp,zipfile,base64,hashlib,struct,gzip,tempfile,uuid
from pathlib import Path as P
bat='CAP-NHAT-ISEKAI-RC2.bat'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
assert sha(P(bat))=='443210e7be3a174ebc793b3d3712ba64000097366c5cbcf11025cdae12dd1cef'
work=P(tempfile.mkdtemp()).resolve()
c=work/'Bạn chơi & test !'
s=work/'Máy chủ (1)'
w=s/'Server'/'Đảo Mây'
for root,pattern,digest in [(c,'*.mrpack','cbc5d10b39f1263e1bdf7be2ebc8e5c102b0641666ac684db88da08d62fe5126'),(s,'Isekai*.zip','c37b01b560bccfa0d82950fa3119662aa1b1676acb4d39140694f8b15288d8ef')]:
 p=next(P('.').glob(pattern));assert sha(p)==digest
 with zipfile.ZipFile(p) as z:
  for n in z.namelist():
   if root==c and not n.startswith('overrides/'):continue
   f=root/n.removeprefix('overrides/')
   f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(z.read(n))
def put(p,b):p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)
def st(x):return struct.pack('>H',len(x.encode()))+x.encode()
def tag(k,n,data):return bytes([k])+st(n)+data
def obj(n,b):return tag(10,n,b+b'\0')
def num(n,v):return tag(3,n,struct.pack('>i',v))
def txt(n,v):return tag(8,n,st(v))
def item(n,id,count):return tag(9,n,b'\x0a'+struct.pack('>i',1)+tag(1,'Slot',b'\0')+txt('id','minecraft:'+id)+tag(1,'Count',bytes([count]))+b'\0')
put(s/'Server/server.properties',b'level-name=\\u0110\\u1ea3o M\\u00e2y\nonline-mode=true\n')
put(s/'Server/giftcode.txt',b'TEST=100xu')
put(w/'level.dat',gzip.compress(obj('',obj('Data',txt('LevelName','Test')+num('DataVersion',3465)))))
put(w/'region/r.0.0.mca',os.urandom(1024*1024))
put(w/'data/scoreboard.dat',gzip.compress(obj('',obj('data',num('score',234)))))
for i,coin in enumerate([12345678901234567890,57200]):
 uid=str(uuid.uuid4())
 ik=num('coin',min(coin,2147483647))+txt('big_coin',str(coin))+txt('big_best',str(712+i))+num('career1.26.0.r2',1+i)+num('job',3)
 body=num('DataVersion',3465)+num('XpLevel',88+i)+item('Inventory','diamond',32+i)+item('EnderItems','emerald',8+i)+obj('ForgeData',obj('PlayerPersisted',obj('isekai',ik)))
 for base in [w,c/'saves/Test']:
  put(base/f'playerdata/{uid}.dat',gzip.compress(obj('',body)))
  put(base/f'stats/{uid}.json',b'{"stats":{}}')
  put(base/f'advancements/{uid}.json',b'{}')
 print('Fixture',i,'coin',coin,'diamonds',32+i,'ender emerald',8+i)
put(c/'mods/notes/private.txt',b'custom')
def snapshot():
 files=[p for d in [w,c/'saves',c/'config',s/'Server/config'] for p in d.rglob('*') if p.is_file()]
 return {p:sha(p) for p in files+[s/'Server/giftcode.txt',s/'Server/server.properties',c/'options.txt',c/'mods/notes/private.txt']}
before=snapshot()
def verify(v):
 assert before==snapshot(),'data mismatch'
 for mods in [c/'mods',s/'Server/mods']:
  f,=mods.glob('Isekai-*.jar')
  assert f.name=='Isekai-'+v+'.jar'
  assert sha(f)==('1652f1fe86f0509f508c9c3b944a7a98e9f15332a199ca7e3ae2b8d6212c2dc2' if v=='0.2.0' else '3c9d82095fa704795f440e7b50e65510838da2619ebe03c3b33a79b11a7f2e47')
 print('HASH PASS',v,len(before),'files')
P('app.jar').write_bytes(base64.b64decode(P(bat).read_bytes().split(b'::PAYLOAD')[-1]))
P('manifest').write_text('Premain-Class: Choose\n\n')
sp.run(['javac','-cp','app.jar','Choose.java','Crash.java'],check=True)
sp.run(['jar','cfm','ui.jar','manifest','Choose.class'],check=True)
def run(ok=True):
 env=dict(os.environ,CLIENT=str(c),HOST=str(s),JAVA_TOOL_OPTIONS='-javaagent:ui.jar')
 p=sp.run(['cmd.exe','/d','/c',bat],input=b'3\r\nx\r\n',env=env,timeout=105)
 print('CMD status',p.returncode)
 assert (p.returncode==0)==ok
verify('0.1.21')
# Never create a fresh world by mistake.
level=w/'level.dat'
level.rename(w/'level.hidden')
run(False)
(w/'level.hidden').rename(level)
verify('0.1.21')
assert not list(work.glob('ISEKAI-BEFORE*'))
print('MISSING WORLD BLOCKED PASS')
# Same folder names, identities and balances must survive failed preflight.
mod=next((s/'Server/mods').glob('carryon-*.jar'))
raw=mod.read_bytes()
mod.write_bytes(b'broken')
run(False)
mod.write_bytes(raw)
verify('0.1.21')
assert not list(work.glob('ISEKAI-BEFORE*'))
print('CORRUPT SECOND SIDE BLOCKED PASS')
run()
verify('0.2.0')
for root,side in [(c,'Client'),(s,'Server')]:
 folder,=work.glob('ISEKAI-BEFORE-RC2-'+side+'-*')
 assert (folder/'BACKUP-OK.txt').exists()
 for p,digest in before.items():
  if p.is_relative_to(root):assert sha(folder/p.relative_to(root))==digest
 print(side,'BACKUP PASS')
run()
verify('0.2.0')
assert len(list(work.glob('ISEKAI-BEFORE*')))==2
print('REPEAT PASS')
import shutil
for root,side in [(c,'Client'),(s,'Server')]:
 folder,=work.glob('ISEKAI-BEFORE-RC2-'+side+'-*')
 root.rename(work/side)
 shutil.copytree(folder,root)
verify('0.1.21')
p=sp.run(['java','-cp','.;app.jar','Crash'],env=dict(os.environ,CLIENT=str(c),HOST=str(s)))
assert p.returncode==44
run(False)
verify('0.1.21')
print('INTERRUPTION RECOVERY PASS')
run()
verify('0.2.0')
print('WINDOWS CHOICE 3 PASS')
# Exercise the same BAT when called from a PowerShell 7 environment.
if os.getenv('ORIGINAL_MODULES'):
 env=dict(os.environ,PSModulePath=os.environ['ORIGINAL_MODULES'],CLIENT=str(c),HOST=str(s),JAVA_TOOL_OPTIONS='-javaagent:ui.jar')
 data=('@echo off\r\nsetlocal\r\nset "PSModulePath="\r\ncall "%~dp0'+bat+'"\r\nexit /b %errorlevel%\r\n').encode('ascii')
 P('RUN-RC2.cmd').write_bytes(data)
 sp.run(['cmd.exe','/d','/c','RUN-RC2.cmd'],input=b'3\r\nx\r\n',env=env,timeout=105,check=True)
 verify('0.2.0')
 print('PSMODULEPATH WORKAROUND PASS')
