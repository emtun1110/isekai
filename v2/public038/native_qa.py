from pathlib import Path
import subprocess,sys,time
s,log=map(lambda p:Path(p).resolve(),sys.argv[1:3])
assert not (s/'world').exists()
p=s/'server.properties'
settings={'server-ip':'127.0.0.1','server-port':'29649','online-mode':'false','white-list':'false','enforce-whitelist':'false','enforce-secure-profile':'false','level-name':'world','level-type':'minecraft:flat','generate-structures':'false','gamemode':'creative','view-distance':'3','simulation-distance':'3','difficulty':'peaceful'}
p.write_text('\n'.join(row for row in p.read_text().splitlines() if row.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
(s/'eula.txt').write_text('eula=true\n');(s/'user_jvm_args.txt').write_text('-Xms768M\n-Xmx3G\n-XX:ActiveProcessorCount=3\n')
assert not (s/'config/isekai-cosmetics-private.tsv').exists()
with log.open('w') as f:
 proc=subprocess.Popen(['java','-Disekai.approvedCatDadQA=true','@user_jvm_args.txt','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=s,stdin=subprocess.PIPE,stdout=f,stderr=subprocess.STDOUT,text=True)
 try:
  deadline=time.monotonic()+600
  while time.monotonic()<deadline:
   data=log.read_text(errors='replace')
   if 'NATIVE YSM FIXTURE FAIL' in data or proc.poll() is not None:raise AssertionError(data[-5000:])
   if 'NATIVE YSM FIXTURE PASS' in data:break
   time.sleep(2)
  else:raise TimeoutError(log.read_text(errors='replace')[-4000:])
  proc.stdin.write('stop\n');proc.stdin.flush();assert proc.wait(timeout=90)==0
  print('NATIVE HEADLESS YSM PURCHASE/EQUIP/RESET PASS (not visual client)')
 finally:
  if proc.poll() is None:proc.terminate()
