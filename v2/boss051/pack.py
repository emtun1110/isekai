"""Code-only release packaging. Use latest verified official game assets, including its exact BATs.
Usage: pack.py baseline verified-overlay.jar staging ecj.jar OLD NEW
Run only after Ultimate and Launcher/BAT have been officially integrated.
"""
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
import hashlib,json,sys,shutil,re,subprocess,copy
root=Path(__file__).resolve().parents[2];sys.path.insert(0,str(root/'v2'))
from release_assets import assets,verify,catalog,BATS
old,jar,out,ecj=map(lambda p:Path(p).resolve(),sys.argv[1:5]); OLD,NEW=sys.argv[5:7]
sha=lambda x:hashlib.sha256(x).hexdigest()
assert tuple(map(int,NEW.split('.')))>tuple(map(int,OLD.split('.')))
assert len(verify(old,OLD))==10
with ZipFile(old/f'Isekai-{OLD}-Server.zip') as z:BASE_SHA=sha(z.read(f'Server/mods/Isekai-{OLD}.jar'))
out.mkdir(parents=True,exist_ok=False);newjar=out.parent/f'Isekai-{NEW}.jar'
with ZipFile(jar) as src,ZipFile(newjar,'w',ZIP_DEFLATED,compresslevel=3) as dest:
 for info in src.infolist():
  data=src.read(info.filename)
  if info.filename=='META-INF/mods.toml':
   version=f'version="{OLD}"'.encode();assert data.count(version)==2;data=data.replace(version,f'version="{NEW}"'.encode())
  dest.writestr(copy.copy(info),data)
binary=newjar.read_bytes()
with ZipFile(jar) as src,ZipFile(newjar) as dest:
 assert dest.testzip() is None and set(src.namelist())==set(dest.namelist())
 assert [n for n in src.namelist() if src.read(n)!=dest.read(n)]==['META-INF/mods.toml']
 assert not any('ForgeCheck' in n or 'NativeQA' in n or 'MotionProbe' in n for n in dest.namelist())
for n in BATS:
 # Exact official BAT bytes, not a regenerated older version.
 shutil.copy2(old/n,out/n)
 assert (out/n).read_bytes()==(old/n).read_bytes()
for i,prefix in enumerate(('overrides/','Server/')):
 oldName,newName=assets(OLD)[i],assets(NEW)[i]
 oldJar,newJar=f'{prefix}mods/Isekai-{OLD}.jar',f'{prefix}mods/Isekai-{NEW}.jar'
 changes={}
 with ZipFile(old/oldName) as src:
  assert src.testzip() is None and sha(src.read(oldJar))==BASE_SHA and len(src.namelist())==len(set(src.namelist()))
  assert not any(re.search(r'(^|/)(world|world_nether|world_the_end|saves|playerdata)(/|$)',n) for n in src.namelist())
  changes[oldJar]=(newJar,binary)
  bat=('' if i else 'overrides/')+BATS[i]
  assert src.read(bat)==(out/BATS[i]).read_bytes()
  for name in ('CHAY-SERVER.bat','Server/HUONG-DAN.txt','overrides/00-MRPACK.txt','overrides/ISEKAI-CLIENT.txt','ISEKAI-SERVER.txt'):
   if name in src.namelist():
    data=src.read(name);fresh=data.replace(OLD.encode(),NEW.encode())
    if fresh!=data:changes[name]=(name,fresh)
  if i==0:
   name='modrinth.index.json';ind=json.loads(src.read(name));assert ind['versionId']==OLD
   ind.update(versionId=NEW,name=f'ISEKAI {NEW} • Tháp Vọng Tinh')
   changes[name]=(name,json.dumps(ind,ensure_ascii=False).encode())
   name=prefix+'DANH-SACH-MOD.tsv';rows=src.read(name).decode().splitlines()
   matches=[j for j,s in enumerate(rows) if s.startswith(f'mods/Isekai-{OLD}.jar\t')];assert len(matches)==1
   j=matches[0];row=rows[j].split('\t');row[:3]=[f'mods/Isekai-{NEW}.jar',str(len(binary)),hashlib.sha512(binary).hexdigest()];rows[j]='\t'.join(row)
   changes[name]=(name,('\n'.join(rows)+'\n').encode())
  else:
   name='Server/SHA256.txt';data=src.read(name);assert data.count(BASE_SHA.encode())==1
   data=data.replace(BASE_SHA.encode(),sha(binary).encode()).replace(f'mods/Isekai-{OLD}.jar'.encode(),f'mods/Isekai-{NEW}.jar'.encode())
   for p,(n,b) in changes.items():
    if p!=oldJar:data=data.replace(sha(src.read(p)).encode(),sha(b).encode())
   changes[name]=(name,data)
  with ZipFile(out/newName,'w',ZIP_DEFLATED,compresslevel=3) as dest:
   for info in src.infolist():
    n,b=changes.get(info.filename,(info.filename,None));dest.writestr(n,src.read(info.filename) if b is None else b)
  with ZipFile(out/newName) as dest:
   assert dest.testzip() is None and len(dest.namelist())==len(src.namelist())==len(set(dest.namelist()))
   for info in src.infolist():
    n,b=changes.get(info.filename,(info.filename,None));assert dest.read(n)==(src.read(info.filename) if b is None else b)
   assert dest.read('EXTERNAL-MODS.tsv')==src.read('EXTERNAL-MODS.tsv')
 smart='Smart-Server.zip' if i else 'Smart-Client.zip'
 with ZipFile(old/smart) as prev,ZipFile(out/newName) as full,ZipFile(out/smart,'w',ZIP_DEFLATED,compresslevel=3) as dst:
  for name in prev.namelist():
   if name=='SMART.tsv':dst.writestr(name,prev.read(name));continue
   actual=changes.get(name,(name,None))[0];dst.writestr(actual,full.read(actual))
 with ZipFile(out/smart) as sm, ZipFile(out/newName) as full:
  assert sm.testzip() is None and sm.read(newJar)==full.read(newJar)==binary
  assert sm.read('EXTERNAL-MODS.tsv')==full.read('EXTERNAL-MODS.tsv')
  for n in sm.namelist():
   if n!='SMART.tsv':assert sm.read(n)==full.read(n)
(out/'MODS.txt').write_bytes(catalog(out,NEW))
(out/'SHA256.txt').write_text(''.join(f'{sha((out/n).read_bytes())}  {n}\n' for n in assets(NEW)),encoding='ascii')
subprocess.run([sys.executable,str(root/'v2/repair_rpg.py'),str(out),NEW,str(ecj)],cwd=root,check=True)
assert len(verify(out,NEW))==10
print('TOWER CANDIDATE TEN PACKAGE PASS',sha(binary),'preserved official BAT bytes',flush=True)
