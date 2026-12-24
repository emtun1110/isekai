"""Actual Forge client wearable smoke; reuse verified localhost launcher.
Args: candidate.jar server_dir client_install ecj.jar output_dir.
No external game asset objects / audio are downloaded by this runner.
"""
from pathlib import Path
import hashlib,os,shutil,subprocess,sys,time,uuid,zipfile
from shield_client_qa import launcher,waitfor,FORGE
HERE=Path(__file__).resolve().parent
def run(candidate,server,root,ecj,out):
 assert not (server/'world').exists(), 'disposable server required'
 assert not (root/'saves').exists(), 'disposable client required'
 assert candidate.is_file()
 assert shutil.which('Xvfb'), 'Xvfb is required (GitHub apt install xvfb libgl1-mesa-dri)'
 out.mkdir(parents=True,exist_ok=False)
 game=out/'client';game.mkdir()
 mods=game/'mods';mods.mkdir()
 original_client=root/'overrides/mods'
 jar_original=original_client/'Isekai-0.3.25.jar'
 assert jar_original.exists()
 for jar in original_client.glob('*.jar'):
  if jar!=jar_original:shutil.copy2(jar,mods/jar.name)
 # QA-only overlay and exact candidate server binary.
 forge=root/'libraries/net/minecraftforge/forge'/FORGE/('forge-'+FORGE+'-client.jar')
 libs=[candidate,forge]+[p for d in (server/'libraries',root/'libraries',original_client) for p in sorted(d.rglob('*.jar'))
                          if 'isekai-' not in p.name.lower() and not any(s in p.name for s in ('-slim','-extra','server-','installertools'))]
 classes=out/'classes';classes.mkdir()
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,dict.fromkeys(libs))),'-d',str(classes),str(HERE/'WearableClientQA.java')],check=True)
 qa_jar=mods/'Isekai-Wearable-QA.jar';shutil.copy2(candidate,qa_jar)
 with zipfile.ZipFile(qa_jar,'a',zipfile.ZIP_DEFLATED) as z:
  for p in classes.rglob('*.class'):z.write(p,p.relative_to(classes).as_posix())
 original_server=server/'mods/Isekai-0.3.25.jar';assert original_server.exists()
 oldserver=out/'Isekai-0.3.25-server.original';original_server.rename(oldserver)
 qa_server=server/'mods/Isekai-Wearable-QA.jar';assert not qa_server.exists()
 shutil.copy2(candidate,qa_server)
 display=':'+str(90+os.getpid()%100)
 xvfb=sv=cl=None
 options='\n'.join(['version:3465','fullscreen:false','pauseOnLostFocus:false','renderDistance:5','simulationDistance:5','graphicsMode:0','maxFps:30','enableVsync:false','guiScale:2','soundCategory_master:0.0','soundCategory_music:0.0','onboardAccessibility:false','skipMultiplayerWarning:true','joinedFirstServer:true','tutorialStep:none'])+'\n'
 (game/'options.txt').write_text(options)
 try:
  settings={'server-ip':'127.0.0.1','server-port':'29649','online-mode':'false','enforce-secure-profile':'false',
            'level-name':'qa-wearable-'+uuid.uuid4().hex,'level-type':'minecraft:flat','generate-structures':'false',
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
   args=launcher(root,game);args.insert(1,'-Disekai.wearableqa=true')
   cl=subprocess.Popen(args,cwd=game,env=env,stdout=clog,stderr=subprocess.STDOUT)
   waitfor(lambda:'ShieldQA joined the game' in logs(out/'server.log'),420,'actual client login',(sv,cl,xvfb))
   def cmd(command):
    sv.stdin.write(command+'\n');sv.stdin.flush()
   time.sleep(4)
   cmd('gamemode creative ShieldQA')
   cmd('execute in minecraft:overworld run fill -8 128 -8 8 128 8 minecraft:smooth_stone')
   cmd('execute in minecraft:overworld run tp ShieldQA 0 129 0 180 0')
   cmd('gamerule doDaylightCycle false');cmd('time set noon');cmd('weather clear');cmd('gamerule fallDamage false')
   seq=0;screen=game/'wearable-smoke'
   def take(kind,grade,named,pose,camera):
    nonlocal seq
    seq+=1;label=f'{seq:02} {kind} {grade} {named} {pose} {camera}';stem=label.replace(' ','-')
    (game/'qa-wearable-step.tmp').write_text(label);(game/'qa-wearable-step.tmp').replace(game/'qa-wearable-step.txt')
    def checked():
     if (screen/'FAILED.txt').exists():raise AssertionError((screen/'FAILED.txt').read_text())
     return (screen/(stem+'.ok')).exists()
    waitfor(checked,60,'actual wearable frame '+label,(sv,cl,xvfb))
    png=screen/('wearable-'+stem+'.png')
    assert png.exists() and png.stat().st_size>1024
    shutil.copy2(png,out/png.name)
    marker=screen/(stem+'.ok');shutil.copy2(marker,out/marker.name)
    if pose=='glide':
     # Confirm the native server actually has FallFlying enabled too.
     msg=f'QA_WING_SERVER_FLYING_{seq:02}'
     cmd(f'execute if entity @a[name=ShieldQA,nbt={{FallFlying:1b}}] run say {msg}')
     waitfor(lambda:msg in logs(out/'server.log'),8,'server accepted genuine Elytra flight',(sv,cl,xvfb))
    print('captured',stem,flush=True)
   armor_slots=[('head','helmet'),('chest','chestplate'),('legs','leggings'),('feet','boots')]
   for grade,named in ((1,0),(6,0),(10,0),(5,1),(8,1),(10,1)):
    for i,(slot,item) in enumerate(armor_slots):
     tag=f'ikRelic:1,ikTier:{grade}'+(f',ikGearArmor313:{43+i}' if named else '')
     cmd(f'item replace entity ShieldQA armor.{slot} with minecraft:diamond_{item}{{{tag}}} 1')
    time.sleep(2)
    for camera in ('THIRD_PERSON_FRONT','THIRD_PERSON_BACK'):take('armor',grade,named,'idle',camera)
    if grade==10:take('armor',grade,named,'crouch','THIRD_PERSON_FRONT')
   # All twelve real wing grades at rest; inspect deployed glide/crouch
   # on representative low/mid/high tiers with both views.
   for grade in range(1,13):
    cmd('gamemode creative ShieldQA')
    cmd('execute in minecraft:overworld run tp ShieldQA 0 129 0 180 0')
    cmd(f'item replace entity ShieldQA armor.chest with minecraft:elytra{{vtGear:15,vtGrade:{grade}}} 1')
    time.sleep(2)
    take('wing',grade,0,'idle','THIRD_PERSON_BACK')
    if grade in (1,6,12):
     for camera in ('THIRD_PERSON_BACK','THIRD_PERSON_FRONT'):take('wing',grade,0,'crouch',camera)
     cmd('gamemode survival ShieldQA')
     cmd('execute in minecraft:overworld run tp ShieldQA 0 260 0 180 0')
     # The real native jump key is pulsed by the QA client. No entity
     # flags or private model pose are artificially set.
     for camera in ('THIRD_PERSON_BACK','THIRD_PERSON_FRONT'):take('wing',grade,0,'glide',camera)
   shots=list(screen.glob('*.png'))
   assert len(shots)==38,len(shots)
   assert len({hashlib.sha256(p.read_bytes()).hexdigest() for p in shots})==38,'repeated actual screenshot bytes'
   print('WEARABLE REAL FORGE CLIENT VISUAL SMOKE PASS 38 shots / all armor families / 12 wing tiers / live server glide',flush=True)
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

if __name__=='__main__':run(*[Path(x).resolve() for x in sys.argv[1:6]])
