"""Independent local verification of the exact candidate across all four packs."""
from pathlib import Path
import sys,re,hashlib,zipfile,json,tempfile
root=Path(__file__).resolve().parents[2];sys.path.insert(0,str(root/'v2'))
from release_assets import verify,BATS
from merge import AUDIT as PIN
old,new,candidate=map(lambda q:Path(q).resolve(),sys.argv[1:4])
assert len(verify(old,'0.3.26'))==10 and len(verify(new,'0.3.27'))==10
binary=candidate.read_bytes()
for name in BATS:assert (old/name).read_bytes()==(new/name).read_bytes(),name
sha=lambda b:hashlib.sha256(b).hexdigest()
for side,prefix,oldname,newname in [('Client','overrides/','ISEKAI-0.3.26-Client.mrpack','ISEKAI-0.3.27-Client.mrpack'),('Server','Server/','Isekai-0.3.26-Server.zip','Isekai-0.3.27-Server.zip')]:
 with zipfile.ZipFile(old/oldname) as a,zipfile.ZipFile(new/newname) as b,zipfile.ZipFile(new/f'Smart-{side}.zip') as smart,zipfile.ZipFile(old/f'Smart-{side}.zip') as prevsmart:
  mods=lambda z:{n:sha(z.read(n)) for n in z.namelist() if n.startswith(prefix+'mods/') and n.endswith('.jar') and '/Isekai-' not in n}
  assert mods(a)==mods(b)
  oldjar=prefix+'mods/Isekai-0.3.26.jar';newjar=prefix+'mods/Isekai-0.3.27.jar'
  allowed={oldjar,newjar,prefix+'DANH-SACH-MOD.tsv','modrinth.index.json','CHAY-SERVER.bat','Server/HUONG-DAN.txt','overrides/00-MRPACK.txt','overrides/ISEKAI-CLIENT.txt','ISEKAI-SERVER.txt','Server/SHA256.txt'}
  assert set(a.namelist())-{oldjar}==set(b.namelist())-{newjar}
  assert set(prevsmart.namelist())-{oldjar}==set(smart.namelist())-{newjar}
  for n in set(a.namelist())-allowed:assert a.read(n)==b.read(n),n
  for n in smart.namelist():
   if n!='SMART.tsv':assert smart.read(n)==b.read(n),n
   else:assert smart.read(n)==prevsmart.read(n)
  assert sha(a.read(oldjar))==PIN,'official client/server baseline'
  path=prefix+'mods/Isekai-0.3.27.jar'
  assert b.read(path)==smart.read(path)==binary
  assert not any(re.search(r'(^|/)(world|world_nether|world_the_end|saves|playerdata)(/|$)',p) for p in b.namelist())
  if side=='Server':
   assert 'Server/giftcode.txt' not in b.namelist() and 'Server/treasure.txt' not in b.namelist()
   assert b.read('Server/giftcode-7-example.txt')==(root/'v2/treasure/giftcode-7-example.txt').read_bytes()
  print(side,'unchanged other mod binaries',len(mods(b)))
with zipfile.ZipFile(candidate) as z:
 assert z.read('META-INF/mods.toml').count(b'version="0.3.27"')==2
 assert not any('Treasure' in n and 'Check.class' in n for n in z.namelist())
 model=json.loads(z.read('assets/isekai/models/item/treasure_chest.json'))
 assert [row['predicate']['custom_model_data'] for row in model['overrides']]==list(range(1,14))+list(range(51,64))+list(range(101,114))
print('EQUIPMENT EXACT PACKAGE PASS 10 files / 4 matching JARs / 39 models',sha(binary))
