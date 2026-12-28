from pathlib import Path
import gzip,json
root=Path(__file__).resolve().parent/'resources/data/isekai'
for name in ('world_ruins','world_dungeon'):
 s=json.loads((root/'worldgen/structure'/f'{name}.json').read_text())
 assert s['type']=='minecraft:jigsaw' and s['size']==1 and s['max_distance_from_center']<=32
 pool=json.loads((root/'worldgen/template_pool'/f'{name}.json').read_text())
 assert len(pool['elements'])==2
 for e in pool['elements']:
  assert e['element']['projection']=='rigid'
  location=e['element']['location'].split(':',1)[1]
  data=gzip.decompress((root/'structures'/f'{location}.nbt').read_bytes())
  assert b'DataVersion' in data and b'LootTable' in data and b'isekai:chests/world_' in data and b'minecraft:chest' in data
  assert b'command_block' not in data and b'mob_spawner' not in data
 placement=json.loads((root/'worldgen/structure_set'/f'{name}.json').read_text())['placement']
 assert placement['spacing']>=48 and 0<placement['separation']<placement['spacing']
 assert (root/'loot_tables/chests'/f'{name}.json').is_file()
assert len(list((root/'structures/world').glob('*.nbt')))==4
print('WORLD STRUCTURE RESOURCE CONTRACT PASS')
