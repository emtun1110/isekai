"""Compile only world0334 overlays on the exact official 0.3.33 JAR."""
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
import hashlib,sys,os,subprocess
base,libs,ecj,out=map(lambda x:Path(x).resolve(),sys.argv[1:5])
root=Path(__file__).resolve().parents[1]
here=Path(__file__).resolve().parent
assert hashlib.sha256(base.read_bytes()).hexdigest()=="dfa21c41d467bcd31f73c63b25c9471a83aba3d6c6b4067c0cc95e09a42030bd"
assert hashlib.sha256(ecj.read_bytes()).hexdigest()=="97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e"
subprocess.run([sys.executable,str(here/'generate_structures.py')],check=True)
subprocess.run([sys.executable,str(here/'structures_check.py')],check=True)
out.mkdir(parents=True,exist_ok=False);classes=out/'classes';classes.mkdir()
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file()
jars=[p for p in sorted(libs.rglob('*.jar')) if p!=forge and not any(s in p.name for s in ('-slim','-extra','installertools'))]
# Caller optionally supplies the exact mod folder for rpgleveling/Champions symbols.
if len(sys.argv)>5:jars.extend(Path(sys.argv[5]).resolve().glob('*.jar'))
cp=os.pathsep.join(str(x.resolve()) for x in [base,forge,*jars])
java=os.environ.get('JAVA','java')
names=['PactWorldRules','PactWorldEventData','PactWorldDirector','PactWildEvents','PactWild','TreasureDrops','PactTravelServer','PactWorldWeekly','PactWorldChill','PactWorldRelic','PactWorldExploreNet','PactWorldExploreScreen']
subprocess.run([java,'-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*[str(root/'hud'/f'{n}.java') for n in names],str(here/'PatchWorldExplore.java')],check=True)
subprocess.run([java,'-cp',str(classes)+os.pathsep+cp,'PatchWorldExplore',str(base),str(classes)],check=True)
overlay={str(x.relative_to(classes)).replace(os.sep,'/'):x.read_bytes() for x in classes.rglob('*.class') if str(x.relative_to(classes)).startswith('vn/isekai/')}
for x in (here/'resources').rglob('*'):
 if x.is_file():overlay[str(x.relative_to(here/'resources')).replace(os.sep,'/')]=x.read_bytes()
with ZipFile(base) as a,ZipFile(out/'Isekai-World0334-QA.jar','w',ZIP_DEFLATED,compresslevel=3) as b:
 for k in a.infolist():
  if k.filename not in overlay:b.writestr(k,a.read(k.filename))
 for k,v in sorted(overlay.items()):b.writestr(k,v)
with ZipFile(base) as a,ZipFile(out/'Isekai-World0334-QA.jar') as b:
 assert b.testzip() is None and len(b.namelist())==len(set(b.namelist()))
 assert not any('/gui/cosmetics/' in n or n.endswith('.ysm') or 'NativeQA' in n or 'ForgeCheck' in n for n in b.namelist())
 for n in a.namelist():
  if n not in overlay:assert a.getinfo(n).CRC==b.getinfo(n).CRC,n
 print('WORLD0334 EXACT OVERLAY BUILD PASS')
