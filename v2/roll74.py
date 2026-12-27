from pathlib import Path
from release_assets import verify,catalog,BATS,assets
from zipfile import ZipFile,ZIP_DEFLATED
import hashlib,sys,subprocess,shutil,time,json,base64,io
from build5 import build
v='0.3.32'
tag='v'+v
old,out=Path('old'),Path('new')
prism='CAI-ISEKAI-PRISM.bat'
sums='SHA256.txt'
client,server=assets(v)[:2]
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def gh(*args):return subprocess.check_output(['gh',*args],encoding='utf-8').strip()
def run(*args):subprocess.run(args,check=True)
def live():
 return {x['name']:x['digest'] for x in json.loads(gh('api','repos/emtun1110/isekai/releases/tags/'+tag))['assets']}
def check(folder):
 assert live()=={p.name:'sha256:'+sha(p) for p in folder.iterdir()}
 verify(folder,v)
 assert sha(folder/client).encode() in (folder/prism).read_bytes()
if len(sys.argv)==1:
 check(old)
 shutil.copytree(old,out)
 src=Path('v2')
 # Use the Java 17 JDK on this runner for the same build inputs.
 import build5
 original=subprocess.run
 def compile17(cmd,**kw):
  assert cmd[:3]==['java','-jar','work/ecj.jar']
  return original(['javac','--release','17',*cmd[4:]],**kw)
 try:
  subprocess.run=compile17
  build(out)
 finally:subprocess.run=original
 for bat in BATS:
  data=(out/bat).read_bytes()
  assert data.splitlines()[1].endswith(b" 7.4")
  raw=base64.b64decode(b''.join(l[7:] for l in data.splitlines() if l.startswith(b'::DATA ')),validate=True)
  assert hashlib.sha256(raw).hexdigest().upper().encode() in data
  Path('updater.jar').write_bytes(raw)
  with ZipFile(io.BytesIO(raw)) as jar:assert jar.testzip() is None and len([n for n in jar.namelist() if n.endswith('.properties')])==6
  run('cmd','/c',str(out/bat),'/preview')
 run('javac','-cp','updater.jar','-d','.',str(src/'tests/DefaultsRetention.java'))
 run('java','-ea','-cp','.;updater.jar','DefaultsRetention')
 defaults={'overrides/config/'+p.name:p.read_bytes() for p in (src/'client-defaults').glob('*.properties')}
 assert len(defaults)==6
 for name in [client,server,'Smart-Client.zip','Smart-Server.zip']:
  side=int(name in (server,'Smart-Server.zip'))
  bat=BATS[side]
  key=('' if side else 'overrides/')+bat
  changes={key:(out/bat).read_bytes()}
  if name==client:changes.update(defaults)
  with ZipFile(old/name) as a:
   assert a.read(key)==(old/bat).read_bytes()
   if side and 'Server/SHA256.txt' in a.namelist():
    changes['Server/SHA256.txt']=a.read('Server/SHA256.txt').replace(sha(old/bat).encode(),sha(out/bat).encode())
   with ZipFile(out/name,'w',ZIP_DEFLATED,compresslevel=3) as b:
    for n in a.namelist():b.writestr(n,changes.get(n,a.read(n)))
    for n in changes.keys()-set(a.namelist()):b.writestr(n,changes[n])
   with ZipFile(out/name) as b:
    assert b.testzip()==None and len(b.namelist())==len(set(a.namelist())|set(changes))
    for n in b.namelist():assert b.read(n)==(changes[n] if n in changes else a.read(n))
 (out/prism).write_bytes((old/prism).read_bytes().replace(sha(old/client).encode(),sha(out/client).encode()))
 assert sha(out/client).encode() in (out/prism).read_bytes()
 (out/'MODS.txt').write_bytes(catalog(out,v))
 (out/sums).write_bytes(''.join(sha(out/n)+'  '+n+'\n' for n in (*assets(v),'SUA-RPG.zip')).encode())
 verify(out,v)
 print('All archives and Windows checks passed')
else:
 for i in range(80):
  if gh('api','repos/emtun1110/isekai/branches/main','--jq','.commit.sha')=='01c839de2b58015fa9869b2147869c7f335645e4':break
  time.sleep(7)
 else:raise RuntimeError('main not ready')
 check(old)
 verify(out,v)
 changed=[p.name for p in out.iterdir() if p.name!=sums and sha(p)!=sha(old/p.name)]+[sums]
 def upload(d,names):
  run('gh','release','upload',tag,*[str(d/n) for n in names],'--clobber')
 try:
  upload(out,changed[:-1])
  upload(out,[sums])
  check(out)
 except Exception:
  upload(old,changed[:-1])
  upload(old,[sums])
  check(old)
  raise
 print('Verified live:',changed)
