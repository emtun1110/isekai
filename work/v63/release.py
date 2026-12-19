from pathlib import Path
from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED
import hashlib,json,sys
assert __debug__
out=Path(sys.argv[1] if len(sys.argv)>1 else '../../output/Beta63')
out.mkdir(parents=True,exist_ok=True)
run=Path('../run')
jar=(run/'b63.jar').read_bytes()
old='1.1.2-beta.6.2'
new='1.1.2-beta.6.3'
mod='Isekai-'+new+'.jar'
(out/mod).write_bytes(jar)
sha=lambda b:hashlib.sha256(b).hexdigest()
sha512=lambda b:hashlib.sha512(b).hexdigest()
base=(run/'b62.jar').read_bytes()
assert sha(base)=='ddb2b6ebf6999f484a92fadce2109c7a9fd6c6432fa06d0af9082f313948103f'
with ZipFile(run/'b63.jar') as z:
 assert new.encode() in z.read('META-INF/mods.toml') and z.testzip() is None
 assert not any(n.startswith(('vn/isekai/Check63','vn/isekai/Basic','vn/isekai/Upgrade','vn/isekai/Regression','vn/isekai/HudCheck')) for n in z.namelist())
checks={
'client.mrpack':'c97ba76e6fac81cddf627f01b4d9d385216b358d005c166758c28a4165764e08',
'local.zip':'b3e43134703e81cd897924f2cc72a03e19f0ede06c7f7a3b0ecade59d7e878c6',
'team.zip':'b56e8c7bc5087fbbc3bcf1cd490156162664ebb6d7e6f2da3ab27d33ec7be05c',
'online.zip':'468853c05c37be23d50336a06ee12e5b9ec2429e2f2692a103c46059a08bd32a'}
for src,digest in checks.items():
 client=src=='client.mrpack'
 assert sha((run/'base62'/src).read_bytes())==digest
 name='ISEKAI-'+new+'-Client.mrpack' if client else 'Isekai-'+new+'-Server-'+src
 prefix='overrides/' if client else 'Server/'
 with ZipFile(run/'base62'/src) as orig,ZipFile(out/name,'w') as dest:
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
