"""Real Forge regression on disposable 0.3.30 -> 0.3.32 test worlds."""
import sys,zipfile,os,subprocess,threading,shutil,uuid,tempfile,time
from pathlib import Path
root=Path(__file__).resolve().parents[2]
candidate,server,client,ecj,logs,deps=map(lambda s:Path(s).resolve(),sys.argv[1:7])
import json,hashlib
external=json.loads((root/"v2/gear0328/dependencies.json").read_text())
for entry in external: assert hashlib.sha256((deps/entry["name"]).read_bytes()).hexdigest()==entry["sha256"]
mods=server/'mods';old=mods/('Isekai-'+os.environ.get('ISEKAI_QA_BASE','0.3.30')+'.jar');target=mods/'Isekai-0.3.32.jar'
assert old.is_file() and not target.exists()
logs.mkdir(parents=True,exist_ok=True)
forge=server/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-server.jar'
libraries=[forge]+[deps/e['name'] for e in external]+[p for d in (server/'libraries',client/'libraries',mods,client/'overrides/mods') for p in sorted(d.rglob('*.jar')) if 'isekai-' not in p.name.lower() and not any(x in p.name for x in ('-slim','-extra','installertools'))]
world='audit0326-'+uuid.uuid4().hex
properties=server/'server.properties';original=properties.read_bytes()
jvm=server/'user_jvm_args.txt';originalJvm=jvm.read_bytes()
def settings(suffix):
 settings={'server-ip':'127.0.0.1','server-port':'29652','level-name':world+'-'+suffix,'level-seed':'19305','online-mode':'false','view-distance':'3','simulation-distance':'3'}
 properties.write_text('\n'.join(s for s in original.decode().splitlines() if s.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
def compile(dest,base,files):
 dest.mkdir()
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,[base,*libraries])),'-d',str(dest),*map(str,files)],check=True)
def overlay(base,dest,classes):
 shutil.copy2(base,dest)
 with zipfile.ZipFile(dest,'a',zipfile.ZIP_DEFLATED) as z:
  for f in classes.rglob('*.class'):z.write(f,f.relative_to(classes).as_posix())
def boot(label,env,markers):
 # Only retry an evidenced pre-start stall. Restore an exact snapshot of the
 # disposable test world between attempts. Never retry failed assertions,
 # crashes, or a stall after server startup/QA begins.
 level=next(s.split('=',1)[1] for s in properties.read_text().splitlines() if s.startswith('level-name='))
 assert level.startswith(world+'-') and '/' not in level and '\\' not in level
 folder=server/level
 with tempfile.TemporaryDirectory(prefix='boot-snapshot-',dir=logs.parent) as snapshot:
  backup=Path(snapshot)/'world'
  if folder.exists():shutil.copytree(folder,backup)
  for attempt in range(1,4):
   success,preboot=boot_once(label,env,markers,attempt)
   if success:return
   if not preboot or attempt==3:raise AssertionError((label,'startup retry exhausted' if preboot else 'actual test failed'))
   print('AUDIT0326 PRE-START STALL RETRY',label,attempt,'thread dump preserved',flush=True)
   if folder.exists():shutil.rmtree(folder)
   if backup.exists():shutil.copytree(backup,folder)
