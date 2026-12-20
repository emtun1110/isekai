"""Build the approved UI-only delta over the byte-verified public 0.0.5 mod."""
from pathlib import Path
from zipfile import ZipFile
import hashlib, os, re, subprocess, sys

ROOT=Path(__file__).resolve().parents[1]
OLD,NEW='0.0.5','0.0.6'
base,server=map(lambda x:Path(x).resolve(),sys.argv[1:3])
assert hashlib.sha256(base.read_bytes()).hexdigest()=='ba780e26b9843fa7bee095d0e074404f2f6e44b4020255fa4a82364899dc7902'
os.chdir(ROOT)
out=Path('output/V2')
classes=out/'classes341'
classes.mkdir(parents=True,exist_ok=True)
lib=server/'libraries'
forge=list(lib.glob('net/minecraftforge/forge/*/*-server.jar'))
assert len(forge)==1
cp=os.pathsep.join(map(str,[base,*forge,*sorted(lib.rglob('*.jar')),*sorted((server/'mods').glob('irons_spellbooks-*.jar')),*sorted((server/'mods').glob('rpgleveling-*.jar'))]))
ecj=Path('work/ecj.jar')
assert hashlib.sha256(ecj.read_bytes()).hexdigest()=='97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e'
stubs=sorted(Path('work/v65/stubs').glob('*.java'))
keep={'PactMayDao','PactMenuHub','PactMayaData','PactMayaViews','PactAtlas','PactAwake'}
src=[Path('v2/hud')/(x+'.java') for x in sorted(keep)]
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),'v2/PatchMayDao.java','v2/hud/InventoryScreen.java',*map(str,src+stubs)],check=True)
legacy={'vn/isekai/'+x+'.class' for x in ('SmartDesk','JournalScreen','JournalScreen$Tab')}
with ZipFile(base) as z:
    assert z.testzip() is None
    data={name:z.read(name) for name in z.namelist()}
    for name in legacy:
        (classes/name).parent.mkdir(parents=True,exist_ok=True)
        (classes/name).write_bytes(data[name])
subprocess.run(['java','-cp',str(classes)+os.pathsep+cp,'PatchMayDao','--views',str(classes)],check=True)
for name in legacy:
    data[name]=(classes/name).read_bytes()
for p in (classes/'vn/isekai').glob('*.class'):
    if p.stem.split('$')[0] in keep:
        data[p.relative_to(classes).as_posix()]=p.read_bytes()
toml=data['META-INF/mods.toml']
assert toml.count(b'version="0.0.5"')==2
data['META-INF/mods.toml']=toml.replace(b'version="0.0.5"',b'version="0.0.6"').replace(b'Alt + V',b'M')
with ZipFile(out/f'Isekai-{NEW}.jar','w') as z:
    for name,body in sorted(data.items()):
        z.writestr(name,body)
print('MAYA OVERLAY BUILD PASS')
