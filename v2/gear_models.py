"""Original native ISEKAI item art. No vanilla or other mod model overrides."""
import json, math, struct, zlib, hashlib

FAMILIES=46
BOW={7,18,35,36,37,42}
STAFF={8,9,19,40,41}
ARMOR=set(range(13,17))|set(range(43,47))
GLOW=[0,0xb0bdd0,0x76ffc2,0x75d4ff,0xe0adff,0xffcb68,0xff8da8,0xffffbf,0xb5fff1,0xddd0ff,0xff5454,0xc0c3cc,0xffffff]
RAINBOW=[0xff4757,0xffa502,0xffee55,0x4cdf79,0x45c7ff,0x7772ff,0xe66dff]
ACCENTS={1:0xffd176,2:0xa89bff,3:0xb0ffff,4:0xff8148,5:0x40d8c7,6:0xd06bff,7:0x65ceff,8:0x65ceff,9:0xff516b,10:0xf8e7ac,11:0xff8148,12:0x73ddff,13:0x829cfa,14:0x69c3bb,15:0xaba3ff,16:0xd8ffcf,17:0xf0b3ff,18:0xffea79,19:0xa5b8ff,20:0xc9b998,21:0x81deff,22:0x9ac7ea,23:0xff8fc5,24:0x83ffd6,25:0x9fc9ff,26:0xff6a2b,27:0xf4fafa,28:0xf79c6b,29:0x40d8c7,30:0xffa6d9,31:0xa89bff,32:0xff516b,33:0x65ceff,34:0xffea79,35:0x9cfaff,36:0xb89aff,37:0x8842c4,38:0xff9352,39:0x79e8ff,40:0xff572d,41:0xb89aff,42:0x8842c4,43:0x71c8ff,44:0x6dffcf,45:0xeba84b,46:0xeee7ff}
def rgb(c,a=255):return ((c>>16)&255,(c>>8)&255,c&255,a)
def mix(a,b,t):
 return tuple(round(x*(1-t)+y*t) for x,y in zip(a,b))
def chunk(tag,data):return struct.pack('>I',len(data))+tag+data+struct.pack('>I',zlib.crc32(tag+data)&0xffffffff)
class Canvas:
 def __init__(self,w,h):self.w=w;self.h=h;self.p=bytearray(w*h*4)
 def dot(self,x,y,c):
  x,y=int(x),int(y)
  if 0<=x<self.w and 0<=y<self.h:self.p[(y*self.w+x)*4:(y*self.w+x+1)*4]=bytes(c)
 def rect(self,x,y,w,h,c):
  for j in range(y,y+h):
   for i in range(x,x+w):self.dot(i,j,c)
 def disk(self,x,y,r,c):
  for j in range(math.floor(y-r),math.ceil(y+r)+1):
   for i in range(math.floor(x-r),math.ceil(x+r)+1):
    if (i-x)**2+(j-y)**2<=r*r+.1:self.dot(i,j,c)
 def line(self,a,b,width,c):
  x,y=a;u,v=b;n=max(1,int(math.hypot(u-x,v-y)*2))
  for i in range(n+1):self.disk(x+(u-x)*i/n,y+(v-y)*i/n,max(.55,width/2),c)
 def poly(self,p,c):
  for y in range(math.floor(min(a[1] for a in p)),math.ceil(max(a[1] for a in p))+1):
   for x in range(math.floor(min(a[0] for a in p)),math.ceil(max(a[0] for a in p))+1):
    inside=False
    for i,(a,b) in enumerate(p):
     d,e=p[i-1]
     if (b>y)!=(e>y) and x<(d-a)*(y-b)/(e-b)+a:inside=not inside
    if inside:self.dot(x,y,c)
 def png(self):
  raw=b''.join(b'\0'+self.p[y*self.w*4:(y+1)*self.w*4] for y in range(self.h))
  return b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',self.w,self.h,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(raw,9))+chunk(b'IEND',b'')
def colors(f,g):
 a=rgb(ACCENTS[f]);r=rgb(GLOW[g]);dark=mix(a,rgb(0x141426),.72)
 mid=mix(a,r,.20+(g-1)*.035);lit=mix(mid,rgb(0xffffff),.55);edge=mix(mid,rgb(0x0d111e),.55)
 return dark,mid,lit,edge,r
