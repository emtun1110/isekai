"""Build a reversible client resource pack from an official 0.3.31 jar."""
import hashlib, json, sys, zipfile
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import celestial_art as art
import gear_geometry as geo
import wearable_visual_0331 as wearable

base, output = map(Path,sys.argv[1:])
assert hashlib.sha256(base.read_bytes()).hexdigest() == '6ff4696df2c67349e6bfedcd4d17d8eeab23aec787db8d90c3b47c447db2a414'
prefix='assets/isekai/models/item/'
pack={}
with zipfile.ZipFile(base) as jar:
    skins=dict(wearable.resources())
    assert len(skins)==232 and all(jar.read(k)==v for k,v in skins.items())
    for family in art.FORM:
        for style in range(24):
            for grade in range(1,13):
                for state in range(art.DRAW.get(family,0)+1):
                    jar.getinfo(f'{prefix}celestial/{family}/{style}_{grade}_{state}.json')
    for style in range(-1,24):
        for grade in range(1,13):
            for state in range(5):
                draw=min(state,3)
                if style<0:
                    suffix=f'_d{state}' if state else ''
                    path=f'gear/f42_b{grade}{suffix}'
                    elements=geo.visible_elements(geo.Mesh(42,grade,draw).build())
                else:
                    path=f'celestial/crossbow/{style}_{grade}_{state}'
                    elements=art.model('crossbow',style,grade,draw)['elements']
                key=prefix+path+'.json'
                data=json.loads(jar.read(key))
                assert data['textures']['mat'].startswith('isekai:item/gear/')
                assert len(elements)<=len(data['elements'])+20
                for e in elements:
                    assert all(-16<=a<b<=32 for a,b in zip(e['from'],e['to']))
                    assert e.get('rotation',{}).get('angle',0) in (-45,-22.5,0,22.5,45)
                if state==4:
                    assert elements==loaded and data['display']!=loading_pose
                if state==3:
                    loaded,loading_pose=elements,data['display']
                data['elements']=elements
                pack[key]=json.dumps(data,separators=(',',':'))
assert len(pack)==1500
with zipfile.ZipFile(output,'x',zipfile.ZIP_DEFLATED) as out:
    out.writestr('pack.mcmeta',json.dumps({'pack':{'pack_format':15,'description':'ISEKAI 0.3.31 | Crossbow preview'}}))
    for key,value in pack.items():
        out.writestr(key,value)
print('PASS',len(art.FORM),'families, 232 textures, 1500 crossbow states')
