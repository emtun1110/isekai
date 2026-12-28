"""Disposable actual Forge test with native YSM server; never modifies a live world."""
import sys,os,shutil,zipfile,subprocess,time,threading,uuid,hashlib,json
from pathlib import Path
here=Path(__file__).resolve().parent
candidate,server,client,ecj,evidence,deps=map(lambda x:Path(x).resolve(),sys.argv[1:7])
evidence.mkdir(parents=True,exist_ok=False)
d=json.loads((here/'ysm-dependency.json').read_text())
assert hashlib.sha256((deps/d['name']).read_bytes()).hexdigest()==d['sha256']
mods=server/'mods'
old=mods/('Isekai-'+os.environ.get('ISEKAI_QA_BASE','0.3.33')+'.jar');assert old.is_file()
target=mods/'Isekai-0.3.34.jar';assert not target.exists()
old.unlink()
for f in deps.glob('*.jar'):shutil.copy2(f,mods/f.name)
classes=evidence/'classes';classes.mkdir()
forge=client/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
libraries=[p for p in client.joinpath('libraries').rglob('*.jar') if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools'))]
cp=os.pathsep.join(map(str,[candidate,forge,*libraries,*mods.glob('*.jar')]))
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*[str(here.parent/'tests'/f'{n}.java') for n in ['PactWorldDirectorForgeCheck','PactWorldExploreForgeCheck']]],check=True)
shutil.copy2(candidate,target)
with zipfile.ZipFile(target,'a',zipfile.ZIP_DEFLATED) as z:
 for f in classes.rglob('*.class'):z.write(f,f.relative_to(classes).as_posix())
(server/'eula.txt').write_text('eula=true\n') # disposable test only; user already authorized native test
(server/'user_jvm_args.txt').write_text('-Xms768M\n-Xmx3G\n-XX:ActiveProcessorCount=4\n')
world='qa-world0334-'+uuid.uuid4().hex
props=server/'server.properties'
current=props.read_text()
settings={'server-ip':'127.0.0.1','server-port':'29734','level-name':world,'level-seed':'19305','online-mode':'false','view-distance':'3','simulation-distance':'3'}
props.write_text('\n'.join(s for s in current.splitlines() if s.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
for name,marker in [('worldDirectorQA','WORLD DIRECTOR FORGE PASS'),('worldExploreQA','WORLD EXPLORE FORGE PASS')]:
 with (evidence/(name+'.log')).open('w') as out:
  p=subprocess.Popen(['java','-Disekai.'+name+'=true','-Disekai.worldRestartQA=true','@user_jvm_args.txt','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,stdin=subprocess.PIPE,text=True,bufsize=1)
  timed=threading.Timer(480,p.kill);timed.start()
  found=False;failed=False;saved=False
  try:
   for line in p.stdout:
    out.write(line);out.flush()
    if 'All dimensions are saved' in line:saved=True
    if 'FORGE FAIL' in line or 'AssertionError' in line or 'Crash report saved to' in line:failed=True
    if not found and (marker in line or failed):
     found=marker in line
     if p.poll() is None:p.stdin.write('stop\n');p.stdin.flush()
   code=p.wait()
   assert found and not failed and saved and code==0,(name,code,found,failed,saved)
  finally:
   timed.cancel()
   if p.poll() is None:p.kill()
 print(marker,flush=True)
