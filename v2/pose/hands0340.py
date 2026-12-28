"""Grip-anchored bow/shield refinement for the current installed ISEKAI JAR.
Only four held display transforms per model are changed; mesh, texture,
other display contexts, gameplay bytes and asset identity are preserved.
"""
import sys,json,zipfile,copy
from pose0329 import describe,HAND,applied,mv,add,sub,grip,xyz,scale_pose

def refine(p,key,kind,f,draw,style):
 sign=1 if key.endswith('righthand') else -1
 R,t,s=applied(p,sign)
 gp=tuple((a-8)/16 for a in grip(f,kind,style))
 anchor=add(t,mv(R,tuple(gp[i]*s[i] for i in range(3))))
 angles=list(p['rotation'])
 if style=='bow':
  if key.startswith('third'):
   # Both hands must point the asymmetric mesh's -X arrow forward.
   # The native left-hand mirror previously reversed its arrow.
   angles=[0 if draw else 90,-90*sign,0]
   # Fit the hand-to-hand extent of an ordinary humanoid; no oversized
   # bow between the hands. Preserve native use-driven bending and timing.
   s=(.98,1.42,1.0)
   anchor=(0,0,0)
  else:
   # Retain vanilla's draw animation and model-local anchor. Moving this
   # independently per stage produces an undesirable leap during charge.
   anchor=add(anchor,(-sign*.012,-.015,-.025))
 elif style=='shield':
  s=tuple(q*1.10 for q in s)
  if key.startswith('third'):anchor=(0,0,0)
  else:
   # Move the slightly larger plate down/out and deeper by a few pixels
   # to maintain peripheral visibility rather than cover the reticle.
   anchor=add(anchor,(sign*.020,-.015,-.055))
 else:return p
 newR=xyz(angles[0],sign*angles[1],sign*angles[2])
 t=sub(anchor,mv(newR,tuple(gp[i]*s[i] for i in range(3))))
 return scale_pose(p,s,angles,t,sign)

def patch(source,out):
 counts={}
 with zipfile.ZipFile(source) as a,zipfile.ZipFile(out,'x') as b:
  for entry in a.infolist():
   n=entry.filename;data=a.read(n);spec=describe(n)
   if spec and spec[-1] in ('bow','shield'):
    k,f,d,style=spec;m=json.loads(data)
    for key in HAND:m['display'][key]=refine(m['display'][key],key,k,f,d,style)
    data=json.dumps(m,separators=(',',':')).encode()
    counts[style]=counts.get(style,0)+1
   b.writestr(copy.copy(entry),data)
 assert counts=={'bow':1392,'shield':600},counts
 print('HANDS OVERLAY',counts)
if __name__=='__main__':patch(*sys.argv[1:3])
