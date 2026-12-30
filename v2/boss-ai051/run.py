"""Boot disposable Forge server and require actual native boss recovery assertions."""
from pathlib import Path
import os, sys, subprocess, uuid, shutil, threading, time
server,qa,logs=map(lambda p:Path(p).resolve(),sys.argv[1:4])
logs.mkdir(parents=True,exist_ok=True); mods=server/'mods'
assert (mods/'Isekai-0.3.50.jar').is_file()
shutil.copy2(qa,mods/'Isekai-0.3.50.jar')
world='boss-ai-qa-'+uuid.uuid4().hex
props=server/'server.properties'
settings={'server-ip':'127.0.0.1','server-port':'29652','level-name':world,'level-seed':'19305','online-mode':'false','view-distance':'3','simulation-distance':'3'}
props.write_text('\n'.join(x for x in props.read_text().splitlines() if x.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
(server/'eula.txt').write_text('eula=true\n')
(server/'user_jvm_args.txt').write_text('-Xms768M\n-Xmx4G\n')
log=logs/'forge.log';p=subprocess.Popen(['java','@user_jvm_args.txt','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,bufsize=1)
timer=threading.Timer(420,lambda:p.kill() if p.poll() is None else None);timer.start()
markers=('BOSS RECOVERY 0331 FORGE PASS','TOWER3 BOSS FORGE PASS','TOWER3 ROLE FORGE PASS')
seen=set()
stopping=False
try:
 with log.open('w') as f:
  for line in p.stdout:
   f.write(line);f.flush()
   for marker in markers:
    if marker in line:
     seen.add(marker);print(line.rstrip(),flush=True)
   if not stopping and (len(seen)==len(markers) or 'BOSS RECOVERY 0331 FORGE FAIL' in line or 'TOWER3 BOSS FORGE FAIL' in line):
    if p.poll() is None:p.stdin.write('stop\n');p.stdin.flush()
    stopping=True
 code=p.wait()
 content=log.read_text(errors='replace')
 assert len(seen)==len(markers) and code==0 and 'All dimensions are saved' in content and 'BOSS RECOVERY 0331 FORGE FAIL' not in content and 'TOWER3 BOSS FORGE FAIL' not in content,(seen,code)
finally:
 timer.cancel()
 if p.poll() is None:p.kill()
