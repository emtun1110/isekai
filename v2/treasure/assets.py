"""Generate original voxel chest geometry, no external art. Reward rarity uses existing ISEKAI palette."""
from pathlib import Path
from PIL import Image,ImageDraw
import json,math
root=Path(__file__).resolve().parent/'resources/assets/isekai'
models=root/'models/item';textures=root/'textures/item/treasure';models.mkdir(parents=True,exist_ok=True);textures.mkdir(parents=True,exist_ok=True)
colors=[0xb38dfb,0xe1e9f5,0x77eba4,0x6cb6ff,0xce99ff,0xffac4c,0xff6979,0xffe982,0x64f4eb,0xc0acff,0xff3c3c,0x999ca3,0xffe3fc]
def rgb(n):return tuple((n>>s)&255 for s in (16,8,0))
def mix(a,b,t):return tuple(round(x*(1-t)+y*t) for x,y in zip(a,b))
def tex(path,accent,kind,grade):
 # Refined celestial reliquary: sapphire enamel, pale metal, luminous inlay.
 navy=(16,28,56); deep=(10,15,32)
 metal=mix((186,165,112) if grade<=8 else (193,196,211),accent,.23)
 light=mix(metal,(255,244,210),.78)
 im=Image.new("RGBA",(64,64),navy+(255,));d=ImageDraw.Draw(im)
 for y in range(64):
  for x in range(64):
   edge=max(abs(x-31.5),abs(y-31.5))/32
   if kind in ("body","panel"):
    base=mix(navy,accent,.12+.12*(1-y/63));base=mix(base,deep,.20*edge)
   elif kind=="lining":
    base=mix(deep,accent,.14+.04*((x+y)%7==0))
   else:base=deep
   im.putpixel((x,y),base+(255,))
 if kind=="body":
  # A single strong astral sigil, framed by fine gilt diagonals; no repeated noise.
  d.rectangle((2,2,61,61),outline=mix(deep,metal,.78),width=1)
  d.line([(4,19),(4,4),(19,4)],fill=light,width=1)
  d.line([(44,4),(59,4),(59,19)],fill=light,width=1)
  d.line([(4,44),(4,59),(19,59)],fill=light,width=1)
  d.line([(44,59),(59,59),(59,44)],fill=light,width=1)
  for x,y,sx,sy in ((9,9,1,1),(54,9,-1,1),(9,54,1,-1),(54,54,-1,-1)):
   d.line([(x+sx*15,y),(x+sx*6,y),(x,y+sy*6),(x,y+sy*15)],fill=metal,width=1)
   d.line([(x+sx*11,y+sy*4),(x+sx*7,y+sy*7),(x+sx*4,y+sy*11)],fill=mix(metal,accent,.53),width=1)
   d.point((x+sx*7,y+sy*7),fill=light)
  d.polygon([(32,11),(50,32),(32,53),(14,32)],outline=metal,width=1)
  d.polygon([(32,17),(44,32),(32,47),(20,32)],outline=mix(metal,accent,.52),width=1)
  # Four-point star, deliberately broad enough to read at 16 px icon size.
  d.polygon([(32,19),(35,29),(45,32),(35,35),(32,45),(29,35),(19,32),(29,29)],fill=mix(accent,light,.18))
  d.polygon([(32,19),(32,32),(19,32),(29,29)],fill=light)
  if grade>=5:
   for xx,yy in ((32,6),(6,32),(57,32),(32,57)):
    d.polygon([(xx,yy-2),(xx+2,yy),(xx,yy+2),(xx-2,yy)],fill=accent)
  if grade>=9:
   d.arc((11,11,53,53),15,75,fill=light,width=1);d.arc((11,11,53,53),105,165,fill=light,width=1)
   d.arc((11,11,53,53),195,255,fill=light,width=1);d.arc((11,11,53,53),285,345,fill=light,width=1)
 elif kind=="metal":
  for y in range(64):
   t=.12+.58*(1-y/63)
   if 7<=y<=10:t=.89
   d.line((0,y,63,y),fill=mix(metal,light,t))
  d.line((0,62,63,62),fill=mix(deep,metal,.55),width=1)
 elif kind=="gem":
  d.rectangle((0,0,63,63),fill=mix(deep,accent,.45))
  d.polygon([(32,0),(63,22),(54,49),(32,63),(9,49),(0,22)],fill=accent,outline=light)
  d.polygon([(32,0),(31,28),(0,22)],fill=mix(accent,(255,255,255),.55))
  d.polygon([(32,0),(63,22),(31,28)],fill=mix(accent,light,.08))
  d.polygon([(31,28),(63,22),(54,49),(32,63)],fill=mix(accent,deep,.37))
  d.polygon([(31,28),(32,63),(9,49),(0,22)],fill=mix(accent,deep,.08))
  d.polygon([(19,11),(23,15),(19,19),(15,15)],fill=(255,253,239))
 elif kind=="lining":
  # Midnight velvet, tiny pinpricks and a restrained floor seal.
  d.rectangle((2,2,61,61),outline=mix(deep,accent,.31))
  for xx in (12,32,51):
   for yy in (12,32,51):d.point((xx,yy),fill=mix(deep,accent,.42))
 else:
  d.line((0,0,63,0),fill=mix(navy,accent,.34),width=1)
 im.save(path)
