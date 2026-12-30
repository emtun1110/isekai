from pathlib import Path
import hashlib,zipfile,tempfile,sys,subprocess,os
src=Path(__file__).parent
old,ecj,asm,output=map(Path,sys.argv[1:])
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
assert sha(old)=='aeb349e8504817437fdb46b90921ffb52fbfb4ae61a9f7816cdc83d72330f9a0'
assert sha(ecj)=='97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e'
assert sha(asm)=='adf46d5e34940bdf148ecdd26a9ee8eea94496a72034ff7141066b3eea5c4e9d'
def invoke(*args):subprocess.run(['java',*args],check=True)
compile=['-jar',ecj,'-17','-nowarn','-proc:none','-encoding','UTF-8']
with tempfile.TemporaryDirectory() as td:
 t=Path(td);classes=t/'classes'
 invoke(*compile,'-cp',asm,'-d',t,src/'RenderPatch.java')
 invoke('-cp',str(t)+os.pathsep+str(asm),'RenderPatch',old,classes)
 invoke(*compile,'-cp',str(classes)+os.pathsep+str(old),'-d',classes,*sorted((src/'src').glob('*.java')))
 changes={p.relative_to(classes).as_posix():p.read_bytes() for p in classes.rglob('*.class')}
 allowed={'ArtDirector','HeroConcept','Flow49','PactStaffFx','PactStaffClient','PulseBoard','PactCareerVisualClient','ResonanceHud','SigilFx'}
 assert all(n.startswith('vn/isekai/') for n in changes)
 assert {Path(k).stem.split('$')[0] for k in changes}==allowed
 with zipfile.ZipFile(old) as base,zipfile.ZipFile(output,'w',zipfile.ZIP_DEFLATED) as out:
  for n in sorted(set(base.namelist())|changes.keys()):
   data=changes[n] if n in changes else base.read(n)
   out.writestr(zipfile.ZipInfo(n),data,compress_type=zipfile.ZIP_DEFLATED)
 with zipfile.ZipFile(output) as new,zipfile.ZipFile(old) as base:
  assert new.testzip() is None
  assert all(new.read(n)==base.read(n) for n in base.namelist() if n not in changes)
  print('render-only overlay:',sorted(changes),'entry digest',hashlib.sha256(b''.join(n.encode()+b'\0'+hashlib.sha256(new.read(n)).digest() for n in sorted(new.namelist()))).hexdigest())
