"""Check the final mod, including the exact model IDs the tower sends to clients."""
from zipfile import ZipFile
from pathlib import Path
import json
import sys

with ZipFile(Path(sys.argv[1])) as archive:
    rules = json.loads(archive.read('assets/minecraft/models/item/knowledge_book.json'))['overrides']
    codes = [r['predicate']['custom_model_data'] for r in rules]
    assert codes == sorted(codes)
    rules=[r for r in rules if 720000<=r["predicate"]["custom_model_data"]<=723208]
    codes=[r["predicate"]["custom_model_data"] for r in rules]
    expected=[720000+i*8+j for i in range(401) for j in range({0:2,100:4,200:5,300:6,400:8}.get(i,3))]
    assert codes[-len(expected)-1:]==expected+[723208]
    assert rules[-1]['model'] == 'isekai:item/book_default'
    seen = set()
    for rule in rules[-len(expected)-1:-1]:
        path = 'assets/'+rule['model'].replace(':','/models/')+'.json'
        raw = archive.read(path)
        seen.add(raw)
        model = json.loads(raw)
        assert model['elements']
        for part in model['elements']:
            assert all(-16 <= a < b <= 32 for a,b in zip(part['from'],part['to']))
            assert all(x['texture'][1:] in model['textures'] for x in part['faces'].values())
    assert len(seen) == len(expected)
print('PANTHEON 1213 MODELS PASS')
