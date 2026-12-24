"""Deterministic original cinematic FX masks: 12 reward bursts and 13 chest plumes."""
from pathlib import Path
from PIL import Image,ImageDraw,ImageFilter
import math,random
root=Path(__file__).resolve().parent/'resources/assets/isekai/textures/gui/treasure'
root.mkdir(parents=True,exist_ok=True)
palette=[0xb38dfb,0xe1e9f5,0x77eba4,0x6cb6ff,0xce99ff,0xffac4c,0xff6979,0xffe982,0x64f4eb,0xc0acff,0xff3c3c,0xc1cee9,0xffe3fc]
N=256;C=(N-1)/2
def rgb(n):return ((n>>16)&255,(n>>8)&255,n&255)
def clamp(x):return max(0,min(1,x))
def color(base,white):return tuple(round(v*(1-white)+255*white) for v in base)
def noise(rng):
 im=Image.new('L',(24,24));im.putdata([rng.randrange(256) for _ in range(24*24)])
 return im.resize((N,N),Image.Resampling.BICUBIC).filter(ImageFilter.GaussianBlur(3))
def radial(grade,base,rng):
 # Unequal rays, non-uniform length and angular dispersion (no geometric circles).
 count=4+(grade-1)*20//11
 beams=[(rng.uniform(-math.pi,math.pi),rng.uniform(.026,.082),rng.uniform(.38,.98),rng.uniform(.38,1.0)) for _ in range(count)]
 table=[]
 for j in range(1024):
  a=j*2*math.pi/1024-math.pi
  weights=[(math.exp(-((math.atan2(math.sin(a-b),math.cos(a-b)))/w)**2)*v,l) for b,w,l,v in beams]
  table.append(weights)
 clouds=noise(rng).load();image=Image.new('RGBA',(N,N));strength=grade/12
 for y in range(N):
  for x in range(N):
   dx=(x-C)/C;dy=(y-C)/C;r=math.hypot(dx,dy)
   if r>=1:continue
   angle=math.atan2(dy,dx);weights=table[min(1023,max(0,int((angle+math.pi)*1024/(2*math.pi))))]
   beam=max((w*clamp(1-r/l)**.55 for w,l in weights),default=0)
   veil=(clouds[x,y]/255)**2
   center=math.exp(-(r/(.20+.12*strength))**2)*(.25+.38*strength)
   haze=math.exp(-((r-.37)/(.23+.10*strength))**2)*veil*(.18+.40*strength)
   lens=math.exp(-(dy/.018)**2)*math.exp(-(dx/(.38+.38*strength))**2)*(.10+.30*strength)
   glare=beam*(.28+.76*strength)*min(1,r/.12)
   alpha=clamp((center+haze+lens+glare)*clamp((1-r)*10))
   if grade==12:
    # Pearl-white core; cold azure and lavender towards the edges.
    bx=(210,229,255) if y<C else (238,202,255)
   else:bx=base
   col=color(bx,clamp(.18+.65*center+.25*glare))
   image.putpixel((x,y),(*col,round(alpha*255)))
 # Distant hot dust/streaks, not rigid shapes. These are static texture
 # details; moving particles are rendered separately by the client.
 d=ImageDraw.Draw(image)
 for i in range(10+4*grade):
  a=rng.uniform(-math.pi,math.pi);r=rng.uniform(.22,.91);x=C+math.cos(a)*r*C;y=C+math.sin(a)*r*C
  length=rng.uniform(1,2.3+.18*grade)
  dx=math.cos(a)*length;dy=math.sin(a)*length
  d.line((x-dx,y-dy,x,y),fill=(*base,rng.randrange(70,155)),width=1)
  d.point((round(x),round(y)),fill=(*color(base,.7),rng.randrange(140,230)))
 return image
def plume(grade,base,rng):
 # Mouth at bottom center, warm core rises into soft expanding, semi-transparent
 # vapor rays. Noise is seeded for stable visuals; no frame-to-frame flicker.
 strength=max(.30,grade/12);cloud=noise(rng).load();im=Image.new('RGBA',(N,N))
 rays=[(rng.uniform(-.80,.8),rng.uniform(.035,.095),rng.uniform(.55,1)) for _ in range(4+grade)]
 for y in range(N):
  q=1-y/(N-1); width=.13+.62*q
  for x in range(N):
   dx=(x-C)/C
   if abs(dx)>=1:continue
   fade=clamp((1-q)*5)*clamp(q*15)
   center=math.exp(-(dx/max(.04,width*.24))**2)*(.52+.23*strength)*(1-q)**.6
   fog=math.exp(-(dx/max(.04,width*.70))**2)*(.06+.22*strength)*(cloud[x,y]/255)**1.5
   streak=max((math.exp(-((dx-direction*q)/(w+.04*q))**2)*power for direction,w,power in rays),default=0)*(.12+.27*strength)*(1-q)**.6
   alpha=clamp((center+fog+streak)*fade)
   if alpha<.003:continue
   im.putpixel((x,y),(*color(base,clamp(.20+.6*center)),round(alpha*255)))
 return im
