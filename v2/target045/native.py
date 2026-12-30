from pathlib import Path as P
import os,sys,subprocess as sp,zipfile,threading,uuid
server=P('work/qa/Server').resolve();jar=server/'mods/Isekai-0.3.44.jar'
libs=P('work/client/libraries').resolve();forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
cp=os.pathsep.join(map(str,[jar,forge,*[x for x in libs.rglob('*.jar') if not any(t in x.name for t in ('-slim','-extra','installertools'))]]))
sp.run(['javac','-proc:none','-cp',cp,'-d','work/targetcheck','v2/target045/TowerTargetGuardCheck.java'],check=True)
with zipfile.ZipFile(jar,'a') as z:
 for f in P('work/targetcheck').rglob('*.class'):z.write(f,f.relative_to('work/targetcheck').as_posix())
(server/'eula.txt').write_text('eula=true\n')
(server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=29652\nlevel-name=TargetQA\nlevel-type=minecraft:flat\nlevel-seed=19305\nonline-mode=false\nview-distance=3\nsimulation-distance=3\n')
out=P('work/evidence');out.mkdir()
p=sp.Popen(['java','-Xms512M','-Xmx3G','-XX:ActiveProcessorCount=3','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,stdin=sp.PIPE,stdout=sp.PIPE,stderr=sp.STDOUT,text=True,bufsize=1)
timer=threading.Timer(420,lambda:p.kill() if p.poll() is None else None);timer.start()
passed=False
try:
 with (out/'target.log').open('w') as f:
  for line in p.stdout:
   f.write(line);f.flush()
   if 'TOWER PIGLIN BRUTE START ATTACKING NULL TARGET PASS' in line:print(line.strip(),flush=True)
   if 'TOWER PROTECTION AND NORMAL AI PASS' in line or 'TOWER TARGET GUARD FAIL' in line:
    print(line.strip(),flush=True);passed='PASS' in line
    if p.poll() is None:p.stdin.write('stop\n');p.stdin.flush()
 code=p.wait()
 if not passed or code!=0:
  print('\n'.join((out/'target.log').read_text(errors='replace').splitlines()[-150:]),flush=True)
  raise AssertionError((passed,code))
finally:
 timer.cancel()
 if p.poll() is None:p.kill()
