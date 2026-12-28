"""Run a genuine 1.20.1 Forge client/server visual smoke, in isolated folders.

Usage under GitHub Ubuntu CI with Java 17, Xvfb and llvmpipe:
    python v2/celestial/shield_client_qa.py candidate.jar server client ecj.jar output
The server and client directories must contain installed Forge (setup_client.py),
the exact official v0.3.30 mods and no save/user data. The script does not fetch
Mojang asset objects, music or sound files; it provides an empty asset index.
A standalone client QA class is compiled into a test-only copy of the candidate.
"""
from pathlib import Path
import hashlib,json,os,re,shutil,subprocess,sys,time,uuid,zipfile,threading
HERE=Path(__file__).resolve().parent
VER='1.20.1-forge-47.4.28'
MC='1.20.1'
FORGE='1.20.1-47.4.28'

def allowed(record,features=None):
 rules=record.get('rules')
 if rules is None:return True
 result=False
 for rule in rules:
  osr=rule.get('os',{})
  if osr.get('name','linux')!='linux':continue
  if osr.get('arch') and not re.fullmatch(osr['arch'],'x86_64'):continue
  if osr.get('version'):continue
  if any((features or {}).get(k,False)!=v for k,v in rule.get('features',{}).items()):continue
  result=rule['action']=='allow'
 return result

def argv(args,variables,features):
 def expand(s):
  for k,v in variables.items():s=s.replace('${'+k+'}',str(v))
  if '${' in s:raise AssertionError('unresolved launcher variable '+s)
  return s
 result=[]
 for a in args:
  if isinstance(a,str):result.append(expand(a))
  elif allowed(a,features):
   vals=a['value'];result.extend(expand(x) for x in ([vals] if isinstance(vals,str) else vals))
 return result

def library_records(vanilla,forge):
 # The child version supersedes an inherited Maven artifact (same group,
 # artifact, classifier; version intentionally excluded from matching).
 def key(lib):
  bits=lib['name'].split(':');return ':'.join(bits[:2]+bits[3:])
 merged={}
 for lib in vanilla['libraries']+forge['libraries']:
  if allowed(lib):merged[key(lib)]=lib
 return list(merged.values())