def element(a,b,texture):
 return {"from":a,"to":b,"faces":{side:{"uv":[0,0,16,16],"texture":"#"+texture} for side in ("up","down","north","south","west","east")}}
display={"gui":{"rotation":[34,135,0],"translation":[0,0,0],"scale":[.82,.82,.82]},
 "ground":{"rotation":[0,0,0],"translation":[0,2,0],"scale":[.45,.45,.45]},
 "firstperson_righthand":{"rotation":[0,-80,8],"translation":[1.4,3,1],"scale":[.65,.65,.65]},
 "firstperson_lefthand":{"rotation":[0,80,-8],"translation":[1.4,3,1],"scale":[.65,.65,.65]},
 "thirdperson_righthand":{"rotation":[60,0,0],"translation":[0,2,1],"scale":[.52,.52,.52]},
 "thirdperson_lefthand":{"rotation":[60,0,0],"translation":[0,2,1],"scale":[.52,.52,.52]}}
overrides=[];half_overrides=[];open_overrides=[]
for g,c in enumerate(colors):
 accent=rgb(c)
 for kind in ("body","panel","metal","lining","gem"):tex(textures/f"{g}_{kind}.png",accent,kind,g)
 def part(a,b,t,inner=None,outer=None):
  e=element(a,b,t)
  if inner:e["faces"][inner]["texture"]="#lining"
  if outer:e["faces"][outer]["texture"]="#body"
  return e
 # A stepped plinth on tiny feet, slender outward corner pillars, a true cavity.
 shell=[part([2,2,3],[14,3.3,13],"panel","up"),
  part([2,3.3,3],[3.15,8.7,13],"panel","east","west"),
  part([12.85,3.3,3],[14,8.7,13],"panel","west","east"),
  part([3.15,3.3,3],[12.85,8.7,4],"panel","south","north"),
  part([3.15,3.3,12],[12.85,8.7,13],"panel","north","south"),
  element([1.65,2,2.65],[14.35,2.33,13.35],"metal"),
  element([1.92,2.33,2.92],[14.08,2.78,13.08],"panel"),
  element([1.85,8.5,2.85],[2.35,9,13.15],"metal"),
  element([13.65,8.5,2.85],[14.15,9,13.15],"metal"),
  element([2.35,8.5,2.85],[13.65,9,3.35],"metal"),
  element([2.35,8.5,12.65],[13.65,9,13.15],"metal")]
 for xx in (1.75,12.95):
  for zz in (2.75,11.95):
   shell += [element([xx,1.35,zz],[xx+1.3,1.75,zz+1.3],"metal"),
    element([xx+.2,1.75,zz+.2],[xx+1.1,2.33,zz+1.1],"panel"),
    element([xx+.2,3.0,zz+.2],[xx+.65,8.45,zz+.65],"metal"),
    element([xx,3.0,zz],[xx+.95,3.38,zz+.95],"metal"),
    element([xx,8.08,zz],[xx+.95,8.49,zz+.95],"metal")]
 # Sculpted central clasp, inset star stone, wings of fine gold.
 shell += [element([6.22,5.2,2.55],[9.78,8.03,2.97],"metal"),
  element([6.47,5.45,2.28],[9.53,7.8,2.57],"panel"),
  element([6.92,5.7,1.98],[9.08,7.55,2.3],"gem"),
  element([7.45,5.25,2.27],[8.55,5.72,2.55],"metal"),
  element([4.48,6.21,2.75],[6.23,6.50,2.98],"metal"),
  element([9.77,6.21,2.75],[11.52,6.50,2.98],"metal")]
 if g>=5:
  for xx in (4.25,11.05):
   shell += [element([xx,3.65,2.77],[xx+.5,5.6,2.98],"metal"),
    element([xx-.16,5.6,2.5],[xx+.66,6.47,2.78],"gem")]
 if g>=9:
  # Additional small astral stones on the corners, never a solid armor plate.
  for xx in (2.05,13.25):
   for zz in (2.95,12.45):
    shell.append(element([xx,7.16,zz],[xx+.70,8.02,zz+.70],"gem"))
 def lid(a,b,t,inner=None,outer=None):
  e=part(a,b,t,inner,outer);e["rotation"]={"origin":[8,9,13],"axis":"x","angle":45,"rescale":False};return e
 # Graduated rounded silhouette, stepped layers, sculpted gold ridge.
 lidparts=[lid([1.8,9,2.8],[14.2,9.38,13.2],"metal","down"),
  lid([2.0,9.38,3.0],[14.0,10.65,13.0],"panel","down","north"),
  lid([2.45,10.65,3.45],[13.55,11.42,12.55],"panel",None,"north"),
  lid([2.95,11.42,4.0],[13.05,12.1,12.0],"body"),
  lid([3.0,12.1,4.0],[13.0,12.28,12.0],"metal"),
  lid([3.35,12.28,4.35],[12.65,12.45,11.65],"body"),
  lid([2.0,10.65,3.0],[14.0,10.84,13.0],"metal"),
  lid([6.8,9.05,2.30],[9.2,10.05,2.8],"metal")]
 # Four sculpted ridge corners plus central stepped jewelled crest.
 for xx,zz in ((3.3,4.4),(11.6,4.4),(3.3,10.55),(11.6,10.55)):
  lidparts.append(lid([xx,12.45,zz],[xx+1.1,12.74,zz+1.1],"metal"))
 lidparts += [lid([5.8,12.45,6.0],[10.2,12.72,10.0],"metal"),
  lid([6.15,12.72,6.35],[9.85,13.08,9.65],"panel"),
  lid([6.62,13.08,6.78],[9.38,13.56,9.22],"gem"),
  lid([7.1,13.56,7.18],[8.9,13.92,8.82],"gem")]
 if g>=5:
  for xx,zz in ((4.2,7.45),(10.8,7.45),(7.45,4.7),(7.45,10.3)):
   lidparts.append(lid([xx,12.45,zz],[xx+1.1,12.98,zz+1.1],"gem"))
 if g>=9:
  lidparts += [lid([7.55,13.92,7.55],[8.45,14.38,8.45],"gem")]
  for xx,zz in ((3.3,4.4),(11.6,4.4),(3.3,10.55),(11.6,10.55)):
   lidparts.append(lid([xx+.2,12.74,zz+.2],[xx+.9,13.21,zz+.9],"gem"))
 opened=shell+lidparts
 closed=json.loads(json.dumps(opened))
 for e in closed:e.pop("rotation",None)
 m={"parent":"minecraft:block/block","textures":{kind:f"isekai:item/treasure/{g}_{kind}" for kind in ("body","panel","metal","gem","lining")}|{"particle":f"isekai:item/treasure/{g}_body"},"elements":closed,"display":display}
 (models/f"treasure_chest_{g}.json").write_text(json.dumps(m,separators=(',',':')))
 overrides.append({"predicate":{"custom_model_data":g+1},"model":f"isekai:item/treasure_chest_{g}"})
 (models/f"treasure_chest_open_{g}.json").write_text(json.dumps({**m,"elements":opened},separators=(',',':')))
 half=json.loads(json.dumps(opened))
 for e in half:
  if "rotation" in e:e["rotation"]["angle"]=22.5
 (models/f"treasure_chest_half_{g}.json").write_text(json.dumps({**m,"elements":half},separators=(',',':')))
 half_overrides.append({"predicate":{"custom_model_data":g+51},"model":f"isekai:item/treasure_chest_half_{g}"})
 open_overrides.append({"predicate":{"custom_model_data":g+101},"model":f"isekai:item/treasure_chest_open_{g}"})
(models/'treasure_chest.json').write_text(json.dumps({"parent":"isekai:item/treasure_chest_0","overrides":overrides+half_overrides+open_overrides},separators=(',',':')))
print("39 closed/half/open chest tier models, 65 textures")
