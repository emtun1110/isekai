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
def material_colors(f,g):
 """Concept-led metals, with restrained family accents and rank identity."""
 a=rgb(ACCENTS[f]);tier=rgb(GLOW[g])
 silver=rgb(0xd1e0ed);gold=rgb(0xe2bd72);navy=rgb(0x385780)
 if g<=4:
  steel=mix(rgb(0xa2b2c6),silver,(g-1)/4)
  gold=mix(rgb(0x8e7250),gold,(g-1)/3)
  spine=mix(rgb(0x536276),a,.12+.055*g)
  wood=mix(rgb(0x493627),rgb(0xa57c51),.35)
  gem=mix(a,silver,.22);edge=mix(steel,rgb(0xffffff),.55)
  dark=rgb(0x26313e)
 else:
  steel=mix(silver,a,.07 if g<9 else .14)
  spine=mix(navy,a,.09+.01*g)
  wood=rgb(0x926b44);gem=mix(a,tier,.12);edge=mix(steel,rgb(0xffffff),.48)
  dark=rgb(0x101d31)
 if f==35 and g>=5:
  steel=mix(steel,rgb(0xb9f0f7),.40);spine=mix(spine,rgb(0x38637e),.42)
 if f==36 and g>=5:spine=mix(spine,rgb(0x3e356c),.26)
 if f==37 and g>=5:
  spine=mix(rgb(0x27162f),spine,.28);gem=mix(a,rgb(0xc4a4ff),.32)
 if g==10:
  gold=mix(gold,rgb(0xb45444),.23);spine=mix(navy,rgb(0x551d35),.27);gem=mix(a,rgb(0xff6460),.50)
 if g==11:
  gold=rgb(0xe3e8ef);spine=rgb(0x384156);gem=mix(a,rgb(0xcaf1ff),.40);steel=rgb(0x9aa3b3)
 if g==12:
  gold=rgb(0xe0c890);spine=rgb(0x3e4f7a);gem=mix(a,rgb(0x9cecff),.40);steel=rgb(0xc3d8e3)
 if f in ARMOR and g>=5:
  # Give each named armor lineage its own forged material instead of
  # painting every piece navy and cyan. Lower tiers stay understated.
  pigment,alloy,jewel={
   13:(0x283c68,0xc2d4ef,0x9aaaff),14:(0x254955,0xbfdcdb,0x67e3c4),
   15:(0x392e62,0xced0ec,0xc4a6ff),16:(0x274e48,0xd0e4cb,0xb0f7ba),
   43:(0x163e69,0xb9e6fa,0x6feeff),44:(0x194941,0xb8d9ce,0x5af0c7),
   45:(0x482c2c,0xd8c3a0,0xffa85f),46:(0x313b60,0xe0e3f0,0xcbd7ff)
  }[f]
  spine=mix(rgb(pigment),a,.07+.012*(g-5));steel=mix(rgb(alloy),rgb(0xffffff),.045*(g-5))
  gold=mix(rgb(0xa8834a),rgb(0xf4d991),(g-4)/6);edge=mix(steel,rgb(0xffffff),.55)
  gem=mix(rgb(jewel),tier,.09+(g-5)*.025)
 if f==25 and g>=5:
  spine=mix(rgb(0x203455),rgb(0x503870),.35 if g>=9 else .12)
  steel=mix(rgb(0xaacdde),rgb(0xf1fbff),.16+.055*g)
  gold=mix(rgb(0xb29159),rgb(0xf7d991),.12+.06*g)
  edge=mix(steel,rgb(0xffffff),.62)
  gem=mix(rgb(0x64dbff),rgb(0xc5b4ff),.24 if g>=9 else .02)

 return {
  "steel":steel,"edge":edge,"spine":spine,"shadow":mix(steel,dark,.45),
  "gold":gold,"goldlight":mix(gold,rgb(0xfff3ce),.56),"wood":wood,"wrap":mix(wood,dark,.40),
  "gem":gem,"gemlight":mix(gem,rgb(0xf1ffff),.70),"dark":dark,"ivory":rgb(0xf3e5c6),
  "accent":mix(gem,a,.30),"accent2":rgb(RAINBOW[f%7]) if g==12 else mix(gem,tier,.4),
  "chain":mix(steel,gold,.45),"rune":mix(gem,rgb(0xffffff),.3)
 }

