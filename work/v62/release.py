from pathlib import Path
from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED
import hashlib,json,sys
assert __debug__
out=Path(sys.argv[1] if len(sys.argv)>1 else '../../output/Beta62')
out.mkdir(parents=True,exist_ok=True)
run=Path('../run')
jar=(run/'b62.jar').read_bytes()
old='1.1.2-beta.6.1'
new='1.1.2-beta.6.2'
mod='Isekai-'+new+'.jar'
(out/mod).write_bytes(jar)
sha=lambda b:hashlib.sha256(b).hexdigest()
sha512=lambda b:hashlib.sha512(b).hexdigest()
base=(run/'b61.jar').read_bytes()
assert sha(base)=='dbead407bed543796ce8036782494daf13c6dd6617ec8a49d6d44c7d2e0308f4'
with ZipFile(run/'b62.jar') as z:
 assert new.encode() in z.read('META-INF/mods.toml') and z.testzip() is None
 assert not any(n.startswith(('vn/isekai/Basic','vn/isekai/Upgrade','vn/isekai/Regression','vn/isekai/HudCheck')) for n in z.namelist())
checks={
'client.mrpack':'7b07518c033ea9b9a529c95bd169f2bebadc2c4972eb861d77b9899a3e262d53',
'local.zip':'4497dcfe96ebeb4e72b4aed4ba65c90cb23650c1d8a470bd42e04a4ced9574ea',
'team.zip':'1a270ae70b60ca5f9bcf6c1b8cd78b91e79432775fbf62e390e1a07c66dddbc2',
'online.zip':'00f5c0497ee869db99c2afc0c8b67a5ce4467a272a2f4c31ff2f0f48863309d8'}
for src,digest in checks.items():
 client=src=='client.mrpack'
 assert sha((run/src).read_bytes())==digest
 name='ISEKAI-'+new+'-Client.mrpack' if client else 'Isekai-'+new+'-Server-'+src
 prefix='overrides/' if client else 'Server/'
 with ZipFile(run/src) as orig,ZipFile(out/name,'w') as dest:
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
