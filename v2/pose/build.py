"""Resource-only held pose candidate. No gameplay classes or NBT/data are modified."""
import hashlib,json,sys,zipfile
from pathlib import Path
root=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(root/'v2'))
from celestial_art import FORM,DRAW,camera
from gear_geometry import display,ARMOR,JEWEL
from gear_models import expected
base,server,out=map(lambda p:Path(p).resolve(),sys.argv[1:4])
pin="bbd123089da038e20f3e9e43fd9b734a86801a3cd29be07d63c759185feafc4d"
digest=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
assert digest(base)==digest(server)==pin
out.parent.mkdir(parents=True,exist_ok=True)
assert not out.exists()
HAND={view+'_'+hand+'hand' for view in ('firstperson','thirdperson') for hand in ('left','right')}
prefix='assets/isekai/models/item/'
with zipfile.ZipFile(base) as src:
 patch={}
 additions={}
 def update(name,pose):
  original=json.loads(src.read(name))
  # Preserve authored geometry, palette, textures, GUI/ground/fixed/head and all gameplay.
  d=original["display"]
  nextd={**d,**{k:pose[k] for k in HAND}}
  if d!=nextd:
   original["display"]=nextd
   patch[name]=json.dumps(original,separators=(',',':')).encode()
  return bool(d!=nextd)
 n=0
 for group,f in FORM.items():
  for i in range(24):
   for grade in range(1,13):
    for draw in range(DRAW.get(group,0)+1):
     key=f'{prefix}celestial/{group}/{i}_{grade}_{draw}.json'
     if group=='trident' and draw:
      original=json.loads(src.read(f'{prefix}celestial/{group}/{i}_{grade}_0.json'))
      pose=camera(group,f,draw)
      original['display'].update({k:pose[k] for k in HAND})
      additions[key]=json.dumps(original,separators=(',',':')).encode()
     else:n+=update(key,camera(group,f,draw))
 legacy=0
 for f,g,d,key in expected():
  if f in ARMOR|JEWEL|{25}:continue
  legacy+=update(f'{prefix}gear/{key}.json',display(f,d))
 toml=src.read('META-INF/mods.toml')
 assert toml.count(b'version="0.3.25"')==2
 patch['META-INF/mods.toml']=toml.replace(b'version="0.3.25"',b'version="0.3.26"')
 with zipfile.ZipFile(out,'x',zipfile.ZIP_DEFLATED,compresslevel=4) as dst:
  for entry in src.infolist():
   dst.writestr(entry,patch.get(entry.filename,src.read(entry.filename)))
  for key,blob in sorted(additions.items()):dst.writestr(key,blob)
 assert n>8000 and legacy>200,(n,legacy)
with zipfile.ZipFile(base) as old,zipfile.ZipFile(out) as new:
 assert new.testzip() is None
 assert set(new.namelist())-set(old.namelist())==set(additions)
 assert len(additions)==288
 for name in additions:
  x=json.loads(old.read(name[:-6]+'0.json'))
  y=json.loads(new.read(name))
  for key in HAND:x['display'].pop(key);y['display'].pop(key)
  assert x==y,name
 for name in old.namelist():
  a,b=old.read(name),new.read(name)
  if name not in patch:assert a==b,name
  elif name.endswith('.json'):
   x,y=json.loads(a),json.loads(b)
   for key in HAND:
    x['display'].pop(key);y['display'].pop(key)
   assert x==y,name
  else:assert name=='META-INF/mods.toml'
print(f'POSE RESOURCE ONLY PASS {n} celestial + {legacy} legacy changed models; 288 dedicated trident use models; all gameplay classes and non-hand properties byte-identical; SHA-256 {digest(out)}')
