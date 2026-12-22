"""Check the final mod, including the exact model IDs the tower sends to clients."""
from zipfile import ZipFile
from pathlib import Path
import json
import sys

with ZipFile(Path(sys.argv[1])) as archive:
    rules = json.loads(archive.read('assets/minecraft/models/item/knowledge_book.json'))['overrides']
    codes = [r['predicate']['custom_model_data'] for r in rules]
    assert codes == sorted(codes)
    assert codes[-304:] == list(range(720000,720304))
    assert rules[-1]['model'] == 'isekai:item/book_default'
    seen = set()
    for rule in rules[-304:-1]:
        path = 'assets/'+rule['model'].replace(':','/models/')+'.json'
        raw = archive.read(path)
        seen.add(raw)
        model = json.loads(raw)
        assert model['elements']
        for part in model['elements']:
            assert all(-16 <= a < b <= 32 for a,b in zip(part['from'],part['to']))
            assert all(x['texture'][1:] in model['textures'] for x in part['faces'].values())
    assert len(seen) == 303
print('PANTHEON 303 MODELS PASS')
