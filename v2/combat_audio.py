"""Overlay original combat samples without changing event IDs or other resources."""
from pathlib import Path
import hashlib,json

ROOT=Path(__file__).resolve().parent/'combat_audio_assets'
SOUNDS='assets/isekai/sounds.json'
FAMILIES=('arcane','blade','bow','crossbow','dual','flame','frost','guard','heavy','scythe','storm','thrust')

def append(overlay,base_zip):
    definitions=json.loads(overlay[SOUNDS] if SOUNDS in overlay else base_zip.read(SOUNDS))
    manifest=json.loads((ROOT/'SHA256.json').read_text())
    expected={f'combat_{f}_{i}' for f in FAMILIES for i in (1,2,3)}
    if set(manifest)!=expected:raise ValueError('incomplete combat manifest')
    for family in FAMILIES:
        key='gear_'+family
        if key not in definitions:raise ValueError('missing existing event '+key)
        variants=[]
        for i in (1,2,3):
            name=f'combat_{family}_{i}';payload=(ROOT/(name+'.ogg')).read_bytes()
            if not payload.startswith(b'OggS') or hashlib.sha256(payload).hexdigest()!=manifest[name]:raise ValueError('corrupt sample '+name)
            overlay['assets/isekai/sounds/'+name+'.ogg']=payload
            variants.append({'name':'isekai:'+name,'stream':False})
        definitions[key]={**definitions[key],'sounds':variants}
    overlay[SOUNDS]=json.dumps(definitions,sort_keys=True,separators=(',',':')).encode()
