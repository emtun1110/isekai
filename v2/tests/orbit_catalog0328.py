"""Independent source-level check against the current server draw table.
Not a replacement for actual Forge GUI/cast/reconnect testing."""
import re, pathlib
from fractions import Fraction
root=pathlib.Path(__file__).resolve().parents[1]
orbit=(root/'hud/PactOrbit.java').read_text()
atlas=(root/'hud/PactAtlas.java').read_text()
catalog=(root/'hud/PactOrbitCatalog.java').read_text()
def array(name):
 m=re.search(r'int\[\] '+name+r'=\{([0-9,]+)\}',orbit);assert m
 return list(map(int,m.group(1).split(',')))
pools=re.search(r'int\[\]\[\] pools=\{(.*?)\};',orbit,re.S).group(1)
pools=[list(map(int,s.split(','))) for s in re.findall(r'\{([0-9,]+)\}',pools)]
assert len(pools)==6
tot=0
for typ,pool in enumerate(pools,4):
 weights=array('sky' if typ==9 else 'festival' if typ>=6 else 'gear')
 floor=6 if typ==9 else typ-4 if typ>=6 else 1
 assert len(pool)==len(set(pool)) and sum(weights)==10000
 assert floor+len(weights)-1<=12
 combos=[(id,floor+i,Fraction(w,10000*len(pool))) for i,w in enumerate(weights) for id in pool]
 assert sum(p for _,_,p in combos)==1
 assert len({(id,g) for id,g,_ in combos})==len(combos)
 tot+=len(combos)
 print(typ,len(pool),'items',len(weights),'grades',len(combos),'exact weighted item/grade pairs')
assert not any(s in atlas for s in ('Bỏ qua [Space]','skipOrbit','skippedEnd','skipHit'))
assert 'if(orbitActive())return true;' in atlas
assert 'PactOrbit.pools[type-4]' in catalog and 'PactOrbit.odds(type)' in catalog
assert 'Bazaar.item' not in catalog and 'Luck.rng' not in catalog
print('ORBIT STATIC POOLS PASS',tot,'gear reward combinations; Space skip removed')
