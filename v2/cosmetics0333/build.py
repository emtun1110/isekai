"""Reproducible code-only cosmetic overlay. No community portraits or YSM model archives."""
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
import hashlib,os,subprocess,sys
base,libs,ecj,out=map(lambda x:Path(x).resolve(),sys.argv[1:5])
root=Path(__file__).resolve().parents[1]
here=Path(__file__).resolve().parent
assert hashlib.sha256(base.read_bytes()).hexdigest()=="d3aa6504f59af335e70d74219127990bceee59a8e400fe05c1342856971303ab"
assert hashlib.sha256(ecj.read_bytes()).hexdigest()=="97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e"
out.mkdir(parents=True,exist_ok=False);classes=out/'classes';classes.mkdir()
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file()
jars=[p for p in sorted(libs.rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools'))]
cp=os.pathsep.join(str(x.resolve()) for x in [base,forge,*jars])
java=os.environ.get('JAVA','java')
names=['PactCosmeticCatalog','PactCosmeticGallery','PactCosmeticReveal','PactCosmeticAuthority','PactCosmeticServer','PactCosmeticNet','PactCosmeticScreen','PactGuildOreGuard']
subprocess.run([java,'-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*[str(root/'hud'/f'{n}.java') for n in names],str(here/'PatchCosmeticPreview.java')],check=True)
subprocess.run([java,'-cp',str(classes)+os.pathsep+cp,'PatchCosmeticPreview',str(base),str(classes)],check=True)
overlay={str(x.relative_to(classes)).replace(os.sep,'/'):x.read_bytes() for x in classes.rglob('*.class') if str(x.relative_to(classes)).startswith('vn/isekai/')}
for folder,target in [('gallery-stage','gallery-stage'),('reveal-stage','cosmetic-reveal')]:
 for i in range(1,9):overlay[f'assets/isekai/textures/gui/{target}/{i}.png']=(here/folder/f'{i}.png').read_bytes()
with ZipFile(base) as a,ZipFile(out/'Isekai-Cosmetic-System-QA.jar','w',ZIP_DEFLATED,compresslevel=3) as b:
 for k in a.infolist():
  if k.filename not in overlay:b.writestr(k,a.read(k.filename))
 for k,v in sorted(overlay.items()):b.writestr(k,v)
with ZipFile(base) as a,ZipFile(out/'Isekai-Cosmetic-System-QA.jar') as b:
 assert b.testzip() is None and len(b.namelist())==len(set(b.namelist()))
 assert not any('/gui/cosmetics/' in n or n.endswith('.ysm') or 'NativeQA' in n for n in b.namelist())
 assert sorted(n for n in a.namelist() if a.getinfo(n).CRC!=b.getinfo(n).CRC)==['vn/isekai/Guild.class','vn/isekai/PactAtlas.class','vn/isekai/PactIndex.class']
 print('CODE-ONLY COSMETIC BUILD PASS')
