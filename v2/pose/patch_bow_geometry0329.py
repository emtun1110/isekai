"""Regenerate exactly bow meshes in a candidate JAR; preserve all displays.
Run after pose0329.py (or before; the generator never touches display).
"""
import sys,json,zipfile,copy,re,hashlib
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import gear_geometry as G
import celestial_art as C
PREFIX='assets/isekai/models/item/'
def geometry(name,old):
 c=re.fullmatch(PREFIX+r'celestial/bow/(\d+)_(\d+)_(\d+)\.json',name)
 l=re.fullmatch(PREFIX+r'gear/f(7|18|35|36|37)_b(\d+)(?:_d(\d+))?\.json',name)
 if c:
  i,g,d=map(int,c.groups());new=C.model('bow',i,g,d)
 elif l:
  f,g,d=int(l[1]),int(l[2]),int(l[3] or 0);new=G.native_model(f,g,d,old['textures']['mat'])
 else:return None
 assert new['textures']==old['textures'],name
 out=dict(old);out['elements']=new['elements'];assert len(out['elements'])<=78,name
 return out

def patch(src,dst):
 counts={'celestial':0,'legacy':0}
 with zipfile.ZipFile(src) as a,zipfile.ZipFile(dst,'x') as b:
  for entry in a.infolist():
   n=entry.filename;data=a.read(n)
   if n.startswith(PREFIX+'celestial/bow/') or re.fullmatch(PREFIX+r'gear/f(7|18|35|36|37)_b(\d+)(?:_d(\d+))?\.json',n):
    new=geometry(n,json.loads(data))
    if new is not None:
     data=json.dumps(new,separators=(',',':')).encode();counts['celestial' if 'celestial/' in n else 'legacy']+=1
   b.writestr(copy.copy(entry),data)
 assert counts=={'celestial':1152,'legacy':240},counts
 print('BOW MESH ONLY',counts,hashlib.sha256(Path(dst).read_bytes()).hexdigest(),flush=True)
if __name__=='__main__':patch(*sys.argv[1:3])
