"""Check immutable historical evidence and exact current native-registry deltas."""
import csv
import os
import sys
from pathlib import Path

root = Path(__file__).resolve().parent

def read(base, name):
    with (base / (name + '.tsv')).open(encoding='utf8') as f:
        return list(csv.reader(f, delimiter='\t'))

def keyed(rows):
    keys = {r[0]:r for r in rows}
    assert len(keys)==len(rows), 'duplicate registry/table key'
    return keys

registry, items, tower, special, families = [
    read(root, n) for n in ('registry','items','tower','special','families')]
# Retain the original 0.3.21 snapshot and compare EVERY row, including
# namespace, class, family and durability. Only these exact versioned
# deltas may differ for the current release; the optional mod can be
# absent, but a partial or foreign namespace is never accepted.
base_registry = keyed(registry)
assert len(base_registry)==3086
registry_delta=keyed(read(root,'registry-current-delta'))
assert set(registry_delta)=={
    'isekai:treasure_chest','irons_spellbooks:artificer_cane',
    'irons_spellbooks:cinderous_soulcaller','irons_spellbooks:hither_thither_wand',
    'irons_spellbooks:lightning_rod','simplyswords:tempest'}
assert set(registry_delta)-set(base_registry)=={'isekai:treasure_chest'}
for k,r in registry_delta.items():
    if k in base_registry:
        old=base_registry[k]
        assert old[1]==r[1] and old[3]==r[3], k
current_registry=base_registry|registry_delta
assert len(current_registry)==3087
mutants=keyed(read(root.parent/'mutants0328','registry'))
assert len(mutants)==21 and all(k.startswith('mutantmonsters:') for k in mutants)
assert not set(current_registry)&set(mutants)
full_registry=current_registry|mutants
assert len(full_registry)==3108

base_families=keyed(families)
family_delta=keyed(read(root,'families-current-delta'))
assert set(family_delta)=={'34'} and set(family_delta)<=set(base_families)
current_families=base_families|family_delta
weapon_delta=keyed(read(root,'families-weapon045-delta'))
assert set(weapon_delta)=={'3','4','6','8','10','11','18','19','27','28','30','31','35','37','39','40'}
for k,r in weapon_delta.items():
    old=current_families[k]
    assert r[:3]==old[:3] and r[4:]==old[4:] and r[3]!=old[3],k
weapon_families=current_families|weapon_delta
assert len(weapon_families)==46 and sum(r[3]!='-' for r in weapon_families.values())==30
if len(sys.argv)>1:
    target=Path(sys.argv[1])
    actual=keyed(read(target,'registry'))
    # Accept only the complete historic, current sans optional mod, or
    # full current registry. No wildcard for additional foreign rows.
    if actual==base_registry:
        assert os.environ.get("ISEKAI_QA_WEAPON045")!="1", "weapon QA requires current registry"
        expected_families=base_families
    elif actual in (current_registry,full_registry):
        expected_families=weapon_families if os.environ.get("ISEKAI_QA_WEAPON045")=="1" else current_families
    else:
        raise AssertionError('registry differs from pinned snapshots')
    assert keyed(read(target,'families'))==expected_families, 'families'
    for name in ('tower','special'):
        assert sorted(read(root,name))==sorted(read(target,name)),name

ids={k:r[2] for k,r in full_registry.items()}
index={k:g for k,g,f in items}
assert len(index)==len(items)==463
assert sum(k.startswith('mutantmonsters:') for k in index)==7
assert all(ids[k]==f for k,g,f in items)
assert all(k in index for k,f in ids.items() if f!='0' or k.startswith('simplyswords:'))
assert 'minecraft:lightning_rod' not in index
assert len(tower)==384 and {(int(i),int(g)) for i,n,g,k in tower}=={
    (i,g) for i in range(1,33) for g in range(1,13)}
assert all(k in index for i,n,g,k in tower)
assert len(base_families)==len(current_families)==46
assert {int(n) for tag,n,k in special if tag=='skyBlade020'}==set(range(500,2501,100))
assert all(k in ids for tag,n,k in special)
other=set('accessory material helmet chest legs boots tool utility headwear backpack mount wings spellbook'.split())
weapons={k:g for k,g in index.items() if g not in other}
assert len(weapons)==205 and len(set(weapons.values()))==33
swords={k for k in weapons if k.startswith('simplyswords:')}
assert len(swords)==121 and sum(g=='material' for g in index.values())==6
print('PASS',len(ids),'registry IDs,',len(weapons),'weapon/shield IDs,',len(special),'special records')
