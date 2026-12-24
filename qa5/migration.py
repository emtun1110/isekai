"""Windows rehearsal switches only transport to local files. Live run uses unchanged BATs."""
from pathlib import Path as P
import subprocess as sp,shutil,sys,hashlib,os,zipfile
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
name='CAP-NHAT-'+sys.argv[1]+'.bat'
live=sys.argv[2]=='live'
base=P.cwd()
legacy=base/'legacy'
def cmd(*args,cwd=base):
 sp.run(args,cwd=cwd,check=True)
(legacy/'work').mkdir(exist_ok=True)
shutil.copyfile('work/ecj.jar',legacy/'work/ecj.jar')
cmd('python','v2/updater.py',cwd=legacy)
cmd('python','v2/combined.py','CAP-NHAT-BOTH.bat',cwd=legacy)
(legacy/'out').mkdir(exist_ok=True)
for p in legacy.glob('CAP-NHAT-*.bat'):p.replace(legacy/'out'/p.name)
cmd('python','v2/verify43.py',cwd=legacy)
original=legacy/'out'/name
candidate=P('out')/name
assert sha(original)+'  out/'+name in (legacy/'v2/expected43.txt').read_text().splitlines()
assert sha(candidate)+'  '+name in P('qa5/expected.txt').read_text().splitlines()
assert sha(P('0.3.21')/name)==sha(candidate if live else original)
if not live:
 for folder in [legacy,base/'fixture']:
  if folder!=legacy:
   shutil.copytree('v2',folder/'v2')
   shutil.copytree('work',folder/'work')
  p=folder/'v2/Update.java'
  s=p.read_text(encoding='utf8')
  s=s[:s.index(' static String latestTag')] + '''
 static String latestTag(){return "v0.3.21";}
 static String manifest(String dir)throws Exception{return Files.readString(Path.of("manifest"));}
 static void fetchBat(String url,Path dest)throws Exception{
  Files.copy(Path.of(url.substring(url.lastIndexOf('/')+1).equals("MODS.txt")?"MODS.txt":"candidate"),dest,StandardCopyOption.REPLACE_EXISTING);
 }
''' + s[s.index(' static String expectedBat'):s.index(' static void fetchBat')] + s[s.index(' static Runtime.Version launcherVersion'):]
  p.write_text(s,encoding='utf8')
 cmd('python','v2/updater.py',cwd=legacy)
 cmd('python','v2/combined.py','CAP-NHAT-BOTH.bat',cwd=legacy)
 cmd('python','v2/build5.py',cwd='fixture')
 original=legacy/name
 candidate=P('fixture/out')/name
d=P('Game & Test 0.3.21')
d.mkdir()
shutil.copyfile(candidate,d/'candidate')
shutil.copyfile('0.3.21/MODS.txt',d/'MODS.txt')
(d/'manifest').write_text(P('0.3.21/SHA256.txt').read_text().replace(sha(P('0.3.21')/name),sha(candidate)))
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
 assert name in paths and 'MODS.txt' in paths and paths.count('SHA256.txt')>=2
assert not any(ext in line.lower() for line in log.splitlines() if 'REQUEST:' in line for ext in ('.mrpack','.zip','.jar'))
print('PASS migration',side,sys.argv[2],sha(candidate),'original backed up, no game download screen or mod changes')