def art(f,g,draw=0):
 c=Canvas(48,48);d,m,l,e,r=colors(f,g)
 def blade(points):
  c.poly(points,e); center=(sum(x for x,y in points)/len(points),sum(y for x,y in points)/len(points))
  c.poly([(center[0]+(x-center[0])*.86,center[1]+(y-center[1])*.86) for x,y in points],m)
 def shaft(a,b,w=5):
  c.line(a,b,w+2,d);c.line(a,b,w,m);c.line((a[0]+1,a[1]),(b[0]+1,b[1]),1,l)
 def gem(x,y,size=3):
  c.poly([(x,y-size),(x+size,y),(x,y+size),(x-size,y)],d)
  c.poly([(x,y-size+1),(x+size-1,y),(x,y+size-1),(x-size+1,y)],r)
  c.dot(x,y-1,l)
 if f in BOW:
  # Grip lower-left, limbs arc towards upper right. Draw states bend limbs/string and add a unique arrow.
  a=(11,38);b=(36,12);gr=(24,25)
  variant=f%4;pull=draw*2
  if f==42:
   # A true crossbow silhouette: horizontal limbs cross a long diagonal stock.
   shaft((10,40),(34,15),8)
   limb=[(7,14),(15,10),(24,21),(35,32),(43,29)]
   for u,v in zip(limb,limb[1:]):c.line(u,v,6,d);c.line(u,v,4,m);c.line(u,v,1,l)
   stock=(27+draw*2,24+draw*2);c.line(limb[0],stock,1,r);c.line(stock,limb[-1],1,r)
   gem(24,22,4);gem(14,12,3);gem(39,31,3)
   if g>=9:
    blade([(5,15),(2,6),(11,11),(16,8),(13,19)])
    blade([(40,26),(46,20),(46,36),(36,35)])
   if draw:c.line(stock,(13,11),2,l);blade([(10,8),(20,12),(14,19)]);gem(stock[0],stock[1],2)
  else:
   # Each bow has a silhouette: celestial crescent, crystalline fork, zigzag lightning or hooked umbral.
   limbs={
    7:[(10,42),(5,31),(10,20),(20,10),(32,5),(42,10)],
    18:[(10,42),(8,30),(14,18),(25,9),(34,7),(42,10)],
    35:[(9,42),(12,33),(3,26),(13,20),(19,7),(30,11),(35,2),(42,10)],
    36:[(10,42),(3,33),(16,30),(8,20),(24,16),(19,7),(34,2),(42,10)],
    37:[(13,42),(6,44),(3,34),(6,25),(16,15),(25,8),(37,4),(43,10),(40,15)]
   }
   limb=limbs[f].copy();limb[0]=(limb[0][0]+pull,limb[0][1]-pull);limb[-1]=(limb[-1][0]-pull,limb[-1][1]+pull)
   for u,v in zip(limb,limb[1:]):c.line(u,v,6+(g>=9),d);c.line(u,v,4,m);c.line(u,v,1,l)
   s=(31+pull,29+pull)
   c.line(limb[0],s,1,r if g>=5 else l);c.line(s,limb[-1],1,r if g>=5 else l)
   gem(limb[len(limb)//2][0],limb[len(limb)//2][1],3)
   if f==7:
    for dx,dy in ((-3,0),(3,0),(0,-3),(0,3)):c.line((24,9),(24+dx,9+dy),1,l)
   if f==35:blade([(9,24),(0,21),(7,17),(14,19)])
   if f==36:blade([(12,30),(4,23),(17,23),(20,30)])
   if f==37:blade([(4,33),(1,24),(7,28),(12,22),(10,34)])
   if g>=5:gem(*limb[1],3);gem(*limb[-2],3)
   if g>=9:
    blade([(6,20),(1,13),(10,16),(16,10),(14,21)])
    blade([(30,5),(36,1),(37,7),(46,7),(40,13)])
   if draw:
    c.line(s,(12,12),2,l);blade([(10,9),(20,13),(14,19)])
    c.line(s,(s[0]+4,s[1]+4),3,m)
 elif f in STAFF:
  shaft((7,41),(31,15),5)
  variant=f%4;gem(34,12,7 if g>=9 else 5)
  for ang in range(0,360,90 if g<5 else 60):
   a=math.radians(ang+variant*17);x=34+9*math.cos(a);y=12+9*math.sin(a)
   blade([(34,12),(x-2,y-2),(x,y),(x+2,y+2)])
  if f==40:
   blade([(30,13),(27,3),(35,7),(42,2),(40,12),(45,16),(35,16)]);gem(34,11,4)
  if f==41:
   blade([(30,16),(32,6),(38,3),(36,10),(43,10),(32,22),(34,15)]);c.line((32,16),(38,7),2,l)
  if g>=9:
   c.line((24,9),(28,2),2,r);c.line((39,20),(45,15),2,r);gem(33,11,3)
 elif f in ARMOR:
  slot=f-43 if f>=43 else f-13
  shapes=[[(8,24),(9,13),(17,6),(31,6),(39,13),(40,24),(30,31),(28,21),(20,21),(18,31)],
    [(7,14),(16,7),(22,12),(26,12),(32,7),(41,14),(38,29),(33,27),(33,42),(15,42),(15,27),(10,29)],
    [(13,7),(35,7),(36,39),(28,42),(24,23),(20,42),(12,39)],
    [(11,10),(23,10),(23,33),(27,36),(27,42),(8,42),(8,36),(11,29),(26,10),(38,10),(38,29),(41,36),(41,42),(29,42),(29,36),(31,33)]]
  blade(shapes[slot]);gem(24,16+slot*2,4);c.line((14,19),(21,25),2,l);c.line((34,19),(27,25),2,l)
  if g>=5:
   for x in (13,34):gem(x,28,3)
  if g>=9:
   for x in (13,34):blade([(x-4,12),(x,3),(x+4,12),(x,18)])
 elif f==12:
  blade([(9,7),(39,7),(41,23),(34,35),(24,44),(14,35),(7,23)])
  c.line((24,10),(24,37),3,l);c.line((12,22),(36,22),3,l);gem(24,23,7)
  if g>=9:
   for x in (13,35):gem(x,13,4);gem(x,30,4)
 elif f in {17,21,22,23,24,25}:
  # jewelry and wing silhouettes, separate from weapon sprites
  if f==25:
   blade([(24,18),(4,5),(3,17),(11,35),(24,29),(37,35),(45,17),(44,5)])
   for x in (12,36):c.line((x,13),(24,28),2,l)
  else:
   c.disk(24,27,13,d);c.disk(24,27,10,m);c.disk(24,27,6,(0,0,0,0));gem(24,13,7)
   if g>=5:gem(11,27,3);gem(37,27,3)
  if g>=9:gem(24,38,4)
 else:
  # Distinct martial categories: polearm, axe/hammer, crescent and sword
  shaft((7,41),(22,26),5)
  if f in {4,11,28,20}:
   shaft((10,38),(31,17),5);blade([(17,11),(27,4),(43,7),(44,22),(34,29),(22,22),(18,26)])
   c.line((22,12),(37,9),3,l)
  elif f in {5,29,30}:
   shaft((7,41),(35,13),4);blade([(28,11),(43,3),(40,19),(35,25),(29,20)]);c.line((33,15),(40,7),2,l)
  elif f in {6,31,34}:
   shaft((7,41),(28,19),5);blade([(19,11),(35,4),(45,7),(37,12),(31,18),(28,28),(21,23)])
   c.line((22,13),(40,8),2,l)
   if f==34:c.disk(30,18,10,e);c.disk(30,18,7,m);c.disk(30,18,4,(0,0,0,0))
  elif f==38:
   blade([(14,28),(18,15),(30,5),(43,3),(37,11),(38,22),(23,36)]);c.line((21,27),(34,10),3,l);gem(29,17,4)
  elif f==39:
   blade([(18,31),(21,20),(40,3),(44,3),(43,8),(25,28)]);c.line((22,25),(41,5),2,l);gem(23,24,3)
  else:
   width=4+(f%4)*2+(g>=9)*2
   blade([(16-width//2,29-width//2),(32-width//2,13-width//2),(43,4),(39+width//3,17+width//3),(23+width//2,34+width//2)])
   c.line((21,27),(39,8),2,l)
   if f in {2,27,32,33}:blade([(20,23),(34,6),(43,3),(37,12),(26,29)])
  c.line((10,23),(25,38),5,d);c.line((11,24),(24,37),3,m);gem(17,31,3)
  if g>=5:gem(25,23,3)
  if g>=9:
   blade([(18,25),(12,13),(23,19),(31,11),(28,24)]);gem(28,20,4)
 # Progressively richer small runic notches, varied by family and exact tier.
 if g>=3:
  for i in range(g//2):
   x=4+i*4;y=45-(f+i*3)%5
   c.dot(x,y,l if i%2==0 else m)
 if g>=9:
  for i in range(g-7):
   x=4+i*3;y=4+(f+i*7)%8
   c.disk(x,y,1.2,rgb(RAINBOW[(f+i)%7]) if g==12 else r)
 return c.png()
def arrow(f,g):
 c=Canvas(32,32);d,m,l,e,r=colors(f,g)
 # Arrow renderer samples 16x10 top-left UV for side + end faces.
 c.rect(0,0,16,5,d);c.rect(0,2,16,1,l);c.rect(0,1,11,1,m);c.rect(0,3,11,1,m)
 for x in range(12,16):c.rect(x,0,1,5,r if (x+f)%2==0 else l)
 for x in range(5,11,2):c.dot(x,1,r);c.dot(x,3,r)
 c.rect(0,5,5,5,m);c.rect(1,6,3,3,r);c.dot(2,7,l)
 if g>=9:
  c.rect(0,0,12,1,r);c.rect(0,4,12,1,r)
 return c.png()
def armor(f,g):
 c=Canvas(64,32);d,m,l,e,r=colors(f,g)
 # Thin rune strips on native humanoid armor UV faces; transparent elsewhere.
 slot=f-43 if f>=43 else f-13
 faces=([(8,8,8,8),(0,8,8,8),(16,8,8,8),(24,8,8,8),(40,8,8,8),(32,8,8,8),(48,8,8,8),(56,8,8,8)] if slot==0 else
  [(20,20,8,12),(16,20,4,12),(28,20,4,12),(32,20,8,12),(44,20,4,12),(40,20,4,12),(48,20,4,12),(52,20,4,12)] if slot==1 else
  [(4,20,4,12),(0,20,4,12),(8,20,4,12),(12,20,4,12),(20,20,8,12),(28,20,4,12),(32,20,8,12)] if slot==2 else
  [(4,20,4,12),(0,20,4,12),(8,20,4,12),(12,20,4,12)])
 for x,y,w,h in faces:
  yy=y+(2 if slot<2 else h-4);c.rect(x,yy,w,1,r)
  if g>=7:c.rect(x+w//2,yy-1,1,3,l)
  if g>=9:c.rect(x,yy+2,w,1,m);c.dot(x+w//2,yy+3,l)
 return c.png()
BOW_DISPLAY={
 "thirdperson_righthand":{"rotation":[-80,260,-40],"translation":[-1,-2,2.5],"scale":[.9,.9,.9]},
 "thirdperson_lefthand":{"rotation":[-80,-280,40],"translation":[-1,-2,2.5],"scale":[.9,.9,.9]},
 "firstperson_righthand":{"rotation":[0,-90,25],"translation":[1.13,3.2,1.13],"scale":[.68,.68,.68]},
 "firstperson_lefthand":{"rotation":[0,90,-25],"translation":[1.13,3.2,1.13],"scale":[.68,.68,.68]}}
def expected():
 for f in range(1,FAMILIES+1):
  for g in range(1,11 if f in ARMOR else 13):
   if g<5 and f<35:continue
   for draw in range(4 if f in BOW else 1):
    yield f,g,draw,f'f{f}_b{g}'+(f'_d{draw}' if draw else '')
def install(data):
 for f,g,draw,key in expected():
  model={'parent':'minecraft:item/generated' if f in BOW|ARMOR|{12,17,21,22,23,24,25} else 'minecraft:item/handheld',
    'textures':{'layer0':'isekai:item/gear/'+key}}
  if f in BOW:model['display']=BOW_DISPLAY
  data['assets/isekai/models/item/gear/'+key+'.json']=json.dumps(model,separators=(',',':')).encode()
  data['assets/isekai/textures/item/gear/'+key+'.png']=art(f,g,draw)
  if f in BOW and draw==0 and g>=5:data[f'assets/isekai/textures/entity/gear/arrow_f{f}_b{g}.png']=arrow(f,g)
  if f in ARMOR and g>=5:data[f'assets/isekai/textures/models/armor/gear_f{f}_b{g}.png']=armor(f,g)
 print('GEAR NATIVE RESOURCE BUILD PASS',len(list(expected())),'MODELS')
