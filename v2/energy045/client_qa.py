"""Actual offline Forge client joins disposable server and captures both energy displays."""
from pathlib import Path
import os,sys,shutil,subprocess,time,uuid,zipfile,importlib.util
HERE=Path(__file__).resolve().parent
spec=importlib.util.spec_from_file_location('native',HERE.parent/'visual0331/tower_ui_qa.py')
native=importlib.util.module_from_spec(spec);spec.loader.exec_module(native)
candidate,server,root,ecj,out,deps=map(lambda p:Path(p).resolve(),sys.argv[1:7])
assert not (server/'world').exists() and not (root/'saves').exists()
out.mkdir(parents=True,exist_ok=False);game=out/'client';game.mkdir();mods=game/'mods';mods.mkdir()
source=root/'overrides/mods';original_client=source/'Isekai-0.3.44.jar'
assert original_client.is_file()
for j in source.glob('*.jar'):
 if j!=original_client:shutil.copy2(j,mods/j.name)
for j in deps.glob('*.jar'):shutil.copy2(j,mods/j.name)
forge=root/'libraries/net/minecraftforge/forge'/native.FORGE/('forge-'+native.FORGE+'-client.jar')
libs=[candidate,forge]+list(deps.glob('*.jar'))+[p for d in (server/'libraries',root/'libraries',source) for p in sorted(d.rglob('*.jar')) if 'isekai-' not in p.name.lower() and not any(t in p.name for t in ('-slim','-extra','server-','installertools'))]
classes=out/'classes';classes.mkdir()
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,dict.fromkeys(libs))),'-d',str(classes),
 *[str(HERE.parent/'tests'/(n+'.java')) for n in ('PactEnergyClientQA','PactEnergyClientServerQA')]],check=True)
def fixture_jar(path,test):
 shutil.copy2(candidate,path)
 with zipfile.ZipFile(path,'a',zipfile.ZIP_DEFLATED) as z:
  for f in classes.rglob(test+'*.class'):z.write(f,f.relative_to(classes).as_posix())
fixture_jar(mods/'Isekai-0.3.44.jar','PactEnergyClientQA')
original=server/'mods/Isekai-0.3.44.jar';backup=out/'baseline.jar';original.rename(backup)
fixture_jar(original,'PactEnergyClientServerQA')
for j in deps.glob('*.jar'):
 assert not (server/'mods'/j.name).exists();shutil.copy2(j,server/'mods'/j.name)
props=server/'server.properties'
settings={'server-ip':'127.0.0.1','server-port':'29649','online-mode':'false','enforce-secure-profile':'false','level-name':'qa-energy-client-'+uuid.uuid4().hex,'level-type':'minecraft:flat','generate-structures':'false','gamemode':'survival','view-distance':'3','simulation-distance':'3'}
props.write_text('\n'.join(row for row in props.read_text().splitlines() if row.split('=',1)[0] not in settings)+'\n'+'\n'.join(k+'='+v for k,v in settings.items())+'\n')
(server/'eula.txt').write_text('eula=true\n')
(server/'user_jvm_args.txt').write_text('-Xms512M\n-Xmx3G\n-XX:ActiveProcessorCount=3\n-Disekai.energy.server=true\n')
(game/'options.txt').write_text('\n'.join(['version:3465','fullscreen:false','pauseOnLostFocus:false','renderDistance:5','simulationDistance:5','graphicsMode:0','maxFps:30','enableVsync:false','guiScale:2','soundCategory_master:0.0','soundCategory_music:0.0','onboardAccessibility:false','skipMultiplayerWarning:true','joinedFirstServer:true','tutorialStep:none'])+'\n')
display=':'+str(90+os.getpid()%100);env=dict(os.environ,DISPLAY=display,LIBGL_ALWAYS_SOFTWARE='1',ALSOFT_DRIVERS='null',MESA_GL_VERSION_OVERRIDE='4.5')
xvfb=sv=cl=None;shots=game/'energy-shots'
def log(path):return path.read_text(errors='replace')
def checked():
 if (shots/'FAIL.txt').exists():raise AssertionError((shots/'FAIL.txt').read_text())
 return (shots/'PASS.txt').is_file()
try:
 with (out/'xvfb.log').open('w') as xlog,(out/'server.log').open('w') as slog,(out/'client.log').open('w') as clog:
  xvfb=subprocess.Popen(['Xvfb',display,'-screen','0','1280x720x24','-ac','-nolisten','tcp'],stdout=xlog,stderr=subprocess.STDOUT);time.sleep(2)
  sv=subprocess.Popen(['java','@user_jvm_args.txt',f'@libraries/net/minecraftforge/forge/{native.FORGE}/unix_args.txt','nogui'],cwd=server,stdin=subprocess.PIPE,stdout=slog,stderr=subprocess.STDOUT,text=True)
  native.waitfor(lambda:'Done (' in log(out/'server.log'),420,'server ready',(sv,))
  command=native.launcher(root,game);command.insert(1,'-Disekai.energy.client=true')
  cl=subprocess.Popen(command,cwd=game,env=env,stdout=clog,stderr=subprocess.STDOUT)
  native.waitfor(lambda:'ENERGY REAL SERVER READY' in log(out/'server.log'),420,'real server character Mana and MP seeded',(sv,cl,xvfb))
  native.waitfor(checked,180,'real world HUD and character screen',(sv,cl,xvfb))
  print(next(x for x in log(out/'client.log').splitlines() if 'ENERGY REAL CLIENT PASS' in x),flush=True)
  for name in ('dual-energy-hud.png','dual-energy-character.png'):
   assert (shots/name).is_file() and (shots/name).stat().st_size>1024
finally:
 if shots.exists():
  for p in shots.iterdir():shutil.copy2(p,out/p.name)
 if cl and cl.poll() is None:cl.terminate()
 if cl:
  try:cl.wait(30)
  except subprocess.TimeoutExpired:cl.kill();cl.wait()
 if sv and sv.poll() is None:
  sv.stdin.write('stop\n');sv.stdin.flush()
  try:sv.wait(60)
  except subprocess.TimeoutExpired:sv.kill();sv.wait()
 if xvfb and xvfb.poll() is None:xvfb.terminate();xvfb.wait()
 original.unlink(missing_ok=True);backup.rename(original)
 for j in deps.glob('*.jar'):(server/'mods'/j.name).unlink(missing_ok=True)
