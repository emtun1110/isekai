"""Celestial Forge II. Native model space, hilt at (8, 3), bisymmetric bevels."""
from gear_geometry import Mesh,display
import math,json,copy
from pathlib import Path

# Body construction and material atlas. Retain per-line materials for the old paths.
FORM=dict(longsword=1,katana=2,rapier=3,hammer=4,spear=5,scythe=6,bow=7,staff=8,
 sword=10,axe=11,shield=12,crossbow=42,greatsword=26,cutlass=27,greataxe=28,
 halberd=29,glaive=30,warglaive=31,twinblade=32,sai=33,chakram=34,
 dagger=10,battlestaff=19,claws=33,gauntlet=11,heavy_special=4,launcher=42,
 mace=4,shredder=34,sickle=6,skillet=11,trident=5,wand=19)
DRAW={'bow':3,'crossbow':3,'shield':1,'trident':1}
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
  if self.royal:
   for side in (-1,1):
    self.line((8+side*.38,y+.3),(8+side*1.18,y+2.23),.14,'goldlight',8,.32)
    b(8+side*1.18,y+2.23,.26,.26,.35,'gem',45)
   if self.g==12:
    b(8,y+1.48,.34,2.4,.65,'gem')
    b(8,y+1.54,.12,2.72,.68,'gemlight')
  if self.ornate:
   if k in ('greatsword','longsword','sword'):
    b(8,y+h*.43,w*.32,h*.78,.61,'spine')
    b(8,y+h*.43,w*.11,h*.74,.65,'gemlight')
    if k=='greatsword':
     for s in (-1,1):
      b(8+s*.58,8.48,.09,6.85,.64,'gold')
   for j in range(1,4):
    u=.16*j
    b(8+bend*u**3,y+h*u,.18,.18,.76,'goldlight',45)
  if self.royal:
   for side in (-1,1):
    self.line((8+side*.36,y),(8+side*2.16,y+.77),.21,'steel',8.33)
    self.line((8+side*2.16,y+.77),(8+side*2.63,y+1.24),.16,'goldlight',8.33)
   b(8,1.03,.56,.56,.87,'gem',45)
  self.quillons(8,y,.5)
 def arch_bow(self):
  # Four structural bow houses, six different spans each. A connected
  # sculpted riser and tapering limbs carry the metal inlay; jewels are
  # seated on the structure rather than thin free-floating branches.
  b=self.centered;i=self.i;d=self.draw;g=self.g;house=i//6
  l=1.95+.14*(i%6)
  # Stronger grip/riser with real connections. Retain native grip (6,8,8).
  b(6,8,.94,2.52,1.00,'wrap')
  for side in (-1,1):
   def xy(x,y):return (6+x,8+side*y)
   profiles=(
    ((0,1.06),(-.48,2.35),(-.66,3.45),(l-.96,5.04)),
    ((0,1.06),(-.24,2.45),(-.36,3.55),(l*.55-.48,5.22)),
    ((0,1.06),(-.82,2.20),(.10,3.55),(l-.25,4.90)),
    ((0,1.06),(-.88,2.35),(-1.00,3.40),(l-.80,5.15)))
   pts=[xy(x,y) for x,y in profiles[house]]+[xy(l+d*.30,6.62-d*.18)]
   width=.82+.021*g;depth=.83+.022*g
   for j,(a,c) in enumerate(zip(pts,pts[1:])):
    w=width*(1.,.93,.78,.57)[j];r=depth*(1.,1.,.92,.78)[j]
    self.line(a,c,w,'gold' if self.ornate else 'steel',8,r)
    self.line(a,c,w*.55,'spine' if self.ornate else 'wood',8,r+.115)
   # Faceted joints form part of the load-bearing riser and shoulder.
   b(*pts[0],1.12,.48,1.13,'gold' if self.ornate else 'steel')
   b(*pts[1],width*.89,.72,depth+.14,'steel',22.5)
   b(*pts[2],width*.74,.69,depth+.08,'gold' if self.ornate else 'steel',22.5)
   if self.ornate:
    b(*pts[2],width*.54,.54,.22,'gem',45,8+depth*.49)
    b(*pts[2],width*.54,.54,.22,'gem',45,8-depth*.49)
   if self.royal:
    # Integrated short swept shoulder brace, both ends on the limb.
    a=pts[1];c=pts[2];mid=((a[0]+c[0])/2-.28,(a[1]+c[1])/2)
    self.line(a,mid,.34,'goldlight',8,.66)
    self.line(mid,c,.34,'goldlight',8,.66)
    b(*pts[1],.41,.41,.28,'gemlight',45,8+depth*.52)
    if g>=11:b(*pts[3],.47,.47,.26,'goldlight',45,8+depth*.44)
   if side<0:lower=pts[-1]
   else:upper=pts[-1]
  # A compact forged crest supports and differentiates the four houses.
  # Place it above the side arrow rest, connect to the grip/riser itself.
  b(6,9.26,1.24,.55,.98,'gold' if self.ornate else 'steel')
  if self.ornate:
   span=.58+.06*(i%6);cy=9.55+house*.06
   b(5.98,cy,1.34,.82,.54,'steel',22.5,8.39)
   b(5.98,cy,.62,.62,.40,'gem',45,8.61)
   if self.royal:
    for sign in (-1,1):
     self.line((6,cy),(6+sign*span,cy+.36),.22,'goldlight',8.52,.36)
     b(6+sign*span,cy+.36,.32,.32,.36,'gold',45,8.52)
    if g>=11:b(6,cy,.34,.34,.24,'gemlight',45,8.87)
  # String, rest and nock are a single common-plane construction, not a
  # front-facing arrow and a rear string with a gap.
  self.bow_string_arrow((lower,upper),6+l+d*1.49,6,d,z=8.68,
                        string_y=8.28,arrow_x=.55)
 def arch(self,k):
  if k=='bow':self.arch_bow();return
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
   nock=xy(l+d*(1.65 if cross else 1.49),0)
   if k=='crossbow':
    self.line(tip,nock,.092,'chain',8.65,.115)
    b(*tip,.26,.26,.76,'steel',0,8.34)
   else:self.line(tip,nock,.092,'chain',7.91,.115)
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
  else:
   if i%4==1:self.ring(6,8,1.43,.14,'goldlight',8.43,(3,4))
   if i%4==2:
    for s in [-1,1]:self.ring(5.4,8+3.38*s,.79,.16,'accent',8.3,(0,1))
   if i%4==3:
    for s in [-1,1]:self.line((6,8+s*1.38),(4.3,8+s*3.08),.28,'gold')
   if self.g==12:
    for s in [-1,1]:
     self.line((5.4,8+s*3.38),(4.64,8+s*5.21),.17,'goldlight',8.18)
     b(4.64,8+s*5.21,.41,.41,.53,'gem',45)
     self.line((5.4,8+s*3.38),(6.6,8+s*4.58),.15,'gemlight',8.4)
     b(6.6,8+s*4.58,.41,.41,.43,'gem',45)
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
  if k=='wand':
   self.line((8,4),(7.15,4.85),.24,'gold')
   self.line((8,4),(8.85,4.85),.24,'gold')
  if self.royal:
   self.ring(8,y,r+.46,.135,'accent',8.08,(1,5))
   for j in (-1,1):
    b(8+j*(r+.38),y,.51,.51,.45,'gem',45)
    b(8,y+j*(r+.3),.58,.58,.41,'goldlight',45)
   b(8,y,2.71,.17,.48,'goldlight')
   if self.g==12:
    b(8,y,.55,.55,.91,'gemlight',45)
 def aegis(self):
  b=self.centered
  roundel=self.i%2==0
  for step in range(28):
   j=step*.5;y=1.25+j
   w=2*math.sqrt(49-(y-8)**2) if roundel else min(9.1,(j+1)*1.08,3.8+(13-j)*2.95)
   b(8,y,w,.5,.93,'gold')
   b(8,y,max(.31,w-.74),.5,1.03,'dark' if self.ornate else 'spine')
  # Rear of the item faces the player in first person. Give the grip a
  # clear dark backing and connected mounts instead of a floating bar.
  b(8,8,2.55,4.98,.46,'shadow',0,7.43)
  for gy in (6.42,9.58):
   b(8,gy,1.18,.69,1.5,'gold',0,6.86)
  b(8,8,.74,3.72,.78,'wrap',0,6.18)
  for gy in (6.87,9.13):b(8,gy,.86,.28,.83,'goldlight',0,6.18)

  if roundel:
   self.ring(8,8,6.32,.23,'goldlight',8.56)
   if self.ornate:
    for j in range(8):
     a=j*math.pi/4
     b(8+5.79*math.cos(a),8+5.79*math.sin(a),.46,.46,.3,'gem',45,8.77)
   if self.royal:
    self.ring(8,8,4.91,.13,'gold',8.7)
    for sign in (-1,1):
     b(8,8+6.12*sign,.94,.94,.47,'gemlight',45,8.97)
     b(8+6.12*sign,8,.94,.94,.47,'gemlight',45,8.97)
  else:
   for s in [-1,1]:
    self.line((8,1.46),(8+s*3.98,10.95),.24,'goldlight',8.62)
    self.line((8,14.64),(8+s*3.98,13),.24,'goldlight',8.62)
  for a in (0,45) if self.ornate else (0,):
   for r in (1,-1):
    b(8,8,.29 if a else .52,7 if a else 11,.26,'goldlight',a,8+.67*r)
    b(8,8,7 if a else 8,.29 if a else .52,.26,'gold',a,8+.69*r)
  if self.royal:self.ring(8,8,3.33,.26,'accent',8.84)
  if self.draw:self.ring(8,8,4.15,.19,'gemlight',9.15)
  self.star(8,8,1.65,1.01)
 def lance(self,k):
  b=self.centered
  b(8,6.26,.44,11.36,.57,'spine')
  b(8,4.21,.57,3.67,.62,'wrap')
  for y in (.84,2.4,6,10.69,11.1):b(8,y,.72,.22,.74,'gold')
  for j in range(7):
   w=(1.52 if k=='spear' else 2.08)*(7-j)/7
   x=8+(.16*j if k=='glaive' else 0)
   b(x,11.4+j*.64,w,.66,.55,'edge')
   b(x,11.4+j*.64,w*.5,.66,.59,'accent' if self.ornate else 'steel')
  if k=='halberd':
   for s in [-1,1]:
    self.line((8,11),(8+s*1.88,12.88),.44,'gold')
    self.line((8+s*1.88,12.88),(8+s*1.88,14.2),.31,'edge')
  if self.royal:
   for s in [-1,1]:self.line((8,10.7),(8+s*1.12,8.04),.16,'gem')
 def relic(self,k):
  """Family-specific frames: pin positions are on structural metal, not on air."""
  b=self.centered;g=self.g;i=self.i;span=.92+.04*(i%6);cut=i//6
  def rod(x,y,h,w=.52):
   b(x,y,w,h,.68,'spine');b(x,y,.135,h,.72,'gold')
   for j in (-1,1):b(x,y+j*(h*.5-.14),w+.14,.26,.81,'goldlight')
  def thorn(x,y,dx,dy,w):
   for j in range(3):
    a=j/3;c=(j+1)/3
    self.line((x+dx*a,y+dy*a),(x+dx*c,y+dy*c),w*(1-.33*j),'edge' if j else 'steel',8,.48)
   self.line((x,y),(x+.71*dx,y+.71*dy),.126,'accent',8.25,.14)
  if k in ('axe','sickle'):
   rod(6,6.6,11.3)
   b(6,3,.68,3,.78,'wrap');self.star(6,1,.55,.44)
   if k=='axe':
    for j in range(5):
     x=6.4+j*.84;y=11.54+.21*j
     b(x,y,.85,1.16+j*.64,.81,'spine')
     b(x,y,.86,.23,.94,'gold')
    for j in (-1,1):
     self.line((6,11.54),(10.28,12.38+j*2.09),.32,'gold',8,.93)
     self.line((10.28,12.38+j*2.09),(11.1,12.38+j*2.91),.55,'edge')
    b(10.9,12.38,.69,5.16,.56,'steel');b(11.31,12.38,.22,4.18,.43,'edge')
    thorn(6,11.6,-2.2*span,.9,.72)
   else:
    nodes=[(6,11.74),(7.23,14.71),(10.51,14.71),(12.83,12.39),(12.83,9.68),(10.7,7.55),(9,7.55)]
    for j,(p,q) in enumerate(zip(nodes,nodes[1:])):
     self.line(p,q,1.04-.14*j,'edge',8,.51)
     self.line(p,q,.47-.07*j,'spine' if j<4 else 'gold',8,.56)
    b(6,9,.68,4.1,.78,'wrap')
   return 6,11.6
  if k in ('mace','heavy_special'):
   rod(8,5.7,9.9,.72);b(8,3.11,.79,3.5,.87,'wrap')
   self.star(8,.96,.59,.48)
   if k=='mace':
    b(8,11.43,2.01,5,1.6,'spine')
    for s in (-1,1):
     self.line((8,9),(8+s*2.36*span,11.36),.79,'gold')
     self.line((8+s*2.36*span,11.36),(8,13.72),.79,'steel')
     thorn(8+s*1.75,11.4,s*1.47,0,.75)
    thorn(8,13.26,0,2.3,.92)
   else:
    b(8,11.2,7,2.8,1.53,'spine')
    for s in (-1,1):
     x=8+s*3.45
     b(x,11.25,1.18,4.5,1.82,'gold')
     b(x+s*.41,11.25,.65,3.84,2.02,'steel')
     for j in (-1,1):
      thorn(x,11.3+j*1.48,-s*1.26,j*1.26,.69)
      self.line((8,11.26),(x,11.26+j*1.44),.16,'goldlight',8.82)
    self.ring(8,11.24,1.58,.29,'gem',8.84)
   return 8,11.3
  if k in ('gauntlet','claws'):
   b(8,6.36,4.15,6.5,2,'spine');b(8,3.65,4.58,.85,2.22,'gold')
   for j in range(3):
    b(8,5.07+j,4.25-j*.36,.51,2.08,'steel')
   for s in (-1,1):self.line((8,5.5),(8+s*2.23,7.73),.34,'gold',9.11)
   for j in range(4):
    x=6.27+1.15*j;h=1.28+.34*(1.5-abs(1.5-j))
    b(x,9.17+h/2,1.06,h,1.5,'steel')
    b(x,9.63,.93,.46,1.71,'gold')
    if k=='claws':thorn(x,9.94,(j-1.5)*1.04,5.24-abs(j-1.5)*.86,.63)
    else:b(x,10.5,.82,.82,1.24,'spine')
   b(5.71,8.42,1.23,2.66,1.5,'steel',22.5)
   return 8,7.74
  if k=='trident':
   rod(8,5.91,10.47)
   for s in (-1,1):
    x=8+s*2*span
    self.line((8,8.85),(x,10.85),.43,'gold')
    thorn(x,10.85,0,3.7+.22*cut,.62)
    self.line((x,12.9),(x+s*.73,13.63),.23,'goldlight')
   thorn(8,10.61,0,5.05,.85)
   return 8,9.76
  if k in ('shredder','skillet'):
   rod(8,4,6.26,.87);y=10.53
   self.ring(8,y,4.01,.64,'gold')
   self.ring(8,y,3.46,.55,'steel')
   if k=='skillet':
    b(8,y,4.92,4.92,.43,'spine');b(8,y,4.83,4.83,.42,'spine',45)
    self.ring(8,y,2.53,.19,'goldlight',8.36)
    b(8,14.6,2,.54,.41,'gold')
   else:
    for j in range(8):
     a=j*math.pi/4
     x=8+3.81*math.sin(a);h=y+3.81*math.cos(a)
     b(x,h,1.25,1.25,.64,'edge',45 if j%2==0 else 0)
     if j<4:self.line((8,y),(x,h),.32,'spine')
     else:self.line((8,y),(x,h),.32,'steel')
   return 8,y
  if k=='launcher':
   rod(8,7,10,.88);b(8,4.14,1.36,4.56,1.14,'wrap',-22.5)
   b(8,9.42,2.88,6.55,1.87,'spine')
   for s in (-1,1):
    x=8+s*1.51
    rod(x,10.4,7.54,.85)
    b(x,13.98,1.02,.74,1.07,'gold')
    self.line((x,8),(x+1.83*s,9.83),.4,'steel')
    thorn(x+s*1.83,9.83,0,3.51,.76)
   b(8,12.85,1.06,4.42,1.44,'steel');b(8,12.74,.32,4.16,1.62,'gem')
   return 8,8.27
  raise ValueError(k)
 def filigree(self,k,x,y,z):
  # Six motifs, each repeated in four botanical/celestial arrangements.
  b=self.centered;motif=self.i%6;house=self.i//6
  if self.g<5:return
  for s in (-1,1):
   w=(1.18+.26*house)*s
   if motif==0:
    self.line((x,y),(x+w,y+abs(w)),.138,'gold',z)
    b(x+w,y+abs(w),.31,.31,.24,'gem',45,z)
   elif motif==1:
    self.line((x,y),(x+w,y-abs(w)),.19,'accent',z)
    self.line((x+w,y-abs(w)),(x+w,y-.12),.14,'gold',z)
   elif motif==2:
    b(x+w*.56,y,.24,2.14,.17,'gold',s*22.5,z)
   elif motif==3:
    self.line((x,y),(x+w,y+.41*abs(w)),.18,'edge',z)
    self.line((x+w,y+.41*abs(w)),(x+w*1.47,y-.06*abs(w)),.12,'gold',z)
   elif motif==4:
    b(x+w*.62,y,.51,.51,.31,'gem',45,z)
   else:
    self.line((x,y),(x+w,y),.14,'gold',z)
    b(x+w,y,.16,1.63,.21,'goldlight',0,z)
  if self.g>=9:
   b(x,y,.13,3.31,.15,'gemlight',0,z+.14)
   b(x,y,.6,.6,.24,'accent',45,z+.26)
   b(x,y,.33,.33,.2,'gemlight',45,z+.4)
 def make(self,k,i):
  self.i=i;b=self.centered
  if k in ('katana','longsword','sword','dagger','cutlass','greatsword','rapier'):self.blade(k);anchor=(8,4.5)
  elif k=='bow':self.arch_bow();return self.elements
  elif k=='crossbow':self.arch(k);anchor=(8,10)
  elif k in ('staff','wand','battlestaff'):self.focus(k);anchor=(8,10.84)
  elif k=='shield':self.aegis();anchor=(8,8)
  elif k in ('spear','halberd','glaive'):self.lance(k);anchor=(8,10.9)
  elif k in ('trident','gauntlet','claws','sickle','axe','mace','skillet','shredder','heavy_special','launcher'):anchor=self.relic(k)
  else:
   self.build()
   anchor=(6.2,10.8) if k in ('scythe','sickle','warglaive') else (8,8) if k in ('chakram','shredder') else (8,9)
   if k in ('chakram','shredder'):
    for a in (0,45):
     b(8,8,.21,11.26,.33,'goldlight',a)
     b(8,8,11.26,.21,.33,'gold',a)
    if self.royal:self.ring(8,8,3.85,.2,'gem',8.3)
   self.quillons(*anchor,1.62 if k=='shield' else 1.04)
  x,y=anchor
  # Signature: four distinct crest constructions, six different spans per house.
  crest_start=len(self.elements)
  z=9.47 if k=='shield' else 9.13
  if k=='shield':b(8,8,.42,2.24,1.1,'gold',0,8.6)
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
  if self.g==12:
   if k in ('greatsword','longsword','dagger','sword','katana','cutlass','rapier'):
    b(x,y+1.13,.22,2.4,.25,'accent',0,z+.14)
    b(x,y+2.41,.27,.27,.26,'gemlight',45,z+.16)
   else:self.ring(x,y,1.38,.115,'gemlight',z+.12,(1,5))
  self.filigree(k,x,y,z+.37)
  if self.royal:
   # Layered gem settings: wide silver base, gold shoulder and raised ice-blue
   # facet. Preserve the original silhouette instead of adding bulk to the blade.
   for s in (-1,1):
    span=1.25+.10*(i%6);xx=x+s*span;yy=y+.44*(1 if i//6%2==0 else -1)
    self.line((x,y),(xx,yy),.23,'steel',z+.11,.27)
    self.line((x,y),(xx,yy),.10,'goldlight',z+.29,.15)
    b(xx,yy,.44,.44,.25,'gold',45,z+.34)
    b(xx,yy,.24,.24,.22,'gemlight',45,z+.52)
    if self.g>=11:
     self.line((xx,yy),(xx+s*.44,yy+.30),.12,'edge',z+.22,.21)
   if self.g==12:
    b(x,y,.68,.68,.25,'steel',45,z+.32)
    b(x,y,.45,.45,.24,'goldlight',45,z+.49)
    b(x,y,.29,.29,.23,'gemlight',45,z+.65)
  # Small engraved objects are seen from both sides in first and third person.
  # Shield backs keep their grip and bow/crossbow strings keep a clean span.
  if self.ornate and k not in ('shield','bow','crossbow','launcher','skillet'):
   for f in self.elements[crest_start:]:
    if f['from'][2]<8:continue  # omit the pin which already reaches the body
    rev=copy.deepcopy(f)
    rev['from'][2]=round(16-f['to'][2],3);rev['to'][2]=round(16-f['from'][2],3)
    if 'rotation' in rev:rev['rotation']['origin'][2]=round(16-f['rotation']['origin'][2],3)
    rev['faces']['north'],rev['faces']['south']=rev['faces']['south'],rev['faces']['north']
    self.elements.append(rev)
  return self.elements

def camera(k,f,d):
 # No separate legacy override: both generators use the same family-aware
 # authored poses and the engine's actual mirror/active-use transforms.
 return display(f,d,k)

def model(k,i,g,d=0,f=None):
 f=f or FORM[k]
 palette={'bow':(7,35,36,37),'staff':(8,9,40,41),'rapier':(3,39),'longsword':(1,38)}.get(k,(f,))
 atlas=palette[i%len(palette)]
 if len(palette)==1 and g>=5:
  atlas=(f,8,30,36,25,39)[i%6]
 return dict(parent='minecraft:block/block',ambientocclusion=False,gui_light='front',
  textures={'mat':f'isekai:item/gear/f{atlas}_b{g}','particle':'#mat'},
  display=camera(k,f,d),elements=Art(f,g,d).make(k,i))

def finery(f,g):
 m=Art(f,g,0);b=m.centered
 if f==25:
  b(8,8,.61,3.46,.73,'spine')
  for s in (-1,1):
   m.line((8,8),(8+s*5.8,13.8),.45,'gold')
   for j in range(6):
    x=8+s*(.78+j*.91);y=8.78+j*.91
    length=(4.82-abs(j-2)*.72)+g*.086
    for q in range(3):
     t=(q+.5)*length/3
     b(x-s*.383*t,y-.924*t,.78-q*.21,length/3+.03,.47,'steel' if j%2 else 'ivory',-s*22.5)
    b(x-s*.191*length,y-.462*length,.135,length,.53,'accent' if g>=5 else 'gold',-s*22.5)
    if g>=9:b(x,y,.42,.42,.79,'gem',45)
   for j in range(4):
    x=8+s*(1.06+j*1.27);y=9.06+j*1.27
    m.line((x,y),(x+s*1.28,y-.54),.43,'spine',8.34)
    m.line((x,y),(x+s*1.37,y-.57),.12,'gold',8.58)
   if g>=5:m.line((8,7.8),(8+s*6.34,10.42),.22,'gold',8.43)
   if g>=9:
    m.line((8+s*1.22,8.92),(8+s*3.72,2.86),.44,'accent',7.6)
    m.line((8+s*3.72,2.86),(8+s*4.54,2.04),.25,'gold',7.6)
    b(8+s*4.54,2.04,.42,.42,.52,'gemlight',45,7.6)
  m.star(8,8,1.16,.44)
  if g>=9:m.ring(8,8,1.47,.12,'goldlight',8.86)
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
   for s in (-1,1):
    if f>=23:
     for j in range(3):b(8+s*(.84+j*.84),8.44+j*.84,.25,.25,.52,'gemlight',45)
     m.line((8,3.63),(8+s*.88,2.75),.13,'gold')
     b(8+s*.88,2.72,.39,.39,.35,'gem',45)
    else:
     b(8+s*1.09,9.87,.25,1.45,.35,'goldlight',s*45,8.31)
   for s in (-1,1):b(8+s*1.6,7.36 if f>=23 else 9.66,.53,.53,.53,'gem',45)
  if g>=9:m.ring(8,5.63 if f>=23 else 9.82,1.54,.19,'accent',8.54,(1,5))
  b(8,7.7 if f>=23 else 10.16,.26,1+g*.161,.42,'goldlight',0,8.63)
 else:
  m.armor()
  slot=(f-13)%30
  if g>=5:
   if slot==1:
    for sign in (-1,1):
     m.line((8,7.16),(8+sign*3.21,10.37),.18,'goldlight',11.04,.25)
     m.line((8,6.23),(8+sign*2.43,8.66),.17,'gold',11.02,.25)
   if slot==0:
    for sign in (-1,1):
     m.line((8,11.1),(8+sign*3.2,12.43),.21,'goldlight',11.09,.3)
     b(8+sign*3.16,12.41,.48,.48,.31,'gem',45,11.17)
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
