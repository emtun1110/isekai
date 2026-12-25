"""Geometric nock proof, not screenshot-only: every native cuboid chain.
Checks all 24×12×4 Celestial and 5×12×4 legacy bows, source and optional JAR.
"""
import sys,math,json,zipfile,re,hashlib
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import gear_geometry as G
import celestial_art as C
orig_join=G.Mesh.joined_line;orig_string=G.Mesh.bow_string_arrow
records=[];segments=[]
def joined(self,a,b,w,depth,mat,z=8):
 start=len(self.elements);orig_join(self,a,b,w,depth,mat,z);segments.append((a,b,z,tuple(self.elements[start:])))
def hook(self,tips,nock_x,grip_x,draw,z=8.66,string_y=8.28,arrow_x=.55,material='ivory'):
 segments.clear();start=len(self.elements)
 orig_string(self,tips,nock_x,grip_x,draw,z,string_y,arrow_x,material)
 records.append(dict(tips=tips,nock=(nock_x,string_y,z),grip_x=grip_x,draw=draw,arrow_x=arrow_x,segments=tuple(segments),tail=tuple(self.elements[-6:] if draw else self.elements[-1:]),prefix=tuple(self.elements[:start])))
G.Mesh.joined_line=joined;G.Mesh.bow_string_arrow=hook

def contains(e,p):return G._oriented(e)[1](p)
def verify(elements,rec,key):
 n=rec['nock'];draw=rec['draw'];tips=rec['tips'];seg=rec['segments'];assert len(seg)==2,key
 # All exact requested joint nodes lie inside their two neighboring
 # oriented cuboids; therefore there is a positive-volume connection.
 for a,b,z,parts in seg:
  assert len(parts)>=1,key
  for i,e in enumerate(parts):
   for j in (i,i+1):
    p=(a[0]+(b[0]-a[0])*j/len(parts),a[1]+(b[1]-a[1])*j/len(parts),z)
    assert contains(e,p),(key,'string gap',i,j,p,e)
  assert contains(parts[-1],n),(key,'terminal nock')
  # Socket overlaps foremost string node and underlying metal tip.
  assert sum(contains(e,(a[0],a[1],z)) for e in elements)>=2,(key,'tip socket gap')
 assert sum(contains(e,n) for e in elements)>=3,(key,'nock gap')
 if draw:
  knot,shaft,head,fletch,collar,rest=rec['tail']
  assert contains(knot,n) and contains(shaft,n) and contains(collar,n),(key,'shaft/nock/string gap')
  top=(rec['grip_x']+.08,n[1]-.060,n[2]);assert contains(shaft,top) and contains(rest,top),(key,'arrow rest gap')
  body=(rec['grip_x']+.08,n[1]-.12,8.18);assert contains(rest,body) and any(contains(e,body) for e in rec['prefix']),(key,'rest/riser gap')
  # Shaft is intentionally slim; actual tip/fletches may be slightly wider.
  assert shaft['to'][1]-shaft['from'][1]<=.15 and shaft['to'][2]-shaft['from'][2]<.33,(key,'chunky shaft')
  assert shaft['from'][0]<rec['grip_x']<shaft['to'][0],(key,'shaft does not pass rest')

jar=zipfile.ZipFile(sys.argv[1]) if len(sys.argv)>1 else None
counts=[0,0];maxel=0
seen={}
for group in ('celestial','legacy'):
 for i in (range(24) if group=='celestial' else (7,18,35,36,37)):
  for grade in range(1,13):
   prev=None
   for draw in range(4):
    records.clear()
    if group=='celestial':
     model=C.model('bow',i,grade,draw);path=f'assets/isekai/models/item/celestial/bow/{i}_{grade}_{draw}.json'
    else:
     model=G.native_model(i,grade,draw,f'isekai:item/gear/f{i}_b{grade}');path=f'assets/isekai/models/item/gear/f{i}_b{grade}'+(f'_d{draw}' if draw else '')+'.json'
    assert len(records)==1,path;rec=records[0];elements=model['elements'];verify(elements,rec,path);maxel=max(maxel,len(elements));assert len(elements)<=78,(path,len(elements))
    if prev is not None:assert rec['nock'][0]>prev+.04,(path,prev,rec['nock'])
    prev=rec['nock'][0]
    if jar:assert json.loads(jar.read(path))['elements']==elements,path
    if group=='celestial' and grade==12 and draw==0:seen[i]=hashlib.sha256(json.dumps(elements,sort_keys=True).encode()).hexdigest()
    counts[group=='legacy']+=1
assert len(set(seen.values()))==24
print('BOW GEOMETRY PASS',counts,'models; all string segment joints, exact nock/shaft/rest intersections, distinct 24 variants, max cuboids',maxel)