for grade in range(13):
 base=rgb(palette[grade]);rng=random.Random(90421+grade*997)
 plume(grade,base,rng).save(root/f'plume_{grade}.png',optimize=True)
 if grade:
  radial(grade,base,rng).save(root/f'nova_{grade}.png',optimize=True)
print('12 irregular cinematic bursts + 13 volumetric plumes generated')
rng=random.Random(490211)
n=noise(rng).load();orb=Image.new('RGBA',(N,N))
for y in range(N):
 for x in range(N):
  r=math.hypot((x-C)/C,(y-C)/C);a=math.atan2(y-C,x-C)
  if r>=1:continue
  rim=math.exp(-((r-(.48+.025*math.sin(a*5)))/.075)**2)*.85
  cloak=math.exp(-(r/.67)**2)*(.10+.13*n[x,y]/255)
  core=math.exp(-(((x-C+15)/C)**2+((y-C+22)/C)**2)/.09)*.33
  v=clamp((rim+cloak+core)*clamp((1-r)*8))
  orb.putpixel((x,y),(*color((143,100,224),clamp(.17+.60*rim+.35*core)),round(255*v)))
orb.save(root/'orb.png',optimize=True)
# Individual diffuse smoke puff and a narrow horizontal leak of pale light.
# Neutral so no rarity is exposed before the authoritative reveal.
rng=random.Random(73431);cloud=noise(rng).load()
smoke=Image.new('RGBA',(N,N));seam=Image.new('RGBA',(N,N))
for y in range(N):
 for x in range(N):
  dx=(x-C)/C;dy=(y-C)/C;r=math.hypot(dx,dy)
  n=cloud[x,y]/255
  a=clamp(math.exp(-(r/.53)**2)*(.19+.43*n)*clamp((1-r)*6));smoke.putpixel((x,y),(185,190,211,round(a*255)))
  light=math.exp(-(dx/.58)**4)*(.47*math.exp(-(dy/.035)**2)+.26*math.exp(-(dy/.17)**2))
  light*=clamp((1-abs(dx))*7)*clamp((1-abs(dy))*7)
  seam.putpixel((x,y),(240,224,255,round(clamp(light)*255)))
smoke.save(root/'smoke.png',optimize=True);seam.save(root/'seam.png',optimize=True)
# Cinematic art-zone vignette: transparent in the center, soft black edges.
vignette=Image.new('RGBA',(N,N));wave=Image.new('RGBA',(N,N))
rng=random.Random(21213);cloud=noise(rng).load()
for y in range(N):
 for x in range(N):
  dx=(x-C)/C;dy=(y-C)/C;r=math.hypot(dx,dy)
  va=clamp((r-.23)/.95)**1.8*.82
  vignette.putpixel((x,y),(1,4,12,round(va*255)))
  # A brief irregular pressure wave in the haze: not a perfect neon circle.
  ang=math.atan2(dy,dx)
  distorted=.66+.035*math.sin(ang*5)+.018*math.cos(ang*9)
  opacity=math.exp(-((r-distorted)/.105)**2)*(.12+.38*cloud[x,y]/255)*clamp((1-r)*8)
  wave.putpixel((x,y),(222,232,255,round(opacity*255)))
vignette.save(root/'vignette.png',optimize=True);wave.save(root/'shockwave.png',optimize=True)
# Three hand-drawn faceted transparent crystal silhouettes for fragments.
for j,points in enumerate(([(113,15),(179,80),(145,217),(61,163),(54,79)],[(120,19),(197,137),(113,233),(57,128)],[(92,14),(190,59),(206,156),(108,227),(49,109)])):
 im=Image.new('RGBA',(N,N));d=ImageDraw.Draw(im)
 d.polygon(points,fill=(185,204,247,220),outline=(240,244,255,245),width=2)
 d.polygon([points[0],points[1],(127,116),points[-1]],fill=(243,249,255,218))
 d.polygon([points[1],points[2],(127,116)],fill=(136,153,219,200))
 d.line([points[0],(127,116),points[2]],fill=(245,243,255,235),width=2)
 im.save(root/f'shard_{j}.png',optimize=True)
