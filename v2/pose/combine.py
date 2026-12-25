"""Join only independently verified held and worn visual entries, keeping all gameplay data identical."""
from pathlib import Path
import hashlib,json,sys,zipfile
ROOT=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(ROOT/'v2/celestial'))
from armor_overlay import verify as verify_wearable,allowed_class
from check_armor_visual import check as check_worn
HAND={view+'_'+hand+'hand' for view in ('firstperson','thirdperson') for hand in ('left','right')}
MIXIN='vn/isekai/mixin/PactGearItemModelMixin.class'
SELECTOR='vn/isekai/PactGearModelClient.class'
PIN='bbd123089da038e20f3e9e43fd9b734a86801a3cd29be07d63c759185feafc4d'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def verify_equipment(base,candidate,with_worn=True,with_crossbow=False):
 assert sha(base)==PIN
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(candidate) as b:
  names=set(a.namelist());new=set(b.namelist())
  assert len(names)==len(a.namelist()) and len(new)==len(b.namelist())
  assert names<=new and b.testzip() is None
  pngs=check_worn(b,a) if with_worn else set()
  models=0;active=0;crossbow=0;renderer=set();wearable=set()
  for name in new:
   x=a.read(name) if name in names else None;y=b.read(name)
   if x==y:continue
   if name=='META-INF/mods.toml':
    assert x.replace(b'version="0.3.25"',b'version="0.3.26"')==y
    continue
   if name in (MIXIN,SELECTOR) or with_worn and allowed_class(name):
    renderer.add(name);continue
   if name in pngs:
    wearable.add(name);continue
   if x is None and with_crossbow and ((name.startswith('assets/isekai/models/item/celestial/crossbow/') and name.endswith('_4.json')) or (name.startswith('assets/isekai/models/item/gear/f42_b') and name.endswith('_d4.json'))):
    x,y=json.loads(a.read(name[:-6]+'3.json')),json.loads(y)
    for key in HAND:x['display'].pop(key);y['display'].pop(key)
    assert x==y,name;crossbow+=1;continue
   if x is None and name.startswith('assets/isekai/models/item/celestial/trident/') and name.endswith('_1.json'):
    x,y=json.loads(a.read(name[:-6]+'0.json')),json.loads(y)
    for key in HAND:x['display'].pop(key);y['display'].pop(key)
    assert x==y,name;active+=1;continue
   assert x is not None and name.startswith(('assets/isekai/models/item/celestial/','assets/isekai/models/item/gear/')) and name.endswith('.json'),name
   x,y=json.loads(x),json.loads(y)
   for key in HAND:x['display'].pop(key);y['display'].pop(key)
   assert x==y,name;models+=1
  assert models==12132 and active==288 and crossbow==(300 if with_crossbow else 0) and {MIXIN,SELECTOR}<=renderer,(models,active,renderer)
  assert set(pngs)==wearable
  if with_worn:assert all(any(n==f'vn/isekai/{c}.class' for n in renderer) for c in ('PactGearArmorDetails','CelestialPlumes','CelestialWingFit'))
  assert not any(n.endswith(('ShieldClientQA.class','WearableClientQA.class','CelestialWingFitCheck.class')) for n in new)
  print('EQUIPMENT EXACT BYTE SCOPE PASS',models,'hand models +',active,'dedicated trident use states,',crossbow,'charged crossbow display states,',len(wearable),'worn textures,',len(renderer),'visual renderer class entries. All other entries byte-identical.',flush=True)
def combine(base,held,worn,manifest,out):
 verify_equipment(base,held,False)
 m=json.loads(manifest.read_text())
 assert m['input_sha256']==sha(base) and m['output_sha256']==sha(worn)
 changed=verify_wearable(base,worn)
 assert sorted(m['changed'])==sorted(changed)
 out.parent.mkdir(parents=True,exist_ok=True)
 with zipfile.ZipFile(held) as h,zipfile.ZipFile(worn) as w,zipfile.ZipFile(out,'x',zipfile.ZIP_DEFLATED,compresslevel=4) as o:
  for info in h.infolist():
   if info.filename not in changed:o.writestr(info,h.read(info.filename))
  for n in sorted(changed):o.writestr(n,w.read(n))
 assert sorted(verify_wearable(held,out))==sorted(changed)
 with zipfile.ZipFile(worn) as a,zipfile.ZipFile(out) as b:
  for n in changed:assert a.read(n)==b.read(n),n
 verify_equipment(base,out)
 print('COMBINED SHA256',sha(out),flush=True)
def verify_held_delta(previous,new):
 with zipfile.ZipFile(previous) as p,zipfile.ZipFile(new) as n:
  old=set(p.namelist());extra=set(n.namelist())-old
  assert old<=set(n.namelist()) and len(extra)==288
  assert all(x.startswith('assets/isekai/models/item/celestial/trident/') and x.endswith('_1.json') for x in extra)
  assert {k for k in old if p.read(k)!=n.read(k)}=={SELECTOR}
 print('HELD QA DELTA PASS: only 288 throw models and model selector changed')
if __name__=='__main__':
 if sys.argv[1]=='--verify-delta':verify_held_delta(Path(sys.argv[2]),Path(sys.argv[3]))
 elif sys.argv[1]=='--verify':verify_equipment(Path(sys.argv[2]),Path(sys.argv[3]),with_crossbow=True)
 else:combine(*map(Path,sys.argv[1:6]))
