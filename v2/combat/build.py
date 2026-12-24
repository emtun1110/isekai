"""Create an isolated candidate only, from the exact verified v0.3.24 mod binary."""
from pathlib import Path
import hashlib,json,sys,subprocess,os,zipfile
root=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(root/'v2'))
from celestial_art import model
from gear_geometry import native_model
base,server,client,ecj,out=map(lambda x:Path(x).resolve(),sys.argv[1:6])
assert hashlib.sha256(base.read_bytes()).hexdigest()=="3f5f633d525e4106818fceb76389e852ad7114371d6e71e941175ec4de9fab7b"
assert hashlib.sha256((server/'mods/Isekai-0.3.24.jar').read_bytes()).hexdigest()==hashlib.sha256(base.read_bytes()).hexdigest()
out.mkdir(parents=True);classes=out/'classes';classes.mkdir()
forge=client/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file()
libs=[base,forge]+[f for d in (client/'libraries',server/'libraries',server/'mods',client/'overrides/mods',client/'mods') for f in sorted(d.rglob('*.jar')) if 'isekai-' not in f.name.lower() and not any(s in f.name for s in ('-slim','-extra','server-','installertools'))]
cp=os.pathsep.join(str(f.resolve()) for f in dict.fromkeys(libs))
names='PactAtlas PactAppraisal PactAppraisalMath PactGearAffixes PactGearCatalog PactGearClient PactGearCombat PactGearCooldown PactGearFxPlan PactGearVisualFx PactKeys PactWire PactNormalAim'.split()
source=[root/'v2/hud'/(n+'.java') for n in names]
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*map(str,source)],check=True)
files={f.relative_to(classes).as_posix():f.read_bytes() for f in classes.rglob('*.class')}
with zipfile.ZipFile(base) as src:
 for i in range(24):
  for g in range(1,13):
   for d in range(2):
    name=f'assets/isekai/models/item/celestial/shield/{i}_{g}_{d}.json'
    assert name in src.namelist()
    files[name]=json.dumps(model('shield',i,g,d),separators=(',',':')).encode()
 for g in range(1,13):
  for d in range(2):
   name=f'assets/isekai/models/item/gear/f12_b{g}'+('_d1' if d else '')+'.json'
   texture=json.loads(src.read(name))['textures']['mat']
   files[name]=json.dumps(native_model(12,g,d,texture),separators=(',',':')).encode()
 toml=src.read('META-INF/mods.toml');assert toml.count(b'version="0.3.24"')==2
 files['META-INF/mods.toml']=toml.replace(b'version="0.3.24"',b'version="0.3.25"')
 target=out/'Isekai-0.3.25-preview.jar'
 with zipfile.ZipFile(target,'w',zipfile.ZIP_DEFLATED,compresslevel=3) as dst:
  for info in src.infolist():
   if info.filename not in files:dst.writestr(info,src.read(info.filename))
  for n,data in sorted(files.items()):dst.writestr(n,data)
with zipfile.ZipFile(target) as z:
 assert z.testzip() is None
 assert not any('GearNormalForgeCheck' in n or 'GearOrdinaryFxForgeCheck' in n for n in z.namelist())
subprocess.run([sys.executable,str(root/'v2/celestial/check_shield_pose.py'),str(target)],check=True)
print('COMBAT PREVIEW JAR PASS',hashlib.sha256(target.read_bytes()).hexdigest(),len(files),'overlaid resources/classes',flush=True)
