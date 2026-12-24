"""Regression: all 13 palettes contain a real open cavity, not a solid box."""
import json
from pathlib import Path
models=Path(__file__).resolve().parent/'resources/assets/isekai/models/item'
def contains(e,p):
    return all(a<x<b for a,x,b in zip(e['from'],p,e['to']))
for g in range(13):
    for pose in ('half','open'):
        model=json.loads((models/f'treasure_chest_{pose}_{g}.json').read_text())
        static=[e for e in model['elements'] if 'rotation' not in e]
        for x in (4.5,6,8,10,11.5):
            for y in (4,6,8,8.8):
                for z in (4.5,6,8,10,11.5):
                    assert not any(contains(e,(x,y,z)) for e in static), f'{g} {pose}: blocked cavity at {(x,y,z)}'
        for point in ((8,2.5,8),(2.5,5,8),(13.5,5,8),(8,5,3.5),(8,5,12.5)):
            assert any(contains(e,point) for e in static), f'{g} {pose}: missing shell at {point}'
        lids=[e for e in model['elements'] if 'rotation' in e]
        assert lids and all(e['rotation']['angle']==(22.5 if pose=='half' else 45) for e in lids)
# All grades/poses must also remain valid Minecraft item models.
root=models.parents[1]
for g in range(13):
    for pose in ('','half_','open_'):
        path=models/f'treasure_chest_{pose}{g}.json'
        model=json.loads(path.read_text())
        assert len(model['elements'])<=80, (path,'too many cuboids')
        assert all((root/'textures'/(v.split(':')[1]+'.png')).is_file() for v in model['textures'].values()), path
        for e in model['elements']:
            assert all(-16<=a<b<=32 for a,b in zip(e['from'],e['to'])), (path,e)
            assert all(face['texture'][1:] in model['textures'] for face in e['faces'].values()), path
            if 'rotation' in e:
                assert pose and e['rotation']['axis']=='x' and e['rotation']['angle'] in (22.5,45), path
print('TREASURE HOLLOW GEOMETRY PASS: 26 open/half models; real floor, four walls and empty 8x8 cavity')
print('TREASURE MODEL VALIDATION PASS: 39 models, textures, cuboid bounds, hinge rotations')

# Transparent burst masks are checked without additional dependencies.
import struct
for g in range(1,13):
    b=(root/'textures/gui/treasure'/f'nova_{g}.png').read_bytes()
    assert b[:8]==b'\x89PNG\r\n\x1a\n' and struct.unpack('>II',b[16:24])==(256,256) and b[25]==6, g
for name in ['orb','smoke','seam','vignette','shockwave','shard_0','shard_1','shard_2']+[f'plume_{g}' for g in range(13)]:
    b=(root/'textures/gui/treasure'/f'{name}.png').read_bytes()
    assert b[:8]==b'\x89PNG\r\n\x1a\n' and struct.unpack('>II',b[16:24])==(256,256) and b[25]==6, name
print('TREASURE CINEMATIC ASSET PASS: 12 burst, 13 plume, orb/smoke/seam/vignette/shockwave/shard PNG masks')
