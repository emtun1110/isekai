"""Re-author .27-held transforms only. No classes or other display/mesh bytes changed."""
import json,zipfile,sys,hashlib,copy,re
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from gear_geometry import display,HELD_STYLE,LEGACY_HELD
from celestial_art import FORM
PREFIX='assets/isekai/models/item/'
HAND={view+'_'+hand+'hand' for view in ('firstperson','thirdperson') for hand in ('left','right')}
def patch(source,out):
 counts={}
 with zipfile.ZipFile(source) as a,zipfile.ZipFile(out,'x',zipfile.ZIP_DEFLATED,compresslevel=4) as b:
  for entry in a.infolist():
   n=entry.filename;data=a.read(n)
   m=re.fullmatch(PREFIX+r'celestial/([a-z_]+)/\d+_\d+_(\d+)\.json',n)
   legacy=re.fullmatch(PREFIX+r'gear/f(\d+)_b\d+(?:_d(\d+))?\.json',n)
   cfg=None;kind=''
   if m and (m[1] in HELD_STYLE or m[1]=='shield'):
    kind=m[1];cfg=display(FORM[kind],int(m[2]),kind)
   elif legacy and (int(legacy[1]) in LEGACY_HELD or int(legacy[1])==12):
    kind='legacy';cfg=display(int(legacy[1]),int(legacy[2] or 0))
   if cfg:
    model=json.loads(data);model['display'].update({k:cfg[k] for k in HAND})
    new=json.dumps(model,separators=(',',':')).encode()
    if json.loads(new)!=json.loads(data):data=new;counts[kind]=counts.get(kind,0)+1
   b.writestr(copy.copy(entry),data)
 with zipfile.ZipFile(source) as a,zipfile.ZipFile(out) as b:
  assert a.namelist()==b.namelist() and b.testzip() is None
  actual=0
  for n in a.namelist():
   x,y=a.read(n),b.read(n)
   if x==y:continue
   assert n.startswith(PREFIX) and n.endswith('.json'),n
   x,y=json.loads(x),json.loads(y)
   for k in HAND:x['display'].pop(k);y['display'].pop(k)
   assert x==y,n
   actual+=1
  assert actual==sum(counts.values())>9000
 print('POSE0328 ONLY HAND TRANSFORMS',actual,counts,hashlib.sha256(Path(out).read_bytes()).hexdigest(),flush=True)
if __name__=='__main__':patch(*sys.argv[1:3])
