import os,sys,time,subprocess as sp,hashlib,shutil,zipfile
from pathlib import Path as P
side=sys.argv[1];test=sys.argv[2];name=f'CAP-NHAT-{side}.bat'
sha=lambda p:hashlib.file_digest(p.open('rb'),'sha256').hexdigest()
source=P('old' if test=='upgrade' else 'public');version='0.3.27' if test=='upgrade' else '0.3.28'
d=P('BAT7 '+side+' '+test).resolve();d.mkdir()
bat=d/name;shutil.copyfile(P('old' if test=='upgrade' else 'public')/name,bat)
roots=[];games=[];preserve=[]
for label,pack in [('CLIENT',f'ISEKAI-{version}-Client.mrpack'),('SERVER',f'Isekai-{version}-Server.zip')]:
 if side not in (label,'BOTH'):continue
 root=d/label
 with zipfile.ZipFile(source/pack) as z:z.extractall(root)
 if label=='CLIENT':root=root/'overrides'
 game=root if label=='CLIENT' else root/'Server'
 for rel,data in ([('saves/Test/level.dat',b'world')] if label=='CLIENT' else [('world/playerdata/test.dat',b'player'),('giftcode.txt',b'private giftcode'),('treasure.txt',b'private pool'),('world/isekai-giftcode-v3.log',b'receipts')]):
  p=game/rel;p.parent.mkdir(exist_ok=True,parents=True);p.write_bytes(data);preserve.append((p,data))
 roots.append(root);games.append(game)
# On the current-release fixture simulate already installed pinned dependencies.
if test=='current':
 import json
 for g in games:
  for dep in json.loads(P('v2/gear0328/dependencies.json').read_text()):
   p=P('work/deps')/dep['name']
   assert sha(p)==dep['sha256']
   shutil.copyfile(p,g/'mods'/p.name)
home=d/'home';state=home/'.isekai';state.mkdir(parents=True)
if side=='BOTH':(state/'pair.properties').write_text(''.join(f'root{i}={root.as_posix()}\n' for i,root in enumerate(roots)))
else:(state/(side.lower()+'.txt')).write_text(str(roots[0]))
(state/('desktop6-'+side.lower()+'.properties')).write_text('option0=true\noption1=true\noption2=false\n')
def files():
 return {str(p):(p.stat().st_mtime_ns,sha(p)) for g in games for p in (g/'mods').glob('*.jar')}
before=files()
(d/'logging.properties').write_text('handlers=java.util.logging.FileHandler\njava.util.logging.FileHandler.pattern=network%u.log\njava.util.logging.FileHandler.formatter=java.util.logging.SimpleFormatter\n.level=INFO\n')
agent=P('v2/gear0328/capture.jar').resolve()
env=dict(os.environ,QA_MODE=test,QA_PIN='v0.3.28',JAVA_TOOL_OPTIONS=f'-Duser.home="{home}" -Djava.util.logging.config.file=logging.properties -Djdk.httpclient.HttpClient.log=requests -javaagent:"{agent}"')
def requests():return '\n'.join(p.read_text(errors='replace') for p in d.glob('network*.log'))
def wait(marker,seconds=240):
 for _ in range(seconds):
  if (d/'error.txt').exists():raise AssertionError('GUI error: '+(d/'error.txt').read_text(errors='replace')[-3000:])
  if (d/marker).exists():return
  time.sleep(1)
 raise AssertionError('Timeout '+marker+' '+(d/'cmd.txt').read_text(errors='replace')[-3000:])
with (d/'cmd.txt').open('wb') as f:
 p=sp.Popen(['cmd.exe','/d','/c',name],cwd=d,env=env,stdout=f,stderr=sp.STDOUT);assert p.wait(timeout=30)==0
if test!='migrate':
 wait('idle.ok');assert files()==before and 'REQUEST:' not in requests() and not list(state.glob('*.lock')),requests()
 assert sha(bat)==sha(source/name)
 print(side,test,'NO AUTO START PASS (legacy preference true; zero HTTP, lock, game writes)',flush=True)
 (d/'continue.ok').touch();wait('compare.ok');assert (d/'pin.ok').is_file();assert 'https://github.com/emtun1110/isekai/releases/tag/v0.3.28 GET' in requests();assert files()==before and not any('/Smart-' in line or '.mrpack' in line for line in requests().splitlines() if 'GET ' in line),requests()
 (d/'apply.ok').touch()
wait('repair-ready.ok',420)
if test=='upgrade':
 # The public 7.0 BAT initially predicts Full, then hands off on explicit
 # Update. Require 7.1 actually downloads Smart plus BOTH pinned dependencies.
 gets=[line for line in requests().splitlines() if 'INFO: REQUEST:' in line and line.endswith(' GET')]
 for label in ([side] if side!='BOTH' else ['CLIENT','SERVER']):
  assert any('/releases/download/v0.3.28/Smart-'+label.title()+'.zip GET' in line for line in gets), 'Missing actual Smart download '+label
 for dep in ('MutantMonsters-v8.0.8-1.20.1-Forge.jar','PuzzlesLib-v8.1.36-1.20.1-Forge.jar'):
  assert any('https://cdn.modrinth.com/' in line and ('/'+dep+' GET') in line for line in gets), 'Missing pinned download '+dep
 assert not any('/releases/download/v0.3.28/ISEKAI-0.3.28-Client.mrpack GET' in line or '/releases/download/v0.3.28/Isekai-0.3.28-Server.zip GET' in line for line in gets),'Unexpected full package download before repair'
 print(side,'OLD 7.0 FULL PREVIEW -> EXPLICIT 7.1 SMART AND PINNED DOWNLOAD PASS',flush=True)
if test=='current':
 assert before==files(),'healthy update modified game mods'
 for g in games:next(p for p in sorted((g/'mods').glob('*.jar')) if not p.name.startswith('Isekai-')).unlink()
(d/'repair.go').touch()
wait('finished.ok',420)
assert all(p.read_bytes()==b for p,b in preserve)
expected=P('public/MODS.txt').read_text().splitlines()
for label,g in zip(([side] if side!='BOTH' else ['CLIENT','SERVER']),games):
 assert {p.name:sha(p) for p in (g/'mods').glob('*.jar')}=={a[2]:a[1] for a in (line.split('\t',2) for line in expected) if a[0]==label}
assert sha(bat)==sha(P('public')/name)
if test=='migrate':
 assert any(sha(p)==sha(P('legacy')/name) for p in (state/'backups'/side.lower()).glob('*.bak'))
else:
 if test=='current':assert {k:v[1] for k,v in before.items()}=={k:v[1] for k,v in files().items()}
 if test=='upgrade':assert all((g/'mods/Isekai-0.3.28.jar').exists() and not (g/'mods/Isekai-0.3.27.jar').exists() for g in games)
P('photos').mkdir(exist_ok=True)
for p in d.glob('*.png'):shutil.copy2(p,P('photos')/(side+'-'+test+'-'+p.name))
print(side,test,'BAT7 WINDOWS PASS manual compare/update/repair, preserve world',flush=True)
