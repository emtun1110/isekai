"""Parse every new function with Mojang's 1.20.1 command dispatcher, without running a server."""
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile
from urllib.request import urlretrieve
from subprocess import run
import hashlib,os
os.chdir(Path(__file__).resolve().parent)
server=Path('../work/run/parser-1.20.1.jar')
server.parent.mkdir(exist_ok=True)
sha='84194a2f286ef7c14ed7ce0090dba59902951553'
if not server.exists():
    urlretrieve(f'https://piston-data.mojang.com/v1/objects/{sha}/server.jar',server)
assert hashlib.sha1(server.read_bytes()).hexdigest()==sha
with TemporaryDirectory() as tmp:
    with ZipFile(server) as z:
        jars=[z.extract(p,tmp) for p in z.namelist() if p.endswith('.jar')]
    # The test harness and the default-package game classes share a class loader.
    with ZipFile(next(p for p in jars if 'server-1.20.1.jar' in p)) as z:
        z.extractall(tmp,[p for p in z.namelist() if p.endswith('.class')])
    cp=os.pathsep.join([tmp,*jars])
    run(['java','-jar','../work/ecj.jar','-17','-proc:none','-cp',cp,'-d',tmp,'Check.java'],check=True)
    jar=Path('../output/V2/Isekai-2.2.2.jar').resolve()
    run(['java','-cp',cp,'Check',str(jar)],cwd=tmp,check=True)

# Exhaust the actual skip/wrap sequence emitted by rooms.py.
from itertools import product
with ZipFile(jar) as z:
    lines=z.read('data/i2/functions/build.mcfunction').decode().splitlines()
    themes=[p for p in z.namelist() if p.startswith('data/i2/functions/theme/')]
    assert len(themes)==12
    ops=[s for s in lines if s.endswith('i2layout 1') or 'i2layout %=' in s]
    def pick(seed,first,prior):
        for line in ops:
            if '%=' in line:
                seed %= len(themes)
            elif seed == (first if 'i2first' in line else prior):
                seed += 1
        return seed
    for prev,a,b,c in product(range(12),repeat=4):
        x=pick(a,-1,prev)
        y=pick(b,x,x)
        z3=pick(c,x,y)
        assert prev!=x and len({x,y,z3})==3
    print('20,736 room selections OK')

# Check the packaged command graph, including every variant of named loot.
with ZipFile(jar) as z:
    root='data/i2/functions/'
    functions={p[len(root):-11]:z.read(p).decode() for p in z.namelist()
               if p.startswith(root) and p.endswith('.mcfunction')}
    posts={k[5:] for k in functions if k.startswith('post/')}
    assert len(posts)==48
    assert posts=={k[5:] for k in functions if k.startswith('take/')}
    for key in posts:
        assert 'function i2:take/'+key in functions['unpack']
        assert 'i2q'+key+' 1' in functions['post/'+key]
        assert 'i2q'+key+' 1' in functions['take/'+key]
        assert 'i2pending 1' in functions['take/'+key]
    for k,v in functions.items():
        if 'run give @s ' in v or any(line.startswith('give @s ') for line in v.splitlines()):
            assert k=='deliver' or k.startswith('take/'),k
    assert 'i2strike = #world i2fight run function i2:reward' in functions['win']
    assert 'i2hit 0' in functions['do/63']
    assert 'i2grace 60' in functions['check_party']
    for end in ['finish','abort']:
        assert 'forceload remove -16 -16 63 15' in functions[end]
    print('48 mailbox variants, tower eligibility and dungeon cleanup OK')
