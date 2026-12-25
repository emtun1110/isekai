"""Add dedicated bow release audio to a JAR overlay, preserving every other event."""
from pathlib import Path
import hashlib
import json

ROOT = Path(__file__).resolve().parent/'bow_release_assets'
SOUNDS = 'assets/isekai/sounds.json'
ALIASES = {f'gear_release_{family}': family for family in ('bow','frost','storm','shade','crossbow')}


def append(overlay, base_zip):
    """Merge base/current sounds.json and add 15 verified samples. Existing IDs stay registered."""
    definitions = json.loads(overlay[SOUNDS] if SOUNDS in overlay else base_zip.read(SOUNDS))
    manifest = json.loads((ROOT/'SHA256.json').read_text())
    expected = {f'bow_release_{family}_{i}' for family in ALIASES.values() for i in (1,2,3)}
    if set(manifest) != expected:
        raise ValueError('incomplete bow release sample manifest')
    for alias, family in ALIASES.items():
        if alias not in definitions:
            raise ValueError('missing existing event '+alias)
        variants = [f'bow_release_{family}_{i}' for i in (1,2,3)]
        for name in variants:
            payload = (ROOT/(name+'.ogg')).read_bytes()
            if not payload.startswith(b'OggS') or hashlib.sha256(payload).hexdigest() != manifest[name]:
                raise ValueError('corrupt sample '+name)
            overlay['assets/isekai/sounds/'+name+'.ogg'] = payload
        definitions[alias] = {**definitions[alias], 'sounds':[{'name':'isekai:'+name,'stream':False} for name in variants]}
    overlay[SOUNDS] = json.dumps(definitions,sort_keys=True,separators=(',',':')).encode()
