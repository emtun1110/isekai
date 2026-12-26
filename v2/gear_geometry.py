"""Bounded native cuboid gear geometry inspired by the approved concept.
All model coordinates are in Minecraft item model space (16 units).  No item
IDs, stats or renderer data are encoded in these shapes.
"""
import copy, math

MATERIALS=('steel','edge','spine','shadow','gold','goldlight','wood','wrap','gem','gemlight','dark','ivory','accent','accent2','chain','rune')
MAT_INDEX={m:i for i,m in enumerate(MATERIALS)}
SIDE={'steel':'shadow','edge':'steel','spine':'dark','gold':'goldlight','goldlight':'gold','gem':'accent','gemlight':'gem','wood':'wrap','ivory':'edge','accent':'dark','chain':'shadow','rune':'gem'}
BOW={7,18,35,36,37,42}; STAFF={8,9,19,40,41}; ARMOR=set(range(13,17))|set(range(43,47))
JEWEL={17,21,22,23,24}; SPEAR={5,29,30}; HEAVY={4,11,20,28}; SHAPES={6,31,34}
FAMILY_THEME={1:'sun',2:'moon',3:'beam',4:'meteor',5:'sea',6:'crescent',7:'star',8:'frost',9:'blood',10:'plain',11:'heavy',12:'guard',13:'helm',14:'plate',15:'legs',16:'boots',17:'charm',18:'hunt',19:'arcane',20:'tool',21:'star-ring',22:'time-ring',23:'calm',24:'mountain',25:'wings',26:'dragon',27:'wind',28:'mountain-axe',29:'long-lance',30:'lotus',31:'moonblade',32:'twin',33:'sai',34:'wheel',35:'snow',36:'thunder',37:'shadow',38:'eclipse',39:'galaxy',40:'phoenix',41:'storm',42:'crossbow',43:'star-helm',44:'turtle-plate',45:'dragon-legs',46:'cloud-boots'}

