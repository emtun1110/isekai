"""Run fixtures on an explicitly disposable server with an already generated world."""
from pathlib import Path
import sys,subprocess,time
server,log=map(lambda p:Path(p).resolve(),sys.argv[1:3])
props=(server/'server.properties').read_text()
assert 'server-ip=127.0.0.1' in props and 'online-mode=false' in props and 'level-name=identity-qa' in props
markers=['GEAR IDENTITY 0331 FORGE PASS','GEAR FREE CAST FORGE PASS','STAFF MAGIC FORGE PASS','BOSS RECOVERY 0331 FORGE PASS']
p=subprocess.Popen(['java','-Xms512m','-Xmx2600m','-XX:ActiveProcessorCount=3','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,bufsize=1)
found=set();failed=False;stopping=False
try:
 with log.open('w') as f:
  for line in p.stdout:
   f.write(line);f.flush()
   for marker in markers:
    if marker in line:found.add(marker);print(marker,flush=True)
   if ('FORGE FAIL' in line or 'AssertionError' in line or 'Crash report saved' in line) and not failed:
    failed=True;print(line.strip(),flush=True)
   if (len(found)==len(markers) or failed) and not stopping:
    stopping=True
    try:p.stdin.write('stop\n');p.stdin.flush()
    except BrokenPipeError:pass
  code=p.wait()
finally:
 if p.poll() is None:p.kill()
print('QA exit',code,'markers',len(found),'of',len(markers),flush=True)
assert code==0 and not failed and len(found)==len(markers)