def launcher(root,game):
 v=json.loads((root/'versions'/MC/(MC+'.json')).read_text())
 f=json.loads((root/'versions'/VER/(VER+'.json')).read_text())
 libs=root/'libraries';native=game/'natives';native.mkdir(exist_ok=True)
 cp=[]
 for item in library_records(v,f):
  a=item.get('downloads',{}).get('artifact')
  if a is None:continue
  path=libs/a['path']
  if not path.exists():raise AssertionError('missing library '+str(path))
  if a.get('sha1'):assert hashlib.sha1(path.read_bytes()).hexdigest()==a['sha1'],path
  cp.append(str(path))
  variants=[]
  if 'natives' in item:
   classifier=item['natives'].get('linux','').replace('${arch}','64')
   n=item.get('downloads',{}).get('classifiers',{}).get(classifier)
   if n is not None:variants.append(libs/n['path'])
  if 'natives-linux' in item['name']:variants.append(path)
  for variant in variants:
   if not variant.exists():raise AssertionError('missing native '+str(variant))
   with zipfile.ZipFile(variant) as z:
    for name in z.namelist():
     if name.endswith('.so') and not name.endswith('/'):
      (native/Path(name).name).write_bytes(z.read(name))
 # Keep the installed original vanilla jar for installer verification, but
 # do not put it on the legacy classpath. Forge's loader assembles the
 # patched Minecraft module from client/extra JARs. On the first Xvfb run,
 # adding the inherited 1.20.1.jar created automatic module _1._20._1,
 # conflicting with module minecraft's net.minecraft.server exports.
 assert (root/'versions'/MC/(MC+'.jar')).is_file()
 # Forge installer creates client SRG, patched and extra JARs; BootstrapLauncher
 # consumes these using its modules and legacyClassPath from the version JSON.
 patched=libs/'net/minecraftforge/forge'/FORGE/('forge-'+FORGE+'-client.jar')
 extra=libs/'net/minecraft/client/1.20.1-20230612.114412/client-1.20.1-20230612.114412-extra.jar'
 assert patched.exists(),patched
 assert extra.exists(),extra
 # Forge JSON includes the universal loader and its module-path libraries.
 assets=game/'assets';(assets/'indexes').mkdir(parents=True,exist_ok=True)
 (assets/'indexes'/'qa-empty.json').write_text('{"objects":{}}')
 vars={'natives_directory':native,'launcher_name':'ISEKAI-QA','launcher_version':'1',
       'classpath':os.pathsep.join(cp),'classpath_separator':os.pathsep,'library_directory':libs,
       'version_name':VER,'game_directory':game,'assets_root':assets,'assets_index_name':'qa-empty',
       'auth_player_name':'ShieldQA','auth_uuid':uuid.uuid3(uuid.NAMESPACE_DNS,'ShieldQA').hex,
       'auth_access_token':'0','auth_client_id':'0','auth_xuid':'0','clientid':'0','user_type':'legacy',
       'version_type':'release','resolution_width':'1280','resolution_height':'720',
       'quickPlayPath':game/'quickplay.json','quickPlayMultiplayer':'127.0.0.1:29649'}
 features={'has_custom_resolution':True,'has_quick_plays_support':True,'is_quick_play_multiplayer':True}
 jvm=argv(v.get('arguments',{}).get('jvm',[])+f.get('arguments',{}).get('jvm',[]),vars,features)
 gameargs=argv(v.get('arguments',{}).get('game',[])+f.get('arguments',{}).get('game',[]),vars,features)
 if '--quickPlayMultiplayer' not in gameargs:gameargs.extend(['--quickPlayMultiplayer','127.0.0.1:29649'])
 assert all('auth_access_token' not in x for x in jvm+gameargs)
 return ['java','-Xms768M','-Xmx3G','-XX:ActiveProcessorCount=3','-Disekai.shieldqa=true','-Dorg.lwjgl.opengl.Display.allowSoftwareOpenGL=true',*jvm,f['mainClass'],*gameargs]

def waitfor(pred,seconds,label,processes=()):
 end=time.monotonic()+seconds
 while time.monotonic()<end:
  if any(p.poll() is not None for p in processes):raise AssertionError(label+': process exited '+str([p.poll() for p in processes]))
  if pred():return
  time.sleep(.25)
 raise AssertionError('timed out: '+label)

