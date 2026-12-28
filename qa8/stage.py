from pathlib import Path
from zipfile import ZipFile
import hashlib, shutil, sys
sys.path.insert(0,str(Path.cwd()))
from v2.release_assets import verify
old=Path(sys.argv[1]); bats=Path(sys.argv[2]); out=Path(sys.argv[3]); version=sys.argv[4]
sha=lambda p:hashlib.file_digest(p.open('rb'),'sha256').hexdigest()
assert len(verify(old,version))==10
out.mkdir(exist_ok=False)
for p in old.iterdir():shutil.copy2(p,out/p.name)
for p in bats.glob('CAP-NHAT-*.bat'):
 assert p.read_bytes().splitlines()[1]==('::ISEKAI '+p.stem[9:].lower()+' 8.1').encode()
 shutil.copy2(p,out/p.name)
for name,prefix,side in [(f'ISEKAI-{version}-Client.mrpack','overrides/','CLIENT'),(f'Isekai-{version}-Server.zip','','SERVER'),('Smart-Client.zip','overrides/','CLIENT'),('Smart-Server.zip','','SERVER')]:
 rel=prefix+f'CAP-NHAT-{side}.bat';tmp=out/(name+'.tmp')
 with ZipFile(old/name) as a,ZipFile(tmp,'w') as b:
  assert a.namelist().count(rel)==1
  b.comment=a.comment
  for info in a.infolist():
   b.writestr(info,(out/f'CAP-NHAT-{side}.bat').read_bytes() if info.filename==rel else a.read(info))
 tmp.replace(out/name)
 with ZipFile(old/name) as a,ZipFile(out/name) as b:
  assert a.namelist()==b.namelist()
  assert all(a.read(n)==b.read(n) for n in a.namelist() if n!=rel)
  assert b.read(rel)==(out/f'CAP-NHAT-{side}.bat').read_bytes()
 print('EMBEDDED BAT ONLY',name,flush=True)
rows=[]
for row in (old/'SHA256.txt').read_text().splitlines():
 _,name=row.split('  ',1);rows.append(sha(out/name)+'  '+name)
(out/'SHA256.txt').write_text('\n'.join(rows)+'\n',encoding='ascii')
assert len(verify(out,version))==10
assert sha(out/'MODS.txt')==sha(old/'MODS.txt') and sha(out/'SUA-RPG.zip')==sha(old/'SUA-RPG.zip')
print('BAT7 FULL ASSETS PASS, EVERY NON-BAT ARCHIVE ENTRY UNCHANGED')

