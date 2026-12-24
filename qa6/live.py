import os,sys,subprocess as sp,time,hashlib,zipfile,shutil,base64,re
from pathlib import Path as P
side=sys.argv[1]
current='0.3.24'
previous='0.3.23'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
home=P.home()/'.isekai';home.mkdir(exist_ok=True)
agent=P('qa6/snap.jar').resolve()
name='CAP-NHAT-'+side+'.bat'
def run(version,repair=False):
 d=P(('Repair ' if repair else 'Game & Test ')+version).resolve();d.mkdir()
 bat=d/name;shutil.copyfile(P('out')/name,bat)
 roots=[];saves=[];games=[];gift_files=[]
 for label,pack in [('CLIENT',f'ISEKAI-{version}-Client.mrpack'),('SERVER',f'Isekai-{version}-Server.zip')]:
  if side not in (label,'BOTH'):continue
  root=d/label
  with zipfile.ZipFile(P(version)/pack) as z:z.extractall(root)
  if label=='CLIENT':root=root/'overrides'
  game=root if label=='CLIENT' else root/'Server'
  save=game/('saves/Test/level.dat' if label=='CLIENT' else 'world/playerdata/test.dat')
  save.parent.mkdir(parents=True,exist_ok=True);save.write_bytes(b'preserve')
  saves.append(save);roots.append(root);games.append(game)
  if label=='SERVER':
   for rel,data in [('giftcode.txt',b'PRIVATE=500xu'),('treasure.txt',b'PRIVATE POOL'),('world/isekai-giftcode.log',b'old receipts'),('world/isekai-giftcode-v3.log',b'stable v3 receipts')]:
    gf=game/rel;gf.parent.mkdir(parents=True,exist_ok=True);gf.write_bytes(data);gift_files.append((gf,data))
 if side=='BOTH':(home/'pair.properties').write_text(''.join(f'root{i}={root.as_posix()}\n' for i,root in enumerate(roots)))
 else:(home/(side.lower()+'.txt')).write_text(str(roots[0]))
 def mods():return {p:(p.stat().st_mtime_ns,sha(p)) for g in games for p in (g/'mods').glob('*.jar')}
 before=mods()
 if repair:
  for g in games:next(p for p in sorted((g/'mods').glob('*.jar')) if not p.name.startswith('Isekai-')).unlink()
 env=dict(os.environ,JAVA_TOOL_OPTIONS='-javaagent:'+str(agent))
 prefs=home/('desktop6-'+side.lower()+'.properties')
 prefs.write_text('option0=false\n')
 snapshot=mods()
 def launch(env,marker):
  with (d/'cmd.txt').open('ab') as f:
   proc=sp.Popen(['cmd.exe','/d','/c',name],cwd=d,env=env,stdout=f,stderr=sp.STDOUT)
   assert proc.wait(timeout=30)==0
  for i in range(300):
   if (d/marker).exists():break
   time.sleep(1)
  assert (d/marker).exists(),(d/'cmd.txt').read_text(errors='replace')
  time.sleep(3)
 launch(dict(env,QA_MODE='compare',QA_PLAN='full' if repair else 'current' if version==current else 'smart'),'comparison.ok')
 assert mods()==snapshot, "read-only planner changed mod files"
 assert all(s.read_bytes()==b'preserve' for s in saves)
 assert all(f.read_bytes()==data for f,data in gift_files)
 print(side,version,'read-only comparison PASS')
 prefs.write_text('option0=true\n')
 env['QA_MODE']='live' 
 with (d/'cmd.txt').open('wb') as f:
  t=time.time()
  p=sp.Popen(['cmd.exe','/d','/c',name],cwd=d,env=env,stdout=f,stderr=sp.STDOUT)
  rc=p.wait(timeout=30)
  print('CMD exit',rc,round(time.time()-t,2),'s',flush=True)
 assert rc==0,(d/'cmd.txt').read_text(errors='replace')
 for i in range(420):
  if (d/'finished.ok').exists() or (d/'error.png').exists():break
  time.sleep(1)
 time.sleep(3)
 for img in d.glob('*.png'):shutil.copyfile(img,P('photos')/(side+'-'+('fix-' if repair else '')+version+'-'+img.name))
 if not (d/'finished.ok').exists():
  print((d/'cmd.txt').read_text(errors='replace'))
  if (home/'updater.log').exists():print((home/'updater.log').read_text(errors='replace')[-1400:])
  raise AssertionError('no success screen')
 assert all((g/f'mods/Isekai-{current}.jar').exists() for g in games)
 assert all(s.read_bytes()==b'preserve' for s in saves)
 assert all(f.read_bytes()==data for f,data in gift_files)
 assert sha(bat)==sha(P('out')/name)
 if repair:assert {p:a[1] for p,a in mods().items()}=={p:a[1] for p,a in before.items()}
 elif version==current:assert mods()==before
 print(side,version,'PASS',len(before),'mods, saves, 6.0 integrity, GUI')
P('photos').mkdir(exist_ok=True)
for version in [current,previous]:run(version)
# Standalone command-line compatibility and same-version repair
for arg in ['/check','/preview']:
 result=sp.run(['cmd.exe','/d','/c',name,arg],cwd='out',input=b'X\r\n',stdout=sp.PIPE,stderr=sp.STDOUT,timeout=120)
 print(arg,result.returncode,result.stdout[-245:])
 assert result.returncode==0 and (b'SHA-256 OK' if arg=='/check' else b'PREVIEW ONLY') in result.stdout
run(current,True)
