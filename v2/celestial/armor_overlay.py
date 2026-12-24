"""Overlay wearable-only armor/wings changes onto an exact official/QA mod JAR.
Args: input.jar server_dir client_install ecj.jar output.jar
No source data mutation or game version changes. Every non-whitelisted entry
must be byte-identical. The caller handles version promotion/release separately.
"""
from pathlib import Path
import hashlib,json,os,sys,subprocess,tempfile,zipfile
HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parent))
from check_armor_visual import resources,check
CLASSES=('PactGearArmorDetails','CelestialPlumes','CelestialWingFit')
def allowed_class(name):
 return any(name==f'vn/isekai/{x}.class' or name.startswith(f'vn/isekai/{x}$') and name.endswith('.class') for x in CLASSES)
def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()
def verify(old,new):
 with zipfile.ZipFile(old) as a,zipfile.ZipFile(new) as b:
  assert a.testzip() is None and b.testzip() is None
  oldnames=set(a.namelist());newnames=set(b.namelist())
  assert len(oldnames)==len(a.namelist()) and len(newnames)==len(b.namelist())
  assert oldnames<=newnames
  pngs=check(b,a);changed=[];unchanged=0
  for name in sorted(newnames):
   same=name in oldnames and a.read(name)==b.read(name)
   if same:unchanged+=1;continue
   assert name in pngs or allowed_class(name),('unexpected byte change',name)
   changed.append(name)
  assert b.read('META-INF/mods.toml')==a.read('META-INF/mods.toml')
  assert all(f'vn/isekai/{x}.class' in newnames for x in CLASSES)
  assert not any('WearableClientQA' in n or 'CelestialWingFitCheck' in n for n in newnames)
  assert pngs<=set(changed),('all wearable resources regenerated',len(pngs&set(changed)))
  print('WEARABLE OVERLAY EXACT PASS',unchanged,'unchanged entries',len(changed),'allowed wearable-only changes')
  print('INPUT',sha(old),'OUTPUT',sha(new),flush=True)
  return changed

def build(old,server,client,ecj,new):
 assert old.is_file() and not new.exists()
 forge=client/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
 assert forge.is_file()
 libs=[old,forge]+[p for d in (server/'libraries',client/'libraries',client/'overrides/mods',server/'mods')
                 for p in sorted(d.rglob('*.jar')) if 'isekai-' not in p.name.lower()
                 and not any(s in p.name for s in ('-slim','-extra','server-','installertools'))]
 with tempfile.TemporaryDirectory() as td:
  dst=Path(td)
  subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',
    os.pathsep.join(map(str,dict.fromkeys(libs))),'-d',str(dst),*[str(HERE.parent/'hud'/(x+'.java')) for x in CLASSES]],check=True)
  files={x.relative_to(dst).as_posix():x.read_bytes() for x in dst.rglob('*.class')}
  assert all(allowed_class(n) for n in files)
  files.update(dict(resources()))
  new.parent.mkdir(parents=True,exist_ok=True)
  with zipfile.ZipFile(old) as orig,zipfile.ZipFile(new,'x',zipfile.ZIP_DEFLATED,compresslevel=4) as out:
   assert all(n in orig.namelist() or allowed_class(n) for n in files)
   for info in orig.infolist():
    if info.filename not in files:out.writestr(info,orig.read(info.filename))
   for name,data in sorted(files.items()):out.writestr(name,data)
 changed=verify(old,new)
 new.with_suffix('.wearable-entries.json').write_text(json.dumps({'input_sha256':sha(old),'output_sha256':sha(new),'changed':changed},indent=2)+'\n')

if __name__=='__main__':
 if len(sys.argv)==4 and sys.argv[1]=='--verify':verify(Path(sys.argv[2]),Path(sys.argv[3]))
 else:build(*[Path(x).resolve() for x in sys.argv[1:6]])
