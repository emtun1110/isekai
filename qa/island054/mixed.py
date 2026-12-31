"""A single disposable server stays up while graphical clients rejoin the same world."""
from pathlib import Path as P
import os
assert os.environ['GITHUB_REF']=='refs/heads/qa/ultimate-054-island-review'
assert os.environ['GITHUB_ACTIONS']=='true'
source=P('checks/live.py').read_text().split('\ntry:\n sv=boot')[0]
assert "def connect(" in source and "def stop(" in source
source=source.replace('0.3.41','0.3.54').replace("'checks/Observe.java'","'qa/island054/Mixed.java','checks/Observe.java'")
source=source.replace("['java','-Xmx3G'","['java','-Disekai.mixed054=true','-Xlog:gc:file=mixed-gc.log','-Xmx3G'")
source=source.replace("235,'login '","450,'login '")
exec(compile(source,'checks/live.py','exec'))
assert not (server/'Sample').exists()
with zipfile.ZipFile(server/'mods'/jar.name,'a') as z:z.write('work/classes/vn/isekai/Mixed.class','vn/isekai/Mixed.class')
(server/'config/isekai-cosmetics-authorized.tsv').write_text('C005\tmisc/2_steve\thttps://example.test/fixture\n')
(server/'defaultconfigs/yes_steve_model-server.toml').write_text('DefaultModelId = "default"\nDefaultModelTexture = "default"\nCanSwitchModel = false\nClientNotDisplayModels = []\n')
for mod in (game/'mods').glob('ysm-*.jar'):mod.unlink() # server-owned fixture only
try:
 sv=boot('server')
 cmd('difficulty normal')
 cmd('gamerule doDaylightCycle false')
 cmd('time set noon')
 client=connect(0,'initial')
 start=time.monotonic()
 cycle=0
 while True:
  (server/('cycle-'+str(cycle))).touch()
  def complete():
   lines=log('server')
   assert not any(msg in lines for msg in ('AssertionError','Exception in server tick loop','Crash report saved to'))
   return 'MIX DONE '+str(cycle)+' ' in lines
  waitfor(complete,600,'mixed cycle '+str(cycle),(sv,client))
  print([x for x in log('server').splitlines() if 'MIX DONE' in x][-1],flush=True)
  cmd('save-all flush')
  time.sleep(5)
  client.terminate();client.wait(timeout=45)
  cycle+=1
  waitfor(lambda:log('server').count('ShieldQA left the game')>=cycle,90,'logout',(sv,))
  if time.monotonic()-start>=14400:break
  client=connect(0,'join'+str(cycle))
 stop()
 assert 'All dimensions are saved' in log('server') and cycle>=12
 samples=[x.split('->')[-1].split('(')[0] for x in (server/'mixed-gc.log').read_text().splitlines() if '->' in x]
 assert samples
 print('MIXED PASS cycles',cycle,'seconds',int(time.monotonic()-start),'post-GC samples',samples[::max(1,len(samples)//20)])
finally:
 for p in reversed(procs):
  if p.poll() is None:p.terminate()
 for p in reversed(procs):
  try:p.wait(timeout=20)
  except sp.TimeoutExpired:p.kill();p.wait()
 for name in ('server',files[-1]):
  print([line[:190] for line in log(name).splitlines() if any(x in line for x in ('MIX ','AssertionError','Caused by:','Exception in server tick loop'))][-10:])
