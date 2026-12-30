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

def stage_write(path,value):
 # Both native clients and server read this while running: never expose an empty stage.
 temporary=path.with_name(path.name+'.writing')
 temporary.write_text(value)
 temporary.replace(path)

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
 return ['java','-Xms768M','-Xmx3G','-XX:ActiveProcessorCount=3','-Disekai.bosshud051.client=true','-Dorg.lwjgl.opengl.Display.allowSoftwareOpenGL=true',*jvm,f['mainClass'],*gameargs]

def waitfor(pred,seconds,label,processes=()):
 end=time.monotonic()+seconds
 while time.monotonic()<end:
  if any(p.poll() is not None for p in processes):raise AssertionError(label+': process exited '+str([p.poll() for p in processes]))
  if pred():return
  time.sleep(.25)
 raise AssertionError('timed out: '+label)

def run(candidate,server,root,ecj,out,deps):
 assert not (server/'world').exists() and not (root/'saves').exists(),'disposable inputs required'
 out.mkdir(parents=True,exist_ok=False);game=out/'client';game.mkdir();mods=game/'mods';mods.mkdir()
 original_client=root/'overrides/mods';original=original_client/('Isekai-'+os.environ.get('ISEKAI_QA_BASE','0.3.30')+'.jar')
 assert original.exists()
 for jar in original_client.glob('*.jar'):
  if jar!=original:shutil.copy2(jar,mods/jar.name)
 for j in deps.glob('*.jar'):shutil.copy2(j,mods/j.name)
 forge=root/'libraries/net/minecraftforge/forge'/FORGE/('forge-'+FORGE+'-client.jar')
 libs=[candidate,forge]+list(deps.glob('*.jar'))+[p for d in (server/'libraries',root/'libraries',original_client) for p in sorted(d.rglob('*.jar'))
                                  if 'isekai-' not in p.name.lower() and not any(s in p.name for s in ('-slim','-extra','server-','installertools'))]
 classes=out/'classes';classes.mkdir()
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,dict.fromkeys(libs))),'-d',str(classes),
                 *[str(HERE/(n+'.java')) for n in ['BossHudClientQA','BossHudServerQA']]],check=True)
 qa_client=mods/'Isekai-0.3.32.jar';shutil.copy2(candidate,qa_client)
 with zipfile.ZipFile(qa_client,'a',zipfile.ZIP_DEFLATED) as z:
  f=classes/'vn/isekai/BossHudClientQA.class';z.write(f,f.relative_to(classes).as_posix())
 original_server=server/('mods/Isekai-'+os.environ.get('ISEKAI_QA_BASE','0.3.30')+'.jar');assert original_server.exists()
 backup=out/'Isekai-0.3.30.original';original_server.rename(backup)
 qa_server=server/'mods/Isekai-0.3.32.jar';assert not qa_server.exists();shutil.copy2(candidate,qa_server)
 with zipfile.ZipFile(qa_server,'a',zipfile.ZIP_DEFLATED) as z:
  f=classes/'vn/isekai/BossHudServerQA.class';z.write(f,f.relative_to(classes).as_posix())
 for j in deps.glob('*.jar'):
  assert not (server/'mods'/j.name).exists();shutil.copy2(j,server/'mods'/j.name)
 display=':'+str(90+os.getpid()%100);xvfb=sv=cl=None
 options='\n'.join(['version:3465','fullscreen:false','pauseOnLostFocus:false','renderDistance:5','simulationDistance:5','graphicsMode:0','maxFps:30','enableVsync:false','guiScale:2','soundCategory_master:0.0','soundCategory_music:0.0','onboardAccessibility:false','skipMultiplayerWarning:true','joinedFirstServer:true','tutorialStep:none'])+'\n'
 (game/'options.txt').write_text(options)
 step=game/'tower0330-menu-client.txt';server_step=server/'bosshud-stage.txt';folder=game/'tower0330-menu-shots'
 def log(path):return path.read_text(errors='replace')
 def checked(name):
  for path in (folder/'FAILED.txt',server/'TOWER0330-SERVER-FAILED.txt'):
   if path.exists():raise AssertionError(path.read_text())
  return (folder/(name+'.ok')).exists()
 try:
  settings={'server-ip':'127.0.0.1','server-port':'29649','online-mode':'false','enforce-secure-profile':'false',
            'level-name':'qa-tower-ui-'+uuid.uuid4().hex,'level-type':'minecraft:flat','generate-structures':'false','gamemode':'survival','view-distance':'5','simulation-distance':'5','difficulty':'normal'}
  properties=server/'server.properties';properties.write_text('\n'.join(row for row in properties.read_text().splitlines() if row.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
  (server/'eula.txt').write_text('eula=true\n')
  (server/'user_jvm_args.txt').write_text('-Xms512M\n-Xmx2G\n-XX:ActiveProcessorCount=3\n-Disekai.bosshud051.server=true\n')
  env=dict(os.environ,DISPLAY=display,LIBGL_ALWAYS_SOFTWARE='1',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5')
  with (out/'xvfb.log').open('w') as xlog,(out/'server.log').open('w') as slog,(out/'client.log').open('w') as clog:
   xvfb=subprocess.Popen(['Xvfb',display,'-screen','0','1280x720x24','-ac','-nolisten','tcp'],stdout=xlog,stderr=subprocess.STDOUT);time.sleep(2);assert xvfb.poll() is None
   sv=subprocess.Popen(['java','@user_jvm_args.txt',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],cwd=server,stdin=subprocess.PIPE,stdout=slog,stderr=subprocess.STDOUT,text=True)
   waitfor(lambda:'Done (' in log(out/'server.log'),420,'server ready',(sv,))
   stage_write(server_step,'seed');stage_write(step,'wait')
   cl=subprocess.Popen(launcher(root,game),cwd=game,env=env,stdout=clog,stderr=subprocess.STDOUT)
   for stage in ('seed','update','classic','classic-compact','clear'):
    if not stage.startswith('classic'):
     stage_write(server_step,stage)
     waitfor(lambda:'BOSS HUD SERVER '+stage in log(out/'server.log'),240,'authoritative server '+stage,(sv,cl,xvfb))
    if stage in ('seed','update'):shutil.copy2(server/('bosshud-'+stage+'.txt'),game/('bosshud-'+stage+'.txt'))
    stage_write(step,stage)
    waitfor(lambda:checked(stage),180,'native client '+stage,(sv,cl,xvfb))
   for stage in ('seed','update','classic','classic-compact'):assert (folder/(stage+'.png')).stat().st_size>1024
   print('BOSS HUD ACTUAL CLIENT/SERVER PASS',flush=True)
 finally:
  if folder.exists():
   for shot in folder.glob("*.png"):shutil.copy2(shot,out/shot.name)
   for marker in folder.glob("*.ok"):shutil.copy2(marker,out/marker.name)
  if (server/"TOWER0330-SERVER-FAILED.txt").exists():shutil.copy2(server/"TOWER0330-SERVER-FAILED.txt",out/"TOWER0330-SERVER-FAILED.txt")
  if cl and cl.poll() is None:cl.terminate()
  if cl:
   try:cl.wait(30)
   except subprocess.TimeoutExpired:cl.kill();cl.wait()
  if sv and sv.poll() is None:
   sv.stdin.write('stop\n');sv.stdin.flush()
   try:sv.wait(60)
   except subprocess.TimeoutExpired:sv.kill();sv.wait()
  if xvfb and xvfb.poll() is None:xvfb.terminate();xvfb.wait()
  qa_server.unlink(missing_ok=True);backup.rename(original_server)
  for j in deps.glob('*.jar'):(server/'mods'/j.name).unlink(missing_ok=True)

if __name__=='__main__':run(*[Path(x).resolve() for x in sys.argv[1:7]])