def material_atlas(f,g):
 from gear_geometry import MATERIALS
 c=Canvas(64,64);palette=material_colors(f,g)
 for i,name in enumerate(MATERIALS):
  x=(i%4)*16;y=(i//4)*16;base=palette[name]
  # Each face samples the same original material cell. Tiny deterministic
  # faceted highlights, bevel and etched strokes, not random speckle.
  for yy in range(16):
   for xx in range(16):
    light=(15-yy)/15*.07+(xx/15)*.025
    col=mix(base,rgb(0xffffff),light)
    if yy in (0,15) or xx in (0,15):col=mix(col,palette["dark"],.14)
    if name in ("steel","edge","gold","goldlight","chain") and xx==2:col=mix(col,palette["edge"],.18)
    if name in ("wood","wrap") and (yy+f)%5==0:col=mix(col,palette["dark"],.13)
    if name in ("spine","dark") and (xx-yy+f)%13==0:col=mix(col,palette["accent"],.055)
    if name in ("gem","gemlight","accent2") and xx+yy<8:col=mix(col,palette["gemlight"],.32)
    if name=="rune" and (xx==yy or xx+yy==15):col=mix(col,palette["gemlight"],.36)
    c.dot(x+xx,y+yy,col)
 return c.png()

def arrow(f,g):
 """Vanilla arrow mesh/physics remain intact. Alpha trims side UV to a
 slender one-pixel illuminated shaft; a concise head and fletch read clearly."""
 c=Canvas(32,32);p=material_colors(f,g)
 # Side UV x0..15/y0..4: fletching at x0, pointed head at x15.
 for x in range(3,14):c.dot(x,2,p['gemlight'] if g>=5 else p['edge'])
 for x in (0,1,2):
  c.dot(x,2,p['steel']);c.dot(x,1,p['edge']);c.dot(x,3,p['edge'])
 c.dot(0,0,p['accent']);c.dot(0,4,p['accent'])
 for x in (13,14):c.dot(x,1,p['accent']);c.dot(x,3,p['accent'])
 c.dot(15,2,p['gemlight']);c.dot(14,2,p['edge'])
 # End face UV only a narrow cross, never an opaque 5x5 square.
 c.dot(2,7,p['gemlight']);c.dot(1,7,p['steel']);c.dot(3,7,p['steel'])
 c.dot(2,6,p['steel']);c.dot(2,8,p['steel'])
 return c.png()

def armor_faces(slot):
 head=[(8,0,8,8),(16,0,8,8),(8,8,8,8),(0,8,8,8),(16,8,8,8),(24,8,8,8)]
 body=[(20,16,8,4),(28,16,8,4),(20,20,8,12),(16,20,4,12),(28,20,4,12),(32,20,8,12)]
 arms=[(44,16,4,4),(48,16,4,4),(44,20,4,12),(40,20,4,12),(48,20,4,12),(52,20,4,12)]
 leg=[(4,16,4,4),(8,16,4,4),(4,20,4,12),(0,20,4,12),(8,20,4,12),(12,20,4,12)]
 return head if slot==0 else body+arms if slot==1 else leg+body if slot==2 else leg

def armor_mask(slot,x,y,i,j,w,h):
 # Native humanoid UV: preserve the visible skin/face proportions, sleeves,
 # separate leggings and boot cuffs. Original armor never paints the eyes
 # or the full arm/leg merely because a face is present in the UV layout.
 if slot==0 and y==0 and x==16:return False
 if slot==0 and y==8:
  if x==8:return j<3 or (j==3 and i in (0,3,4,7)) or (j<=4 and i in (0,7))
  if x in (0,16):return j<5 or j<7 and i in (0,1,6,7)
  if x==24:return j<7
 if slot==1:
  if x in (40,44,48,52) and y==20:return j<6 or j<9 and i in (0,3)
  if x==20 and y==20:return j>1 or i in (0,1,6,7)
 if slot==2:
  if y==16 and x==8:return False
  if x in (0,4,8,12) and y==20:return j<10
  if y==20 and x in (16,20,28,32):return j>=8
 if slot==3:
  return y==16 and x==8 or y==20 and j>=7
 return True

def armor_panel(slot,named,g,x,y,i,j,W,H,col,p):
 """Connected engraved plates within the existing vanilla UV mask.
 The extra 2x-resolution strokes align on the model rather than filling
 bare skin, open brows and bending joints. Named families keep distinct
 crest/scale/feather motifs and rank studs, using the approved metal palette.
 """
 # Soft bevel across each metal plate, applied to opaque pixels only.
 if g<=4:
  if 2<=j<H-2 and (i==2 or i==W-3):col=mix(col,p['edge'],.28)
  if H>8 and j==H//2 and 2<=i<W-2:col=mix(col,p['shadow'],.20)
  return col
 if slot==0 and y==8:
  if x==8:
   # Open visor: a narrow forehead crystal; never paint the eye opening.
   if named:
    if i in (7,8) and j in (0,1,2,3,4,5):col=p['goldlight']
    if j in (2,3) and 5<=i<=10:col=p['gold']
    if (i,j) in ((7,2),(8,2),(7,3),(8,3)):col=p['gemlight']
    if j==4 and i in (5,10):col=p['gem']
   if j==0 and (i in (2,W-3)):col=p['goldlight']
  elif x in (0,16,24):
   # Narrow stepped temple / nape plates, following the helmet seam.
   if 2<=j<=8 and (i==2+j//4 or i==W-3-j//4):col=p['gold'] if named else p['edge']
   if j in (6,9) and 2<=i<=W-3:col=mix(col,p['dark'],.30)
   if named and x==24 and j in (3,4) and abs(i-(W-1)/2)<1.5:col=p['gem']
 if slot==1 and y==20:
  if x==32: # structured backplate instead of a solid dark square
   d=abs(i-(W-1)/2)
   if 2<=j<=20 and (2.0<=d<=5.8):col=mix(p['steel'],p['spine'],.22 if j<9 else .36)
   if j in (7,13,19) and 2<=i<W-2:col=p['shadow']
   if 2<=j<=20 and d<1.1:col=p['gold'] if named else p['spine']
   if 9<=j<=15 and abs(i-7.5)+abs(j-12)<=3.0:col=p['goldlight'] if named else p['gold']
   if named and abs(i-7.5)+abs(j-12)<=1.5:col=p['gem']
  elif x==20 and named:
   # Turtle chestplate: a faceted shell motif nested inside the existing V.
   d=abs(i-7.5)
   if 5<=j<=17 and d>=2.5 and j in (8,14):col=p['shadow']
   if 5<=j<=17 and abs(d-(3.1+abs(j-11)*.31))<.48:col=p['gold']
   if 5<=j<=16 and abs(i-7.5)+abs(j-10)<=2.2:col=p['gem'] if j>=10 else p['gemlight']
  elif x in (16,28):
   if j in (6,12,18) and 1<=i<W-1:col=mix(col,p['shadow'],.55)
   if j in (7,13,19) and 2<=i<W-2:col=p['gold'] if named else p['edge']
  elif x in (40,44,48,52):
   if j in (3,8) and 1<=i<W-1:col=p['shadow']
   if j in (4,9) and 2<=i<W-2:col=p['gold'] if named else p['edge']
 if slot==2 and y==20:
  if x in (0,4,8,12) and W==8 and 2<=j<=18:
   # Dragon leg plates overlap in small offset scales, rather than a
   # bulky rectangular shin. The inner seams remain the darker metal.
   if named:
    local=(j-2)%5
    if local==3 and abs(i-3.5)>1:col=p['shadow']
    if local==4 and abs(i-3.5)<=2.5:col=p['gold']
    if local in (1,2) and abs(i-3.5)<1:col=p['gem'] if g>=9 else p['edge']
   elif j in (5,12,18) and 1<=i<W-1:col=p['shadow']
  elif W>=8 and j in (20,21) and 1<=i<W-1:col=p['gold'] if named else p['edge']
 if slot==3 and y==20:
  if 15<=j<=20 and named:
   # Cloud boots: a compact raised chevron above the toe; heel and sole
   # stay readable and do not turn into an extended glowing plank.
   d=abs(i-3.5)
   if abs(j-(19-d*.85))<.56:col=p['goldlight']
   if abs(j-(18-d*.85))<.58:col=p['edge']
   if d<1.0 and j==17:col=p['gem']
  if j==22 and 1<=i<W-1:col=p['shadow']
 # Bright knife-edge bevels and shaded recesses on the individual plates.
 # They are readable at actual 2x native UV rather than noisy micro patterns.
 if g>=5:
  if slot==0 and y==8 and x in (0,16,24):
   if 2<=j<=8 and i==1+j//3:col=mix(p['edge'],p['goldlight'],.25)
   if named and g>=8 and j in (2,3) and i in (5,6):col=p['gem']
  if slot==1 and y==20 and x==20:
   d=abs(i-7.5)
   if 3<=j<=12 and abs(d-(6.5-(j-3)*.40))<.51:col=p['goldlight']
   if 14<=j<=20 and abs(d-(2.0+(j-14)*.43))<.45:col=p['edge']
   if 14<=j<=20 and abs(d-(3.0+(j-14)*.43))<.45:col=p['shadow']
  if slot==1 and y==20 and x in (40,44,48,52):
   if 1<=j<=7 and i==1:col=p['goldlight']
   if g>=8 and j in (2,5) and i==W-2:col=p['gem']
  if slot==2 and y==20 and W==8 and 4<=j<=18:
   if abs(i-3.5)>2.0:col=p['edge'] if i==1 else p['shadow']
  if slot==3 and y==20 and 14<=j<=21 and i in (1,W-2):col=p['goldlight']
 # Inner rank rivets, progressively present along the upper trim.
 # Use a single pixel and existing accent palette, not extra opaque areas.
 if ((slot==0 and y==8 and x==24) or (slot==1 and y==20 and x==32) or
     (slot==2 and y==20 and x==12) or (slot==3 and y==20 and x==12)):
  row=2 if slot<2 else 3 if slot==2 else 16
  if j==row and 1<=i<=min(W-2,g-4):col=p['accent2']
 return col

def armor_base(f,g):
 # Double-resolution native UV allows a single thin gold edge rather than
 # a quarter-width band on the actual four-pixel arm. All worn armor
 # retains ordinary face/arm/leg UV and transparency.
 c=Canvas(128,64);p=material_colors(f,g);slot=f-43 if f>=43 else f-13;named=f>=43
 for x,y,w,h in armor_faces(slot):
  W,H=w*2,h*2
  main=p['spine'] if g>=5 else p['steel']
  for j in range(H):
   for i in range(W):
    if not armor_mask(slot,x,y,i//2,j//2,w,h):continue
    edge=(i in (0,W-1) or j in (0,H-1))
    col=mix(main,p['dark'],.11 if i<W*.14 else .04 if i<W*.6 else .13)
    if g<5:
     if edge:col=p['shadow']
     if i==1 or j==1:col=p['edge']
    else:
     if edge:col=p['gold'] if j in (0,H-1) else p['shadow']
     if j==1 and 1<=i<W-1:col=p['edge']
     if slot==0 and y==8 and x==8:
      # Forehead and separate silver temple plates, face cutout untouched.
      if 1<=j<=4 and (1<=i<=6 or 9<=i<=14):col=p['steel']
      if j in (1,5) and 2<=i<=13:col=p['gold']
      if (i,j) in ((7,1),(8,1),(6,3),(9,3),(7,5),(8,5)):col=p['goldlight']
      if i in (7,8) and 2<=j<=4:col=p['gemlight'] if j==2 else p['gem']
     elif slot==0 and y==8 and x in (0,16,24):
      if 1<=j<=5 and 1<=i<W-1:col=p['steel']
      if j==6 and 2<=i<W-2:col=p['shadow']
      if j==7 and 1<=i<W-1:col=p['gold']
      if j==4 and i in (2,W-3):col=p['accent']
     elif slot==1 and x==20 and y==20:
      # Two bright sloped silver breastplates. The navy center and dark
      # seams create a real V-shaped silhouette; narrow gold border.
      dist=abs(i-(W-1)/2)
      if 2<=j<=11 and 1.7<=dist<=6.8-(j-2)*.27:col=p['steel']
      if 3<=j<=12 and abs(dist-(6.8-(j-2)*.27))<.65:col=p['gold']
      if 7<=j<=10 and 1.7<=dist<=2.8:col=p['shadow']
      if 4<=j<=13 and abs(i-7.5)+abs(j-8.5)<=4.0:col=p['goldlight']
      if 5<=j<=12 and abs(i-7.5)+abs(j-8.5)<=2.5:col=p['gemlight'] if j<=8 else p['gem']
      if 15<=j<=17 and 3<=i<=12:col=p['steel'] if i in (3,12) else p['spine']
      if j==21 and 1<=i<W-1:col=p['gold']
     elif slot==1 and x in (40,44,48,52) and y==20:
      if 1<=j<=7 and 1<=i<W-1:col=p['steel']
      if j in (4,8):col=p['shadow']
      if j==0 or j==9:col=p['gold']
      if j in (10,11) and i in (3,4):col=p['gem']
     elif slot==2 and w==4 and y==20:
      if 3<=j<=11 and 1<=i<W-1:col=p['steel']
      if j in (4,12):col=p['shadow']
      if j in (2,13):col=p['gold']
      if 9<=j<=12 and i in (3,4):col=p['gem'] if named else p['spine']
     elif slot==3 and y==20:
      if j in (14,15):col=p['gold'] if j==14 else p['shadow']
      if 16<=j<=20 and 1<=i<W-1:col=p['steel']
      if j==21:col=p['shadow']
      if j==23:col=p['gold'] if named else p['edge']
     elif h>=8:
      if j in (2,3,H-5) and 1<=i<W-1:col=p['steel']
      if j==H//2 and i==W//2:col=p['gem']
     if g>=9 and j==2 and i in (2,W-3):col=p['goldlight']
    col=armor_panel(slot,named,g,x,y,i,j,W,H,col,p)
    c.dot(x*2+i,y*2+j,col)
 return c.png()

def armor(f,g):
 c=Canvas(128,64);p=material_colors(f,g);slot=f-43 if f>=43 else f-13;named=f>=43
 # Emissive insets only on real plate crests. The face, sleeves and
 # exposed skin never get unrelated glowing pixels; other metal uses
 # regular scene lighting to preserve depth.
 for x,y,w,h in armor_faces(slot):
  W=w*2;cx=x*2+W//2
  row=None
  if slot==0 and y==8 and x==8:row=3
  elif slot==1 and y==20 and x==20:row=9
  elif slot==1 and y==20 and x==32 and named:row=12
  elif slot==2 and y==20 and x==4:row=11 if not named else 9
  elif slot==3 and y==20 and x==4:row=17
  if row is None:continue
  cy=y*2+row
  points=[(cx,cy,p['gemlight'])]
  if g>=7:points.append((cx,cy+1,p['gem']))
  if g>=9:points.append((cx-1,cy,p['accent']))
  for xx,yy,col in points:
   if armor_mask(slot,x,y,(xx-x*2)//2,(yy-y*2)//2,w,h):c.dot(xx,yy,col)
 return c.png()

# Exact occupied rows of the 1.20.1 native lightweight Elytra wing UV.
# This is the compatibility skin when the articulated mesh isn't selected:
# keep the native taper and hinge, with no colored pixels beyond the vane.
WING_ROWS=((31,39),(32,33),(34,41),(34,42),(35,43),(35,43),(35,43),
 (35,44),(35,44),(35,44),(35,44),(36,45),(36,45),(36,45),(36,45),(36,45),
 (37,45),(37,45),(37,45),(38,45),(38,45),(39,45))
def wings(g):
 c=Canvas(64,32);p=material_colors(25,g)
 for y,(lo,hi) in enumerate(WING_ROWS):
  for x in range(lo,hi+1):
   width=max(1,hi-lo);u=(x-lo)/width
   col=mix(p['spine'] if g>=5 else p['steel'],p['shadow'],.12+.17*abs(u-.55))
   if x in (lo,hi):col=p['gold'] if g>=5 else p['edge']
   elif (y+int((1-u)*4))%5==0:col=p['steel'] if g<5 else p['edge']
   elif (y+int((1-u)*4))%5==1:col=mix(col,p['dark'],.36)
   if g>=5 and abs(x-39)+abs(y-8)<=2:col=p['gold'] if abs(x-39)+abs(y-8)==2 else p['gem']
   if g>=9 and (x,y)==(39,8):col=p['gemlight']
   # One restrained rank notch per tier along the leading edge.
   if x==lo+1 and 3<=y<=min(20,2+g):col=p['accent2'] if g>=5 else p['steel']
   c.dot(x,y,col)
 for y in range(11,22):c.dot(22,y,p['goldlight'] if g>=9 and y in (12,20) else p['gold'] if g>=5 else p['shadow'])
 return c.png()

def expected():
 for f in range(1,FAMILIES+1):
  for g in range(1,11 if f in ARMOR else 13):
   for draw in range(4 if f in BOW else 2 if f==12 else 1):
    yield f,g,draw,f'f{f}_b{g}'+(f'_d{draw}' if draw else '')

def install(data):
 import gear_geometry as geo
 for f,g,draw,key in expected():
  base=f'f{f}_b{g}'
  texture='isekai:item/gear/'+base
  model=geo.native_model(f,g,draw,texture)
  data['assets/isekai/models/item/gear/'+key+'.json']=json.dumps(model,separators=(',',':')).encode()
  if draw==0:
   data['assets/isekai/textures/item/gear/'+base+'.png']=material_atlas(f,g)
   if f in BOW and g>=5:data[f'assets/isekai/textures/entity/gear/arrow_f{f}_b{g}.png']=arrow(f,g)
   if f==25:data[f'assets/isekai/textures/entity/gear/wings_b{g}.png']=wings(g)
   if f in ARMOR:
    data[f'assets/isekai/textures/models/armor/base_f{f}_b{g}.png']=armor_base(f,g)
    if g>=5:data[f'assets/isekai/textures/models/armor/gear_f{f}_b{g}.png']=armor(f,g)
 print('GEAR NATIVE RESOURCE BUILD PASS',len(list(expected())),'MODELS')
