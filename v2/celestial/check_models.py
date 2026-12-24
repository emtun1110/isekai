"""Run against rebuilt jar; no third-party packages, game saves or network."""
import json,hashlib,sys,zipfile,collections
from pathlib import Path
def verify(path):
 with zipfile.ZipFile(path) as jar:
  assert jar.testzip() is None
  files=set(jar.namelist())
  assert len(files)==len(jar.namelist())
  groups=set();shapes=collections.defaultdict(set);base=draw=legacy=0
  entries=[p for p in files if p.startswith(('assets/isekai/models/item/celestial/','assets/isekai/models/item/gear/')) and p.endswith('.json')]
  for path in sorted(entries):
   m=json.loads(jar.read(path));tex=m['textures']['mat'].split(':')[1]
   assert 'assets/isekai/textures/'+tex+'.png' in files,path
   assert len(m['display'])==8 and m['elements'],path
   geo=[]
   for b in m['elements']:
    a,c=b['from'],b['to']; rot=b.get('rotation',{})
    assert rot.get('angle',0) in (-45,-22.5,0,22.5,45) and b['faces'],path
    assert all(-16<=x<y<=32 for x,y in zip(a,c)),path
    assert all(f['texture']=='#mat' and all(0<=q<=16 for q in f['uv']) for f in b['faces'].values()),path
    geo.append((a,c,rot))
   if '/gear/' in path:legacy+=1;continue
   k,name=path.split('/')[-2:];i,g,d=map(int,name[:-5].split('_'))
   groups.add(k)
   assert 0<=i<24 and 1<=g<=12 and 0<=d<={'bow':3,'crossbow':3,'shield':1}.get(k,0)
   if d:draw+=1
   else:base+=1
   shapes[k,d].add(hashlib.sha256(str(geo).encode()).digest())
  assert (base,draw,legacy,len(groups))==(9504,2016,764,33),(base,draw,legacy,len(groups))
  assert all(len(s)==288 for s in shapes.values()),[(k,len(s)) for k,s in shapes.items() if len(s)!=288]
  print('OK',base,'base',draw,'draw/block',legacy,'legacy',len(groups),'groups')
if __name__=='__main__':verify(sys.argv[1])
