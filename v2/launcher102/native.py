"""Run isolated tests against a copy of the staged mod, never touch release files."""
from pathlib import Path as P
from zipfile import ZipFile, ZIP_DEFLATED
import subprocess as sp, shutil, os
root=P('work/game56')
server=root/'Server'
jar=server/'mods/Isekai-0.3.56.jar'
src=root/'fixtures';src.mkdir()
q=P('v2/launcher102')
for name in 'JobSkillsForgeCheck PartyJobForgeCheck ShadowDashForgeCheck ShadowMarkForgeCheck ShadowUltimateForgeCheck TreasureTowerForgeCheck TreasureQuestForgeCheck TowerVictoryForgeCheck tower/Tower3BossForgeCheck tower/BossRecovery0331ForgeCheck PactBossPartyHpForgeCheck Upgrade222Evolution CareerCombatForgeCheck'.split():
 f=P('v2/tests',name+'.java')
 s=f.read_text()
 if name=='JobSkillsForgeCheck':
  s=s.replace('CareerCombatForgeCheck.run(server);','').replace('ShadowMarkForgeCheck.run(server);','')
 if name=='CareerCombatForgeCheck':
  s=s.replace('Pact.set(p,"career1.cd"+slot,0);','Pact.d(p).m_128356_("career1.cdms"+slot,0);Pact.set(p,"career1.cd"+slot,0);')
 (src/f.name).write_text(s)
shutil.copy(q/'Full56.java',src)
cp=os.pathsep.join(str(f) for d in ('libraries','mods') for f in (server/d).rglob('*.jar') if not any(k in f.name for k in ('slim','unpacked','installer','-client.jar')))
patched=next((server/"libraries/net/minecraftforge/forge").glob("*/forge-*-server.jar"))
cp=str(patched)+os.pathsep+cp
out=root/'classes'
sp.run(['java','-jar','work/ecj.jar','-proc:none','-nowarn','-17','-cp',cp,'-d',str(out),*map(str,src.glob('*.java'))],check=True)
with ZipFile(jar,'a',ZIP_DEFLATED) as z:
 for f in out.rglob('*.class'):
  n=f.relative_to(out).as_posix()
  assert n not in z.namelist()
  z.write(f,n)
(server/'eula.txt').write_text('eula=true\n')
(server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=25584\nmax-tick-time=-1\nlevel-type=minecraft\\:flat\ngenerator-settings={"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:stone","height":3}],"biome":"minecraft:plains"}\nview-distance=3\nsimulation-distance=3\n')
p=sp.Popen(['java','-Xmx5G','-XX:ActiveProcessorCount=4','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,stdin=sp.PIPE,stdout=sp.PIPE,stderr=sp.STDOUT,text=True)
log=[]
for line in p.stdout:
 log.append(line)
 if any(x in line for x in ['PASS','FAIL','AssertionError','AUDIT56','Done (','Exception','at vn.isekai']):print(line.strip()[:320],flush=True)
 if 'Done (' in line:print('save-all flush\nstop',file=p.stdin,flush=True)
text=''.join(log)
if p.wait()!=0:print(text[-3000:]);raise RuntimeError('Forge terminated')
for marker in ['AUDIT56 PASS combat','AUDIT56 PASS shadowMark','AUDIT56 PASS shadowDash','AUDIT56 PASS quests','CAREER 31 KITS 310 REAL CASTS PASS','CAREER FREE CAST FORGE PASS','JOB SKILLS FORGE PASS','SHADOW ULTIMATE 120T FORGE PASS','TOWER3 BOSS FORGE PASS','TOWER315 PASS','BOSS RECOVERY 0331 FORGE PASS','TREASURE QUEST FORGE PASS','TREASURE TOWER FORGE PASS','BOSS PARTY NATIVE PASS','All dimensions are saved']:
 assert marker in text,marker
assert 'FORGE FAIL' not in text and 'AUDIT56 FAIL' not in text
