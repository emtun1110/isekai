"""Execute the actual unchanged official 6.1 BAT (no fake transport) on Windows."""
import hashlib,os,shutil,subprocess as sp,sys,time,zipfile
from pathlib import Path as P
side=sys.argv[1];name=f'CAP-NHAT-{side}.bat'
old,new=P('old'),P('public')
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
assert sha(old/name)==sha(new/name)
assert (old/name).read_bytes().splitlines()[1]==f'::ISEKAI {side.lower()} 6.1'.encode()
d=P('Game & Test 0327').resolve();d.mkdir()
bat=d/name;shutil.copy2(old/name,bat)
roots=[];games=[];preserve=[]
for label,pack in [('CLIENT','ISEKAI-0.3.26-Client.mrpack'),('SERVER','Isekai-0.3.26-Server.zip')]:
 if side not in (label,'BOTH'):continue
 root=d/label
 with zipfile.ZipFile(old/pack) as z:z.extractall(root)
 if label=='CLIENT':root=root/'overrides'
 game=root if label=='CLIENT' else root/'Server'
 for rel,data in [('saves/Test/level.dat',b'world')] if label=='CLIENT' else [('world/playerdata/test.dat',b'player'),('giftcode.txt',b'private giftcode'),('treasure.txt',b'private pool'),('world/isekai-giftcode-v3.log',b'receipts')]:
  p=game/rel;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data);preserve.append((p,data))
 roots.append(root);games.append(game)
testhome=d/'test-home';home=testhome/'.isekai';home.mkdir(parents=True)
if side=='BOTH':(home/'pair.properties').write_text(''.join(f'root{i}={root.as_posix()}\n' for i,root in enumerate(roots)))
else:(home/(side.lower()+'.txt')).write_text(str(roots[0]))
def mods():return {p:sha(p) for g in games for p in (g/'mods').glob('*.jar')}
before=mods()
(d/'logging.properties').write_text('handlers=java.util.logging.FileHandler\njava.util.logging.FileHandler.pattern=network%u.log\njava.util.logging.FileHandler.level=INFO\n.level=INFO\n')
agent=P('qa6/snap.jar').resolve()
env=dict(os.environ,QA_MODE='repeat-upgrade',JAVA_TOOL_OPTIONS='-Djava.util.logging.config.file=logging.properties -Djdk.httpclient.HttpClient.log=requests -javaagent:'+str(agent)+' -Duser.home="'+str(testhome)+'"')
with (d/'cmd.txt').open('wb') as f:
 p=sp.Popen(['cmd.exe','/d','/c',name],cwd=d,env=env,stdout=f,stderr=sp.STDOUT)
 assert p.wait(timeout=30)==0
for i in range(600):
 if (d/'finished.ok').exists():break
 if (d/'error.png').exists():raise AssertionError('updater error')
 time.sleep(1)
assert (d/'finished.ok').exists(),'no 6.1 completion screen'
assert sha(bat)==sha(new/name),'unchanged 6.1 BAT hash'
after=mods()
stable=lambda items:{p:h for p,h in items.items() if not p.name.lower().startswith('isekai-')}
assert stable(before)==stable(after)
assert all((g/'mods/Isekai-0.3.27.jar').exists() and not (g/'mods/Isekai-0.3.26.jar').exists() for g in games)
expected=[row.split('\t',2) for row in (new/'MODS.txt').read_text().splitlines()]
for label,g in zip(([side] if side!='BOTH' else ['CLIENT','SERVER']),games):
 assert {p.name:sha(p) for p in (g/'mods').glob('*.jar')}=={row[2]:row[1] for row in expected if row[0]==label}
assert all(p.read_bytes()==b for p,b in preserve)
log=(d/'cmd.txt').read_text(errors='replace')+''.join(p.read_text(errors='replace') for p in d.glob('network*.log'))
requests=[line for line in log.splitlines() if 'REQUEST:' in line and '/releases/download/' in line]
downloads=[r for r in requests if any(ext in r.split('?')[0].lower() for ext in ('.mrpack','.zip','.jar'))]
assert len(downloads)==len(games) and all('Smart-' in r for r in downloads),'wrong download plan '+str(downloads)
P('photos').mkdir(exist_ok=True)
for p in d.glob('*.png'):shutil.copy2(p,P('photos')/(side+'-'+p.name))
print(side,'LIVE 0.3.26 -> 0.3.27 PASS real 6.1 BAT, Smart delta, saved data, compare and repair repeat')
