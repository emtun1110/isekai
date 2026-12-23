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
    jar=Path('../output/V2/Isekai-0.3.10.jar').resolve()
    run(['java','-cp',cp,'Check',str(jar)],cwd=tmp,check=True)

# Exercise wraparound at all offsets and long random runs.
import random,re
with ZipFile(jar) as z:
    lines=z.read('data/i2/functions/build.mcfunction').decode().splitlines()
    assert len([n for n in z.namelist() if n.startswith('data/i2/functions/theme/')])==30
    ops=[s.split() for s in lines if s.endswith('i2layout 1') or 'i2layout %=' in s]
    rng=random.Random(230)
    prior=-1
    for _ in range(10000):
        history=dict.fromkeys(['i2first','i2seen2','i2seen3','i2seen4'],-1)
        for k in [*history,'i2last']:
            history['i2prior']=prior
            seed=rng.randrange(30)
            for line in ops:
                if '%=' in line:seed%=30
                elif seed==history[line[7]]:seed+=1
            assert 0<=seed<30 and seed not in history.values()
            prior=history[k]=seed
    print('50000 layout choices OK')

# Check the packaged command graph, including every variant of named loot.
with ZipFile(jar) as z:
    root='data/i2/functions/'
    functions={p[len(root):-11]:z.read(p).decode() for p in z.namelist()
               if p.startswith(root) and p.endswith('.mcfunction')}
    posts={k[5:] for k in functions if k.startswith('post/')}
    goods=re.findall(r'^  new Good\("([a-z0-9_]*)",(\d+),',Path("hud/PactStore.java").read_text(encoding="utf-8"),re.M)
    assert len(goods)==90 and [i for i,(key,qty) in enumerate(goods) if not key]==[20,21]
    parcels={f"shop{i}":f"minecraft:{key}"+(f" {qty}" if qty!="1" else "")
             for i,(key,qty) in enumerate(goods) if key}
    assert {k for k in posts if k.startswith("shop")}==set(parcels)
    assert len(posts-set(parcels))==96
    for key,item in parcels.items():
        assert f"scoreboard objectives add i2q{key} dummy" in functions["load"].splitlines()
        assert f"give @s {item}" == functions["take/"+key].splitlines()[1].removeprefix(
            "execute store success score @s i2temp run ")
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
    print(f'{len(posts)} mailbox variants, including {len(parcels)} shop items, tower eligibility and dungeon cleanup OK')
    for i in range(48):
        key='forge'+str(i)
        action=functions['do/'+str(201+i)]
        check=functions['try/'+str(201+i)]
        price=[14,36,68,120][i//12]+3*(i%3)
        assert f'i2coin matches {price}..' in check
        if i>=12:
            assert f'i2best matches {[0,4,8,16][i//12]}..' in check
        assert 'store success score @s i2ok run scoreboard players add @s i2q'+key in functions['post/'+key]
        assert action.index('function i2:post/'+key)<action.index('if score @s i2ok matches 1 run scoreboard players remove @s i2coin '+str(price))
        assert 'ik300:'+str(i+1)+',' in functions['take/'+key]
    print('48 forge recipes, gates, debit order and delivery IDs OK')
