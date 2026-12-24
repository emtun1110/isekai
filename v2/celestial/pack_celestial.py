"""Build 0.3.21 distribution from verified published 0.3.20 media only.
No real player save is opened. Native mods, launcher, and recovery assets are
preserved. Smart delta replaces only the ISEKAI mod and indexed metadata."""
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
import hashlib,json,sys,re,subprocess
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from release_assets import assets,verify,catalog,BATS
OLD,NEW='0.3.20','0.3.21'
BASE_SHA='1bc1d4a1b1ec5bbe0a16878cdc8401d48f95084d36ac527448f50750e6c346e4'
def sha(b):return hashlib.sha256(b).hexdigest()
def run(old,jar,out,ecj):
 verify(old,OLD);out.mkdir(parents=True,exist_ok=True);binary=jar.read_bytes();oldname='Isekai-'+OLD+'.jar';newname='Isekai-'+NEW+'.jar'
 with ZipFile(jar) as z:
  assert z.testzip() is None and z.read('META-INF/mods.toml').count(b'version="0.3.21"')==2
  assert 'vn/isekai/CelestialFxScreen.class' in z.namelist() and 'vn/isekai/CelestialCombatProfile.class' in z.namelist()
  assert not any('/CelestialStudioQA' in x or '/Audit.class' in x or x.endswith('/NativeCombatForgeCheck.class') for x in z.namelist())
 # Regenerate the launchers even when the native mod set is reused.
 root=Path(__file__).resolve().parents[2]
 subprocess.run([sys.executable,str(root/'v2/updater.py')],cwd=out,check=True)
 subprocess.run([sys.executable,'v2/combined.py',str(out.resolve()/BATS[2])],cwd=root,check=True)
 for side,prefix in enumerate(('overrides/','Server/')):
  srcName=assets(OLD)[side];newPack=out/assets(NEW)[side];modified={}
  with ZipFile(old/srcName) as src:
   assert src.testzip() is None
   assert sha(src.read(prefix+'mods/'+oldname))==BASE_SHA
   assert not any(re.search(r'(^|/)(world|world_nether|world_the_end|saves|playerdata)(/|$)',p) for p in src.namelist()),'clean media required'
   for name in src.namelist():
    data=src.read(name)
    if name==('' if side else 'overrides/')+BATS[side]:
     modified[name]=(name,(out/BATS[side]).read_bytes())
    elif name==prefix+'mods/'+oldname:modified[name]=(prefix+'mods/'+newname,binary)
    elif name==prefix+'DANH-SACH-MOD.tsv':
     rows=data.decode().splitlines();indices=[i for i,s in enumerate(rows) if s.startswith('mods/'+oldname+'\t')];assert len(indices)==1
     fragments=rows[indices[0]].split('\t');fragments[:3]=['mods/'+newname,str(len(binary)),hashlib.sha512(binary).hexdigest()];fragments=[x.replace(OLD,NEW) for x in fragments];rows[indices[0]]='\t'.join(fragments);modified[name]=(name,('\n'.join(rows)+'\n').encode())
    elif name=='modrinth.index.json':
     idx=json.loads(data);assert idx['versionId']==OLD;idx.update(versionId=NEW,name='ISEKAI 0.3.21 • Celestial Forge');modified[name]=(name,json.dumps(idx,ensure_ascii=False).encode())
    elif name in ('CHAY-SERVER.bat','Server/HUONG-DAN.txt','overrides/00-MRPACK.txt'):
     new=data.replace(OLD.encode(),NEW.encode());modified[name]=(name,new)
   if side:
    name='Server/SHA256.txt';data=src.read(name);assert BASE_SHA.encode() in data and oldname.encode() in data
    data=data.replace(BASE_SHA.encode(),sha(binary).encode()).replace(oldname.encode(),newname.encode())
    for p,(n,b) in modified.items():
     if p!='Server/SHA256.txt' and p!=prefix+'mods/'+oldname and p in src.namelist():data=data.replace(sha(src.read(p)).encode(),sha(b).encode())
    modified[name]=(name,data)
   with ZipFile(newPack,'w',ZIP_DEFLATED,compresslevel=4) as dst:
    for name in src.namelist():
     p,b=modified[name] if name in modified else (name,src.read(name));dst.writestr(p,b)
   with ZipFile(newPack) as check:
    assert check.testzip() is None and len(check.namelist())==len(src.namelist())
    for name in src.namelist():
     p,b=modified[name] if name in modified else (name,src.read(name));assert check.read(p)==b
    if side:assert b'eula=false' in check.read('Server/eula.txt')
   with ZipFile(old/assets(OLD)[6+side]) as prev,ZipFile(newPack) as full,ZipFile(out/assets(NEW)[6+side],'w',ZIP_DEFLATED,compresslevel=4) as smart:
    reuse=prev.read('SMART.tsv');smart.writestr('SMART.tsv',reuse)
    for name in prev.namelist():
     if name=='SMART.tsv':continue
     actual=modified.get(name,(name,None))[0];assert actual in full.namelist(),actual;smart.writestr(actual,full.read(actual))
 (out/'MODS.txt').write_bytes(catalog(out,NEW));names=assets(NEW)
 (out/'SHA256.txt').write_text(''.join(f'{sha((out/x).read_bytes())}  {x}\n' for x in names),encoding='ascii')
 subprocess.run([sys.executable,'v2/repair_rpg.py',str(out.resolve()),NEW,str(ecj.resolve())],cwd=Path(__file__).resolve().parents[2],check=True)
 verified=verify(out,NEW);assert len(verified)==10
 print('CELESTIAL PACK PASS 10 verified assets: exact old native mods, clean server, shared UPGRADE JAR and Smart reuse')
if __name__=='__main__':run(*map(Path,sys.argv[1:5]))