def boot_once(label,env,markers,attempt):
 path=logs/(label+('.startup-retry-'+str(attempt) if attempt>1 else '')+'.log')
 p=subprocess.Popen(['java','@user_jvm_args.txt','@libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt','nogui'],cwd=server,env=dict(os.environ,**env),stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,bufsize=1)
 seen=set();stop=False;preboot_timeout=False;last=[time.monotonic()];ended=threading.Event()
 def dump():
  with (logs/(path.stem+'.threads.txt')).open('a') as out:
   print('JVM thread dump for',label,'attempt',attempt,flush=True,file=out)
   try:subprocess.run(['jcmd',str(p.pid),'Thread.print','-l'],stdout=out,stderr=subprocess.STDOUT,timeout=12,check=False)
   except (OSError,subprocess.TimeoutExpired) as exc:print(str(exc),file=out)
 def monitor():
  nonlocal preboot_timeout
  start=time.monotonic();dumped=False
  while not ended.wait(3) and p.poll() is None:
   idle=time.monotonic()-last[0]
   if idle>=65 and not dumped:
    dump();dumped=True
   if ('Done (' not in seen and not (seen & set(markers)) and idle>=100) or time.monotonic()-start>=420:
    preboot_timeout='Done (' not in seen and not (seen & set(markers))
    if not dumped:dump()
    if p.poll() is None:p.kill()
    return
 guard=threading.Thread(target=monitor,daemon=True);guard.start()
 try:
  with path.open('w') as f:
   for line in p.stdout:
    f.write(line);f.flush();last[0]=time.monotonic()
    for marker in ['Done (',*markers]:
     if marker in line:seen.add(marker)
    if not stop and len(seen)==len(markers)+1:
     if p.poll() is None:p.stdin.write('stop\n');p.stdin.flush()
     stop=True
    if not stop and ('AssertionError' in line or 'FORGE FAIL' in line or 'MIGRATION FAIL' in line or 'LEGACY MAIL FAIL' in line or 'RESTART FAIL' in line):
     if p.poll() is None:p.stdin.write('stop\n');p.stdin.flush()
     stop=True
  code=p.wait()
  content=path.read_text(errors='replace')
  failures=['FORGE FAIL','MIGRATION FAIL','RESTART FAIL','AssertionError','LEGACY MAIL FAIL','Crash report saved to','Exception in server tick loop']
  invalid=any(x in content for x in failures)
  success=code==0 and not invalid and all(m in content for m in [*markers,'All dimensions are saved'])
  if success:
   print('AUDIT0326 NATIVE',label,'PASS attempt',attempt,flush=True);return True,False
  if preboot_timeout and not invalid:
   print('AUDIT0326 WATCHDOG PRE-START',label,'attempt',attempt,'exit',code,flush=True);return False,True
  raise AssertionError((label,code,[m for m in markers if m not in content]))
 finally:
  ended.set()
  if p.poll() is None:p.kill()
  guard.join(timeout=15)
def files(names):
 return [root/'v2/tests'/(n+'.java') for n in names.split()]
