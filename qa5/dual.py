"""Live Windows migration from published 4.1 straight to published 5.0."""
from pathlib import Path as P
import subprocess as sp,shutil,sys,hashlib,os,zipfile
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
name='CAP-NHAT-'+sys.argv[1]+'.bat'
live=True
original=P('0.3.20')/name
candidate=P('0.3.21')/name
assert sha(original)+'  '+name in """379654631db0278e56c2e31dc8b10cde2f31175622a88ae0d44bb83e326af53b  CAP-NHAT-CLIENT.bat
eafe1f12b1114859680ad877cb7652ec2f6e9968be1f0cc089ab11dfd7eb63df  CAP-NHAT-SERVER.bat
54ecf394f131c5bbf05ab87ec04718066633f6f8749b60514edf29336a714aca  CAP-NHAT-BOTH.bat
""".splitlines()
assert sha(candidate)+'  '+name in P('qa5/expected.txt').read_text().splitlines()
for f,ver in [(original,b'4.1'),(candidate,b'5.0')]:
 assert f.read_bytes().splitlines()[1]==b'::ISEKAI '+sys.argv[1].lower().encode()+b' '+ver
 print(f,ver,sha(f))
d=P('Game & Test 0.3.20')
d.mkdir()
source=P('qa5/test.py').read_text().split("for version in ['0.3.21'")[0]
source=source.replace('d.mkdir()','d.mkdir(exist_ok=True)').replace("shutil.copyfile(P('out')/name,bat)","shutil.copyfile(original,bat)").replace("sha(P('out')/name)","sha(candidate)").replace("timeout=30","timeout=140").replace("'-javaagent:'","'-Djdk.httpclient.HttpClient.log=requests -javaagent:'")
(d/'logging.properties').write_text('handlers=java.util.logging.FileHandler\njava.util.logging.FileHandler.pattern=network%u.log\njava.util.logging.FileHandler.formatter=java.util.logging.SimpleFormatter\n.level=INFO\n')
source=source.replace('-Djdk.httpclient.HttpClient.log=requests','-Djava.util.logging.config.file=logging.properties -Djdk.httpclient.HttpClient.log=requests')
exec(source)
run('0.3.20')
assert any(sha(p)==sha(original) for p in (home/'backups'/side.lower()).glob('*.bak'))

assert not (home/(side.lower()+'.restart')).exists()
log=(d/'cmd.txt').read_text(errors='replace')
assert 'Dang tai '+name in log
log+=''.join(p.read_text(errors='replace') for p in d.glob('network*.log'))
if live:
 paths=[l.split('?')[0].split('/')[-1].split(' ')[0] for l in log.splitlines() if 'REQUEST:' in l and '/releases/download/' in l]
 print('GitHub release filenames',paths)
 assert paths.count(name)==1 and 'MODS.txt' in paths and paths.count('SHA256.txt')>=2
for label,pack,prefix,game in [('CLIENT','ISEKAI-0.3.21-Client.mrpack','overrides/mods/',d/'CLIENT/overrides/mods'),('SERVER','Isekai-0.3.21-Server.zip','Server/mods/',d/'SERVER/Server/mods')]:
 if side not in (label,'BOTH'):continue
 with zipfile.ZipFile(P('0.3.21')/pack) as z:
  expected={n[len(prefix):]:hashlib.sha256(z.read(n)).hexdigest() for n in z.namelist() if n.startswith(prefix) and n.endswith('.jar')}
 actual={p.name:sha(p) for p in game.glob('*.jar')}
 print(label,len(actual),'mods compared to published 0.3.21',actual==expected)
 assert actual==expected and 'Isekai-0.3.20.jar' not in actual
print('PASS one launch',side,'4.1 -> 5.0 and 0.3.20 -> 0.3.21, backup and save markers verified')
