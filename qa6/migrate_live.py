"""Actual original 5.0 BAT to published 6.0. No game archive may be requested."""
import hashlib,os,shutil,subprocess as sp,sys,time,zipfile
from pathlib import Path as P
side=sys.argv[1];name=f'CAP-NHAT-{side}.bat'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
old=P('oldbat')/name;new=P('public')/name
assert new.read_bytes().splitlines()[1]==f'::ISEKAI {side.lower()} 6.0'.encode()
assert old.read_bytes().splitlines()[1]==f'::ISEKAI {side.lower()} 5.0'.encode()
assert sha(old)+'  '+name in P('qa6/official-0324-before.txt').read_text().splitlines()
d=P('Game & Test Current').resolve();d.mkdir()
bat=d/name;shutil.copyfile(old,bat)
roots=[];games=[];preserve=[]
for label,pack in [('CLIENT','ISEKAI-0.3.24-Client.mrpack'),('SERVER','Isekai-0.3.24-Server.zip')]:
 if side not in (label,'BOTH'):continue
 root=d/label
 with zipfile.ZipFile(P('public')/pack) as z:z.extractall(root)
 if label=='CLIENT':root=root/'overrides'
 game=root if label=='CLIENT' else root/'Server'
 for rel,data in [('saves/Test/level.dat',b'world')] if label=='CLIENT' else [('world/playerdata/test.dat',b'player'),('giftcode.txt',b'private giftcode'),('treasure.txt',b'private pool'),('world/isekai-giftcode-v3.log',b'receipts')]:
  p=game/rel;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data);preserve.append((p,data))
 roots.append(root);games.append(game)
home=P.home()/'.isekai';home.mkdir(exist_ok=True)
if side=='BOTH':(home/'pair.properties').write_text(''.join(f'root{i}={root.as_posix()}\n' for i,root in enumerate(roots)))
else:(home/(side.lower()+'.txt')).write_text(str(roots[0]))
def mods():return {p:(p.stat().st_mtime_ns,sha(p)) for g in games for p in (g/'mods').glob('*.jar')}
before=mods()
(d/'logging.properties').write_text('handlers=java.util.logging.FileHandler\njava.util.logging.FileHandler.pattern=network%u.log\njava.util.logging.FileHandler.formatter=java.util.logging.SimpleFormatter\n.level=INFO\n')
agent=P('qa6/snap.jar').resolve()
env=dict(os.environ,QA_MODE='live',JAVA_TOOL_OPTIONS='-Djava.util.logging.config.file=logging.properties -Djdk.httpclient.HttpClient.log=requests -javaagent:'+str(agent))
with (d/'cmd.txt').open('wb') as f:
 p=sp.Popen(['cmd.exe','/d','/c',name],cwd=d,env=env,stdout=f,stderr=sp.STDOUT)
 assert p.wait(timeout=30)==0
for i in range(300):
 if (d/'finished.ok').exists():break
 if (d/'error.png').exists():raise AssertionError('updater error')
 time.sleep(1)
assert (d/'finished.ok').exists(),'no 6.0 completion screen'
for _ in range(90):
 if not (home/(side.lower()+'.restart')).exists():break
 time.sleep(1)
assert not (home/(side.lower()+'.restart')).exists(),'restart not acknowledged'
assert sha(bat)==sha(new),'did not self-update'
assert any(sha(p)==sha(old) for p in (home/'backups'/side.lower()).glob('*.bak')),'no BAT backup'
assert mods()==before,'mod hashes or mtimes changed'
assert all(p.read_bytes()==b for p,b in preserve)
assert not (d/'download.png').exists(),'game download UI'
log=(d/'cmd.txt').read_text(errors='replace')+''.join(p.read_text(errors='replace') for p in d.glob('network*.log'))
requests=[line for line in log.splitlines() if 'REQUEST:' in line and '/releases/download/' in line]
print('GitHub RELEASE REQUESTS',requests)
assert any(name in r for r in requests) and any('MODS.txt' in r for r in requests),'missing network evidence'
assert not any(ext in r.split('?')[0].lower() for r in requests for ext in ('.mrpack','.zip','.jar')),'unnecessary download'
P('photos').mkdir(exist_ok=True)
for p in d.glob('*.png'):shutil.copy2(p,P('photos')/(side+'-'+p.name))
print(side,'PASS 5.0 -> 6.0, unchanged 0.3.24 mods, world, playerdata, no game download, BAT backed up')
