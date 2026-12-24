"""Create local giftcode candidate with identical non-ISEKAI mod binaries and current 5.0 launchers."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib,json,re,subprocess,sys,shutil
root=Path(__file__).resolve().parents[2];sys.path.insert(0,str(root/'v2'))
from release_assets import assets, verify, catalog, BATS
OLD,NEW='0.3.21','0.3.22'
BASE_SHA='2c3e8ddf857bdd4098d3b3af5804d4c4d67e0f0ed5ad50f513261761ea13d868'
def sha(b):return hashlib.sha256(b).hexdigest()
old,jar,out,ecj=map(lambda v:Path(v).resolve(),sys.argv[1:5])
assert len(verify(old,OLD))==10
out.mkdir(parents=True,exist_ok=True)
oldname='Isekai-'+OLD+'.jar';newname='Isekai-'+NEW+'.jar'
with ZipFile(jar) as src,ZipFile(out.parent/newname,'w',ZIP_DEFLATED,compresslevel=2) as dest:
 assert not any(n.startswith('vn/isekai/Gift3') for n in src.namelist())
 for info in src.infolist():
  b=src.read(info.filename)
  if info.filename=='META-INF/mods.toml':
   assert b.count(b'version="0.3.21"')==2
   b=b.replace(b'version="0.3.21"',b'version="0.3.22"')
  dest.writestr(info,b)
binary=(out.parent/newname).read_bytes()
for name in BATS:
 shutil.copy2(old/name,out/name)
 assert b' 5.0\r\n' in (out/name).read_bytes()[:120]
for side,prefix in enumerate(('overrides/','Server/')):
 srcName=assets(OLD)[side];newPack=out/assets(NEW)[side];modified={}
 with ZipFile(old/srcName) as src:
  assert src.testzip() is None and sha(src.read(prefix+'mods/'+oldname))==BASE_SHA
  assert not any(re.search(r'(^|/)(world|world_nether|world_the_end|saves|playerdata)(/|$)',p) for p in src.namelist())
  for name in src.namelist():
   data=src.read(name)
   if name==('' if side else 'overrides/')+BATS[side]:modified[name]=(name,(out/BATS[side]).read_bytes())
   elif name==prefix+'mods/'+oldname:modified[name]=(prefix+'mods/'+newname,binary)
   elif name==prefix+'DANH-SACH-MOD.tsv':
    rows=data.decode().splitlines();indices=[i for i,s in enumerate(rows) if s.startswith('mods/'+oldname+'\t')];assert len(indices)==1
    fragments=rows[indices[0]].split('\t');fragments[:3]=['mods/'+newname,str(len(binary)),hashlib.sha512(binary).hexdigest()];fragments=[x.replace(OLD,NEW) for x in fragments];rows[indices[0]]='\t'.join(fragments);modified[name]=(name,('\n'.join(rows)+'\n').encode())
   elif name=='modrinth.index.json':
    idx=json.loads(data);assert idx['versionId']==OLD;idx.update(versionId=NEW,name='ISEKAI '+NEW+' • Giftcode 3.0');modified[name]=(name,json.dumps(idx,ensure_ascii=False).encode())
   elif name in ('CHAY-SERVER.bat','Server/HUONG-DAN.txt','overrides/00-MRPACK.txt','overrides/ISEKAI-CLIENT.txt','ISEKAI-SERVER.txt'):
    modified[name]=(name,data.replace(OLD.encode(),NEW.encode()))
  if side:
   name='Server/SHA256.txt';data=src.read(name);assert BASE_SHA.encode() in data and oldname.encode() in data
   data=data.replace(BASE_SHA.encode(),sha(binary).encode()).replace(oldname.encode(),newname.encode())
   for p,(n,b) in modified.items():
    if p!='Server/SHA256.txt' and p!=prefix+'mods/'+oldname and p in src.namelist():data=data.replace(sha(src.read(p)).encode(),sha(b).encode())
   modified[name]=(name,data)
  additions={'Server/GIFTCODE-3.md':(root/'v2/giftcode/GIFTCODE-3.md').read_bytes()} if side else {}
  with ZipFile(newPack,'w',ZIP_DEFLATED,compresslevel=4) as dst:
   for name in src.namelist():
    p,b=modified[name] if name in modified else (name,src.read(name));dst.writestr(p,b)
   for name,data in additions.items():dst.writestr(name,data)
  with ZipFile(newPack) as check:
   assert check.testzip() is None and len(check.namelist())==len(src.namelist())+len(additions)
   for name in src.namelist():
    p,b=modified[name] if name in modified else (name,src.read(name));assert check.read(p)==b
   if side:assert b'eula=false' in check.read('Server/eula.txt') and 'Server/giftcode.txt' not in check.namelist()
  with ZipFile(old/assets(OLD)[6+side]) as prev,ZipFile(newPack) as full,ZipFile(out/assets(NEW)[6+side],'w',ZIP_DEFLATED,compresslevel=4) as smart:
   smart.writestr('SMART.tsv',prev.read('SMART.tsv'))
   for name in prev.namelist():
    if name=='SMART.tsv':continue
    actual=modified.get(name,(name,None))[0];assert actual in full.namelist(),actual;smart.writestr(actual,full.read(actual))
   for name,data in additions.items():smart.writestr(name,data)
(out/'MODS.txt').write_bytes(catalog(out,NEW))
names=assets(NEW)
(out/'SHA256.txt').write_text(''.join(f'{sha((out/x).read_bytes())}  {x}\n' for x in names),encoding='ascii')
subprocess.run([sys.executable,'v2/repair_rpg.py',str(out),NEW,str(ecj)],cwd=root,check=True)
assert len(verify(out,NEW))==10
print('GIFT3 PACK PASS 10 LOCAL ASSETS')
