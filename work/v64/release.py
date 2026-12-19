from pathlib import Path
from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED
import hashlib,json,sys
assert __debug__
out=Path(sys.argv[1] if len(sys.argv)>1 else '../../output/Beta64')
out.mkdir(parents=True,exist_ok=True)
run=Path('../run')
jar=(run/'b64.jar').read_bytes()
old='1.1.2-beta.6.3'
new='1.1.2-beta.6.4'
mod='Isekai-'+new+'.jar'
(out/mod).write_bytes(jar)
sha=lambda b:hashlib.sha256(b).hexdigest()
sha512=lambda b:hashlib.sha512(b).hexdigest()
base=(run/'b63.jar').read_bytes()
assert sha(base)=='7e86d4df5ffccde0e209c26503e196f4d44c1d92d26206bfc3f24ed7f5d08646'
with ZipFile(run/'b64.jar') as z:
 assert new.encode() in z.read('META-INF/mods.toml') and z.testzip() is None
 assert not any(n.startswith(('vn/isekai/Check64','vn/isekai/Check63','vn/isekai/Basic','vn/isekai/Upgrade','vn/isekai/Regression','vn/isekai/HudCheck')) for n in z.namelist())
checks={
'client.mrpack':'5c3900da8e295617a722c10a7177356cddd6bc6a21e15e8ec4027f958c634d35',
'local.zip':'16f3847723c43487af293748096deb344560649bc1a3ef8b4430813e766d3149',
'team.zip':'fe9faf867e1e54e524e79389a7b580c6f323f440222546a7ce4d8038b67c3d7c',
'online.zip':'1012c4833a41dbe30df5e46cf76a47486ae479a31fa8e9af028e3c65223a8c5d'}
for src,digest in checks.items():
 client=src=='client.mrpack'
 assert sha((run/'base63'/src).read_bytes())==digest
 name='ISEKAI-'+new+'-Client.mrpack' if client else 'Isekai-'+new+'-Server-'+src
 prefix='overrides/' if client else 'Server/'
 with ZipFile(run/'base63'/src) as orig,ZipFile(out/name,'w') as dest:
  for path in orig.namelist():
   data=orig.read(path)
   key=path.replace(old,new)
   if key==prefix+'mods/'+mod:
    assert data==base
    data=jar
   elif path.endswith(('.txt','.tsv','.json','.properties','.bat')):
    data=data.replace(old.encode(),new.encode()).replace(sha(base).encode(),sha(jar).encode())
    if path.endswith('.tsv'):
     data=data.replace((str(len(base))+'\t'+sha512(base)).encode(),(str(len(jar))+'\t'+sha512(jar)).encode())
   dest.writestr(ZipInfo(key),data,ZIP_DEFLATED,compresslevel=1)
 with ZipFile(out/name) as z:
  assert z.testzip() is None and z.read(prefix+'mods/'+mod)==jar
  assert len([n for n in z.namelist() if n.lower().startswith(prefix.lower()+'mods/isekai-')])==1
  if client:
   assert json.loads(z.read('modrinth.index.json'))['versionId']==new
   assert (mod+'\t'+str(len(jar))+'\t'+sha512(jar)).encode() in z.read('overrides/DANH-SACH-MOD.tsv')
  else:
   assert b'eula=false' in z.read('Server/eula.txt')
   cfg=z.read('Server/server.properties')
   assert (b'online-mode=true' in cfg)==(src=='online.zip')
   assert src=='online.zip' or b'server-ip=127.0.0.1' in cfg
   assert mod.encode() in z.read('CHAY-SERVER.bat')
   for line in z.read('Server/SHA256.txt').decode().splitlines():
    digest,path=line.split('  ',1)
    assert sha(z.read('Server/'+path))==digest,path
 print('PASS',name,flush=True)
