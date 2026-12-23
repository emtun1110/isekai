"""Validate the generated resources as shipped (not only their source)."""
from pathlib import Path
from zipfile import ZipFile
import hashlib,json,struct,zlib,sys
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import gear_models as g
def png(data,w,h):
 assert data[:8]==b'\x89PNG\r\n\x1a\n'
 off=8;expect=b'';size=None
 while off<len(data):
  n=struct.unpack('>I',data[off:off+4])[0];tag=data[off+4:off+8];raw=data[off+8:off+8+n]
  assert struct.unpack('>I',data[off+8+n:off+12+n])[0]==zlib.crc32(tag+raw)&0xffffffff
  if tag==b'IHDR':size=struct.unpack('>IIBBBBB',raw)
  if tag==b'IDAT':expect+=raw
  off+=12+n
 assert size==(w,h,8,6,0,0,0)
 pix=zlib.decompress(expect);assert len(pix)==h*(1+w*4)
 alpha=[pix[y*(w*4+1)+1+x*4+3] for y in range(h) for x in range(w)]
 assert 0 in alpha and 255 in alpha and sum(a!=0 for a in alpha)>8
 return hashlib.sha256(data).digest()
with ZipFile(sys.argv[1]) as jar:
 assert jar.testzip() is None
 names=set(jar.namelist());count=0
 expected={key for _,_,_,key in g.expected()}
 modelnames={Path(n).stem for n in names if n.startswith('assets/isekai/models/item/gear/') and n.endswith('.json')}
 assert expected==modelnames and len(expected)==592,(len(expected),len(modelnames))
 textures=set()
 for f,t,d,key in g.expected():
  model=json.loads(jar.read('assets/isekai/models/item/gear/'+key+'.json'))
  assert model['textures']['layer0']=='isekai:item/gear/'+key
  assert model['parent'] in ('minecraft:item/handheld','minecraft:item/generated')
  if f in g.BOW:assert len(model['display'])==4
  image=jar.read('assets/isekai/textures/item/gear/'+key+'.png')
  textures.add(png(image,48,48))
  if f in g.BOW and d==0 and t>=5:
   png(jar.read(f'assets/isekai/textures/entity/gear/arrow_f{f}_b{t}.png'),32,32)
  if f in g.ARMOR and t>=5:
   png(jar.read(f'assets/isekai/textures/models/armor/gear_f{f}_b{t}.png'),64,32)
  count+=1
 assert len(textures)==count,(len(textures),count)
 mix=json.loads(jar.read('isekai.structures.mixins.json'))
 for name in ('PactGearItemModelMixin','PactGearArrowModelMixin','PactGearArmorGlowMixin'):
  assert name in mix['client'] and f'vn/isekai/mixin/{name}.class' in names
  assert name not in mix.get('mixins',[])
 for name in ('PactGearVisualProfile','PactGearArrowState','PactGearModelClient','PactGearVisualFx'):assert f'vn/isekai/{name}.class' in names
 assert not any(n.startswith('net/minecraft/client/') and n.endswith('.class') for n in names)
 print('GEAR PACKAGED RESOURCE PASS',count,'DISTINCT ITEM MODELS',48,'ARROW TEXTURES',48,'ARMOR EMISSIVE TEXTURES')