migration=[root/'v2/audit0326/Audit0326Migration.java',*files('TreasureRestartForgeCheck Gift3RestartCheck')]
reg='PartyJobForgeCheck ShadowMarkForgeCheck ShadowDashForgeCheck JobSkillsForgeCheck CareerCombatForgeCheck Upgrade222Evolution GearNormalForgeCheck GearCooldownForgeCheck GearSkillDistinctForgeCheck GearOrdinaryHandForgeCheck CombatBalance0326ForgeCheck GearFreeCastForgeCheck GearOrdinaryFxForgeCheck GearReleaseSoundForgeCheck WildRangedForgeCheck WildRangedForgeCheckExpanded TowerManaForgeCheck AppraisalForgeCheck AppraisalRecoveryForgeCheck AppraisalShopForgeCheck AppraisalTypedForgeCheck ConversionForgeCheck CuttingEconomyForgeCheck DailyShop341Check GearAffixForgeCheck GearAffixForgeCheckSpecial GearCraftingForgeCheck GearCuttingForgeCheck GearFusionForgeCheck GearPreservationForgeCheck GearStationsForgeCheck TowerIdentity0320ForgeCheck TreasureNativeForgeCheck TreasureServerForgeCheck TreasureTowerForgeCheck TreasureQuestForgeCheck TreasureDropsForgeCheck Gift3ForgeCheck Gift3LegacyPendingCheck Treasure0326GroupForgeCheck Treasure0326ReplayForgeCheck LegacyMail0326Check OreProvenanceForgeCheck LegacyCrate0328ForgeCheck'
markers=['PARTY JOB UNIQUENESS FORGE PASS','SHADOW MARK FORGE PASS','SHADOW DASH FORGE PASS','JOB SKILLS FORGE PASS','CAREER 31 KITS 310 REAL CASTS PASS','CAREER FREE CAST FORGE PASS','GEAR NORMAL LAUNCH FORGE PASS','GEAR COOLDOWN FORGE PASS','GEAR SKILL DISTINCT FORGE PASS','GEAR ORDINARY HAND FORGE PASS','COMBAT BALANCE 0326 FORGE PASS','GEAR DURABILITY FORGE PASS','GEAR FREE CAST FORGE PASS','GEAR ORDINARY FX FORGE PASS','GEAR ACTUAL HIT FX FORGE PASS','GEAR RELEASE SOUND FORGE PASS','AUDIT0326 ADDITIONAL FORGE PASS','WILD EXPANDED FORGE PASS','DAILY341 PASS','TOWER MANA FORGE PASS','APPRAISAL FORGE TRANSACTION PASS','APPRAISAL RECOVERY FORGE PASS','APPRAISAL SHOP FORGE PASS','APPRAISAL TYPED FORGE PASS','CONVERSION ECONOMY FORGE PASS','GEAR AFFIX FORGE PASS','SPECIAL NATIVE PROJECTILE FORGE PASS','SPECIAL NATIVE DAMAGE FORGE PASS','GEAR CRAFT PRESERVATION FORGE PASS','GEAR CUTTING PRESERVATION FORGE PASS','GEAR FUSION PRESERVATION FORGE PASS','GEAR PRESERVATION FORGE PASS','TREASURE NATIVE ITEMS FORGE PASS','TREASURE SERVER FORGE PASS','TREASURE TOWER FORGE PASS','TREASURE QUEST FORGE PASS','TREASURE DROPS FORGE PASS','GIFT3 FORGE PASS','GIFT3 LEGACY PENDING PASS','TREASURE 0326 GROUP FORGE PASS','TREASURE 0326 REPLAY FORGE PASS','AUDIT LEGACY MAIL PASS hidden=0 exact=48 Roman=48 recipeIndex=0','ORE PROVENANCE FORGE PASS write','LEGACY CRATE SERVER PASS']
if os.environ.get('ISEKAI_COSMETIC_QA')=='1':
 reg+=' CosmeticServerForgeCheck'
 markers+=['COSMETIC SERVER FORGE PASS']
