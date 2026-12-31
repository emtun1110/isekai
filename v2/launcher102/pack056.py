"""Build a local/CI candidate of all ten v0.3.56 files. Never publish."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib,json,sys,shutil,re,subprocess,copy
root=Path(__file__).resolve().parents[2];sys.path.insert(0,str(root/'v2'))
from release_assets import assets,verify,catalog,BATS,external_pins
old,jar,out,ecj,bats=map(lambda p:Path(p).resolve(),sys.argv[1:6])
OLD,NEW='0.3.55','0.3.56'
assert ('VERSION="'+NEW+'"') in (root/'v2/RepairRpg.java').read_text()
sha=lambda b:hashlib.sha256(b).hexdigest()
PIN=json.loads((root/'v2/astral048/photon-dependency.json').read_text())
PN,PH,PU=PIN['name'],PIN['sha256'],PIN['url']
assert sha((old/'SHA256.txt').read_bytes())=='24244703ae792933d30b5b6dd416beeac02f82b194cedbe4923b6a8dec0c2299'
assert len(verify(old,OLD))==10
def entry_digest(path):
 h=hashlib.sha256()
 with ZipFile(path) as z:
  assert len(z.namelist())==len(set(z.namelist()))
  for n in sorted(z.namelist()):
   h.update(n.encode());h.update(b'\0');h.update(hashlib.sha256(z.read(n)).digest())
 return h.hexdigest()
# The packaging step must consume the SHA from the same sealed build, not a
# rebuilt or unrelated jar. The workflow pins the source commit and baseline.
assert len(sys.argv)==7 and re.fullmatch(r'[a-f0-9]{64}',sys.argv[6])
assert sha(jar.read_bytes())==sys.argv[6]
print('Candidate class entry digest',entry_digest(jar),flush=True)
out.mkdir(parents=True,exist_ok=False);newjar=out.parent/'Isekai-0.3.56.jar'
with ZipFile(old/'Isekai-0.3.55-Server.zip') as z, ZipFile(old/'ISEKAI-0.3.55-Client.mrpack') as c:
 BASE_SHA=sha(z.read('Server/mods/Isekai-0.3.55.jar'))
 assert BASE_SHA==sha(c.read('overrides/mods/Isekai-0.3.55.jar'))==sha(jar.read_bytes())
keys=[('cataclysm.ability','x','insert'),('cataclysm.helmet_ability','c','home'),('cataclysm.boots_ability','v','end'),('cataclysm.chestplate_ability','y','f8'),('trashslot.toggle','t','f9')]
def defaults(raw,opts=False):
 text=raw.decode()
 for id,oldkey,newkey in keys:
  prefix=('key_key.'+id+':' if opts else 'key.'+id+chr(9))+'key.keyboard.'
  assert text.count(prefix+oldkey)==1 and not re.search(r'key[.]keyboard[.]'+re.escape(newkey)+r'(?=\s|$)',text)
  text=text.replace(prefix+oldkey,prefix+newkey)
 return text.encode()
profile='assets/isekai/key-profile.tsv'
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-d',str(out.parent/'backup56'),str(root/'v2/launcher102/Backup.java')],check=True)
with ZipFile(jar) as a,ZipFile(newjar,'w',ZIP_DEFLATED,compresslevel=3) as b:
 for i in a.infolist():
  d=a.read(i.filename)
  if i.filename=='META-INF/mods.toml':
   assert d.count(b'version="0.3.55"')==2;d=d.replace(b'version="0.3.55"',b'version="0.3.56"')
  if i.filename==profile:d=defaults(d)
  b.writestr(copy.copy(i),d)
keys=[('cataclysm.ability','x','insert'),('cataclysm.helmet_ability','c','home'),('cataclysm.boots_ability','v','end'),('cataclysm.chestplate_ability','y','f8'),('trashslot.toggle','t','f9')]
def defaults(raw,opts=False):
 text=raw.decode()
 for id,oldkey,newkey in keys:
  prefix=('key_key.'+id+':' if opts else 'key.'+id+chr(9))+'key.keyboard.'
  assert text.count(prefix+oldkey)==1 and not re.search(r'key[.]keyboard[.]'+re.escape(newkey)+r'(?=\s|$)',text)
  text=text.replace(prefix+oldkey,prefix+newkey)
 return text.encode()
profile='assets/isekai/key-profile.tsv'
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-d',str(out.parent/'backup56'),str(root/'v2/launcher102/Backup.java')],check=True)
with ZipFile(jar) as a,ZipFile(newjar) as b:
 assert b.testzip() is None and set(a.namelist())==set(b.namelist())
 assert {n for n in a.namelist() if a.read(n)!=b.read(n)}=={'META-INF/mods.toml',profile}
 assert all(a.read(n)==b.read(n) for n in a.namelist() if 'PactCosmetic' in n)
 print('UPSTREAM GAMEPLAY ENTRY IDENTITY PASS (metadata and new defaults only)',flush=True)
 assert not any('/gui/cosmetics/' in n or n.endswith(('.ysm','.igm')) or any(t in n for t in ('NativeQA','MotionProbe','MotionStudio','PrivateYsmForgeCheck','BossGroupTicks','MayaNativeProbe','SideNativeProbe','SkillQuoteProbe','SidePlanProbe','MayaPermissionProbe','CollectionPageProbe','GuiScaleProbe','MayaWalkServer','MayaWalkClient','MatchedPerfServer','MatchedPerfClient','MayaWorkProbe','MenuNativeProbe','AtlasMemoryProbe')) for n in b.namelist())
binary=newjar.read_bytes()
for n in BATS:
 assert (bats/n).read_bytes().splitlines()[1]==('::ISEKAI '+n[9:-4].lower()+' 9.3').encode(),n
 shutil.copy2(bats/n,out/n)
phrow=(PN+'\t'+PH+'\t'+PU+'\n').encode()
for idx,prefix in enumerate(('overrides/','Server/')):
 oldName,newName=assets(OLD)[idx],assets(NEW)[idx];oldJar=prefix+'mods/Isekai-'+OLD+'.jar';newJar=prefix+'mods/Isekai-'+NEW+'.jar';changes={}
 with ZipFile(old/oldName) as src:
  assert src.testzip() is None and sha(src.read(oldJar))==BASE_SHA and len(src.namelist())==len(set(src.namelist()))
  assert not any(re.search(r'(^|/)(world|world_nether|world_the_end|saves|playerdata)(/|$)',n) for n in src.namelist())
  if idx:changes['Server/backup/Backup.class']=('Server/backup/Backup.class',(out.parent/'backup56/Backup.class').read_bytes())
  else:changes['overrides/options.txt']=('overrides/options.txt',defaults(src.read('overrides/options.txt'),True))
  changes[oldJar]=(newJar,binary)
  bat=('' if idx else 'overrides/')+BATS[idx];changes[bat]=(bat,(bats/BATS[idx]).read_bytes())
  ext=src.read('EXTERNAL-MODS.tsv');assert phrow in ext and len(ext.splitlines())==4
  for name in ('CHAY-SERVER.bat','Server/HUONG-DAN.txt','overrides/00-MRPACK.txt','overrides/ISEKAI-CLIENT.txt','ISEKAI-SERVER.txt'):
   if name in src.namelist():
    data=src.read(name);fresh=data.replace(OLD.encode(),NEW.encode())
    changes[name]=(name,fresh)
  if idx==0:
   name='modrinth.index.json';ind=json.loads(src.read(name));assert ind['versionId']==OLD and sum(f['path']=='mods/'+PN for f in ind['files'])==1
   ind.update(versionId=NEW,name='ISEKAI '+NEW+' • Ultimate · Launcher 1.0.2')
   changes[name]=(name,json.dumps(ind,ensure_ascii=False).encode())
   name=prefix+'DANH-SACH-MOD.tsv';rows=src.read(name).decode().splitlines()
   matches=[i for i,s in enumerate(rows) if s.startswith('mods/Isekai-'+OLD+'.jar\t')];assert len(matches)==1
   i=matches[0];row=rows[i].split('\t');row[:3]=['mods/Isekai-'+NEW+'.jar',str(len(binary)),hashlib.sha512(binary).hexdigest()];rows[i]='\t'.join(row)
   assert sum(PN in r for r in rows)==1
   changes[name]=(name,('\n'.join(rows)+'\n').encode())
  else:
   name='Server/SHA256.txt';data=src.read(name);assert data.count(BASE_SHA.encode())==1 and data.count(PH.encode())==1
   data=data.replace(BASE_SHA.encode(),sha(binary).encode()).replace(('mods/Isekai-'+OLD+'.jar').encode(),('mods/Isekai-'+NEW+'.jar').encode())
   for p,(n,b) in changes.items():
    if p!=oldJar:data=data.replace(sha(src.read(p)).encode(),sha(b).encode())
   changes[name]=(name,data)
  with ZipFile(out/newName,'w',ZIP_DEFLATED,compresslevel=3) as dst:
   for info in src.infolist():
    n,b=changes.get(info.filename,(info.filename,None));dst.writestr(n,src.read(info.filename) if b is None else b)
  with ZipFile(out/newName) as chk:
   assert chk.testzip() is None and len(chk.namelist())==len(src.namelist()) and len(chk.namelist())==len(set(chk.namelist()))
   for info in src.infolist():
    n,b=changes.get(info.filename,(info.filename,None));assert chk.read(n)==(src.read(info.filename) if b is None else b)
 smartName='Smart-Server.zip' if idx else 'Smart-Client.zip'
 with ZipFile(old/smartName) as prev,ZipFile(out/newName) as full,ZipFile(out/smartName,'w',ZIP_DEFLATED,compresslevel=3) as sm:
  for name in prev.namelist():
   if name=='SMART.tsv':sm.writestr(name,prev.read(name));continue
   actual=changes.get(name,(name,None))[0];sm.writestr(actual,full.read(actual))
 with ZipFile(out/smartName) as sm,ZipFile(out/newName) as full:
  assert sm.testzip() is None and sm.read(newJar)==full.read(newJar)==binary
  assert sm.read('EXTERNAL-MODS.tsv')==full.read('EXTERNAL-MODS.tsv')
  for n in sm.namelist():
   if n!='SMART.tsv':assert sm.read(n)==full.read(n)
(out/'MODS.txt').write_bytes(catalog(out,NEW))
(out/'SHA256.txt').write_text(''.join(f'{sha((out/n).read_bytes())}  {n}\n' for n in assets(NEW)),encoding='ascii')
subprocess.run([sys.executable,str(root/'v2/repair_rpg.py'),str(out),NEW,str(ecj)],cwd=root,check=True)
assert len(verify(out,NEW))==10
print('LAUNCHER102 CANDIDATE TEN PACKAGE PASS',sha(binary),flush=True)
