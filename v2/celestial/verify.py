"""Check the published baseline snapshots or pass a Forge test directory to compare a new run."""
import csv
import sys
from pathlib import Path

root = Path(__file__).resolve().parent

def read(base, name):
    with (base / (name + '.tsv')).open(encoding='utf8') as f:
        return list(csv.reader(f, delimiter='\t'))

registry, items, tower, special, families = [
    read(root, n) for n in ('registry','items','tower','special','families')]
if len(sys.argv)>1:
    for name in ('registry','tower','special','families'):
        assert sorted(read(root,name)) == sorted(read(Path(sys.argv[1]),name)), name

ids = {k:f for k,cls,f,d in registry}
index = {k:g for k,g,f in items}
assert len(ids)==len(registry)==3086
assert len(index)==len(items)==456
assert all(ids[k]==f for k,g,f in items)
assert all(k in index for k,f in ids.items() if f!='0' or k.startswith('simplyswords:'))
assert 'minecraft:lightning_rod' not in index
assert len(tower)==384 and {(int(i),int(g)) for i,n,g,k in tower}=={
    (i,g) for i in range(1,33) for g in range(1,13)}
assert all(k in index for i,n,g,k in tower)
assert len(families)==46
assert {int(n) for tag,n,k in special if tag=='skyBlade020'}==set(range(500,2501,100))
assert all(k in ids for tag,n,k in special)
other=set('accessory material helmet chest legs boots tool utility headwear backpack mount wings spellbook'.split())
weapons={k:g for k,g in index.items() if g not in other}
assert len(weapons)==202 and len(set(weapons.values()))==33
swords={k for k in weapons if k.startswith('simplyswords:')}
assert len(swords)==121 and sum(g=='material' for g in index.values())==6
print('PASS',len(ids),'registry IDs,',len(weapons),'weapon/shield IDs,',len(special),'special records')
