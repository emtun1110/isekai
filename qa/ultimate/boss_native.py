"""Real Forge server regression in the isolated QA workflow; synthetic actor only."""
from pathlib import Path as P
import os, subprocess as sp, time, zipfile, shutil
assert os.environ.get('GITHUB_ACTIONS')=='true'
assert os.environ.get('GITHUB_REF')=='refs/heads/qa/ultimate-major-0.3.49'
root=P(__file__).resolve().parents[2]
server=(root/'work/qa/Server').resolve()
client=(root/'work/client').resolve()
candidate=root/'work/exact.jar'
mods=server/'mods'
jar=mods/('Isekai-'+os.environ['ISEKAI_QA_BASE']+'.jar')
assert candidate.read_bytes()==jar.read_bytes()
world=server/'UltimateBossProbe'
assert not world.exists()
source=root/'work/boss-source';source.mkdir()
classes=root/'work/boss-classes';classes.mkdir()
evidence=root/'work/evidence';evidence.mkdir()
fixture=(root/'v2/tests/tower/BossRecovery0331ForgeCheck.java').read_text()
anchor='   for(long t=100;t<=160;t+=20)'
assert fixture.count(anchor)==1
fixture=fixture.replace(anchor,'''   // Accumulate three stalled samples, then legitimately cast. A new
   // warning is forbidden until three fresh pursuit samples are observed.
   for(long t=20;t<=80;t+=20)state.pursue(r,boss,life,p,t);
   life.cast=1;state.pursue(r,boss,life,p,81);life.cast=-1;
'''+anchor)
probe=source/'BossRecovery0331ForgeCheck.java';probe.write_text(fixture)
forge=server/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-server.jar'
assert forge.is_file()
libs=[candidate,forge]+[p for d in (server/'libraries',client/'libraries',mods,client/'overrides/mods',root/'work/deps') for p in sorted(d.rglob('*.jar')) if 'isekai-' not in p.name.lower() and not any(x in p.name for x in ('-slim','-extra','installertools'))]
sp.run(['java','-jar',str(root/'work/ecj.jar'),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,libs)),'-d',str(classes),str(probe)],check=True)
with zipfile.ZipFile(jar,'a',zipfile.ZIP_DEFLATED) as z:
 for f in classes.rglob('*.class'):
  name=f.relative_to(classes).as_posix()
  assert name not in z.namelist()
  z.write(f,name)
for f in (root/'work/deps').glob('*.jar'):
 if not (mods/f.name).exists():shutil.copy2(f,mods/f.name)
(server/'eula.txt').write_text('eula=true\n')
(server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=29649\nlevel-name=UltimateBossProbe\nlevel-seed=19305\nlevel-type=minecraft:flat\nonline-mode=false\nview-distance=5\nsimulation-distance=5\n')
log=root/'work/boss-native.log'
marker='BOSS RECOVERY 0331 FORGE PASS'
fail=('BOSS RECOVERY 0331 FORGE FAIL','AssertionError','Exception in server tick loop','Crash report saved to')
with log.open('w') as out:
 p=sp.Popen(['java','-Xmx3G','-XX:ActiveProcessorCount=3','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,stdin=sp.PIPE,stdout=out,stderr=sp.STDOUT,text=True)
try:
 start=time.monotonic()
 while time.monotonic()-start<480 and p.poll() is None:
  s=log.read_text(errors='replace')
  if any(x in s for x in fail):raise AssertionError('boss fixture failed')
  if marker in s and 'Done (' in s:
   p.stdin.write('stop\n');p.stdin.flush()
   assert p.wait(timeout=150)==0
   s=log.read_text(errors='replace')
   assert 'All dimensions are saved' in s and not any(x in s for x in fail)
   result='BOSS NATIVE PAUSE + ORIGINAL RECOVERY PASS (synthetic actor, no FPS/MSPT claim)'
   print(result,flush=True)
   (evidence/'boss.txt').write_text(result+'\n')
   break
  time.sleep(2)
 else:raise AssertionError('isolated boss runtime did not complete')
finally:
 if p.poll() is None:
  p.terminate()
  try:p.wait(timeout=15)
  except sp.TimeoutExpired:p.kill();p.wait()
 s=log.read_text(errors='replace')
 print('\n'.join(x[-200:] for x in s.splitlines() if any(y in x for y in (*fail,marker)))[-2000:],flush=True)
