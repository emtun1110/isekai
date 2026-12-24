"""Windows rehearsal switches only transport to local files. Live run uses unchanged BATs."""
from pathlib import Path as P
import subprocess as sp,shutil,sys,hashlib,os,zipfile
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
name='CAP-NHAT-'+sys.argv[1]+'.bat'
live=True
original=P('legacy')/name
candidate=P('0.3.21')/name
assert sha(original)+'  '+name in """379654631db0278e56c2e31dc8b10cde2f31175622a88ae0d44bb83e326af53b  CAP-NHAT-CLIENT.bat
eafe1f12b1114859680ad877cb7652ec2f6e9968be1f0cc089ab11dfd7eb63df  CAP-NHAT-SERVER.bat
54ecf394f131c5bbf05ab87ec04718066633f6f8749b60514edf29336a714aca  CAP-NHAT-BOTH.bat
""".splitlines()
assert sha(candidate)+'  '+name in P('qa5/expected.txt').read_text().splitlines()
for f,ver in [(original,b'4.1'),(candidate,b'5.0')]:
 assert f.read_bytes().splitlines()[1]==b'::ISEKAI '+sys.argv[1].lower().encode()+b' '+ver
 print(f,ver,sha(f))
d=P('Game & Test 0.3.21')
d.mkdir()
source=P('qa5/test.py').read_text().split("for version in ['0.3.21'")[0]
source=source.replace('d.mkdir()','d.mkdir(exist_ok=True)').replace("shutil.copyfile(P('out')/name,bat)","shutil.copyfile(original,bat)").replace("sha(P('out')/name)","sha(candidate)").replace("timeout=30","timeout=140").replace("'-javaagent:'","'-Djdk.httpclient.HttpClient.log=requests -javaagent:'")
(d/'logging.properties').write_text('handlers=java.util.logging.FileHandler\njava.util.logging.FileHandler.pattern=network%u.log\njava.util.logging.FileHandler.formatter=java.util.logging.SimpleFormatter\n.level=INFO\n')
source=source.replace('-Djdk.httpclient.HttpClient.log=requests','-Djava.util.logging.config.file=logging.properties -Djdk.httpclient.HttpClient.log=requests')
exec(source)
run('0.3.21')
assert any(sha(p)==sha(original) for p in (home/'backups'/side.lower()).glob('*.bak'))
assert not (d/'download.png').exists()
assert not (home/(side.lower()+'.restart')).exists()
log=(d/'cmd.txt').read_text(errors='replace')
assert 'Dang tai '+name in log
log+=''.join(p.read_text(errors='replace') for p in d.glob('network*.log'))
if live:
 paths=[l.split('?')[0].split('/')[-1].split(' ')[0] for l in log.splitlines() if 'REQUEST:' in l and '/releases/download/' in l]
 print('GitHub release filenames',paths)
 assert paths.count(name)==1 and set(paths)=={name,'MODS.txt','SHA256.txt'} and name in paths and 'MODS.txt' in paths and paths.count('SHA256.txt')>=2
assert not any(ext in line.lower() for line in log.splitlines() if 'REQUEST:' in line for ext in ('.mrpack','.zip','.jar'))
print('PASS migration',side,sys.argv[2],sha(candidate),'original backed up, no game download screen or mod changes')
