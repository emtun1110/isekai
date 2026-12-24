"""Build-time import of checked-in, original, compact ISEKAI audio assets."""
from pathlib import Path
import hashlib,json
ROOT=Path(__file__).resolve().parent/'gear_audio_assets'

def append(data):
    manifest=json.loads((ROOT/'SHA256.json').read_text())
    sounds={}
    for name,expected in sorted(manifest.items()):
        payload=(ROOT/(name+'.ogg')).read_bytes()
        if hashlib.sha256(payload).hexdigest()!=expected or not payload.startswith(b'OggS'):raise ValueError('invalid original cue '+name)
        data['assets/isekai/sounds/'+name+'.ogg']=payload
        sounds[name]={'sounds':[{'name':'isekai:'+name,'stream':False}]}
    data['assets/isekai/sounds.json']=json.dumps(sounds,sort_keys=True,separators=(',',':')).encode()
