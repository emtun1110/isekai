"""Celestial Forge II. Native model space, hilt at (8, 3), bisymmetric bevels."""
from gear_geometry import Mesh,display
import math,json
from pathlib import Path

# Body construction and material atlas. Retain per-line materials for the old paths.
FORM=dict(longsword=1,katana=2,rapier=3,hammer=4,spear=5,scythe=6,bow=7,staff=8,
 sword=10,axe=11,shield=12,crossbow=42,greatsword=26,cutlass=27,greataxe=28,
 halberd=29,glaive=30,warglaive=31,twinblade=32,sai=33,chakram=34,
 dagger=10,battlestaff=19,claws=33,gauntlet=11,heavy_special=4,launcher=42,
 mace=4,shredder=34,sickle=6,skillet=11,trident=5,wand=19)
DRAW={'bow':3,'crossbow':3,'shield':1}
# Number of rays, sweep direction, shoulder length, jewel shape, metal silhouette
# are independent of rarity. Stable order is CelestialForge.DESIGNS.
SWEEP=(1,-1,0,2,-2,1, -1,2,1,0,-2,-1, 1,0,2,-2,-1,0, 2,1,-1,-2,0,2)
class Art(Mesh):
 def line(self,a,b,w,mat,z=8,d=.44):
  # Subdivide off-axis lines to keep endpoints joined on vanilla's angle grid.
  dx,dy=b[0]-a[0],b[1]-a[1]
  angle=math.atan2(dy,dx);step=math.pi/8
  drift=abs(math.sin(angle-round(angle/step)*step))*math.hypot(dx,dy)
  n=max(1,math.ceil(drift/(w*.82)))
  for i in range(n):
   p=lambda j:(a[0]+dx*j/n,a[1]+dy*j/n)
   self.beam(p(i),p(i+1),w,d,mat,z)
 def ring(self,x,y,r,w,mat,z=8,skip=()):
  points=[(x+r*math.cos((i+.5)*math.pi/4),y+r*math.sin((i+.5)*math.pi/4)) for i in range(9)]
  for i in range(8):
   if i not in skip:self.beam(points[i],points[i+1],w,.38,mat,z)
 def star(self,x,y,s,z):
  b=self.centered
  for sign in (-1,1):
   dz=sign*z
   b(x,y,s*1.3,s*1.3,.38,'gold',45,8+dz)
   b(x,y,s*.87,s*.87,.26,'gem',45,8+dz+sign*.21)
   if self.ornate:b(x,y,s*.32,s*.32,.15,'gemlight',45,8+dz+sign*.39)
 def quillons(self,x,y,z):
  i=self.i;b=self.centered
  for side in (-1,1):
   r=1.05+.22*(i%6)+.035*self.g
   u=x+side*r;v=y+SWEEP[i]*r*.42
   self.line((x,y),(u,v),.32,'gold',8,z*2)
   if self.ornate or i>=18:
    self.line((u,v),(u+side*.48,v+(.48 if i%2 else -.48)),.21,'edge')
   if self.royal:
    b(u,v,.41,.41,.61,'gem',45)
    self.line((x,y-.4),(x+side*r*.66,y-.4),.19,'goldlight')
  self.star(x,y,.57+self.g*.019,z)
 def blade(self,k):
  b=self.centered;i=self.i; y=4.5
  w={'greatsword':1.63,'katana':.62,'rapier':.36,'cutlass':1.04,'dagger':.92,'sword':.95}.get(k,.79)
  h={'dagger':6.7,'sword':8.9,'cutlass':9.1}.get(k,10.62)-.14*(i//6)
  self.grip(8,.82,y,.64,.68)
  bend={'katana':1.18,'cutlass':2.1}.get(k,0)
  if bend:
   a=(8,y)
   for t in (.46,.72,.89,1):
    c=(8+bend*t**3,y+h*t)
    self.line(a,c,w*(1.08-.46*t),'steel',8,.52)
    self.line((a[0]-w*.31,a[1]),(c[0]-w*.31,c[1]),.18,'edge',8,.58)
    a=c
   b(*a,.42,.42,.46,'edge',45)
  else:
   b(8,y+h*.45,w,h*.9,.54,'steel')
   b(8-w*.43,y+h*.45,.14,h*.9,.59,'edge')
   for j in range(5):
    b(8,y+h*(.91+.02*j),max(.09,w*(.92-.19*j)),h*.021,.45-j*.055,'edge')
   if k=='rapier':self.ring(8,3.66,1.09,.17,'gold',8.36,(3,4))
   if w>.5:
    b(8,y+h*.39,w*.29,h*.78,.57,'accent' if self.ornate else 'spine')
    if self.royal:
     for j in range(3):b(8,y+2+j*1.3,.3,.3,.64,'gemlight',45)
   if k=='greatsword':
    for side in [-1,1]:b(8+side*.82,6.2,.2,3.45,.47,'gold')
  self.quillons(8,y,.5)
 def arch(self,k):
  b=self.centered;i=self.i;d=self.draw
  cross=k in ('launcher','crossbow')
  if cross:
   b(8,6.15,.86,10,.98,'spine');b(8,6.6,.27,9,.99,'gold')
   b(8,3,1.24,3.7,.94,'wrap');b(8,9.9,3,.56,1.14,'steel')
   if k=='launcher':b(8,11,2,5,1.25,'steel')
  else:b(6,8,.59,3,.7,'wrap')
  for side in [-1,1]:
   def xy(a,h):return (8+side*h,10-a) if cross else (6+a,8+side*h)
   l=1.22+.19*(i%6)
   pts=[xy(0,1 if not cross else 0),xy(-.6,2.35),xy(-.6,3.38),xy(l-1,4.98),xy(l+d*.32,6.62-d*.18)]
   for j,(a,c) in enumerate(zip(pts,pts[1:])):
    self.line(a,c,.56-.07*j,['gold','spine','steel','goldlight'][j],8,.62)
   tip=pts[-1]
   self.line(tip,xy(l+d*(1.65 if cross else 1.49),0),.092,'chain',7.91,.115)
   b(*tip,.4,.4,.51,'gold',45)
   self.star(*pts[2],.42,.32)
   if self.ornate:self.line(pts[2],xy(.41,3.38+SWEEP[i]*.44),.23,'accent')
   if self.royal:
    self.line(pts[1],xy(-1.64,3.38),.24,'gold')
    b(*xy(-1.64,3.38),.32,.32,.43,'gemlight',45)
  if d:
   x=l+d*(1.65 if cross else 1.49)
   if cross:
    b(8,11.6-x*.5,.14,3.2+x,.18,'ivory',0,8.65);b(8,13.2,.48,.48,.26,'gem',45,8.65)
   else:
    b((6+x)/2,8,6+x,.145,.18,'ivory',0,8.53);b(.25,8,.48,.48,.26,'gem',45,8.53)
  if cross:self.star(8,10,.68,.65)
 def focus(self,k):
  i=self.i;b=self.centered;r=1.57+.12*(i%6);y=12.68
  start=3.9 if k=='wand' else .71
  b(8,(start+11.4)/2,.39,11.4-start,.47,'spine')
  b(8,start,.54,.54,.61,'gold',45);b(8,5.5,.55,2.9,.58,'wrap')
  self.ring(8,y,r,.26,'gold',8,[(1,),(0,1,2),(),(2,3)][i//6])
  if k=='battlestaff':self.ring(8,1.5,.93,.28,'steel')
  self.star(8,y,.93,.19);self.star(8,10.84,.49,.36)
  if self.ornate:
   b(8,y,.17,3.94,.24,'gemlight')
   for s in (-1,1):
    x=8+s*r*.924
    b(x,y-.96,.09,1.96,.14,'chain')
    b(x,y-1.98,.38,.38,.36,'gem',45)
  if self.royal:self.ring(8,y,r+.46,.135,'accent',8.08,(1,5))
 def make(self,k,i):
  self.i=i;b=self.centered
  if k in ('katana','longsword','sword','dagger','cutlass','greatsword','rapier'):self.blade(k);anchor=(8,4.5)
  elif k in ('bow','crossbow','launcher'):self.arch(k);anchor=(8,10) if k!='bow' else (6,8)
  elif k in ('staff','wand','battlestaff'):self.focus(k);anchor=(8,10.84)
  else:
   if k in ('trident','claws','gauntlet','mace','skillet'):
    b(8,5,.58,8.6,.63,'wrap');b(8,8.9,3.46,.61,.85,'gold')
    if k=='skillet':self.ring(8,11.48,3.05,.5,'steel');b(8,11.48,4.45,4.45,.48,'spine')
    elif k=='mace':
     for a in (0,45):b(8,11.4,3.88,3.88,1.8,'steel',a)
    else:
     for s in (-1,0,1):b(8+s*1.52,11.3,.46,5.32+(1-abs(s)),.45,'edge',s*22.5 if k=='claws' else 0)
     if k=='gauntlet':b(8,7.1,4,5,2.38,'steel')
   else:self.build()
   if k in ('sickle','heavy_special','shredder'):
    for s in (-1,1):b(8+1.5*s,9.5,.38,4,.58,'gold',s*45)
   anchor=(8,9 if k!='shield' else 9.15)
   self.quillons(*anchor,1.62 if k=='shield' else 1.04)
  x,y=anchor
  # Signature: four distinct crest constructions, six different spans per house.
  z=10.06 if k=='shield' else 9.54
  if k=='bow':y=9.3
  for s in (-1,1):
   l=.55+.128*(i%6);p=(x+s*l,y)
   q=[(x,y+l),(x+s*l,y+l),(x,y-l),(x+s*l*.62,y-l)][i//6]
   self.line((x,y),p,.133,'gold',z,.22)
   self.line(p,q,.15,'goldlight',z,.21)
   if i//6==3:self.line(p,(x+s*l*1.5,y+l*.5),.17,'gold',z,.21)
  # Pin reaches the body, supporting the wire filigree.
  b(x,y,.24,.24,z-8,'gold',0,(8+z)/2)
  b(x,y,.34+self.g*.019,.34+self.g*.019,.31,'gem',45,z+.09)
  b(x,y,.115,1.02+self.g*.105,.17,'ivory',0,z+.28)
  if self.g==12:self.ring(x,y,1.38,.115,'gemlight',z+.12,(1,5))
  return self.elements

def model(k,i,g,d=0,f=None):
 f=f or FORM[k]
 return dict(parent='minecraft:block/block',ambientocclusion=False,gui_light='front',
  textures={'mat':f'isekai:item/gear/f{f}_b{g}','particle':'#mat'},
  display=display(f,d),elements=Art(f,g,d).make(k,i))

def finery(f,g):
 m=Art(f,g,0);b=m.centered
 if f==25:
  b(8,8,.61,3.46,.73,'spine')
  for s in (-1,1):
   m.line((8,8),(8+s*5.8,13.8),.45,'gold')
   for j in range(6):
    x=8+s*(.78+j*.91);y=8.8+j*.91
    length=3.18+j*.54+g*.081
    b(x+s*.191*length,y-.46*length,.81,length,.49,'steel' if j%2 else 'ivory',s*22.5)
    b(x+s*.191*length,y-.46*length,.16,length,.56,'accent' if g>=5 else 'gold',s*22.5)
    if g>=9:b(x,y,.42,.42,.79,'gem',45)
  m.star(8,8,1.16,.44)
 elif f in (17,21,22,23,24):
  if f in (23,24):
   for s in (-1,1):
    for a,c in [((8+s*4,13),(8+s*3,10.6)),((8+s*3,10.6),(8,7.6))]:
     m.line(a,c,.21,'gold')
    b(8+s*3,10.6,.43,.43,.46,'gem',45)
   m.ring(8,5.63,2.13,.28,'gold')
   m.star(8,5.63,1.08,.32)
   b(8,5.63,.18,4.09,.54,'goldlight')
   if f==24:b(8,3.4,.73,1.16,.54,'gem')
  else:
   m.ring(8,7,3,.66,'gold')
   m.star(8,9.82,1.46,.4)
   if f==22:m.ring(8,7,2.35,.29,'steel')
  if g>=5:
   for s in (-1,1):b(8+s*1.6,7.36 if f>=23 else 9.66,.53,.53,.53,'gem',45)
  if g>=9:m.ring(8,5.63 if f>=23 else 9.82,1.54,.19,'accent',8.54,(1,5))
  b(8,7.7 if f>=23 else 10.16,.26,1+g*.161,.42,'goldlight',0,8.63)
 else:
  m.armor()
  # Small rank-specific setting on the outward face.
  front=max(e['to'][2] for e in m.elements)
  x,y={0:(8,11),1:(8,9),2:(8,12),3:(5,6)}[(f-13)%30]
  b(x,y,.49,.51+.058*g,front-7.78,'gold',0,(front+8)/2)
  if g>=5:b(x,y,.38,.38,.25,'gem',45,front+.19)
 return m.elements

def entries():
 from gear_models import expected
 for k,f in FORM.items():
  for i in range(24):
   for g in range(1,13):
    for d in range(DRAW.get(k,0)+1):
     yield f'celestial/{k}/{i}_{g}_{d}',model(k,i,g,d)
 for f,g,d,key in expected():
  if f not in {13,14,15,16,17,21,22,23,24,25,43,44,45,46}:continue
  yield 'gear/'+key,dict(parent='minecraft:block/block',ambientocclusion=False,gui_light='front',
   textures={'mat':f'isekai:item/gear/f{f}_b{g}','particle':'#mat'},display=display(f,d),elements=finery(f,g))
def install(data):
 for key,obj in entries():
  data['assets/isekai/models/item/'+key+'.json']=json.dumps(obj,separators=(',',':')).encode()
