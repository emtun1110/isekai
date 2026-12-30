"""Original material atlas: distinct skin, fabric, enamel armor, gold engraving,
 layered hair, highlight strand, painted anime eyes and fine face details."""
from PIL import Image,ImageDraw
from pathlib import Path
import random,math
out=Path(__file__).parent/'assets/isekai/textures/entity/boss'
out.mkdir(parents=True,exist_ok=True)
palettes=[
((189,149,117),(22,49,38),(47,85,69),(194,170,96),(45,54,35),(112,142,80),(129,229,163)),
((211,159,113),(44,21,27),(92,49,33),(214,155,69),(60,24,35),(164,93,71),(241,181,64)),
((224,200,208),(38,55,96),(98,139,175),(175,217,230),(160,203,239),(232,249,255),(98,192,251)),
((196,137,111),(66,28,49),(95,41,65),(213,146,90),(45,18,30),(188,70,94),(245,115,81)),
((179,157,134),(18,57,73),(29,98,107),(176,218,174),(18,85,92),(72,171,166),(104,239,213)),
((219,174,135),(83,32,24),(148,65,32),(236,182,84),(83,24,22),(240,104,44),(251,196,55)),
((215,175,177),(65,44,85),(90,76,143),(216,167,202),(99,78,151),(170,151,208),(234,155,226)),
((210,188,177),(30,42,75),(68,91,135),(198,202,223),(30,35,62),(110,130,180),(168,205,247)),
((190,176,206),(32,20,59),(67,35,101),(176,117,222),(38,21,61),(117,68,186),(225,125,255)),
((223,188,145),(50,38,57),(112,84,73),(236,199,135),(65,40,46),(191,137,105),(253,224,138))]
def blend(a,b,t):return tuple(int(x*(1-t)+y*t) for x,y in zip(a,b))
for index in range(500):
 f=(index//2)%10;p=palettes[f]
 for variation in [index//20%3]:
  rng=random.Random(index*727+variation*17);im=Image.new('RGB',(32,256));pix=im.load()
  skin,cloth,armor,metal,hair,shine,eye=p
  if variation==1: cloth=blend(cloth,(20,18,33),.23);armor=blend(armor,(94,87,132),.19)
  if variation==2: cloth=blend(cloth,(103,44,33),.22);armor=blend(armor,(163,103,56),.18)
  for k,c in enumerate((skin,cloth,armor,metal,hair,shine,eye,(42,21,31))):
   for y in range(32):
    for x in range(32):
     shade=.77+.20*math.sin(math.pi*x/31)+.09*math.cos(math.pi*y/31)+rng.uniform(-.035,.035)
     if k in (4,5):shade*=.82+.27*math.sin(x*.67+y*.10)**2
     if k==1:shade*=.93+.10*((x+y)%4==0)
     rgb=tuple(max(0,min(255,int(a*shade))) for a in c);pix[x,k*32+y]=rgb
  d=ImageDraw.Draw(im)
  # Artisan pattern: fine contrasting seams, enamel inset and filigree.
  for row in (1,2,3):
   y=row*32
   detail=blend(metal,(255,237,185),.3)
   d.line([(2,y+5),(15,y+3),(29,y+5)],fill=detail,width=1)
   d.line([(2,y+27),(15,y+29),(29,y+27)],fill=detail,width=1)
   if row==2:
    d.polygon([(16,y+6),(22,y+16),(16,y+26),(10,y+16)],outline=detail)
    d.polygon([(16,y+10),(19,y+16),(16,y+22),(13,y+16)],fill=blend(armor,eye,.5))
    for bit in range(9):
     if (index+1)>>bit&1:
      xx=4+bit%3*3;yy=y+9+bit//3*5;d.rectangle((xx,yy,xx+1,yy+2),fill=detail)
   if row==1:
    for x in [7,25]:d.line([(x,y+7),(x,y+25)],fill=blend(cloth,metal,.4),width=1)
  # Eye atlas has dark upper lash, ivory sclera, shaded iris, black pupil,
  # handmade catchlight and lower lash. The face plane maps the whole tile.
  y=192
  d.rectangle((0,y,31,y+31),fill=blend(skin,(42,21,31),.45))
  d.polygon([(2,y+9),(28,y+5),(30,y+13),(23,y+24),(8,y+24),(2,y+16)],fill=(237,228,223))
  d.ellipse((10,y+6,23,y+25),fill=blend(eye,(20,20,36),.22))
  d.ellipse((13,y+8,20,y+22),fill=(26,21,35))
  d.ellipse((13,y+9,16,y+12),fill=(255,255,255));d.point((20,y+20),fill=(222,233,249))
  d.line([(2,y+9),(28,y+5)],fill=(30,20,28),width=3)
  im.quantize(colors=128,dither=Image.Dither.NONE).save(out/f'skin_{index}.png',optimize=True)
print('500 original parameterized texture atlases; ten authored archetypes')
