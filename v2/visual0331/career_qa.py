"""Real graphical career skill QA. Disposable isolated server/client, no gameplay
save or user data. Uses production mod packet paths, real keyboard presses and
actual Forge renderer capture; QA classes are appended only to temporary copies.
Install Xvfb/xdotool/llvmpipe first; v2/gear0328/client_qa.py supplies launcher.
Usage: python v2/cecombat0329/career_qa.py candidate.jar server client ecj.jar evidence deps
"""
from pathlib import Path
import hashlib,os,re,shutil,subprocess,sys,time,uuid,zipfile
HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parent/'gear0328'))
from client_qa import launcher,waitfor,FORGE

def run(candidate,server,root,ecj,out,deps):
 assert not (server/'world').exists() and not (root/'saves').exists(),'isolated runtime required'
 assert shutil.which('Xvfb') and shutil.which('xdotool')
 out.mkdir(parents=True,exist_ok=False);game=out/'client';game.mkdir()
 mods=game/'mods';mods.mkdir()
 # The base client and server folders may have .27 (old test setup) or .28.
 # Preserve all installed third-party jars, requiring exact pins for new deps.
 original_client=root/'overrides/mods'
 for jar in original_client.glob('*.jar'):
  if not jar.name.lower().startswith('isekai-'):shutil.copy2(jar,mods/jar.name)
 for jar in deps.glob('*.jar'):
  to=mods/jar.name
  if to.exists():assert hashlib.sha256(to.read_bytes()).digest()==hashlib.sha256(jar.read_bytes()).digest()
  else:shutil.copy2(jar,to)
 forge=root/'libraries/net/minecraftforge/forge'/FORGE/('forge-'+FORGE+'-client.jar')
 libs=[candidate,forge]+list(deps.glob('*.jar'))+[p for d in (server/'libraries',root/'libraries',original_client) for p in sorted(d.rglob('*.jar')) if 'isekai-' not in p.name.lower() and not any(s in p.name for s in ('-slim','-extra','server-','installertools'))]
 classes=out/'classes';classes.mkdir()
 sources=[HERE.parent/'tests'/('Career0329'+kind+'QA.java') for kind in ('Server','Client')]
 skill_menu_qa=os.environ.get('ISEKAI_SKILL_MENU_WORLD_QA')=='1'
 if skill_menu_qa:sources.append(HERE.parent/'skills039/SkillMenuWorldQA.java')
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,dict.fromkeys(libs))),'-d',str(classes),*map(str,sources)],check=True)
 qa_jar=mods/candidate.name;shutil.copy2(candidate,qa_jar)
 with zipfile.ZipFile(qa_jar,'a',zipfile.ZIP_DEFLATED) as z:
  for f in classes.rglob('*.class'):z.write(f,f.relative_to(classes).as_posix())
 server_mods=server/'mods';orig=list(server_mods.glob('Isekai-*.jar'));assert len(orig)==1,orig
 original=orig[0];backup=out/'BASE_SERVER.original';original.rename(backup)
 qa_server=server_mods/candidate.name;shutil.copy2(qa_jar,qa_server)
 added=[]
 for jar in deps.glob('*.jar'):
  to=server_mods/jar.name
  if to.exists():assert hashlib.sha256(to.read_bytes()).digest()==hashlib.sha256(jar.read_bytes()).digest()
  else:shutil.copy2(jar,to);added.append(to)
 display=':'+str(90+os.getpid()%100);xvfb=sv=cl=None
 (game/'options.txt').write_text('\n'.join(['version:3465','fullscreen:false','pauseOnLostFocus:false','renderDistance:5','simulationDistance:5','graphicsMode:1','particles:0','maxFps:40','enableVsync:false','guiScale:2','soundCategory_master:0.0','soundCategory_music:0.0','onboardAccessibility:false','skipMultiplayerWarning:true','joinedFirstServer:true','tutorialStep:none'])+'\n')
 settings={'server-ip':'127.0.0.1','server-port':'29649','online-mode':'false','enforce-secure-profile':'false','level-name':'qa-career-'+uuid.uuid4().hex,'level-type':'minecraft:flat','generate-structures':'false','gamemode':'survival','view-distance':'5','simulation-distance':'5','difficulty':'normal','spawn-protection':'0'}
 try:
  properties=server/'server.properties'
  properties.write_text('\n'.join(row for row in properties.read_text().splitlines() if row.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
  (server/'eula.txt').write_text('eula=true\n')
  (server/'user_jvm_args.txt').write_text('-Xms512M\n-Xmx2G\n-XX:ActiveProcessorCount=3\n-Disekai.career0329.server=true\n')
  env=dict(os.environ,DISPLAY=display,LIBGL_ALWAYS_SOFTWARE='1',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5')
  with (out/'xvfb.log').open('w') as xlog,(out/'server.log').open('w') as slog,(out/'client.log').open('w') as clog:
   xvfb=subprocess.Popen(['Xvfb',display,'-screen','0','1280x720x24','-ac','-nolisten','tcp'],stdout=xlog,stderr=subprocess.STDOUT)
   time.sleep(2);assert xvfb.poll() is None
   sv=subprocess.Popen(['java','@user_jvm_args.txt',f'@libraries/net/minecraftforge/forge/{FORGE}/unix_args.txt','nogui'],cwd=server,stdin=subprocess.PIPE,stdout=slog,stderr=subprocess.STDOUT,text=True)
   def log(name):return (out/name).read_text(errors='replace')
   waitfor(lambda:'Done (' in log('server.log'),420,'server ready',(sv,xvfb))
   args=launcher(root,game);args.insert(1,'-Disekai.career0329.client=true')
   if skill_menu_qa:args.insert(1,'-Disekai.skills039.worldqa=true')
   cl=subprocess.Popen(args,cwd=game,env=env,stdout=clog,stderr=subprocess.STDOUT)
   waitfor(lambda:'ShieldQA joined the game' in log('server.log'),420,'client login',(sv,cl,xvfb))
   waitfor(lambda:'Time from main menu to in-game' in log('client.log'),180,'client ready',(sv,cl,xvfb))
   window=subprocess.check_output(['xdotool','search','--onlyvisible','--name','Minecraft'],env=env,text=True).splitlines()[-1]
   subprocess.run(['xdotool','windowfocus','--sync',window],env=env,check=True,timeout=10)
   shots=[]
   # All physical profession keys, plus visibly different slash/fire/aid and
   # stealth/dash. No in-game player data or direct pact cast interception.
   steps=[(10,i,'frost-'+k,k) for i,k in enumerate('zxcvi')]
   steps += [(0,1,'steel-x','x'),(9,2,'fire-c','c'),(4,0,'light-z','z'),(26,0,'shadow-z','z'),(26,2,'shadow-c','c'),(10,0,'miss-frost','z'),(10,0,'frost-balanced','z'),(10,0,'frost-minimal','z'),(10,0,'frost-off','z')]
   for kit,slot,label,key in steps:
    request=f'{kit} {slot} {label}';marker=request.replace(' ','-')
    (server/'career-qa-step.txt').write_text(request)
    waitfor(lambda:'CAREER0329 SERVER READY '+request in log('server.log'),30,'server grant '+label,(sv,cl,xvfb))
    (game/'career-qa-step.txt').write_text(request)
    waitfor(lambda:'CAREER0329 CLIENT READY '+request in log('client.log'),30,'client view '+label,(sv,cl,xvfb))
    subprocess.run(['xdotool','keydown','--clearmodifiers',key],env=env,check=True)
    time.sleep(1.3 if key=='i' else .28)
    subprocess.run(['xdotool','keyup','--clearmodifiers',key],env=env,check=True)
    folder=game/'career-smoke'
    def passed():
     if (folder/'FAILED.txt').exists():raise AssertionError((folder/'FAILED.txt').read_text())
     if 'CAREER0329 SERVER FAILED' in log('server.log'):raise AssertionError(log('server.log')[-3000:])
     return 'CAREER0329 SERVER CAST PASS '+request in log('server.log') and 'CAREER0329 RAW PHYSICAL '+str(ord(key.upper()))+' '+request in log('client.log') and (folder/(marker+'.ok')).exists()
    try:
     waitfor(passed,60,'physical skill '+label,(sv,cl,xvfb))
    except Exception:
     # Retain the strict AND gate, print which real path is missing.
     raw='CAREER0329 RAW PHYSICAL '+str(ord(key.upper()))+' '+request in log('client.log')
     cast='CAREER0329 SERVER CAST PASS '+request in log('server.log')
     captured=(folder/(marker+'.ok')).exists()
     print(f'CAREER0329 DIAGNOSTIC {request} raw={raw} server={cast} capture={captured}',flush=True)
     for name in ('server.log','client.log'):
      print(name+' QA markers:\n'+'\n'.join(row for row in log(name).splitlines() if 'CAREER0329' in row or (any(x in row for x in ('Exception', 'LinkageError', 'NoSuchMethodError', 'Failed to handle', 'PactCareerVisualServer', 'PactWire:')) and 'HttpConnectTimeout' not in row))[-6000:],flush=True)
     (out/'career-failure.txt').write_text('\n'.join(row for name in ('server.log','client.log') for row in log(name).splitlines() if 'CAREER0329' in row or (any(x in row for x in ('Exception', 'LinkageError', 'NoSuchMethodError', 'Failed to handle', 'PactCareerVisualServer', 'PactWire:')) and 'HttpConnectTimeout' not in row)))
     raise
    if not label.endswith('-off'):
     png=folder/('career-'+marker+'.png');to=out/(label+'.png');shutil.copy2(png,to);shots.append(to)
    shutil.copy2(folder/(marker+'.ok'),out/(label+'.ok'))
    time.sleep(3.8) # skill scene settles before next real cast
   assert len(shots)==13 and len({hashlib.sha256(p.read_bytes()).hexdigest() for p in shots})==13
   print('CAREER0329 REAL FORGE CLIENT 14 PHYSICAL CAREER CASTS / SERVER MANA+CD / 13 RENDER SCREENSHOTS / FREE MISS / ALL FOUR FX PRESETS PASS',flush=True)
   if skill_menu_qa:
    (game/'career-qa-step.txt').write_text('done')
    (game/'skills039-world.go').touch()
    folder=game/'skills039-world'
    def menu_pass():
     if (folder/'FAILED.txt').exists():raise AssertionError((folder/'FAILED.txt').read_text())
     return (folder/'PASS.txt').exists()
    waitfor(menu_pass,60,'connected skill menu and real server metadata',(sv,cl,xvfb))
    for name in ('world-overview.png','world-detail.png','PASS.txt'):shutil.copy2(folder/name,out/('skills039-'+name))
    print('SKILLS039 CONNECTED FORGE MENU PASS',flush=True)

 finally:
  if cl and cl.poll() is None:cl.terminate()
  if cl:
   try:cl.wait(25)
   except subprocess.TimeoutExpired:cl.kill();cl.wait()
  if sv and sv.poll() is None:
   sv.stdin.write('stop\n');sv.stdin.flush()
   try:sv.wait(50)
   except subprocess.TimeoutExpired:sv.kill();sv.wait()
  if xvfb and xvfb.poll() is None:xvfb.terminate();xvfb.wait()
  qa_server.unlink(missing_ok=True);backup.rename(original)
  for p in added:p.unlink(missing_ok=True)
if __name__=='__main__':run(*[Path(x).resolve() for x in sys.argv[1:7]])
