"""Rebuild 0.3.32 on the pinned 0.3.30 base with all 0.3.31 overlays and BAT 7.3."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib,json,re,shutil,subprocess,sys
root=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(root/'v2'))
from release_assets import assets, verify, catalog, BATS
OLD,NEW='0.3.30','0.3.32'
BASE_SHA='4856e5a7a82703c82737b380d8896476767579ed393a002eccc1bf70878d3e18'
old,jar,out,ecj=map(lambda p:Path(p).resolve(),sys.argv[1:5])
sha=lambda x:hashlib.sha256(x).hexdigest()
assert len(verify(old,OLD))==10
binary=jar.read_bytes();assert sha(binary)!=BASE_SHA
with ZipFile(jar) as z:assert z.read('META-INF/mods.toml').count(b'version="0.3.32"')==2
out.mkdir(parents=True,exist_ok=False)
from build5 import build
build(out)
for index,prefix in enumerate(('overrides/','Server/')):
 oldName,newName=assets(OLD)[index],assets(NEW)[index]
 oldJar,newJar=prefix+'mods/Isekai-'+OLD+'.jar',prefix+'mods/Isekai-'+NEW+'.jar'
 bat=('' if index else prefix)+BATS[index]
 changes={bat:(bat,(out/BATS[index]).read_bytes())}
 with ZipFile(old/oldName) as src:
  assert src.testzip() is None and sha(src.read(oldJar))==BASE_SHA
  assert len(src.namelist())==len(set(src.namelist()))
  assert not any(re.search(r'(^|/)(world|world_nether|world_the_end|saves|playerdata)(/|$)',n) for n in src.namelist())
  changes[oldJar]=(newJar,binary)
  text_paths=('CHAY-SERVER.bat','Server/HUONG-DAN.txt','overrides/00-MRPACK.txt','overrides/ISEKAI-CLIENT.txt','ISEKAI-SERVER.txt')
  for name in text_paths:
   if name in src.namelist():
    data=src.read(name);nextData=data.replace(OLD.encode(),NEW.encode())
    if data!=nextData:changes[name]=(name,nextData)
  if index==0:
   name='modrinth.index.json';idx=json.loads(src.read(name));assert idx['versionId']==OLD
   idx.update(versionId=NEW,name='ISEKAI '+NEW+' • Chiến đấu & ngoại hình · BAT 7.3')
   changes[name]=(name,json.dumps(idx,ensure_ascii=False).encode())
   name=prefix+'DANH-SACH-MOD.tsv';rows=src.read(name).decode().splitlines()
   key='mods/Isekai-'+OLD+'.jar';matches=[i for i,s in enumerate(rows) if s.startswith(key+'\t')];assert len(matches)==1
   n=matches[0];row=rows[n].split('\t');row[:3]=['mods/Isekai-'+NEW+'.jar',str(len(binary)),hashlib.sha512(binary).hexdigest()];rows[n]='\t'.join(row)
   changes[name]=(name,('\n'.join(rows)+'\n').encode())
  else:
   name='Server/SHA256.txt';data=src.read(name);assert data.count(BASE_SHA.encode())==1
   data=data.replace(BASE_SHA.encode(),sha(binary).encode()).replace(('mods/Isekai-'+OLD+'.jar').encode(),('mods/Isekai-'+NEW+'.jar').encode())
   for p,(n,b) in changes.items():
    if p!=oldJar:data=data.replace(sha(src.read(p)).encode(),sha(b).encode())
   changes[name]=(name,data)
  defaults={} if index else {'overrides/config/'+p.name:p.read_bytes() for p in (root/'v2/client-defaults').glob('isekai-*.properties')}
  for name in defaults.keys() & set(src.namelist()):changes[name]=(name,defaults.pop(name))
  with ZipFile(out/newName,'w',ZIP_DEFLATED,compresslevel=4) as dest:
   for info in src.infolist():
    n,b=changes.get(info.filename,(info.filename,None));dest.writestr(n,src.read(info.filename) if b is None else b)
   for name,data in sorted(defaults.items()):dest.writestr(name,data)
  with ZipFile(out/newName) as check:
   assert all(check.read(k)==v for k,v in defaults.items())
   assert check.testzip() is None and len(check.namelist())==len(src.namelist())+len(defaults) and len(check.namelist())==len(set(check.namelist()))
   for info in src.infolist():
    n,b=changes.get(info.filename,(info.filename,None));assert check.read(n)==(src.read(info.filename) if b is None else b)
   assert check.read('EXTERNAL-MODS.tsv')==src.read('EXTERNAL-MODS.tsv')
 smartName='Smart-Server.zip' if index else 'Smart-Client.zip'
 with ZipFile(old/smartName) as prev,ZipFile(out/newName) as full,ZipFile(out/smartName,'w',ZIP_DEFLATED,compresslevel=4) as smart:
  assert prev.testzip() is None
  for name in prev.namelist():
   if name=='SMART.tsv':smart.writestr(name,prev.read(name));continue
   actual=changes.get(name,(name,None))[0];smart.writestr(actual,full.read(actual))
  assert full.read(newJar)==binary
 with ZipFile(out/smartName) as smart,ZipFile(out/newName) as full:
  assert smart.testzip() is None and smart.read(newJar)==binary
  assert smart.read('EXTERNAL-MODS.tsv')==full.read('EXTERNAL-MODS.tsv')
  assert len(smart.namelist())==len(set(smart.namelist()))
  # Existing third-party dependency pins and archive paths are retained exactly.
  for name in smart.namelist():
   if name!='SMART.tsv':assert smart.read(name)==full.read(name)
(out/'MODS.txt').write_bytes(catalog(out,NEW))
names=assets(NEW)
(out/'SHA256.txt').write_text(''.join(f'{sha((out/x).read_bytes())}  {x}\n' for x in names),encoding='ascii')
subprocess.run([sys.executable,'v2/repair_rpg.py',str(out),NEW,str(ecj)],cwd=root,check=True)
assert len(verify(out,NEW))==10
print('CORE0331 PACK PASS: 10 assets, rebuilt BAT7.3 and dependency manifest preserved, exact RPG repair 0.3.32, 4 identical candidate JARs')
