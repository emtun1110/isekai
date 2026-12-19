from pathlib import Path
from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED
import hashlib,json,sys
assert __debug__
out=Path(sys.argv[1] if len(sys.argv)>1 else '../../output/Beta65')
out.mkdir(parents=True,exist_ok=True)
run=Path('../run')
jar=(run/'b65.jar').read_bytes()
old='1.1.2-beta.6.4'
new='1.1.2-beta.6.5'
mod='Isekai-'+new+'.jar'
(out/mod).write_bytes(jar)
sha=lambda b:hashlib.sha256(b).hexdigest()
sha512=lambda b:hashlib.sha512(b).hexdigest()
base=(run/'b64.jar').read_bytes()
assert sha(base)=='c4d61926fcb9825c2137397b16307e0e6156626e2e2a703045394ab30dac90fa'
with ZipFile(run/'b65.jar') as z:
 assert new.encode() in z.read('META-INF/mods.toml') and z.testzip() is None
 assert not any(n.startswith(('vn/isekai/Check64','vn/isekai/Check63','vn/isekai/Basic','vn/isekai/Upgrade','vn/isekai/Regression','vn/isekai/HudCheck')) for n in z.namelist())
checks={
'client.mrpack':'c30d3cde58a78fea744e83af3e35ade458044367e2d8bf58d9787bf129d097c3',
'local.zip':'40b661e5f06b94c19a93ee663d4cae59853956071cc79edaac31d4f0796cd44e',
'team.zip':'443116611b202e5a4b575f0bdb168a31cd78d73d9cf7d5f13c2cba7ceadddea6',
'online.zip':'2f9dd52bbf42808c56475d044dada2e6364fa1e480781d7283557d60dbfd5b2e'}
for src,digest in checks.items():
 client=src=='client.mrpack'
 assert sha((run/'base64'/src).read_bytes())==digest
 name='ISEKAI-'+new+'-Client.mrpack' if client else 'Isekai-'+new+'-Server-'+src
 prefix='overrides/' if client else 'Server/'
 with ZipFile(run/'base64'/src) as orig,ZipFile(out/name,'w') as dest:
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
