"""QA overlay only. Build to a fresh output path, never edit a live instance."""
import argparse,hashlib,sys,zipfile,tempfile,os,subprocess
from pathlib import Path
here=Path(__file__).resolve().parent
sys.path.insert(0,str(here.parent))
import celestial_art,check_models
def build():
 p=argparse.ArgumentParser()
 for k in ('base','libraries','mods','ecj','output'):p.add_argument(k,type=Path)
 p.add_argument('--release',action='store_true',help='versioned 0.3.21 release candidate (no QA classes)')
 p.add_argument('--studio',action='store_true',help='isolated world only: adds audit and GUI gallery')
 a=p.parse_args()
 if a.release and a.studio:p.error('release must not contain QA classes')
 assert hashlib.sha256(a.base.read_bytes()).hexdigest()=='1bc1d4a1b1ec5bbe0a16878cdc8401d48f95084d36ac527448f50750e6c346e4'
 if a.output.exists():p.error('choose a new output path')
 forge=list(a.libraries.rglob('forge-1.20.1-47.4.28-client.jar'))
 assert len(forge)==1
 jars=[a.base,*forge]+[f for f in sorted(a.libraries.rglob('*.jar')) if f not in forge and not any(t in f.name for t in ('-slim','-extra','server-','installertools'))]+list(a.mods.glob('*.jar'))
 with tempfile.TemporaryDirectory() as tmp:
  src=[here.parent/'hud'/(n+'.java') for n in ('CelestialForge','CelestialPlumes','PactGearWingsMixin','CelestialWardrobe','PactGearModelClient','PactGearArmorDetails','CelestialCombatProfile','PactGearAffixes','PactGearCombat','PactGearClient','PactAppraisal','PactAppraisalMath','CelestialFxMotion','CelestialFxPreferences','CelestialFxSettings','CelestialFxScreen','PactGearFxPlan','PactGearDropVisualClient','PactWire','PactKeys')]
  if a.studio:src.extend([here/'CelestialStudioQA.java',here/'Audit.java'])
  subprocess.run(['java','-jar',str(a.ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,jars)),'-d',tmp,*map(str,src)],check=True)
  files={q.relative_to(tmp).as_posix():q.read_bytes() for q in Path(tmp).rglob('*.class')}
  with zipfile.ZipFile(a.base) as old:
   assert not ({'vn/isekai/CelestialStudioQA.class','vn/isekai/Audit.class'} & set(old.namelist()))
  files['vn/isekai/celestial.tsv']=(here/'items.tsv').read_bytes()
  if a.release:
   with zipfile.ZipFile(a.base) as old:
    toml=old.read('META-INF/mods.toml');assert toml.count(b'version=\"0.3.20\"')==2
    files['META-INF/mods.toml']=toml.replace(b'version=\"0.3.20\"',b'version=\"0.3.21\"')
  with zipfile.ZipFile(a.base) as orig,zipfile.ZipFile(a.output,'x',8,compresslevel=2) as z:
   class Store:
    def __setitem__(self,k,v):z.writestr(k,v)
   celestial_art.install(Store())
   for k,v in files.items():z.writestr(k,v)
   for k in orig.namelist():
    if k not in z.NameToInfo:z.writestr(k,orig.read(k))
 check_models.verify(a.output)
if __name__=='__main__':build()