def run(candidate,server,root,ecj,out,deps):
 assert not (server/'world').exists(), 'disposable server required'
 assert not (root/'saves').exists(), 'disposable client required'
 assert candidate.is_file()
 assert shutil.which('Xvfb'), 'Xvfb is required (GitHub apt install xvfb libgl1-mesa-dri)'
 out.mkdir(parents=True,exist_ok=False)
 game=out/'client';game.mkdir()
 mods=game/'mods';mods.mkdir()
 original_client=root/'overrides/mods'
 jar_original=original_client/('Isekai-'+os.environ.get('ISEKAI_QA_BASE','0.3.30')+'.jar')
 assert jar_original.exists()
 for jar in original_client.glob('*.jar'):
  if jar!=jar_original:shutil.copy2(jar,mods/jar.name)
 for j in deps.glob('*.jar'):shutil.copy2(j,mods/j.name)
 # QA-only overlay and exact candidate server binary.
 forge=root/'libraries/net/minecraftforge/forge'/FORGE/('forge-'+FORGE+'-client.jar')
 libs=[candidate,forge]+list(deps.glob('*.jar'))+[p for d in (server/'libraries',root/'libraries',original_client) for p in sorted(d.rglob('*.jar'))
                          if 'isekai-' not in p.name.lower() and not any(s in p.name for s in ('-slim','-extra','server-','installertools'))]
 classes=out/'classes';classes.mkdir()
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,dict.fromkeys(libs))),'-d',str(classes),str(HERE.parent/'celestial/ShieldClientQA.java'),str(HERE.parent/'hudnext/WheelMovementQA.java'),str(HERE.parent/'hudnext/WheelCountQA.java'),str(HERE.parent/'hudnext/StaffVisualQA.java'),str(HERE.parent/'hudnext/StaffServerQA.java')],check=True)
 qa_jar=mods/'Isekai-0.3.32.jar';shutil.copy2(candidate,qa_jar)
 with zipfile.ZipFile(qa_jar,'a',zipfile.ZIP_DEFLATED) as z:
  for p in classes.rglob('*.class'):z.write(p,p.relative_to(classes).as_posix())
 original_server=server/('mods/Isekai-'+os.environ.get('ISEKAI_QA_BASE','0.3.30')+'.jar');assert original_server.exists()
 oldserver=out/'Isekai-0.3.30-server.original';original_server.rename(oldserver)
 qa_server=server/'mods/Isekai-0.3.32.jar';assert not qa_server.exists()
 shutil.copy2(candidate,qa_server)
 with zipfile.ZipFile(qa_server,'a',zipfile.ZIP_DEFLATED) as z:
  for filename in ('WheelCountQA.class','StaffServerQA.class'):
   p=classes/'vn/isekai'/filename;z.write(p,p.relative_to(classes).as_posix())
 for j in deps.glob('*.jar'):
  assert not (server/'mods'/j.name).exists()
  shutil.copy2(j,server/'mods'/j.name)
 display=':'+str(90+os.getpid()%100)
 xvfb=sv=cl=None
 options='\n'.join(['version:3465','fullscreen:false','pauseOnLostFocus:false','renderDistance:5','simulationDistance:5','graphicsMode:0','maxFps:30','enableVsync:false','guiScale:2','soundCategory_master:0.0','soundCategory_music:0.0','onboardAccessibility:false','skipMultiplayerWarning:true','joinedFirstServer:true','tutorialStep:none'])+'\n'
 (game/'options.txt').write_text(options)
 try:
  settings={'server-ip':'127.0.0.1','server-port':'29649','online-mode':'false','enforce-secure-profile':'false',
            'level-name':'qa-shield-'+uuid.uuid4().hex,'level-type':'minecraft:flat','level-seed':'32625','generate-structures':'false',
            'gamemode':'creative','view-distance':'5','simulation-distance':'5','difficulty':'peaceful'}
  properties=server/'server.properties'
  properties.write_text('\n'.join(row for row in properties.read_text().splitlines() if row.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
  (server/'eula.txt').write_text('eula=true\n')
  (server/'user_jvm_args.txt').write_text('-Xms512M\n-Xmx2G\n-XX:ActiveProcessorCount=3\n')
  env=dict(os.environ,DISPLAY=display,LIBGL_ALWAYS_SOFTWARE='1',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5')
  with (out/'xvfb.log').open('w') as xlog,(out/'server.log').open('w') as slog,(out/'client.log').open('w') as clog:
   xvfb=subprocess.Popen(['Xvfb',display,'-screen','0','1280x720x24','-ac','-nolisten','tcp'],stdout=xlog,stderr=subprocess.STDOUT)
   time.sleep(2);assert xvfb.poll() is None
   sv=subprocess.Popen(['java','@user_jvm_args.txt',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],cwd=server,stdin=subprocess.PIPE,stdout=slog,stderr=subprocess.STDOUT,text=True)
   def logs(path):return path.read_text(errors='replace')
   waitfor(lambda:'Done (' in logs(out/'server.log'),420,'server ready',(sv,))
   cl=subprocess.Popen(launcher(root,game),cwd=game,env=env,stdout=clog,stderr=subprocess.STDOUT)
   waitfor(lambda:'ShieldQA joined the game' in logs(out/'server.log'),420,'actual client login',(sv,cl,xvfb))
   def cmd(command):
    sv.stdin.write(command+'\n');sv.stdin.flush()
   time.sleep(4)
   cmd('gamemode creative ShieldQA')
   # Isolate the photo stage above potential modded terrain and make
   # the genuine in-game lighting deterministic for the visual review.
   cmd('execute in minecraft:overworld run tp ShieldQA 0 310 0 180 0')
   cmd('execute in minecraft:overworld run fill -8 308 -8 8 308 8 minecraft:smooth_stone')
   cmd('gamerule doDaylightCycle false');cmd('time set noon');cmd('gamerule doWeatherCycle false');cmd('weather clear')
   cmd('effect give ShieldQA minecraft:night_vision 99999 0 true')
   time.sleep(3)
   if os.environ.get('ISEKAI_WHEEL_QA')=='1':
    sys.path.insert(0,str(HERE.parent/'hudnext'))
    from wheel_qa import run as wheel_qa
    wheel_qa(server,game,out,env,cmd,waitfor,(sv,cl,xvfb))
   if os.environ.get('ISEKAI_STAFF_QA')=='1':
    sys.path.insert(0,str(HERE.parent/'hudnext'))
    from staff_qa import run as staff_qa
    staff_qa(server,game,out,env,cmd,waitfor,(sv,cl,xvfb))
   seq=0;screen=game/'shield-smoke'
   def take(group,hand,camera,pose):
    nonlocal seq
    seq+=1;label=f'{seq:02} {hand} {camera} {pose} {group}';stem=label.replace(' ','-')
    (game/'qa-shield-step.tmp').write_text(label);(game/'qa-shield-step.tmp').replace(game/'qa-shield-step.txt')
    def checked():
     if (screen/'FAILED.txt').exists():raise AssertionError((screen/'FAILED.txt').read_text())
     return (screen/(stem+'.ok')).exists()
    waitfor(checked,45,'real held frame '+label,(sv,cl,xvfb))
    png=screen/(group+'-'+stem+'.png')
    assert png.exists() and png.stat().st_size>1024
    shutil.copy2(png,out/png.name)
    marker=screen/(stem+'.ok');shutil.copy2(marker,out/marker.name)
    print('captured',stem,flush=True)
   def equip(hand,item,tower):
    cmd('item replace entity ShieldQA weapon.'+('mainhand' if hand=='off' else 'offhand')+' with minecraft:air')
    cmd('item replace entity ShieldQA weapon.'+('offhand' if hand=='off' else 'mainhand')+f' with {item}'+(f'{{vtGear:{tower},vtGrade:12}}' if tower else '')+' 1')
    time.sleep(2)
   # Right-dominant player: main and off hand select real right and left
   # render contexts. Native use is verified before each snapshot.
   for group,item,tower,use in [('shield','minecraft:shield',14,'block'),('bow','minecraft:bow',7,'draw')]:
    if group=='bow':cmd('give ShieldQA minecraft:arrow 64')
    for hand in ('off','main'):
     equip(hand,item,tower)
     if group=="shield" and hand=="off":cmd("item replace entity ShieldQA weapon.mainhand with minecraft:diamond_sword")
     for camera in ('FIRST_PERSON','THIRD_PERSON_BACK','THIRD_PERSON_FRONT'):
      for pose in ('idle',use):take(group,hand,camera,pose)
   # User's actual held combination: bow and offhand shield, both visible at
   # idle, shield naturally suppressed during two-handed native draw.
   equip('main','minecraft:bow',7)
   cmd('item replace entity ShieldQA weapon.offhand with minecraft:shield{vtGear:14,vtGrade:12} 1')
   time.sleep(2)
   take('bow','main','FIRST_PERSON','idle')
   take('bow','main','FIRST_PERSON','draw')
   # Representative actual held family silhouettes. No test model or
   # UI preview substitute: use normal tier XII Tower-designated items.
   for group,item,tower in (
    ('longsword','simplyswords:netherite_longsword',1),
    ('spear','simplyswords:netherite_spear',5),
    ('hammer','simplyswords:netherite_greathammer',4),
    ('staff','irons_spellbooks:ice_staff',8),
    ('chakram','simplyswords:netherite_chakram',24),
    ('crossbow','minecraft:crossbow',32),
    ('katana','simplyswords:netherite_katana',2),
    ('rapier','simplyswords:netherite_rapier',3),
    ('scythe','simplyswords:netherite_scythe',6),
    ('greatsword','simplyswords:netherite_claymore',16),
    ('cutlass','simplyswords:netherite_cutlass',17),
    ('greataxe','simplyswords:netherite_greataxe',18),
    ('halberd','simplyswords:netherite_halberd',19),
    ('glaive','simplyswords:netherite_glaive',20),
    ('warglaive','simplyswords:netherite_warglaive',21),
    ('twinblade','simplyswords:netherite_twinblade',22),
    ('sai','simplyswords:netherite_sai',23)):
    equip('main',item,tower)
    for camera in ('FIRST_PERSON','THIRD_PERSON_FRONT','THIRD_PERSON_BACK'):take(group,'main',camera,'idle')
   # Capture start and mid draw on both hands, then a strictly vanilla
   # untagged bow in the same game and lighting for visual comparison.
   for hand in ('off','main'):
    equip(hand,'minecraft:bow',7)
    for pose in ('draw-early','draw-mid'):take('bow',hand,'FIRST_PERSON',pose)
   equip('main','minecraft:bow',None)
   for pose in ('idle','draw'):take('vanilla_bow','main','FIRST_PERSON',pose)
   # 14 wardrobe-only cosmetic groups, selected via the exact client
   # preference API and normal native item rendering (never fake NBT).
   for group,item in (
    ('axe','minecraft:netherite_axe'),
    ('battlestaff','simplyswords:magiblade'),
    ('claws','cataclysm:tidal_claws'),
    ('dagger','aquaculture:diamond_fillet_knife'),
    ('gauntlet','cataclysm:gauntlet_of_guard'),
    ('heavy_special','cataclysm:the_annihilator'),
    ('launcher','cataclysm:laser_gatling'),
    ('mace','simplyswords:frostfall'),
    ('shredder','cataclysm:meat_shredder'),
    ('sickle','simplyswords:livyatan'),
    ('skillet','farmersdelight:skillet'),
    ('sword','minecraft:netherite_sword'),
    ('trident','minecraft:trident'),
    ('wand','irons_spellbooks:hither_thither_wand')):
    equip('main',item,None)
    for camera in ('FIRST_PERSON','THIRD_PERSON_FRONT','THIRD_PERSON_BACK'):take(group,'main',camera,'wardrobe')
    if group=='trident':take(group,'main','FIRST_PERSON','wardrobe_throw')
   # Native crossbow charge and charged state (actual vanilla item use).
   equip('main','minecraft:crossbow',32)
   take('crossbow','main','FIRST_PERSON','charge')
   cmd('item replace entity ShieldQA weapon.mainhand with minecraft:crossbow{vtGear:32,vtGrade:12,Charged:1b,ChargedProjectiles:[{id:"minecraft:arrow",Count:1b}]} 1')
   time.sleep(2)
   for camera in ('FIRST_PERSON','THIRD_PERSON_FRONT'):take('crossbow','main',camera,'loaded')
   shots=list(screen.glob('*.png'))
   assert len(shots)==129,len(shots)
   assert len({hashlib.sha256(p.read_bytes()).hexdigest() for p in shots})==129,'repeated actual screenshot bytes'
   print('HELD REAL FORGE CLIENT VISUAL SMOKE PASS 129 shots',flush=True)
  assert not (screen/'FAILED.txt').exists()
 finally:
  if cl and cl.poll() is None:cl.terminate()
  if cl:
   try:cl.wait(30)
   except subprocess.TimeoutExpired:cl.kill();cl.wait()
  if sv and sv.poll() is None:
   sv.stdin.write('stop\n');sv.stdin.flush()
   try:sv.wait(60)
   except subprocess.TimeoutExpired:sv.kill();sv.wait()
  if xvfb and xvfb.poll() is None:xvfb.terminate();xvfb.wait()
  qa_server.unlink(missing_ok=True);oldserver.rename(original_server)
  for j in deps.glob('*.jar'):(server/'mods'/j.name).unlink(missing_ok=True)

if __name__=='__main__':run(*[Path(x).resolve() for x in sys.argv[1:7]])
