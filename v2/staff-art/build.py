"""Build the staff artwork overlay locally. Never change the release version."""
import hashlib,zipfile,subprocess,sys,tempfile
from pathlib import Path
here=Path(__file__).resolve().parent
base,ecj,dest=map(Path,sys.argv[1:])
def check(p,h):
 if hashlib.sha256(p.read_bytes()).hexdigest()!=h: raise ValueError(str(p))
check(base,'26c378aa0a688b6f46f819b51631c7e0080a5ca9d769ce07bc0131683b7fed39')
check(ecj,'97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e')
with tempfile.TemporaryDirectory() as tmp:
 t=Path(tmp)
 src=(here.parent/'astral14/src/AstralGearPolish.java').read_text()
 pos=src.index('  if(scene==null',src.index(' meshFrame('))
 src=src[:pos]+'''  if(scene!=null && scene.parts() instanceof StaffArt art)
   return art.frame(age,mode,scene.motion(),budget);
'''+src[pos:]
 pos=src.index('if(cast==null',src.index(' staffScene('))
 src=src[:pos]+'''
  if(cast!=null && cast.kind()==PactGearFxPlan.G && !base.parts().isEmpty())
   return new PactCinematicGearFx.Scene(new StaffArt(cast,base),base.lifetime(),base.motion());
  '''+src[pos:]
 (t/'AstralGearPolish.java').write_text(src)
 subprocess.run(['java','-jar',ecj,'-17','-proc:none','-encoding','UTF-8','-d',t,'-cp',base,t/'AstralGearPolish.java',here/'StaffArt.java'],check=True)
 overlay={p.relative_to(t).as_posix():p.read_bytes() for p in t.rglob('*.class')}
 assert all(k.startswith(('vn/isekai/StaffArt','vn/isekai/AstralGearPolish')) for k in overlay)
 with zipfile.ZipFile(base) as old,zipfile.ZipFile(dest,'x') as new:
  for name in sorted(set(old.namelist())|overlay.keys()):
   new.writestr(zipfile.ZipInfo(name),overlay[name] if name in overlay else old.read(name),compress_type=zipfile.ZIP_DEFLATED)
 with zipfile.ZipFile(base) as old,zipfile.ZipFile(dest) as new:
  assert new.testzip()==None
  assert all(new.read(n)==old.read(n) for n in old.namelist() if n not in overlay)
  print('Staff preview only', sorted(overlay))
