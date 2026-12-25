"""Create local treasure candidate with identical non-ISEKAI mod binaries and current 5.0 launchers."""
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib,json,re,subprocess,sys,shutil
root=Path(__file__).resolve().parents[2];sys.path.insert(0,str(root/'v2'))
from release_assets import assets, verify, catalog, BATS
OLD,NEW='0.3.27','0.3.28'
BASE_SHA='051ae98c99b56b7aa802dcfef56e0b0860a4b0309e492dc380d50dcd10447b2e'
def sha(b):return hashlib.sha256(b).hexdigest()
old,jar,out,ecj=map(lambda v:Path(v).resolve(),sys.argv[1:5])
assert len(verify(old,OLD))==10
deps_dir=Path(sys.argv[5]).resolve()
deps_info=json.loads((root/'v2/gear0328/dependencies.json').read_text())
deps={}
for note in deps_info:
 p=deps_dir/note['name'];data=p.read_bytes()
 assert sha(data)==note['sha256'],p
 deps[note['name']]=(data,note['url'])
license_data=(root/'v2/gear0328/THIRD-PARTY-MUTANTS.md').read_bytes()

out.mkdir(parents=True,exist_ok=True)
oldname='Isekai-'+OLD+'.jar';newname='Isekai-'+NEW+'.jar'
with ZipFile(jar) as src:
 assert not any(n.startswith('vn/isekai/Treasure') and 'Check' in n for n in src.namelist())
 assert src.read('META-INF/mods.toml').count(b'version="0.3.28"')==2
shutil.copy2(jar,out.parent/newname)
binary=(out.parent/newname).read_bytes()
from build5 import build as build_bat
build_bat(out)
for name in BATS:
 assert b' 7.1\r\n' in (out/name).read_bytes()[:120]
with TemporaryDirectory() as backup_build:
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-d',backup_build,str(root/'work/repo/tools/Backup.java')],check=True)
 backup_class=(Path(backup_build)/'Backup.class').read_bytes()
for side,prefix in enumerate(('overrides/','Server/')):
 srcName=assets(OLD)[side];newPack=out/assets(NEW)[side];modified={}
 with ZipFile(old/srcName) as src:
  assert src.testzip() is None and sha(src.read(prefix+'mods/'+oldname))==BASE_SHA
  assert not any(re.search(r'(^|/)(world|world_nether|world_the_end|saves|playerdata)(/|$)',p) for p in src.namelist())
  for name in src.namelist():
   data=src.read(name)
   if name==('' if side else 'overrides/')+BATS[side]:modified[name]=(name,(out/BATS[side]).read_bytes())
   elif name==prefix+'mods/'+oldname:modified[name]=(prefix+'mods/'+newname,binary)
   elif side and name=='Server/backup/Backup.class':modified[name]=(name,backup_class)
   elif name==prefix+'DANH-SACH-MOD.tsv':
    rows=data.decode().splitlines();indices=[i for i,s in enumerate(rows) if s.startswith('mods/'+oldname+'\t')];assert len(indices)==1
    fragments=rows[indices[0]].split('\t');fragments[:3]=['mods/'+newname,str(len(binary)),hashlib.sha512(binary).hexdigest()];fragments=[x.replace(OLD,NEW) for x in fragments];rows[indices[0]]='\t'.join(fragments)
    for mod,(blob,url) in sorted(deps.items()):rows.append('\t'.join(['mods/'+mod,str(len(blob)),hashlib.sha512(blob).hexdigest(),url]))
    modified[name]=(name,('\n'.join(rows)+'\n').encode())
   elif name=='modrinth.index.json':
    idx=json.loads(data);assert idx['versionId']==OLD;idx.update(versionId=NEW,name='ISEKAI '+NEW+' • Chiến đấu và Vòng quay · BAT 7.1');idx['files']=[{'path':'mods/'+mod,'hashes':{'sha1':hashlib.sha1(blob).hexdigest(),'sha512':hashlib.sha512(blob).hexdigest()},'env':{'client':'required','server':'required'},'downloads':[url],'fileSize':len(blob)} for mod,(blob,url) in sorted(deps.items())];modified[name]=(name,json.dumps(idx,ensure_ascii=False).encode())
   elif name in ('CHAY-SERVER.bat','Server/HUONG-DAN.txt','overrides/00-MRPACK.txt','overrides/ISEKAI-CLIENT.txt','ISEKAI-SERVER.txt'):
    fixed=data.replace(OLD.encode(),NEW.encode())
    if name=='CHAY-SERVER.bat':
     commands=[]
     for mod,(blob,url) in sorted(deps.items()):
      digest=sha(blob);commands.append("$p='mods/"+mod+"';if(!(Test-Path -LiteralPath $p -PathType Leaf)){$t=$p+'.download';try{Invoke-WebRequest -UseBasicParsing -Uri '"+url+"' -OutFile $t;if((Get-FileHash -LiteralPath $t -Algorithm SHA256).Hash -ne '"+digest+"'){throw 'Sai SHA-256 mod phu'};Move-Item -LiteralPath $t -Destination $p}finally{if(Test-Path -LiteralPath $t){Remove-Item -LiteralPath $t -Force}}}")
     command="powershell.exe -NoProfile -NonInteractive -Command \"$ErrorActionPreference='Stop';"+(';'.join(commands))+'"\r\nif errorlevel 1 goto damaged\r\n'
     fixed=fixed.replace(b':verify\r\n',b':verify\r\n'+command.encode('ascii'));assert b'Invoke-WebRequest' in fixed
    modified[name]=(name,fixed)
  if side:
   name='Server/SHA256.txt';data=src.read(name);assert BASE_SHA.encode() in data and oldname.encode() in data
   data=data.replace(BASE_SHA.encode(),sha(binary).encode()).replace(oldname.encode(),newname.encode())
   for p,(n,b) in modified.items():
    if p!='Server/SHA256.txt' and p!=prefix+'mods/'+oldname and p in src.namelist():data=data.replace(sha(src.read(p)).encode(),sha(b).encode())
   for mod,(blob,url) in sorted(deps.items()):data+=f'{sha(blob)}  mods/{mod}\n'.encode()
   modified[name]=(name,data)
  manifest=''.join(f'{mod}\t{sha(blob)}\t{url}\n' for mod,(blob,url) in sorted(deps.items())).encode('ascii')
  additions={'EXTERNAL-MODS.tsv':manifest,prefix+'THIRD-PARTY-MUTANTS.md':license_data}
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
print('COMBAT0328 PACK PASS 10 LOCAL ASSETS WITH PINNED EXTERNAL MODS')