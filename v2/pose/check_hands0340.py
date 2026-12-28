"""Verify held-only refinement against exact latest binary (all bow/shield states)."""
import sys,json,zipfile,math
from collections import Counter
from pose0329 import describe,HAND,applied,mv,add,sub,norm,matmul,grip,vertices,project,native,xyz,rot

def check(old,new):
 counts=Counter(); stages={}
 with zipfile.ZipFile(old) as a,zipfile.ZipFile(new) as b:
  assert a.namelist()==b.namelist()
  for n in a.namelist():
   spec=describe(n)
   if not spec or spec[-1] not in ('bow','shield'):
    assert a.getinfo(n).CRC==b.getinfo(n).CRC,n
    continue
   k,f,d,style=spec
   x,y=map(json.loads,(a.read(n),b.read(n)))
   before,after=[m.pop('display') for m in (x,y)]
   assert x==y and {q:v for q,v in before.items() if q not in HAND}=={q:v for q,v in after.items() if q not in HAND}
   if style=='bow':
    # Same camera-space attachment for all three native pull frames.
    # Third-person pull frames share one grip and orientation too.
    family=(n.rsplit('_',1)[0] if k else n.split('_d')[0].removesuffix('.json'))
    first=tuple(after[q] for q in sorted(HAND) if q.startswith('first'))
    assert stages.setdefault((family,'first'),first)==first,n
    if d:
     third=tuple(after[q] for q in sorted(HAND) if q.startswith('third'))
     assert stages.setdefault((family,'third'),third)==third,n
   for sign in (-1,1):
    hand='right' if sign>0 else 'left'
    R,t,s=applied(after['thirdperson_'+hand+'hand'],sign)
    g=grip(f,k,style)
    gp=tuple((g[i]-8)*s[i]/16 for i in range(3))
    assert norm(add(t,mv(R,gp)))<.00001,(n,hand,'grip')
    if style=='bow' and d:
     world=matmul(matmul(rot('y',-sign*5.73),rot('x',-90)),matmul(xyz(-90,180,0),R))
     arrow=mv(world,(-1,0,0));up=mv(world,(0,1,0))
     assert arrow[2]<-.97 and abs(arrow[0])<.25 and up[1]<-.97,(n,hand,arrow,up)
    p=after['firstperson_'+hand+'hand'];R,t,s=applied(p,sign)
    if style=='shield':
     assert 1.07<=s[0]/before['firstperson_'+hand+'hand']['scale'][0]<=1.13,(n,'scale')
    for prog in ([.05,.3,.6,1.] if d and style=='bow' else [0]):
     anchor,N=native(sign,prog,style)
     bnd=project(vertices(y),matmul(N,R),s,add(anchor,mv(N,t)),sign)
     xmin,xmax,ymin,ymax,zmax=bnd
     if style=='shield':
      assert xmin>.035 and xmax<.97 and ymax<.72 and ymin>-1.32 and zmax<-.21,(n,hand,bnd)
     else:
      assert xmin>-.10 and xmax<1.75 and ymax<1.45 and ymin>-2.35 and zmax<-.19,(n,hand,bnd)
   counts[style]+=1
 assert counts=={'bow':1392,'shield':600},counts
 print('HANDS VERIFIED',counts,'all only held transforms; both left/right aim and grip; projected visibility')
if __name__=='__main__':check(*sys.argv[1:3])
