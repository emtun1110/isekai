from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import os,sys,subprocess,hashlib
base,lib,ecj,out=map(Path,sys.argv[1:5])
classes=out.parent/'gallery-classes'
forge=lib/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
cp=os.pathsep.join(map(str,[base,forge,*[x for x in lib.rglob('*.jar') if not any(t in x.name for t in ('-slim','-extra','installertools'))]]))
names=('GallerySync','GalleryClient','MotionClip','GalleryMotion','GalleryMotionClient','PactCosmeticScreen')
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',cp,'-d',str(classes),*[f'v2/hud/{n}.java' for n in names]],check=True)
overlay={x.relative_to(classes).as_posix():x.read_bytes() for x in classes.rglob('*.class')}
assert overlay and all(any(n.startswith(f'vn/isekai/{c}$') or n==f'vn/isekai/{c}.class' for c in names) for n in overlay)
with ZipFile(base) as a,ZipFile(out,'w',ZIP_DEFLATED,compresslevel=3) as b:
 for info in a.infolist():
  if info.filename not in overlay:b.writestr(info,a.read(info.filename))
 for n,data in overlay.items():b.writestr(n,data)
with ZipFile(base) as a,ZipFile(out) as b:
 assert b.testzip() is None and set(b.namelist())==set(a.namelist())|set(overlay)
 assert all(b.read(n)==a.read(n) for n in a.namelist() if n not in overlay)
 assert not any(n.endswith(('.igm','.ysm')) or any(x in n for x in ('MotionStudio','PortraitStudio','MotionProbe')) for n in b.namelist())
print('GALLERY OVERLAY PASS: preserved every non-gallery entry',len(overlay),hashlib.sha256(out.read_bytes()).hexdigest())
