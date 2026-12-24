"""Actual original 5.0/6.0 BAT to published 6.1. No game archive may be requested."""
import hashlib,os,shutil,subprocess as sp,sys,time,zipfile
from pathlib import Path as P
side=sys.argv[1];name=f'CAP-NHAT-{side}.bat'
oldver=sys.argv[2] if len(sys.argv)>2 else '6.0'
assert oldver in ('5.0','6.0','6.1')
gamever=sys.argv[3] if len(sys.argv)>3 else '0.3.24'
assert gamever in ('0.3.24','0.3.25','0.3.26')
latest=sys.argv[4] if len(sys.argv)>4 else gamever
upgrade=latest!=gamever
assert latest in ('0.3.24','0.3.25','0.3.26')
pin='oldgame/SHA256.txt' if oldver=='6.1' else 'qa6/official-0324-before.txt' if oldver=='5.0' else 'qa6/official-0324-bat60.txt'
fixture=os.environ.get('QA_BAT_FIXTURE')=='1'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
old=P('oldbat')/name;new=P('public')/name
assert new.read_bytes().splitlines()[1]==f'::ISEKAI {side.lower()} 6.1'.encode()
assert old.read_bytes().splitlines()[1]==f'::ISEKAI {side.lower()} {oldver}'.encode()
assert sha(old)+'  '+name in P('oldbat/SHA256.txt' if fixture else pin).read_text().splitlines()
d=P('Game & Test '+gamever).resolve();d.mkdir()
bat=d/name;shutil.copyfile(old,bat)
roots=[];games=[];preserve=[]
for label,pack in [('CLIENT',f'ISEKAI-{gamever}-Client.mrpack'),('SERVER',f'Isekai-{gamever}-Server.zip')]:
 if side not in (label,'BOTH'):continue
 root=d/label
 with zipfile.ZipFile(P('oldgame' if upgrade else 'public')/pack) as z:z.extractall(root)
 if label=='CLIENT':root=root/'overrides'
 game=root if label=='CLIENT' else root/'Server'
 for rel,data in [('saves/Test/level.dat',b'world')] if label=='CLIENT' else [('world/playerdata/test.dat',b'player'),('giftcode.txt',b'private giftcode'),('treasure.txt',b'private pool'),('world/isekai-giftcode-v3.log',b'receipts')]:
  p=game/rel;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data);preserve.append((p,data))
 roots.append(root);games.append(game)
testhome=P(os.environ['QA_TEST_HOME']).resolve() if fixture else d/'test-home'
home=testhome/'.isekai';home.mkdir(parents=True,exist_ok=True)
if not fixture:(home/('desktop6-'+side.lower()+'.properties')).write_text('option0=true\n')
if side=='BOTH':(home/'pair.properties').write_text(''.join(f'root{i}={root.as_posix()}\n' for i,root in enumerate(roots)))
else:(home/(side.lower()+'.txt')).write_text(str(roots[0]))
def mods():return {p:(p.stat().st_mtime_ns,sha(p)) for g in games for p in (g/'mods').glob('*.jar')}
before=mods()
(d/'logging.properties').write_text('handlers=java.util.logging.FileHandler\njava.util.logging.FileHandler.pattern=network%u.log\njava.util.logging.FileHandler.formatter=java.util.logging.SimpleFormatter\n.level=INFO\n')
agent=P('qa6/snap.jar').resolve()
env=dict(os.environ,QA_MODE='repeat-upgrade' if upgrade else 'repeat',JAVA_TOOL_OPTIONS='-Djava.util.logging.config.file=logging.properties -Djdk.httpclient.HttpClient.log=requests -javaagent:'+str(agent))
env['JAVA_TOOL_OPTIONS']+=' -Duser.home="'+str(testhome)+'"'
with (d/'cmd.txt').open('wb') as f:
 p=sp.Popen(['cmd.exe','/d','/c',name],cwd=d,env=env,stdout=f,stderr=sp.STDOUT)
 assert p.wait(timeout=30)==0
for i in range(300):
 if (d/'finished.ok').exists():break
 if (d/'error.png').exists():raise AssertionError('updater error')
 time.sleep(1)
assert (d/'finished.ok').exists(),'no 6.1 completion screen'
for _ in range(90):
 if not (home/(side.lower()+'.restart')).exists():break
 time.sleep(1)
assert not (home/(side.lower()+'.restart')).exists(),'restart not acknowledged'
assert sha(bat)==sha(new),'did not self-update'
if oldver=='6.1':
 assert sha(old)==sha(new)==sha(bat),'unchanged BAT expected'
else:assert any(sha(p)==sha(old) for p in (home/'backups'/side.lower()).glob('*.bak')),'no BAT backup'
if not upgrade:assert mods()==before,'mod hashes or mtimes changed'
else:
 after=mods();stable=lambda items:{p:a[1] for p,a in items.items() if not p.name.lower().startswith('isekai-')}
 assert stable(before)==stable(after),'unrelated mods changed'
 assert all((g/f'mods/Isekai-{latest}.jar').exists() and not (g/f'mods/Isekai-{gamever}.jar').exists() for g in games)
 expected=[row.split('\t',2) for row in P('public/MODS.txt').read_text().splitlines()]
 for label,g in zip(([side] if side!='BOTH' else ['CLIENT','SERVER']),games):
  assert {p.name:sha(p) for p in (g/'mods').glob('*.jar')}=={row[2]:row[1] for row in expected if row[0]==label},'new complete mod catalog'
assert all(p.read_bytes()==b for p,b in preserve)
if not upgrade:assert not (d/'download.png').exists(),'game download UI'
log=(d/'cmd.txt').read_text(errors='replace')+''.join(p.read_text(errors='replace') for p in d.glob('network*.log'))
requests=(d/'fixture-network.log').read_text().splitlines() if fixture else [line for line in log.splitlines() if 'REQUEST:' in line and '/releases/download/' in line]
print('Fixture RELEASE REQUESTS' if fixture else 'GitHub RELEASE REQUESTS',requests)
assert any(name in r for r in requests) and any('MODS.txt' in r for r in requests),'missing network evidence'
if not upgrade:assert not any(ext in r.split('?')[0].lower() for r in requests for ext in ('.mrpack','.zip','.jar')),'unnecessary download'
else:
 downloads=[r for r in requests if any(ext in r.split('?')[0].lower() for ext in ('.mrpack','.zip','.jar'))]
 assert len(downloads)==len(games) and all('Smart-' in r for r in downloads),'wrong game download plan '+str(downloads)
P('photos').mkdir(exist_ok=True)
for p in d.glob('*.png'):shutil.copy2(p,P('photos')/(side+'-'+gamever+'-'+p.name))
print(side,f'PASS {oldver} -> 6.1, compare/update twice and repair in same window, {gamever}->{latest}, preserved world/playerdata, BAT backed up, '+('Smart update only' if upgrade else 'no game download'))
