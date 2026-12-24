from pathlib import Path
from zipfile import ZipFile
import os,sys,subprocess,hashlib,re,platform
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
print(platform.platform())
side=sys.argv[1]
name='CAP-NHAT-'+side+'.bat'
media=Path('media')
expected=media/name
assert sha(expected)+'  out/'+name in Path('v2/expected43.txt').read_text().splitlines()
folder=Path('Desktop & Games').resolve()
folder.mkdir()
bat=folder/name
bat.write_bytes((Path('old')/name).read_bytes())
original=sha(bat)
assert original==dict(CLIENT='379654631db0278e56c2e31dc8b10cde2f31175622a88ae0d44bb83e326af53b',SERVER='eafe1f12b1114859680ad877cb7652ec2f6e9968be1f0cc089ab11dfd7eb63df',BOTH='54ecf394f131c5bbf05ab87ec04718066633f6f8749b60514edf29336a714aca')[side]
state=Path.home()/'.isekai'
state.mkdir(exist_ok=True)
roots=[]; games=[]; saves=[]
for label,archive in [('CLIENT','ISEKAI-0.3.21-Client.mrpack'),('SERVER','Isekai-0.3.21-Server.zip')]:
    if side not in (label,'BOTH'):continue
    root=folder/label
    with ZipFile(media/archive) as z:z.extractall(root)
    if label=='CLIENT':root=root/'overrides'
    game=root if label=='CLIENT' else root/'Server'
    assert (game/'mods/Isekai-0.3.21.jar').exists()
    save=game/('saves/Test/level.dat' if label=='CLIENT' else 'world/playerdata/test.dat')
    save.parent.mkdir(parents=True,exist_ok=True)
    save.write_bytes(os.urandom(64))
    saves.append(save);roots.append(root);games.append(game)
if side=='BOTH':
    (state/'pair.properties').write_text(''.join(f'root{i}={root.as_posix()}\n' for i,root in enumerate(roots)))
else:(state/(side.lower()+'.txt')).write_text(str(roots[0]))
def snapshot():
    files=saves+[p for g in games for p in (g/'mods').rglob('*') if p.is_file()]
    return {p:(sha(p),p.stat().st_mtime_ns,p.stat().st_ino) for p in files}
before=snapshot()
print(side,'before',original,'tracked mods',len(before)-len(saves))
for n in (1,2):
    env=dict(os.environ,JAVA_TOOL_OPTIONS='-Djdk.httpclient.HttpClient.log=requests')
    r=subprocess.run(['cmd.exe','/d','/c',name],cwd=folder,input=b'X\r\n'*5,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=240,env=env)
    log=r.stdout.decode('utf8','replace')
    urls=re.findall(r'REQUEST: (https?://[^\s?]+)',log)
    paths=[u.split('/download/v0.3.21/')[-1] for u in urls if '/releases/download/' in u]
    print('run',n,'exit',r.returncode,'assets',paths,'BAT',sha(bat))
    print('\n'.join(l for l in log.splitlines() if not any(t in l for t in ['http','INFO:', 'jdk.internal','Picked up']) and len(l)<250)[-1400:])
    assert r.returncode==0 and sha(bat)==sha(expected)
    assert 'ISEKAI Smart Updater 4.3' in log and ('OK - Client + Server v0.3.21' if side=='BOTH' else 'Da la ban moi nhat') in log
    assert 'SHA256.txt' in paths and set(paths)<={'MODS.txt','SHA256.txt',name}
    assert (name in paths)==(n==1)
    assert not any(re.search(r'\.(zip|mrpack|jar)\b',u,re.I) for u in urls)
    assert before==snapshot()
    assert any(sha(p)==original for p in (state/'backups'/side.lower()).glob('*.bak'))
    print('PASS',side,n,'4.3, original backup, no game download, mods and save markers unchanged')