def uv(material):
 i=MAT_INDEX[material];x=(i%4)*4;y=(i//4)*4
 return [x+.20,y+.20,x+3.8,y+3.8]

def r(v):return round(float(v),3)

class Mesh:
 def __init__(self,f,g,draw): self.f=f;self.g=g;self.draw=draw;self.elements=[]
 @property
 def ornate(self):return self.g>=5
 @property
 def royal(self):return self.g>=9
 @property
 def trim(self):return 'gold' if self.ornate else 'steel' if self.g<=2 else 'gold'
 @property
 def body(self):return 'spine' if self.ornate else 'steel'
 @property
 def haft(self):return 'wood'
 def box(self,x0,y0,z0,x1,y1,z1,material,angle=0,origin=None,sides=True):
  bias=len(self.elements)*.0009
  a=[r(x0),r(y0),r(z0-bias)];b=[r(x1),r(y1),r(z1+bias)]
  if any(a[i]>=b[i] for i in range(3)):raise ValueError((self.f,a,b))
  faces={}
  for face in ('north','south','west','east','up','down'):
   mat=SIDE.get(material,material) if sides and face in ('east','down') else material
   faces[face]={'uv':uv(mat),'texture':'#mat'}
  e={'from':a,'to':b,'faces':faces}
  if angle:e['rotation']={'origin':list(map(r,origin or [(a[i]+b[i])/2 for i in range(3)])),'axis':'z','angle':angle,'rescale':False}
  self.elements.append(e)
 def centered(self,x,y,w,h,depth,mat,angle=0,z=8):
  self.box(x-w/2,y-h/2,z-depth/2,x+w/2,y+h/2,z+depth/2,mat,angle)
 def beam(self,a,b,width,depth,mat,z=8):
  # Native JSON supports cardinal / ±22.5° / ±45° elements. Snap the segment
  # to one of eight printable directions; the overlap caps hide joins.
  x,y=a;u,v=b;dx=u-x;dy=v-y;length=math.hypot(dx,dy)
  if length<.02:return
  ang=math.degrees(math.atan2(dy,dx))
  # Orient either horizontal or vertical so native rotation remains in range.
  horizontal=abs(dx)>=abs(dy)
  angle=round((ang if horizontal else ang-90)/22.5)*22.5
  while angle>90:angle-=180
  while angle<-90:angle+=180
  angle=max(-45,min(45,angle))
  self.centered((x+u)/2,(y+v)/2,length+width*.24 if horizontal else width,width if horizontal else length+width*.24,depth,mat,angle,z=z)
 def joined_line(self,a,b,width,depth,mat,z=8):
  """Native rotation-grid polyline with physical coverage at each joint.
  Segment perpendicular error is <= .425 width at both ends, so snapped
  adjacent cuboids overlap at the requested nodes rather than float.
  """
  dx,dy=b[0]-a[0],b[1]-a[1];length=math.hypot(dx,dy)
  if length<.01:return
  angle=math.atan2(dy,dx);step=math.pi/8
  drift=abs(math.sin(angle-round(angle/step)*step))*length
  count=max(1,math.ceil(drift/(width*.85)))
  for j in range(count):
   q=lambda i:(a[0]+dx*i/count,a[1]+dy*i/count)
   self.beam(q(j),q(j+1),width,depth,mat,z)
 def bow_string_arrow(self,tips,nock_x,grip_x,draw,z=8.66,
                      string_y=8.28,arrow_x=.55,material='ivory'):
  """One physically continuous string plane, nock, shaft and side rest.
  Tip sockets wrap the actual upper/lower limbs. A narrow shaft and fletching
  share the nock plane rather than being on an unrelated floating layer.
  """
  nock=(nock_x,string_y)
  for x,y in tips:
   # Socket depth covers the bow core and front-side string plane.
   self.centered(x,y,.54,.68,max(1.34,(z-8)*2+.20),self.trim,22.5,z=8.06)
   self.joined_line((x,y),nock,.15,.18,material,z)
  # Exact nock collider: both rotated string halves terminate in this knot.
  self.centered(nock_x,string_y,.17,.18,.18,material,z=z)
  if draw:
   length=nock_x-arrow_x+.08
   self.centered((arrow_x+nock_x+.08)/2,string_y,length,.132,.148,'ivory',z=z)
   self.centered(arrow_x-.15,string_y,.45,.32,.26,'steel',45,z=z)
   # Thin fletching and nock collar, overlapping the shaft and string.
   self.centered(nock_x-.20,string_y,.38,.24,.20,'accent',z=z)
   self.centered(nock_x+.03,string_y,.19,.16,.18,'edge',z=z)
   # Real side rest joins riser and touches shaft's lower edge.
   rest_depth=max(.28,z-8+.08)
   self.centered(grip_x+.08,string_y-.12,.68,.15,rest_depth,'steel',z=8+rest_depth/2)
 def band(self,x,y,w,depth=1.45):self.centered(x,y,w,.45,depth,self.trim)
 def gem(self,x,y,size=.8,z=8.78,depth=.6):
  self.centered(x,y,size*1.32,size*1.32,depth+.35,self.trim,45,z)
  self.centered(x,y,size,size,depth,'gem',45,z+.30)
  self.centered(x-.10,y+.10,size*.44,size*.44,.22,'gemlight',45,z+.63)
  # Most handheld jewels are finished on both faces; armor face-specific
  # jewels retain their single outward facing socket.
  if 7.5<=z<=9.15:
   self.centered(x,y,size*1.32,size*1.32,depth+.28,self.trim,45,16-z)
   self.centered(x,y,size*.90,size*.90,depth,'gem',45,15.70-z)
 def grip(self,x=8,y0=1.0,y1=4.9,w=1.25,d=1.32):
  self.centered(x,(y0+y1)/2,w,y1-y0,d,self.haft)
  # All grades receive a bound pommel and selected grip bands; avoid a
  # disconnected floating embellishment.
  self.centered(x,y0+.18,w*1.35,.55,d*1.1,self.trim)
  for i in range(1,3+(self.g>=4)):
   self.centered(x,y0+(y1-y0)*i/(3+(self.g>=4)),w*1.06,.28,d*1.07,'wrap')
  self.band(x,y1-.15,w*1.2,d*1.1)
  if self.royal:
   self.centered(x,y0+.08,w*1.68,.76,d*1.28,'edge',45)
   self.centered(x,y0+.08,w*.85,.48,d*1.35,self.trim,45)
   if self.g==12:self.centered(x,y0+.10,w*.62,.53,.33,'gemlight',45,z=8+d*.75)
 def metal_tip(self,x,y0,y1,width,depth=1.05,body=None,offset=0):
  body=body or ('steel' if self.f in (1,2,3,5,10,27,29,30,32,33,39) else self.body)
  # Stepped, faceted point instead of flat rectangle.
  base=y1-y0
  for i,(a,b,w) in enumerate(((0,.66,width),(.66,.80,width*.81),(.80,.91,width*.57),(.91,1,width*.25))):
   cy=y0+(a+b)*base/2
   self.centered(x+offset*(a+b)/2,cy,w,(b-a)*base,depth*(1-.18*i),body if i==0 else 'steel')
   self.centered(x+offset*(a+b)/2+w*.34,cy,w*.28,(b-a)*base,max(.30,depth*.76),'edge',z=8.07)
   if self.ornate:self.centered(x+offset*(a+b)/2-w*.34,cy,w*.22,(b-a)*base,max(.30,depth*.74),'edge',z=8.04)
  if self.ornate:
   self.centered(x,y0+base*.35,width*.29,base*.60,.32,'spine',z=8+depth*.52)
   self.centered(x,y0+base*.37,max(.16,width*.10),base*.52,.14,'accent',z=8+depth*.76)
   self.centered(x,y0+base*.35,width*.29,base*.60,.32,'spine',z=8-depth*.52)
   self.centered(x,y0+base*.37,max(.16,width*.10),base*.52,.14,'accent',z=8-depth*.76)
   if self.royal:
    for side in (-1,1):
     self.centered(x+side*width*.31,y0+base*.14,max(.15,width*.11),base*.20,.18,'goldlight',z=8+depth*.60)
 def guard(self,x,y,w=3.8,depth=1.5,style=0):
  w+=.14*max(0,self.g-4)+(.57 if self.royal else 0)+(.30 if self.g>=11 else 0)
  self.centered(x,y,w,.68,depth,self.trim)
  for side in (-1,1):
   xx=x+side*(w*.45);self.centered(xx,y+.19,.55,1.05,depth,self.trim,side*(22.5 if style%2 else -22.5))
   if self.ornate:self.centered(x+side*w*.27,y+.37,.55,.46,depth+.14,'goldlight',side*45)
  if self.ornate:self.gem(x,y+.18,.68 if not self.royal else .92,z=8+depth*.5+.20,depth=.72)
  elif self.g>=3:self.centered(x,y+.10,.48,.45,depth+.12,'accent',45)
  if self.royal:
   for side in (-1,1):
    self.beam((x+side*w*.30,y+.18),(x+side*(w*.63),y+1.12),.64,depth*.80,self.trim)
    self.centered(x+side*w*.52,y+.87,.62,.68,depth,'goldlight',45)
    if self.g>=11:
     self.centered(x+side*w*.58,y+.35,.68,.72,depth*.86,'accent2',45)
     self.beam((x+side*w*.46,y+.96),(x+side*w*.63,y+1.35),.40,depth*.72,'edge')
   if self.g==12 and not (self.f==32 and y<6):
    self.centered(x,y+.66,1.65,.42,depth*1.05,'goldlight',45)
    self.centered(x,y+.66,.42,1.65,depth*1.05,'goldlight',45)
    self.gem(x,y+.85,.71,z=8+depth*.48+.25,depth=.54)
 def signature(self,x,y,w=1.2,z=8.8):
  # Every tier adds one restrained, attached rank notch pattern. Lower
  # families use small studs; V+ inlays and IX+ bright accent facets.
  n=self.g; span=min(2.8,max(.80,w));steps=min(n,6)
  for i in range(steps):
   xx=x+(i-(steps-1)/2)*span/max(steps,3)
   yy=y+(.16 if i%2 else 0)
   self.centered(xx,yy,.20+.035*(self.g%3),.18+.025*self.f%0.15,.12,'rune' if self.g>=5 else 'edge',z=z)
  if n>=7:
   for i in range(n-6):
    self.centered(x+((i%3)-1)*.29,y+.28+(i//3)*.19,.18,.14,.12,'gemlight' if self.g==12 else 'goldlight',z=z+.025)
  # Distinguish each consecutive rank even where notch count caps.
  self.centered(x,y-.22,.26+.012*n,.18,.12,'accent2' if self.g>=9 else self.trim,z=z)
 def sword(self):
  f=self.f
  x=8
  # Each silhouette defined by actual family; a greatsword is broader,
  # katana stepped and curved, rapier needle-like, cutlass swept.
  if f==2: self.grip(7.7,1.0,4.5,.95);self.guard(7.7,4.7,2.65,1.25,1);self.metal_tip(7.9,5.0,15.1,1.35,.83,offset=.95);self.signature(7.7,4.68,1.65,9.0)
  elif f==3:
   self.grip(x,1.0,4.8,.9);self.guard(x,5.0,3.1,1.2,0);self.metal_tip(x,5.45,15.3,.78,.65);self.beam((x-1.2,4.8),(x-1.7,3.2),.37,.78,self.trim);self.signature(x,5.0,1.65,8.8)
  elif f in (26,38):
   wide=(3.25 if f==26 else 3.55)+max(0,self.g-4)*.035
   self.grip(x,0.8,4.0,1.45,1.55);self.guard(x,4.3,5.2 if f==26 else 5.6,1.82,f%2);self.metal_tip(x,4.85,15.4,wide,1.28)
   self.centered(x,8.5,wide*.45,4.1,.28,'spine',z=8.84)
   if self.ornate:self.gem(x,6.65,.80 if f==26 else 1.0,z=8.78)
   if f==38:
    for side in (-1,1):self.beam((x+side*1.3,7),(x+side*1.75,6.2),.42,.72,self.trim)
   self.signature(x,4.34,2.5,9.04)
  elif f==27:
   self.grip(7.3,1.4,4.75,1.2);self.guard(7.3,4.9,3.1,1.35,1);self.metal_tip(7.7,5.3,14.6,2.1,.98,offset=1.8)
   self.beam((6.0,4.7),(5.7,2.4),.48,.8,self.trim);self.signature(7.3,4.9,1.7,8.97)
  elif f==39:
   self.grip(x,1,4.3,1.05);self.guard(x,4.6,3.75,1.45,1);self.metal_tip(x,5,15.35,1.95,.9,offset=.3)
   if self.ornate:self.centered(x,9.8,.22,5.4,.18,'gemlight',z=8.73)
   self.signature(x,4.6,2.0,8.99)
  elif f==32:
   self.grip(x,5.5,10.3,.9,1.1)
   for y in (5.2,10.7):self.guard(x,y,2.7,1.17,1)
   self.metal_tip(x,10.95,15.5,1.55,.82,offset=.3)
   # Lower blade is mirrored by stacking upward segments in reverse.
   for a,b,w in ((.7,1.5,.55),(1.5,2.7,.93),(2.7,4.9,1.6)):self.centered(x-.25,(a+b)/2,w,b-a,.82,self.body)
   self.signature(x,7.8,.95,8.7)
  elif f==33:
   self.grip(x,1.2,4.5,.94);self.guard(x,4.7,2.5,1.1,0);self.metal_tip(x,5,15,.8,.66)
   for side in (-1,1):
    self.beam((x+side*.7,5.1),(x+side*1.7,6.4),.47,.76,self.trim);self.beam((x+side*1.7,6.4),(x+side*1.7,10),.47,.75,'steel')
   self.signature(x,4.8,1.7,8.78)
  else:
   width=1.75 if f==10 else 2.20+(max(0,self.g-4)*.035)
   self.grip(x,1,4.5,1.15);self.guard(x,4.8,3.3 if f==10 else 4.2,1.48);self.metal_tip(x,5.2,15.2,width,.96)
   if f==1 and self.ornate:self.gem(x,6.03,.55,z=8.72)
   self.signature(x,4.8,1.8,8.95)
 def spear(self):
  f=self.f; x=8
  self.centered(x,6.2,.69,10.9,1.0,self.haft)
  self.centered(x,1.0,1,.65,1.2,self.trim)
  for y in (2.1,3.0,10.2,11.0):self.band(x,y,1.0,1.15)
  width=1.8 if f==5 else 2.6 if f==29 else 2.85
  self.metal_tip(x,10.85,15.65,width,1.07)
  if f in (29,30):
   for side in (-1,1):
    xx=x+side*(1.3 if f==29 else 1.8)
    self.beam((x,10.95),(xx,12.1),.62,.9,self.trim);self.beam((xx,12.1),(xx+side*.45,13.7 if f==29 else 12.9),.57,.82,'edge')
  if self.ornate:
   self.gem(x,10.85,.68,z=8.46)
   if self.royal:
    for side in (-1,1):self.beam((x+side*.78,10.6),(x+side*1.3,8.8),.31,.58,'accent')
  self.signature(x,10.2,1.1,8.65)
 def heavy(self):
  f=self.f;x=7.8
  self.centered(x,6.3,1.25,10.6,1.45,self.haft);self.centered(x,1.0,1.68,.65,1.7,self.trim)
  for y in (2.8,3.7,9.8,10.7):self.band(x,y,1.45,1.60)
  if f==4:
   self.centered(x,12.05,7.0,3.9,3.0,self.body)
   for side in (-1,1):
    self.centered(x+side*3.30,12.05,1.05,4.45,3.25,self.trim);self.centered(x+side*3.62,12.05,.44,3.85,2.55,'edge')
   self.centered(x,13.95,4.9,.45,2.65,'steel')
  elif f==20:
   self.centered(x,12.25,6.0,2.0,1.45,self.body)
   self.beam((x-2.65,12.3),(x-3.85,10.8),1.14,1.2,'edge');self.beam((x+2.65,12.3),(x+3.85,14.0),1.0,1.2,'steel')
  else:
   # Single broad axe head, or double heavy mountain axe.
   sides=(-1,1) if f==28 else (1,)
   for side in sides:
    for j,(xx,yy,w,h) in enumerate(((1.35,12.6,2.5,3.2),(2.75,12.65,1.85,4.75),(3.65,12.65,.69,3.75))):
     self.centered(x+side*xx,yy,w,h,1.30-j*.15,self.body if j==0 else 'steel')
    self.centered(x+side*3.95,12.65,.35,3.6,1.05,'edge')
   if f==11:self.centered(x-1,12.5,1.6,1.7,1.3,self.trim)
  if self.ornate:
   self.gem(x,12.3,.84 if f==4 else .70,z=9.65 if f==4 else 8.78)
   self.band(x,10.84,2.35,1.7)
  if self.royal:
   self.centered(x,9.5,.47,1.4,1.62,'accent')
   if f==4:
    for side in (-1,1):
     self.centered(x+side*3.0,14.05,1.14,1.15,2.4,'edge',side*22.5)
     self.centered(x+side*2.92,10.21,1.1,1.02,2.35,self.trim,side*22.5)
    self.centered(x,12.25,3.25,2.2,.38,'steel',z=9.62)
    self.gem(x,12.25,1.1,z=9.95)
  self.signature(x,10.68,1.8,9.79 if f==4 else 8.95)
 def crescent(self):
  f=self.f
  if f==34:
   # Hollow wheel, with a small crossbar grip keeps its identity in hand.
   points=[(4,4),(8,2),(12,4),(14,8),(12,12),(8,14),(4,12),(2,8)]
   for i,p in enumerate(points):
    q=points[(i+1)%8];self.beam(p,q,1.3 if not self.royal else 1.55,1.03,'steel');self.beam(p,q,.46,.32,'spine' if self.ornate else 'edge',z=8.6)
   self.centered(8,8,.85,4.5,1.2,self.haft);self.band(8,8,2.1,1.32)
   if self.ornate:
    for x,y in (points[1],points[3],points[5],points[7]):self.gem(x,y,.6)
   self.signature(8,8,1.75,8.9);return
  self.centered(6.2,6.1,.8,10.8,1.08,self.haft);self.centered(6.2,.9,1.2,.55,1.25,self.trim)
  for y in (2.4,4.0,10.7):self.band(6.2,y,1.1,1.22)
  if f==6:
   nodes=[(6.2,11.2),(7.5,13.0),(10.2,14.3),(13.0,14.4),(15.0,12.5)]
   for i in range(len(nodes)-1):
    self.beam(nodes[i],nodes[i+1],1.9-i*.24,1.12,'steel');self.beam((nodes[i][0],nodes[i][1]+.5),(nodes[i+1][0],nodes[i+1][1]+.5),.48,.95,'edge')
    if self.ornate:self.beam(nodes[i],nodes[i+1],.75-i*.10,.28,'spine',z=8.70)
  else:
   nodes=[(6.2,11.0),(8.0,12.5),(9.3,14.2),(11.7,14.7),(13.4,13.2)]
   for i in range(len(nodes)-1):self.beam(nodes[i],nodes[i+1],1.52-i*.14,.95,self.body)
   self.beam((6.2,11.0),(8.5,10.2),.78,.88,'edge')
  if self.ornate:self.gem(6.3,11.1,.75);self.band(6.2,9.9,1.2,1.35)
  if self.royal:self.beam((6.2,10.8),(4.9,9.3),.32,.58,'accent')
  self.signature(6.2,10.7,1.1,8.75)
 def bow(self):
  f,g,d=self.f,self.g,self.draw
  if f==42:
   # Crossbow stock is vertical in model space, limbs extend left/right.
   self.centered(8,6.4,1.48,10,1.62,self.haft);self.centered(8,10.8,3.1,1.25,1.83,self.trim)
   limb=[(1.75+d*.35,10.9+d*.10),(4.0,12.1),(8,10.6),(12.0,12.1),(14.25-d*.35,10.9+d*.10)]
   for p,q in zip(limb,limb[1:]):self.beam(p,q,1.0,1.1,self.body);self.beam(p,q,.31,.80,self.trim)
   pull=(8,7.2-d*.62)
   # Keep the cable above the stock and seat both ends in the limb tips.
   for a in (limb[0],limb[-1]):
    self.centered(*a,.48,.54,1.26,self.trim,z=8.44)
    self.joined_line(a,pull,.16,.16,'ivory',z=9)
   self.centered(*pull,.30,.25,.28,'steel',z=9)
   self.centered(8,2.0,1.75,.75,1.68,self.trim)
   if self.ornate:self.gem(8,10.9,.69,z=8.81)
   if d:
    self.centered(8,10.2,0.18,6.0,.38,'gemlight',z=9.0);self.centered(8,pull[1]+8,.57,.75,.60,'edge',45,z=9)
   self.signature(8,10.75,1.65,9.02);return
  # Vertical crescent bow, with grip left, string to the right.
  # Lower tier is thin wood; higher groups add curved faceted metal, gold
  # reinforcement and a modest gemstone at the grip. Draw bends both limbs.
  profiles={
   7:[(12.5,1.3),(8.7,2.6),(6.25,5.35),(5.7,8),(6.25,10.65),(8.7,13.4),(12.5,14.7)],
   18:[(12,1.55),(9.2,2.9),(6.8,5.5),(6.1,8),(6.8,10.5),(9.2,13.1),(12,14.45)],
   35:[(13.0,1.55),(10,2.45),(7.1,4.55),(5.5,7.95),(6.8,11.1),(9.7,13.2),(13.0,14.45)],
   36:[(12.8,1.2),(8.65,2.6),(9.4,5.1),(5.2,8),(9.4,10.9),(8.65,13.4),(12.8,14.8)],
   37:[(14.0,1.7),(10.3,1.3),(6.2,3.7),(4.9,8),(6.2,12.3),(10.3,14.7),(14.0,14.3)]}
  points=[(a+(d*(.15 if f==37 else .37) if i in (0,6) else d*.10 if i in (1,5) else 0),b+(d*.22 if i==0 else -d*.22 if i==6 else 0)) for i,(a,b) in enumerate(profiles[f])]
  width=(.75 if g<=2 else .84 if g<=4 else .98 if not self.royal else 1.24+(.045*(g-9)))*1.10
  main=self.body if self.ornate else 'wood'
  for i,(a,b) in enumerate(zip(points,points[1:])):
   # Gold/steel rim is visible around the inlaid navy limbs, not buried
   # under an opaque face. Dark interior stays narrow and readable.
   rim=self.trim if g>=3 else main
   self.beam(a,b,width,1.05,rim)
   if g>=3:
    self.beam(a,b,width*(.62 if self.ornate else .74),1.36,main,z=8)
  self.centered(points[3][0],8,1.12,2.0,1.35,'wrap')
  for x,y in (points[0],points[-1]):self.centered(x,y,.85 if self.ornate else .66,1.1 if self.ornate else .9,1.25,self.trim,45)
  if self.ornate:
   self.gem(points[3][0],8,.82 if not self.royal else 1.03)
   for i in (1,5):self.gem(*points[i],.60 if not self.royal else .76)
   for i in (0,6):
    x,y=points[i];self.centered(x-.38,y,.70,.60,1.15,'goldlight',45)
   if g>=7:
    for i in (2,4):
     x,y=points[i]; self.centered(x-.31,y,.60,.58,1.02,self.trim,45)
  if self.royal:
   # Integrated metal braces and seated tip jewels replace old scattered
   # branch/tassel pieces. Keep rarity progression and distinct profiles.
   for i in (2,4):
    x,y=points[i];self.centered(x,y,1.22,.54,1.36,'goldlight',22.5)
   for i in (0,6):
    x,y=points[i];self.centered(x-.28,y,.78,.78,1.12,self.trim,45)
    self.centered(x-.28,y,.40,.40,.23,'gemlight',45,z=8.67)
   if g>=11:
    for i in (1,5):
     x,y=points[i];self.centered(x-.26,y,.62,.57,.38,'goldlight',45,z=8.62)
   if g==12:self.centered(points[3][0]-.32,8.56,.40,.40,.39,'gemlight',45,z=8.82)
  # Each special bow has its own structural motif, not just palette.
  if f==35 and g>=5:
   for i,side in ((1,-1),(5,1)):
    x,y=points[i];self.beam((x,y),(x-1.35,y+side*.65),.57,.82,'edge')
    if self.royal:self.beam((x-.6,y+side*.25),(x-1.75,y+side*1.25),.39,.72,'accent')
  if f==36 and g>=5:
   for i,side in ((2,-1),(4,1)):
    x,y=points[i];self.beam((x,y),(x+1.5,y+side*.53),.52,.84,'goldlight')
    if self.royal:self.centered(x+1.34,y+side*.45,.50,.72,.73,'accent',45)
  if f==37:
   for i,side in ((0,1),(6,-1)):
    x,y=points[i];self.beam((x,y),(x-.72,y+side*.77),.46,.81,'shadow' if g<5 else 'gold')
   if g>=5:
    for i,side in ((2,-1),(4,1)):
     x,y=points[i];self.beam((x,y),(x-.94,y+side*.96),.48,.79,'accent')
  # Native arrow nock and both halves of the string share one physically
  # connected front-side plane. Legacy geometry is thicker than Celestial.
  self.bow_string_arrow((points[0],points[-1]),min(15.95,(points[0][0]+points[-1][0])/2+d*.58),points[3][0],d,
                        z=8.86,string_y=8.28,arrow_x=4.0)
  self.signature(points[3][0],7.42,1.00,8.83)
 def staff(self):
  f=self.f;x=8
  self.centered(x,5.95,.8,10.7,1.18,self.haft)
  self.centered(x,1.0,1.22,.75,1.38,self.trim)
  for y in (2.4,3.1,9.8,10.5):self.band(x,y,1.12,1.33)
  # The head has a hollow structured rim and faceted central crystal.
  center=(x,12.85)
  if f==40:
   for side in (-1,1):
    self.beam((x,11.1),(x+side*2.5,12.7),.64,1.0,self.trim)
    self.beam((x+side*2.5,12.7),(x+side*1.9,15.1),.57,.9,'goldlight')
   self.centered(x,13.0,1.5,2.6,1.24,'gem',45)
  elif f==41:
   nodes=[(6.8,11.0),(9.1,12.0),(7.2,13.5),(10.7,15.1)]
   for p,q in zip(nodes,nodes[1:]):self.beam(p,q,1.0,1.10,self.trim)
   self.gem(8.6,13.0,.82)
  elif f==9:
   nodes=[(8,10.8),(6,11.2),(5.4,13.2),(7.1,15),(10.1,14.9)]
   for p,q in zip(nodes,nodes[1:]):self.beam(p,q,.65,1.04,self.trim)
   self.gem(8.5,13.1,.95)
  else:
   rad=2.15 if f==8 else 1.85
   points=[(x,y) for x,y in [(8-rad,12.85),(8-rad*.70,12.85-rad*.70),(8,12.85-rad),(8+rad*.70,12.85-rad*.70),(8+rad,12.85),(8+rad*.70,12.85+rad*.70),(8,12.85+rad),(8-rad*.70,12.85+rad*.70)]]
   for p,q in zip(points,points[1:]+points[:1]):self.beam(p,q,.70 if not self.royal else .84,1.08,self.trim)
   if self.royal:
    for dx,dy in ((0,-1),(1,0),(-1,0),(0,1)):
     self.beam((x+dx*rad*.75,12.85+dy*rad*.75),(x+dx*rad*.40,12.85+dy*rad*.40),.37,.78,'goldlight')
   self.gem(*center,(1.04 if f==8 else .95)+(max(0,self.g-4)*.065))
   if self.g>=11:
    for side in (-1,1):
     self.beam((x+side*rad*.72,12.85+rad*.7),(x+side*(rad+1.0),13.55),.58,.94,'goldlight')
     self.centered(x+side*(rad+.78),13.53,.62,.72,.62,'edge',45)
   if self.g==12:self.centered(x,12.85+rad+.44,.77,.77,.68,'gemlight',45)
  if self.ornate:
   self.gem(x,10.75,.55,z=8.42)
   if self.royal:
    for side in (-1,1):self.centered(x+side*2.35,12.95,.42,.55,.8,'goldlight',45)
    self.beam((x-1.1,10.8),(x-1.1,8.0),.39,.52,'accent')
  self.signature(x,10.8,1.3,8.76)
 def shield(self):
  block=self.draw>0
  # Layered taper creates kite silhouette, edges metallic, inlay navy and
  # central diamond. Back handle is actual 3D volume for third person.
  for a,b,w in ((.75,1.75,.85),(1.75,3.2,2.55),(3.2,4.9,4.75),(4.9,6.45,6.65),(6.45,11.9,8.45),(11.9,13.55,7.0),(13.55,14.75,4.5)):
   self.centered(8,(a+b)/2,w,b-a,1.48,'edge' if self.ornate else 'shadow')
   self.centered(8,(a+b)/2,max(.50,w-.46),max(.1,b-a-.05),.28,self.trim,z=8.78)
   self.centered(8,(a+b)/2,max(.4,w-1.20),max(.1,b-a-.15),.35,self.body if self.ornate else 'steel',z=9.00)
   self.centered(8,(a+b)/2,max(.4,w-.8),max(.1,b-a-.18),.24,'shadow',z=7.15)
  self.centered(8,8.5,.88,7.5,.28,'goldlight' if self.ornate else 'steel',z=9.19)
  self.centered(8,9,6.3,.72,.29,self.trim,z=9.20)
  if self.ornate:
   self.gem(8,9,1.85 if self.royal else 1.48,z=9.42)
   if self.royal:
    self.centered(8,9,3.8,.55,.36,'goldlight',45,z=9.37)
    self.centered(8,9,.55,3.8,.36,'goldlight',45,z=9.39)
    self.centered(8,5.35,.40,3.5,.34,'accent',z=9.37)
  elif self.g>=3:self.gem(8,9,.62,z=9.2)
  if self.royal:
   for side in (-1,1):
    self.gem(8+side*2.75,11.55,.48,z=9.07);self.beam((8+side*2.72,6.55),(8+side*1.1,3.85),.34,.36,'goldlight')
  self.centered(8,8,2.4,3.3,.70,'wood',z=6.72);self.centered(8,8,.67,3.7,.70,'wrap',z=6.24)
  self.signature(8,6.4,2.1,9.56)
  if self.g==12:self.centered(8,14.50,1.04,.68,.45,'goldlight',45,z=9.31)
  if block:self.centered(8,5.7,.30,.30,.16,'goldlight',z=9.34) # state-specific hinge gleam
 def armor(self):
  slot=self.f-43 if self.f>=43 else self.f-13
  named=self.f>=43
  if slot==0:
   self.centered(8,10.15,7.2,5.8,5.4,self.body)
   self.centered(8,12.95,7.6,.95,5.9,self.trim)
   self.centered(8,9.1,6.6,2.0,5.8,'shadow',z=8.07)
   self.centered(8,9.25,6.6,1.15,.43,'dark',z=11.01)
   for side in (-1,1):
    self.centered(8+side*3.15,7.8,1.13,2.4,4.6,self.trim)
    if named:self.centered(8+side*2.5,13.75,.9,1.45,3.25,self.trim,side*22.5)
    if self.royal:self.centered(8+side*2.25,14.08,1.12,1.85,3.45,'edge',side*22.5)
   if self.ornate:
    self.centered(8,12.1,5.5,.67,.37,'edge',z=11.05)
    self.gem(8,12.1,.99 if not named else 1.20,z=11.30)
    if self.royal:
     for side in (-1,1):self.centered(8+side*3.3,13.12,.82,1.32,3.8,'edge',side*22.5)
   self.signature(8,10.2,2,11.36)
  elif slot==1:
   self.centered(8,8.7,5.9,6.8,3.4,self.body)
   self.centered(8,12.0,5.7,.8,3.65,self.trim)
   for side in (-1,1):
    self.centered(8+side*3.62,11.0,2.55,3.0,4.1,self.body)
    self.centered(8+side*3.68,12.5,2.45,.75,4.20,self.trim)
    if named:self.centered(8+side*4.45,11.2,.64,2.35,3.95,'goldlight')
   self.centered(8,5.45,5.7,.7,3.67,self.trim)
   if self.ornate:
    for side in (-1,1):
     self.centered(8+side*1.0,9.4,1.9,3.5,.29,'steel',side*22.5,z=9.91)
     self.centered(8+side*3.70,11.25,2.5,1.3,.55,'edge',z=10.12)
     if self.royal:self.centered(8+side*4.45,12.25,1.75,1.57,3.65,'steel',side*22.5)
    self.gem(8,9.65,1.11 if not named else 1.38,z=10.22)
   self.signature(8,7.0,2.4,9.95)
  elif slot==2:
   self.centered(8,12,6.2,2.2,3.1,self.body);self.centered(8,13.1,6.6,.76,3.4,self.trim)
   for side in (-1,1):
    self.centered(8+side*1.7,7.4,2.88,7.15,2.72,self.body)
    self.centered(8+side*1.7,9.8,2.97,.62,2.96,self.trim)
    self.centered(8+side*1.7,4.10,2.95,.71,2.95,self.trim)
    if self.ornate:self.centered(8+side*1.7,7.7,1.55,3.4,.38,'steel',z=9.55)
    if named:self.centered(8+side*1.7,7.2,.46,2.8,.20,'accent',z=9.78)
   if self.ornate:self.gem(8,12.2,.65,z=9.74)
   self.signature(8,11.5,1.65,9.77)
  else:
   for side in (-1,1):
    xx=8+side*2.05
    self.centered(xx,7.1,3.20,5.0,3.25,self.body)
    self.centered(xx,4.25,3.45,1.35,5.5,self.body,z=8.70)
    self.centered(xx,9.65,3.38,.7,3.48,self.trim)
    self.centered(xx,3.65,3.5,.46,5.55,self.trim,z=8.70)
    self.centered(xx,4.3,3.3,.83,.62,'edge',z=11.45)
    if self.ornate:self.centered(xx,7.1,2.5,2.7,.42,'steel',z=9.82)
    if named:self.centered(xx+side*.8,8.1,.65,1.8,.46,'accent',z=10.05)
    if self.ornate:self.gem(xx,7.5,.55,z=9.88)
   self.signature(5.95,6.0,1.65,9.85)
 def accessory(self):
  f=self.f
  if f==25:
   self.centered(8,9,.8,4.2,1.3,self.haft)
   for side in (-1,1):
    for i in range(4):
     x=8+side*(2.0+i*1.1);y=10.7-i*.9
     self.centered(x,y,1.8,6.8-i*.8,.8,self.body,side*22.5)
     self.centered(x,y+1.0,1.75,.4,1.0,self.trim,side*22.5)
    if self.ornate:self.gem(8+side*3.05,10,.65)
   self.signature(8,9.1,.80,8.8);return
  cx,cy=8,7.6
  necklace=f in (23,24)
  if necklace:
   for a,b in zip([(4.2,13),(4,10),(6,7.5),(8,6.3),(10,7.5),(12,10)],[(4,10),(6,7.5),(8,6.3),(10,7.5),(12,10),(11.8,13)]):self.beam(a,b,.46,.62,self.trim)
   if f==24:self.centered(8,5.3,2.6,2.65,1.1,self.trim,45);self.centered(8,5.3,1.6,1.7,.35,self.body,z=8.68)
   else:self.centered(8,5.3,2.3,2.6,.9,self.trim);self.centered(8,5.6,.78,1.78,.36,self.body,z=8.59)
   if self.ornate:self.gem(8,5.3,.8,z=8.83)
   self.signature(8,4.7,1.52,8.85)
  else:
   rr=2.75 if f==21 else 3.0 if f==22 else 2.35
   pts=[(cx+rr*math.cos(i*math.pi/4),cy+rr*math.sin(i*math.pi/4)) for i in range(8)]
   for p,q in zip(pts,pts[1:]+pts[:1]):self.beam(p,q,.72,.78,self.trim)
   self.centered(8,cy+rr,.92 if f==22 else 1.35,1.12,1.05,self.trim,45)
   if self.ornate:self.gem(8,cy+rr,.95 if f==21 else .76)
   if self.royal:
    for side in (-1,1):self.gem(8+side*1.5,cy+rr-.75,.43)
   self.signature(8,cy+rr,1.3,8.8)
 def build(self):
  f=self.f
  if f in BOW:self.bow()
  elif f in STAFF:self.staff()
  elif f in SPEAR:self.spear()
  elif f in HEAVY:self.heavy()
  elif f in SHAPES:self.crescent()
  elif f==12:self.shield()
  elif f in ARMOR:self.armor()
  elif f in JEWEL or f==25:self.accessory()
  else:self.sword()
  return self.elements

# Conservative convex-volume occlusion. All equipment atlas faces are
# opaque; a face can be omitted only when all four corners plus a tiny
# outward displacement lie strictly inside another oriented cuboid. The
# test uses its inverse rotation, not approximate screen projection.
_FACE_AXIS={'west':(0,0),'east':(0,1),'down':(1,0),'up':(1,1),'north':(2,0),'south':(2,1)}
def _oriented(e):
 rot=e.get('rotation')
 angle=math.radians(rot['angle']) if rot else 0.
 ox,oy,_=rot['origin'] if rot else (0.,0.,0.)
 co,si=math.cos(angle),math.sin(angle)
 lower=e['from'];upper=e['to']
 def forward(v):
  x,y,z=v
  return (ox+co*(x-ox)-si*(y-oy),oy+si*(x-ox)+co*(y-oy),z)
 def inside(v):
  x,y,z=v
  q=(ox+co*(x-ox)+si*(y-oy),oy-si*(x-ox)+co*(y-oy),z)
  return all(lower[i]+1e-5<q[i]<upper[i]-1e-5 for i in range(3))
 pts=[forward((x,y,z)) for x in (lower[0],upper[0]) for y in (lower[1],upper[1]) for z in (lower[2],upper[2])]
 low=tuple(min(v[i] for v in pts) for i in range(3))
 high=tuple(max(v[i] for v in pts) for i in range(3))
 return forward,inside,low,high

def _hidden(e,face,index,boxes):
 axis,side=_FACE_AXIS[face];other=[i for i in range(3) if i!=axis];pts=[];surface=[]
 for a in (0,1):
  for b in (0,1):
   v=[0.]*3
   v[axis]=e['to' if side else 'from'][axis]+(.0001 if side else -.0001)
   v[other[0]]=e['to' if a else 'from'][other[0]]
   v[other[1]]=e['to' if b else 'from'][other[1]]
   pts.append(boxes[index][0](v))
   v[axis]=e['to' if side else 'from'][axis]
   surface.append(boxes[index][0](v))
 lo=tuple(min(v[i] for v in pts) for i in range(3));hi=tuple(max(v[i] for v in pts) for i in range(3))
 for j,(_,inside,a,b) in enumerate(boxes):
  if j==index or any(lo[i]<=a[i] or hi[i]>=b[i] for i in range(3)):continue
  # Convexity: if all four displaced points are strictly inside this opaque
  # convex cuboid, its entire quad is covered, including the original face.
  if all(inside(v) for v in pts+surface):return True
 return False

def visible_elements(elements):
 boxes=[_oriented(e) for e in elements]
 out=[]
 for i,e in enumerate(elements):
  faces={name:spec for name,spec in e['faces'].items() if not _hidden(e,name,i,boxes)}
  if faces:out.append({**e,'faces':faces})
 return out

def shield_display(draw):
 # JSON geometry is centered, with the decorated face at +Z and the
 # rear hand grip near (8, 8, 6.2). Minecraft ItemTransform.apply
 # mirrors X translation and Y/Z rotation for a left-hand context.
 # Use identical authored transforms for both contexts: a second
 # manual mirror makes the offhand plate turn edge-on.
 #
 # The first-person idle position keeps the plate down/outward but
 # visible; on block it rises inwards without rotating onto its edge.
 # In third person the ItemInHandLayer applies Rx(-90), Ry(180) after
 # the humanoid hand joint. Counter that rotation for upright arm
 # poses; the block pose also compensates the arm's ~54° lift.
 if draw:
  third={'rotation':[36,150,0],'translation':[.79,.83,-1.14],'scale':[.90]*3}
  first={'rotation':[-9,142,-7],'translation':[-1.9,5.3,-2.4],'scale':[.54]*3}
 else:
  third={'rotation':[90,155,0],'translation':[.70,1.40,0],'scale':[.90]*3}
  first={'rotation':[-10,130,8],'translation':[.1,2.7,-2.4],'scale':[.41]*3}
 return {view+'_'+hand+'hand':{k:list(v) for k,v in pose.items()}
         for view,pose in [('firstperson',first),('thirdperson',third)]
         for hand in ('right','left')}

# The built-in hand transform is authored once and mirrored by Minecraft.
# Family-level scales make the long, compact and heavy silhouettes readable
# without changing geometry, power, hit boxes, inventory icons or metadata.
HELD_STYLE={
 'longsword':'blade','katana':'blade','rapier':'blade','greatsword':'blade',
 'sword':'blade','cutlass':'blade','twinblade':'blade','sai':'blade',
 'spear':'pole','halberd':'pole','glaive':'pole','trident':'pole','staff':'pole','battlestaff':'pole',
 'hammer':'heavy','axe':'heavy','greataxe':'heavy','scythe':'heavy','warglaive':'heavy',
 'mace':'heavy','sickle':'heavy','heavy_special':'heavy',
 'dagger':'compact','wand':'compact','claws':'compact','gauntlet':'compact',
 'shredder':'compact','skillet':'compact','launcher':'compact',
 'chakram':'wheel','bow':'bow','crossbow':'cross',
}
LEGACY_HELD={**{f:'blade' for f in (1,2,3,10,26,27,32,33,38,39)},
             **{f:'pole' for f in STAFF|SPEAR},**{f:'heavy' for f in (4,6,11,20,28,31)},
             **{f:'bow' for f in BOW-{42}},34:'wheel',42:'cross'}
FIRST_POSE={
 'blade':((-5,-67,20),(-1.3,7.8,-2.8),1.00),
 'pole':((-7,-72,15),(-1.0,7.7,-3.2),1.10),
 'heavy':((-4,-62,20),(-1.1,7.2,-3.3),1.02),
 'compact':((-3,-53,12),(-1.2,6.9,-2.6),.94),
 'wheel':((-5,-45,8),(-2,5.2,-3),.81),
}
# Fine-tune silhouettes that must not share a generic upright sword grip.
# First-person pose (rotation, translation, size), third-person rotation/size.
CATEGORY_POSE={
 'spear':(((-28,-72,15),(-1.6,6.9,-3.1),1.10),(65,-46,8),1.26),
 'halberd':(((-20,-67,12),(-1.7,6.7,-3.0),1.08),(70,-48,8),1.24),
 'glaive':(((-25,-69,13),(-1.6,6.9,-3.0),1.10),(65,-46,8),1.26),
 'trident':(((-28,-70,12),(-1.8,6.8,-3.1),1.08),(70,-48,8),1.22),
 'staff':(((-8,-70,16),(-2.0,6.7,-3.7),1.08),(79,-43,8),1.26),
 'battlestaff':(((-10,-70,16),(-1.9,6.7,-3.5),1.08),(79,-43,8),1.26),
 'claws':(((-48,-20,4),(-1.6,5.3,-2.7),.98),(-65,-8,4),1.02),
 'gauntlet':(((-50,-15,4),(-1.7,4.8,-2.5),.96),(-70,-8,4),1.02),
 'launcher':(((-69,-16,2),(-1.9,5.6,-2.9),.96),(12,-18,0),1.05),
 'skillet':(((-26,-40,6),(-1.6,5.6,-3.0),.94),(60,-30,6),1.02),
 'shredder':(((-20,-46,8),(-1.8,5.8,-3.1),.94),(67,-40,6),1.04),
 'twinblade':(((-10,-64,16),(-1.5,7.4,-3.4),1.03),(71,-44,10),1.16),
}
def _rotate_xyz(pt,angles):
 # JOML rotationXYZ applies Z then Y then X to column vectors.
 x,y,z=pt
 a,b,c=map(math.radians,angles)
 x,y=(x*math.cos(c)-y*math.sin(c),x*math.sin(c)+y*math.cos(c))
 x,z=(x*math.cos(b)+z*math.sin(b),-x*math.sin(b)+z*math.cos(b))
 y,z=(y*math.cos(a)-z*math.sin(a),y*math.sin(a)+z*math.cos(a))
 return x,y,z

def _grip(f,kind,style):
 # Native geometry's handle centers, used to keep the model attached to
 # the hand in the ItemInHandLayer even after increasing its scale.
 if style=='bow':return (6 if kind else {7:5.7,18:6.1,35:5.5,36:5.2,37:4.9}[f],8,8)
 if style=='cross':return (8,3,8)
 if kind:
  if kind in ('staff','battlestaff','wand'):return (8,5.5,8)
  if kind in ('spear','halberd','glaive'):return (8,4.21,8)
  if kind in ('axe','sickle'):return (6,3,8)
  if kind in ('scythe','warglaive'):return (6.2,3.2,8)
  if kind in ('twinblade','chakram'):return (8,8,8)
  if kind in ('claws','gauntlet'):return (8,6.36,8)
  if kind=='launcher':return (8,4.14,8)
  if kind in ('shredder','skillet'):return (8,3.6,8)
  return (8,3,8)
 if f in (32,34):return (8,8,8)
 if f in (6,31):return (6.2,3.2,8)
 if f in HEAVY:return (7.8,3.1,8)
 if f==2:return (7.7,2.8,8)
 if f==27:return (7.3,3,8)
 return (8,3,8)

def held_display(f,draw,kind=None):
 style=HELD_STYLE.get(kind) if kind is not None else LEGACY_HELD.get(f)
 if style is None:return {}
 if style=='bow':
  # Forge 1.20.1 uses vanilla's separate active bow branch: translation
  # (-.2785682,.18344387,.15731531), Rx(-13.935), Ry(35.3),
  # Rz(-9.785), draw-depth translation/scale and YN(45), i.e. Ry(-45). These authored
  # poses compensate that native movement; idle and all draw stages
  # therefore stay upright and off the reticle. Active yaw points the
  # arrow into camera depth instead of presenting a flat sideways bow.
  cfg=((43.9,-62.8,9.5),(.3,6.1,-6.5),.97) if draw else ((-6,-68,19),(-.4,3.9,-3.2),1.00)
  if not kind and not draw:cfg=((-6,-68,13),(-.8,5.3,-3.7),.86)
  if not kind and draw:cfg=((43.9,-62.8,9.5),(0,7.3,-6.5),.93)
  third_rot=(5,-60,0) if draw else (90,-22,0)
  ts=1.30
 elif style=='cross':
  # The charged state 4 copies state 3 geometry and compensates native
  # main-hand view animation to center its rendered stock. Keep a lower
  # position during charge to protect visibility.
  cfg=((-75.2178,-2.5759,-9.6658),(1.6789,4.48,-1.9785),.84) if draw==4 else ((-65,-20,0),(-1,4.9,-3.3),.77) if draw else ((-55,-20,0),(-1.5,5.2,-2.8),.84)
  third_rot=(80 if draw>=3 else 55 if draw else 0,-18,0)
  ts=1.02
 else:
  cfg=FIRST_POSE[style]
  third_rot=(75,-58,12)
  ts={'blade':1.15,'pole':1.26,'heavy':1.15,'compact':1.02,'wheel':.96}[style]
  if style=='wheel':third_rot=(90,155,0)
  key=kind if kind else ('staff' if f in STAFF else 'spear' if f in SPEAR else 'twinblade' if f==32 else None)
  if key in CATEGORY_POSE:cfg,third_rot,ts=CATEGORY_POSE[key]
  if kind=='trident' and draw:
   # Counter native SPEAR use: T(-.5,.7,.1), Rx(-55), Ry(35.3),
   # Rz(-9.785), forward Z pull/scale then YN(45). Keep the stylized
   # spear point forward in view rather than raising the handle offscreen.
   cfg=((26.3,-48.3,16.1),(2.6,5.4,-10.8),1.08)
  twohand=kind in ('katana','greatsword','hammer','greataxe','scythe','spear','halberd','glaive','warglaive','twinblade') if kind else f in {2,4,5,6,26,28,29,30,31,32}
  if twohand:
   # Native Simply Swords / Better Combat two-hand stances expect the
   # blade along the diagonal of a 2-D handheld sprite. Our mesh already
   # has its tip along +Y, so normalize the native 0,-90,55 transform by
   # the sprite's 45-degree diagonal. This keeps long edges pointing
   # forward from the grip rather than back into the animated torso.
   third_rot=(0,-90,10)
   ts=1.46 if style=='pole' else 1.32 if style=='heavy' else 1.28
 first_rot,t,fs=cfg
 # Increase physical presence without moving the grip or changing any entity
 # reach, hitbox, icon, GUI, dropped transform, mesh or native model.
 if style not in ('bow','cross'):
  fs=round(fs*(1.10 if style in ('blade','pole','heavy') else 1.08),3)
  ts=round(ts*1.10,3)
  t=(t[0]+.25,t[1]+.4,t[2]-.3)
 elif style=='cross' and draw!=4:
  fs=round(fs*1.06,3)
  ts=round(ts*1.09,3)
 grip=_grip(f,kind,style)
 # The first-person arm is already hidden by Minecraft's native renderer;
 # third-person grip position is exact in authored item units.
 # For asymmetric grips, the left hand mirrors the transform but NOT
 # the JSON geometry. Account for that reflected local X in translation.
 result={}
 for hand,sgn in [('right',1),('left',-1)]:
  delta=((8-grip[0])*ts*sgn,(8-grip[1])*ts,(8-grip[2])*ts)
  offset=_rotate_xyz(delta,third_rot)
  result['thirdperson_'+hand+'hand']={'rotation':list(third_rot),'translation':[round(x,3) for x in offset],'scale':[ts]*3}
  # Bow arrow/string geometry is asymmetric; reflect its physical facing
  # for the off hand, not just the vanilla mirrored JSON transform.
  view_rot=first_rot
  if style=='bow' and sgn<0:
   view_rot=(-136.1,62.8,170.5) if draw else (174,68,161 if kind else 167)
  result['firstperson_'+hand+'hand']={'rotation':list(view_rot),'translation':list(t),'scale':[fs]*3}
 return result

def display(f,draw,kind=None):
 # Native weapon axis Y, in-hand origin remains near grip. GUI is slightly
 # turned so the actual voxel thickness is visible, not a flat sprite.
 gui={'rotation':[6,-12,-39],'translation':[0,0,0],'scale':[1.08,1.08,1.08]}
 if f in ARMOR|{12}|JEWEL|{25}:gui={'rotation':[9,15,-5],'translation':[0,0,0],'scale':[1.18,1.18,1.18] if f in ARMOR|JEWEL else [1.06,1.06,1.06]}
 if f in BOW:gui={'rotation':[4,-9,-20],'translation':[0,0,0],'scale':[1.03,1.03,1.03]}
 right={'rotation':[0,-90,55],'translation':[0,3.2,1.0],'scale':[.93,.93,.93]}
 left={'rotation':[0,90,-55],'translation':[0,3.2,1.0],'scale':[.93,.93,.93]}
 firstR={'rotation':[0,-90,25],'translation':[1.13,3.2,1.13],'scale':[.78,.78,.78]}
 firstL={'rotation':[0,90,-25],'translation':[1.13,3.2,1.13],'scale':[.78,.78,.78]}
 if f in BOW:
  # Match vanilla bow orientation/arm draw instead of handheld sword angle.
  right={'rotation':[-80,260,-40],'translation':[-1,-2,2.5],'scale':[.88,.88,.88]}
  left={'rotation':[-80,-280,40],'translation':[-1,-2,2.5],'scale':[.88,.88,.88]}
  firstR={'rotation':[0,-90,25],'translation':[1.13,3.2,1.13],'scale':[.67,.67,.67]}
  firstL={'rotation':[0,90,-25],'translation':[1.13,3.2,1.13],'scale':[.67,.67,.67]}
 poses=shield_display(draw) if f==12 else held_display(f,draw,kind)
 if poses:
  right=poses['thirdperson_righthand'];left=poses['thirdperson_lefthand']
  firstR=poses['firstperson_righthand'];firstL=poses['firstperson_lefthand']
 return {'gui':gui,'ground':{'rotation':[0,0,0],'translation':[0,2.2,0],'scale':[.44,.44,.44]},'fixed':{'rotation':[0,180,0],'translation':[0,0,0],'scale':[.85,.85,.85]},'head':{'rotation':[0,180,0],'translation':[0,13,7],'scale':[.7,.7,.7]},'thirdperson_righthand':right,'thirdperson_lefthand':left,'firstperson_righthand':firstR,'firstperson_lefthand':firstL}

def native_model(f,g,draw,texture):
 m=Mesh(f,g,draw)
 return {'parent':'minecraft:block/block','ambientocclusion':False,'gui_light':'front','textures':{'mat':texture,'particle':'#mat'},'display':display(f,draw),'elements':visible_elements(m.build())}