pure='Treasure0326Check TreasureConfigCheck TreasureLedgerCheck TreasureSourceCheck TreasureGiftCheck TreasureRulesCheck TreasureLayoutCheck CombatBalance0326Check GearSkill0328Check GearOrdinaryInputCheck OrbitCatalog0328Check AppraisalMathCheck GearCatalogCheck GearVfxPlanCheck GearVfxRobustCheck CareerMesh0329Check CinematicGear0329Check GearNormalAimCheck GearOrdinaryFxCheck GearImpactVisualCheck'
with tempfile.TemporaryDirectory() as tmp:
 d=Path(tmp);base=d/'official.jar';shutil.copy2(old,base)
 oldqa=d/'oldqa';compile(oldqa,base,migration)
 q=d/'candidateqa';compile(q,candidate,migration)
 tests=d/'reg';compile(tests,candidate,files(reg+' StaffMagicForgeCheck GearIdentity0331ForgeCheck')+[root/'v2/tests/tower/BossRecovery0331ForgeCheck.java',root/'v2/tests/tree/SkillTreeSummaryForgeCheck.java']+[root/'v2/celestial/NativeCombatForgeCheck.java',root/'v2/celestial/Audit.java',root/'v2/audit0326/Audit0326AdditionalForgeCheck.java',root/'v2/gear0328/Additional0328ForgeCheck.java'])
 pure+=' CinematicIdentity0331Check CombatVisualBudget0331Check StaffSpellCheck GearBalance0331Check GearIdentity0331Check BossRecovery0331Check BossPose0331Check PlayerCombatAudio0331Check'
 pureqa=d/'pure';compile(pureqa,candidate,files(pure)+[root/'v2/tests/tower/TowerDiversityCheck.java'])
 for n in pure.split()+['TowerDiversityCheck']:subprocess.run(['java','-cp',os.pathsep.join(map(str,[pureqa,candidate,*libraries])),'vn.isekai.'+n],check=True)
 (server/'eula.txt').write_text('eula=true\n');jvm.write_text('-Xms768M\n-Xmx3G\n-XX:ActiveProcessorCount=4\n')
 try:
  for entry in external:
   assert not (mods/entry['name']).exists()
   shutil.copy2(deps/entry['name'],mods/entry['name'])
  settings('migration')
  overlay(base,old,oldqa)
  boot('migration-write',{'AUDIT_0326_MIGRATION':'write','ISEKAI_GIFT_PHASE':'write','ISEKAI_TREASURE_PHASE':'write'},['AUDIT0326 MIGRATION WRITE PASS','GIFT3 RESTART WRITE PASS','TREASURE RESTART WRITE PASS'])
  old.unlink()
  for phase in ('read','recheck'):
   overlay(candidate,target,q)
   boot('migration-'+phase,{'AUDIT_0326_MIGRATION':phase,'ISEKAI_GIFT_PHASE':phase,'ISEKAI_TREASURE_PHASE':phase},['AUDIT0326 MIGRATION '+phase.upper()+' PASS','GIFT3 RESTART '+phase.upper()+' PASS','TREASURE RESTART '+phase.upper()+' PASS'])
  markers+=['STAFF MAGIC FORGE PASS','GEAR IDENTITY 0331 FORGE PASS','BOSS RECOVERY 0331 FORGE PASS','SKILL TREE SUMMARY NATIVE FORGE PASS']
  settings('regression')
  overlay(candidate,target,tests)
  boot('regression',{'ISEKAI_ORE_QA':'write','ISEKAI_STAGE3':'legacy-mail0326'},markers)
  subprocess.run([sys.executable,str(root/'v2/celestial/verify.py'),str(server)],check=True)
  # Reopen only ore QA on same world; don't rerun unrelated fixtures against persisted synthetic wallets.
  ore=d/'ore';compile(ore,candidate,files('OreProvenanceForgeCheck'))
  overlay(candidate,target,ore)
  boot('ore-read',{'ISEKAI_ORE_QA':'read'},['ORE PROVENANCE FORGE PASS read'])
  tower=d/'tower';compile(tower,candidate,[root/'v2/tests/tower/TowerDiversityForgeCheck.java'])
  settings('tower');overlay(candidate,target,tower)
  boot('tower-high-depth',{},['TOWER ENDLESS CADENCE 0326 FORGE PASS','TOWER DIVERSITY FORGE PASS'])
  reconnect=d/'reconnect';compile(reconnect,candidate,[root/'v2/tests/tower/TowerReconnectForgeCheck.java'])
  settings('boss-reconnect');overlay(candidate,target,reconnect)
  oldargs=jvm.read_bytes()
  try:
   jvm.write_bytes(oldargs+b'-Disekai.reconnectQA=true\n')
   boot('boss-reconnect',{},['TOWER RECONNECT FORGE PASS'])
  finally:jvm.write_bytes(oldargs)
  defeat=d/'defeat';compile(defeat,candidate,[root/'v2/tests/tower/TowerDefeatLogoutForgeCheck.java'])
  # Reopen the disposable boss world so the defeat/logout test also exercises startup cleanup.
  overlay(candidate,target,defeat)
  oldargs=jvm.read_bytes()
  try:
   jvm.write_bytes(oldargs+b'-Disekai.defeatLogoutQA=fixed\n')
   boot('boss-defeat-logout',{},['DEFEAT LOGOUT FORGE PASS'])
  finally:jvm.write_bytes(oldargs)
  mutant=d/'mutant';compile(mutant,candidate,[root/'v2/gear0328/Mutants0328ForgeCheck.java',root/'v2/gear0328/Mutants0328Check.java'])
  settings('mutants');overlay(candidate,target,mutant)
  boot('mutants',{},['MUTANTS0328 FULL FORGE PASS'])
 finally:
  target.unlink(missing_ok=True);shutil.copy2(base,old);properties.write_bytes(original);jvm.write_bytes(originalJvm)
  for entry in external:(mods/entry['name']).unlink(missing_ok=True)
 print('ISEKAI0330 FULL FORGE REGRESSION PASS')
