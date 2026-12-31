"""Boot disposable Forge server and require actual native kill assertions."""
from pathlib import Path
import os, sys, subprocess, uuid, shutil, threading, time
server,qa,logs=map(lambda p:Path(p).resolve(),sys.argv[1:4])
logs.mkdir(parents=True,exist_ok=True); mods=server/'mods'
assert (mods/'Isekai-0.3.52.jar').is_file()
shutil.copy2(qa,mods/'Isekai-0.3.52.jar')
world='mobxp-qa-'+uuid.uuid4().hex
props=server/'server.properties'
settings={'server-ip':'127.0.0.1','server-port':'29652','level-name':world,'level-seed':'19305','online-mode':'false','view-distance':'3','simulation-distance':'3'}
props.write_text('\n'.join(x for x in props.read_text().splitlines() if x.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
(server/'eula.txt').write_text('eula=true\n')
(server/'user_jvm_args.txt').write_text('-Xms768M\n-Xmx4G\n')
log=logs/'forge.log';p=subprocess.Popen(['java','@user_jvm_args.txt','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,bufsize=1)
timer=threading.Timer(420,lambda:p.kill() if p.poll() is None else None);timer.start()
passed=False
try:
 with log.open('w') as f:
  for line in p.stdout:
   f.write(line);f.flush()
   if 'MOB XP NATIVE PASS' in line or 'MOB XP NATIVE FAIL' in line:
    print(line.rstrip(),flush=True);passed='MOB XP NATIVE PASS' in line
    if p.poll() is None:p.stdin.write('stop\n');p.stdin.flush()
 code=p.wait()
 content=log.read_text(errors='replace')
 assert passed and code==0 and 'TOWER3 BOSS FORGE PASS' in content and 'TOWER3 ROLE FORGE PASS' in content and 'TOWER PROGRESSION NATIVE PASS' in content and 'TOWER XP NATIVE PASS' in content and 'BOSS PARTY NATIVE PASS' in content and 'WILD RANDOM NATIVE PASS' in content and 'XP CAP OVERFLOW NATIVE PASS' in content and 'All dimensions are saved' in content,(passed,code)
 for marker in ('TOWER3 BOSS FORGE PASS','TOWER3 ROLE FORGE PASS','TOWER PROGRESSION NATIVE PASS','TOWER XP NATIVE PASS','BOSS PARTY NATIVE PASS','WILD RANDOM NATIVE PASS','XP CAP OVERFLOW NATIVE PASS'):
  print(next(x for x in content.splitlines() if marker in x),flush=True)
finally:
 timer.cancel()
 if p.poll() is None:p.kill()
