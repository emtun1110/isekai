"""Validate the actual shipped native voxel resources, not only their source."""
from pathlib import Path
from zipfile import ZipFile
import hashlib,json,struct,zlib,sys,math
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import gear_models as g
import gear_geometry as geo

def png(data,w,h,transparent,min_opaque=9):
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
 assert 255 in alpha and sum(a!=0 for a in alpha)>=min_opaque
 if transparent:assert 0 in alpha
 else:assert all(a==255 for a in alpha)
 return hashlib.sha256(data).digest(),alpha

with ZipFile(sys.argv[1]) as jar:
 assert jar.testzip() is None
 names=set(jar.namelist());count=0
 expected={key for _,_,_,key in g.expected()}
 modelnames={Path(n).stem for n in names if n.startswith('assets/isekai/models/item/gear/') and n.endswith('.json')}
 assert expected==modelnames and len(expected)==764,(len(expected),len(modelnames))
 textures=set();arrows=0;armor=0;bases=0;wings=0;max_elements=0
 for f,t,d,key in g.expected():
  model=json.loads(jar.read('assets/isekai/models/item/gear/'+key+'.json'))
  base=f'f{f}_b{t}'
  assert model==geo.native_model(f,t,d,'isekai:item/gear/'+base),('exact native geometry',key)
  assert model['parent']=='minecraft:block/block' and model['textures']['mat']=='isekai:item/gear/'+base
  assert model['textures']['particle']=='#mat' and len(model['display'])==8
  assert 3<=len(model['elements'])<=88;max_elements=max(max_elements,len(model['elements']))
  for e in model['elements']:
   assert all(math.isfinite(v) and -2<=v<=18 for v in e['from']+e['to'])
   assert all(e['from'][i]<e['to'][i] for i in range(3))
   for face in e['faces'].values():assert face['texture']=='#mat' and all(0<=v<=16 for v in face['uv'])
  if d==0:
   image=jar.read('assets/isekai/textures/item/gear/'+base+'.png')
   assert image==g.material_atlas(f,t)
   textures.add(png(image,64,64,False)[0])
  if f in g.BOW and d==0 and t>=5:
   image=jar.read(f'assets/isekai/textures/entity/gear/arrow_f{f}_b{t}.png')
   assert image==g.arrow(f,t)
   _,alpha=png(image,32,32,True)
   # Exactly one visible shaft pixel through x3..12, no opaque full rectangle.
   for x in range(3,13):assert sum(alpha[y*32+x]>0 for y in range(5))==1
   assert sum(a!=0 for a in alpha)<=44
   arrows+=1
  if f==25 and d==0:
   image=jar.read(f'assets/isekai/textures/entity/gear/wings_b{t}.png');assert image==g.wings(t);png(image,64,32,True);wings+=1
  if f in g.ARMOR and d==0:
   image=jar.read(f'assets/isekai/textures/models/armor/base_f{f}_b{t}.png');assert image==g.armor_base(f,t);_,basealpha=png(image,128,64,True);bases+=1
   slot=(f-43 if f>=43 else f-13)
   if slot==0:
    assert all(basealpha[y*128+x]==0 for y in range(26,32) for x in range(16,32)), 'open helmet face'
    assert all(basealpha[y*128+x]==0 for y in range(16) for x in range(32,48)), 'open bottom of helmet'
   if slot==3:
    assert all(basealpha[y*128+x]==0 for y in range(40,54) for x in range(32)), 'boots do not paint leggings'
    assert all(basealpha[y*128+x]==255 for y in range(32,40) for x in range(16,24)), 'opaque boot soles'
   if t>=5:
    image=jar.read(f'assets/isekai/textures/models/armor/gear_f{f}_b{t}.png');assert image==g.armor(f,t)
    _,alpha=png(image,128,64,True,1);assert sum(a!=0 for a in alpha)<=42,'sparse emissive only'
    assert all(not a or basealpha[i] for i,a in enumerate(alpha)),'no emissive overlay on exposed skin'
    armor+=1
  count+=1
 assert len(textures)==536,(len(textures),count)
 assert (arrows,armor,bases,wings)==(48,48,80,12)
 mix=json.loads(jar.read('isekai.structures.mixins.json'))
 for name in ('PactGearItemModelMixin','PactGearArrowModelMixin','PactGearArmorGlowMixin','PactGearWingsMixin','PactGearLootBeamMixin'):
  assert name in mix['client'] and f'vn/isekai/mixin/{name}.class' in names
  assert name not in mix.get('mixins',[])
 for name in ('PactGearVisualProfile','PactGearArrowState','PactGearModelClient','PactGearVisualFx','PactGearAudio','PactGearFxPlan','PactGearArmorDetails','PactGearArmorDetailClient','PactGearDropVisualProfile','PactGearDropVisualClient','PactGearGuiLod','PactGearGuiLodProfile'):assert f'vn/isekai/{name}.class' in names
 manifest=json.loads((Path(__file__).resolve().parents[1]/'gear_audio_assets/SHA256.json').read_text())
 sounds=json.loads(jar.read('assets/isekai/sounds.json'))
 assert set(sounds)==set(manifest) and len(sounds)==12
 for sound,expected in manifest.items():
  payload=jar.read('assets/isekai/sounds/'+sound+'.ogg')
  assert payload.startswith(b'OggS') and hashlib.sha256(payload).hexdigest()==expected
  assert sounds[sound]['sounds']==[{'name':'isekai:'+sound,'stream':False}]
 print('GEAR ORIGINAL AUDIO PACKAGE PASS',len(sounds),'HASH VERIFIED OGG CUES')
 assert not any(n.startswith('net/minecraft/client/') and n.endswith('.class') for n in names)
 print('GEAR PACKAGED RESOURCE PASS',count,'NATIVE 3D MODELS',len(textures),'MATERIALS',arrows,'THIN ARROWS',armor,'SPARSE EMISSIVE',bases,'ARMOR BASE',wings,'WINGS MAX ELEMENTS',max_elements)
