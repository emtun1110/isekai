"""Deterministic original compact structure NBTs for natural chunk generation only."""
from pathlib import Path
import struct,gzip,json
root=Path(__file__).resolve().parent/'resources/data/isekai'
def s(value):
 b=value.encode('utf8');return struct.pack('>H',len(b))+b
def i(v):return struct.pack('>i',v)
def named(t,k,v):return bytes([t])+s(k)+v
def compound(fields):return b''.join(named(t,k,v) for t,k,v in fields)+b'\0'
def list_(t,items):return bytes([t])+i(len(items))+b''.join(items)
def file_(path,fields):path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(gzip.compress(b'\x0a\x00\x00'+compound(fields),mtime=0))
def json_(p,obj):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(obj,indent=2,ensure_ascii=False)+'\n')
def make(kind,variant):
 ruined=kind=='world_ruins';w,d,h=(11,11,6) if ruined else (13,11,7)
 pal=[];blocks={}
 def put(x,y,z,name,be=None):
  if name not in pal:pal.append(name)
  blocks[(x,y,z)]=(pal.index(name),be)
 for x in range(w):
  for z in range(d):
   for y in range(h):
    if y==0: name='mossy_stone_bricks' if (x+2*z+variant)%7==0 else ('cracked_stone_bricks' if (x*z+variant)%9==0 else 'stone_bricks')
    elif not ruined and y==h-1:name='stone_bricks'
    elif x in (0,w-1) or z in (0,d-1):
     if (z==0 and x in (w//2,w//2+1) and y<=3):name='air'
     elif ruined and y>2 and (x*5+z*7+variant)%4:name='air'
     else:name='mossy_stone_bricks' if (x+y+z+variant)%5==0 else 'stone_bricks'
    else:name='air'
    put(x,y,z,name)
 # Four engraved columns, damaged arch, alcove steps; underground version
 # has two chamber dividers and a winding central passage.
 for x,z in ((2,2),(w-3,2),(2,d-3),(w-3,d-3)):
  for y in range(1,4+(variant%2)):put(x,y,z,'chiseled_stone_bricks' if y==1 or y==3 else 'stone_bricks')
 if not ruined:
  for z in (3,7):
   for x in range(2,w-2):
    if x in (w//2-1,w//2,w//2+1):continue
    for y in range(1,4):put(x,y,z,'deepslate_bricks' if variant else 'cracked_stone_bricks')
 for x,z in ((2,1),(w-3,d-2)):put(x,1,z,'lantern')
 # One unopened chest in each bounded template. Extra ISEKAI chest awarded
 # only by the server's earned source ledger on legitimate discovery.
 chest=compound([(8,'id',s('minecraft:chest')),(8,'LootTable',s('isekai:chests/'+kind))])
 put(w//2,1,d-2,'chest',chest)
 for dx in (-1,1):put(w//2+dx,1,d-2,'chiseled_stone_bricks')
 entries=[]
 for (x,y,z),(state,be) in sorted(blocks.items(),key=lambda row:(row[0][1],row[0][2],row[0][0])):
  fields=[(9,'pos',list_(3,[i(x),i(y),i(z)])),(3,'state',i(state))]
  if be is not None:fields.append((10,'nbt',be))
  entries.append(compound(fields))
 palette=[compound([(8,'Name',s('minecraft:'+n))])for n in pal]
 file_(root/'structures/world'/f'{kind}_{variant}.nbt',[(3,'DataVersion',i(3465)),(9,'size',list_(3,[i(w),i(h),i(d)])),(9,'palette',list_(10,palette)),(9,'blocks',list_(10,entries)),(9,'entities',list_(10,[]))])
for kind in ('world_ruins','world_dungeon'):
 for variant in (0,1):make(kind,variant)
 ruined=kind=='world_ruins'
 definition={'type':'minecraft:jigsaw','biomes':'#isekai:world_exploration','start_pool':'isekai:'+kind,'size':1,'start_height':{'absolute':0 if ruined else -16},'max_distance_from_center':32,'step':'surface_structures' if ruined else 'underground_structures','spawn_overrides':{},'terrain_adaptation':'beard_thin' if ruined else 'beard_box','use_expansion_hack':False}
 if ruined:definition['project_start_to_heightmap']='WORLD_SURFACE_WG'
 json_(root/'worldgen/structure'/f'{kind}.json',definition)
 json_(root/'worldgen/structure_set'/f'{kind}.json',{'structures':[{'structure':'isekai:'+kind,'weight':1}],'placement':{'type':'minecraft:random_spread','spacing':52 if ruined else 70,'separation':22 if ruined else 30,'salt':28334004 if ruined else 28334005}})
 json_(root/'worldgen/template_pool'/f'{kind}.json',{'name':'isekai:'+kind,'fallback':'minecraft:empty','elements':[{'element':{'element_type':'minecraft:single_pool_element','location':f'isekai:world/{kind}_{i}','projection':'rigid','processors':'minecraft:empty'},'weight':1}for i in (0,1)]})
 items=[('amethyst_shard',8,2,5),('iron_ingot',10,1,4),('bread',10,2,5),('emerald',2,1,2),('torch',10,4,10)]
 if not ruined:items += [('gold_ingot',5,1,3),('golden_apple',1,1,1)]
 json_(root/'loot_tables/chests'/f'{kind}.json',{'type':'minecraft:chest','pools':[{'rolls':{'type':'minecraft:uniform','min':2,'max':4},'entries':[{'type':'minecraft:item','name':'minecraft:'+n,'weight':weight,'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':lo,'max':hi}}]}for n,weight,lo,hi in items]}]})
biomes=['plains','sunflower_plains','forest','birch_forest','flower_forest','taiga','snowy_plains','desert','savanna','badlands','meadow','windswept_hills','cherry_grove','grove','jungle','old_growth_pine_taiga','dark_forest','swamp','mangrove_swamp']
json_(root/'tags/worldgen/biome/world_exploration.json',{'replace':False,'values':['minecraft:'+b for b in biomes]+[{'id':'terralith:'+b,'required':False}for b in ('alpine_grove','blooming_plateau','lavender_forest','sakura_grove','arid_highlands','desert_canyon','emerald_peaks','fractured_savanna','rocky_mountains','snowy_maple_forest')]})
