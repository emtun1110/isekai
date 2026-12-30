"""Real Forge purchase regression; synthetic actors and official bundled YSM fixture only."""
from pathlib import Path as P
import os, subprocess as sp, time, zipfile, shutil
assert os.environ.get('GITHUB_ACTIONS')=='true'
assert os.environ.get('GITHUB_REF')=='refs/heads/qa/ultimate-major-0.3.49'
root=P(__file__).resolve().parents[3]
server=(root/'work/qa/Server').resolve()
client=(root/'work/client').resolve()
candidate=root/'work/exact.jar'
mods=server/'mods'
jar=mods/('Isekai-'+os.environ['ISEKAI_QA_BASE']+'.jar')
assert candidate.read_bytes()==jar.read_bytes()
world=server/'UltimatePurchaseProbe'
assert not world.exists()
source=root/'work/purchase-source';source.mkdir()
classes=root/'work/purchase-classes';classes.mkdir()
evidence=root/'work/evidence';evidence.mkdir()
probe=root/'qa/ultimate/purchase/NativeQueueProbe.java'
sp.run(['python',str(root/'v2/world0334/fetch_ysm.py'),str(root/'work/deps')],check=True)
forge=server/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-server.jar'
assert forge.is_file()
libs=[candidate,forge]+[p for d in (server/'libraries',client/'libraries',mods,client/'overrides/mods',root/'work/deps') for p in sorted(d.rglob('*.jar')) if 'isekai-' not in p.name.lower() and not any(x in p.name for x in ('-slim','-extra','installertools'))]
# Only in this disposable native fixture, observe the same buy call before
# the next server event can add unrelated passive RPG income. The candidate
# jar remains immutable; this injected QA class is never distributed.
net=(root/'v2/hud/PactCosmeticNet.java').read_text()
needle='result=PactCosmeticServer.buy(job.player(),ticket.index(),ticket.nonce());'
assert net.count(needle)==1
net=net.replace(needle,'''{
    var before=new Journey(PactGift3.wallet(job.player())).coin();
    result=PactCosmeticServer.buy(job.player(),ticket.index(),ticket.nonce());
    try{NativeQueueProbe.observed(job.player(),before,result);}catch(Exception ex){throw new AssertionError(ex);}
   }''')
wrapped=source/'PactCosmeticNet.java';wrapped.write_text(net)
sp.run(['java','-jar',str(root/'work/ecj.jar'),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,libs)),'-d',str(classes),str(probe),str(wrapped)],check=True)
overlay={f.relative_to(classes).as_posix():f.read_bytes() for f in classes.rglob('*.class')}
assert all(n.startswith(('vn/isekai/PactCosmeticNet','vn/isekai/NativeQueueProbe')) for n in overlay)
temp=jar.with_suffix('.fixture')
with zipfile.ZipFile(jar) as z,zipfile.ZipFile(temp,'w',zipfile.ZIP_DEFLATED) as dst:
 for info in z.infolist():dst.writestr(info,overlay.pop(info.filename) if info.filename in overlay else z.read(info.filename))
 for n,data in overlay.items():dst.writestr(n,data)
temp.replace(jar)
for f in (root/'work/deps').glob('*.jar'):
 if not (mods/f.name).exists():shutil.copy2(f,mods/f.name)
(server/'config').mkdir(exist_ok=True)
(server/'config/isekai-cosmetics-authorized.tsv').write_text('C005\tmisc/2_steve\thttps://example.test/fixture\n')
(server/'defaultconfigs').mkdir(exist_ok=True)
(server/'defaultconfigs/yes_steve_model-server.toml').write_text('DefaultModelId = "default"\nDefaultModelTexture = "default"\nCanSwitchModel = false\nClientNotDisplayModels = []\n')
(server/'eula.txt').write_text('eula=true\n')
(server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=29649\nlevel-name=UltimatePurchaseProbe\nlevel-seed=19305\nlevel-type=minecraft:flat\nonline-mode=false\nview-distance=5\nsimulation-distance=5\n')
fail=('NATIVE PURCHASE QUEUE FAIL','AssertionError','Exception in server tick loop','Crash report saved to')
def boot(phase,marker):
 log=root/f'work/purchase-{phase}.log'
 with log.open('w') as out:
  p=sp.Popen(['java','-Disekai.ultimatePurchaseQA='+phase,'-Xmx3G','-XX:ActiveProcessorCount=3','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,stdin=sp.PIPE,stdout=out,stderr=sp.STDOUT,text=True)
 try:
  start=time.monotonic()
  while time.monotonic()-start<480 and p.poll() is None:
   s=log.read_text(errors='replace')
   if any(x in s for x in fail):raise AssertionError('purchase fixture failed '+phase)
   if marker in s and 'Done (' in s:
    p.stdin.write('stop\n');p.stdin.flush()
    assert p.wait(timeout=150)==0
    s=log.read_text(errors='replace')
    assert 'All dimensions are saved' in s and not any(x in s for x in fail)
    assert ('NATIVE STORE WRITE PASS' if phase=='write' else 'NATIVE STORE RESTART PASS') in s
    if phase=='write':assert 'NATIVE COMPARE PASS' in s
    assert ('NATIVE APPRAISAL ORBIT WRITE PASS' if phase=='write' else 'NATIVE APPRAISAL ORBIT RESTART PASS') in s
    result=marker+' (synthetic users, no visual/human gameplay claim)'
    print(result,flush=True)
    (evidence/f'purchase-{phase}.txt').write_text(result+'\n')
    return
   time.sleep(2)
  raise AssertionError('isolated purchase runtime did not complete '+phase)
 finally:
  if p.poll() is None:
   p.terminate()
   try:p.wait(timeout=15)
   except sp.TimeoutExpired:p.kill();p.wait()
  s=log.read_text(errors='replace')
  print('\n'.join(x[-200:] for x in s.splitlines() if any(y in x for y in (*fail,marker,"NATIVE PURCHASE DEBUG","NATIVE STORE","NATIVE COMPARE","NATIVE APPRAISAL ORBIT","Player action receipt not verified","Store order requires reconciliation","Wallet save not verified")))[-2000:],flush=True)
boot('write','NATIVE PURCHASE QUEUE PASS')
boot('read','NATIVE PURCHASE RESTART PASS')
