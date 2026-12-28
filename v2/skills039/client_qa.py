"""Real Forge skill menu smoke using the exact release UI and deterministic fixture."""
import sys,os,shutil,time,subprocess,zipfile
from pathlib import Path
here=Path(__file__).resolve().parent
candidate,client,ecj,output,deps=map(lambda p:Path(p).resolve(),sys.argv[1:6])
sys.path.insert(0,str(here.parent/'visual0331'))
from client_qa import launcher
output.mkdir(parents=True,exist_ok=True)
game=output/'client';game.mkdir();mods=game/'mods';mods.mkdir()
for f in (client/'overrides/mods').glob('*.jar'):
 if not f.name.lower().startswith('isekai-'):shutil.copy2(f,mods/f.name)
for f in deps.glob('*.jar'):shutil.copy2(f,mods/f.name)
target=mods/'Isekai-0.3.39.jar';shutil.copy2(candidate,target)
classes=output/'classes';classes.mkdir()
forge=client/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
libs=[p for p in sorted(client.joinpath('libraries').rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools'))]
cp=os.pathsep.join(map(str,[candidate,forge,*libs,*mods.glob('*.jar')]))
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),str(here/'SkillMenuNativeQA.java')],check=True)
with zipfile.ZipFile(target,'a',zipfile.ZIP_DEFLATED) as z:
 for f in classes.rglob('*.class'):z.write(f,f.relative_to(classes).as_posix())
(game/'options.txt').write_text('version:3465\nfullscreen:false\npauseOnLostFocus:false\nrenderDistance:4\nsimulationDistance:4\nmaxFps:30\nenableVsync:false\nguiScale:3\nsoundCategory_master:0.0\nsoundCategory_music:0.0\nonboardAccessibility:false\n')
cmd=launcher(client,game)
# Remove auto-join. This test opens the real route from the title screen.
for flag in ['--quickPlayMultiplayer','--quickPlayPath']:
 while flag in cmd:
  i=cmd.index(flag);del cmd[i:i+2]
wide=sys.argv[6] in ('wide','scale2')
scale={'scale2':2,'scale4':4}.get(sys.argv[6],3)
opts=game/'options.txt'
opts.write_text(opts.read_text().replace('guiScale:3','guiScale:'+str(scale)))
size=('1672','940') if wide else ('1280','720')
if scale==2:size=('1114','626')
if scale==4:size=('1680','960')
for flag,value in zip(('--width','--height'),size):
 if flag in cmd:cmd[cmd.index(flag)+1]=value
 else:cmd.extend([flag,value])
cmd[1:1]=['-Disekai.skills039.qa=true','-Disekai.skills039.size='+sys.argv[6],'-Disekai.skills039.wide='+str(wide).lower()]
with (output/'game.log').open('w') as log:
 p=subprocess.Popen(cmd,cwd=game,stdout=log,stderr=subprocess.STDOUT,env=dict(os.environ,LIBGL_ALWAYS_SOFTWARE='1',ALSOFT_DRIVERS='null'))
 try:
  evidence=game/'skill-native-evidence'
  for _ in range(400):
   if (evidence/'FAILED.txt').exists():raise RuntimeError((evidence/'FAILED.txt').read_text())
   if (evidence/'PASS.txt').exists():
    print((evidence/'PASS.txt').read_text(),flush=True);break
   if p.poll() is not None:raise RuntimeError('Skill menu client exited')
   time.sleep(2)
  else:raise RuntimeError('Skill menu client timed out')
 finally:
  p.terminate()
  try:p.wait(timeout=15)
  except subprocess.TimeoutExpired:p.kill()
