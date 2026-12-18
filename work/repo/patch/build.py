from pathlib import Path
from hashlib import sha256
from zipfile import ZipFile, ZIP_DEFLATED
from subprocess import run
from urllib.request import urlopen
import os, sys, tempfile

def check(data, digest):
    if sha256(data).hexdigest()!=digest:
        raise ValueError("Unexpected SHA-256")
    return data

base=check(Path(sys.argv[1]).read_bytes(),'cba7698f0f758727178d759c17df50450bcfc1c7d0f6e59882c6f1f87a700c86')
def tool(name,path,digest):
    jar=Path(name+'.jar')
    if not jar.exists():
        jar.write_bytes(check(urlopen('https://repo.maven.apache.org/maven2/'+path).read(),digest))
    check(jar.read_bytes(),digest)
    return str(jar)
asm=tool('asm','org/ow2/asm/asm/9.7.1/asm-9.7.1.jar','8cadd43ac5eb6d09de05faecca38b917a040bb9139c7edeb4cc81c740b713281')
ecj=tool('ecj','org/eclipse/jdt/ecj/3.38.0/ecj-3.38.0.jar','97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e')
def java(*args):
    run(['java',*args],check=True)
def compile_to(folder,paths,*files):
    java('-jar',ecj,'-17','-encoding','UTF-8','-proc:none','-cp',os.pathsep.join(map(str,paths)),'-d',folder,*files)

with tempfile.TemporaryDirectory() as tmp:
    t=Path(tmp)
    game=t/'base.jar'
    game.write_bytes(base)
    classes=t/'classes'
    tests=t/'tests'
    compile_to(classes,[game,asm],'ServerPlayer.java','ItemStack.java','Capacity.java','Patch.java')
    compile_to(tests,[classes,game],'Test.java')
    java('-Xverify:all','-cp',os.pathsep.join(map(str,[tests,classes,game])),'vn.isekai.Test')
    shop='vn/isekai/Shop14.class'
    helper='vn/isekai/Capacity.class'
    meta='META-INF/mods.toml'
    out=Path('Isekai-1.1.2-beta.1.jar')
    with ZipFile(game) as src:
        (t/'old').write_bytes(src.read(shop))
        java('-cp',os.pathsep.join([str(classes),asm]),'Patch',t/'old',t/'new')
        changes={shop:(t/'new').read_bytes(),helper:(classes/helper).read_bytes(),
                 meta:src.read(meta).replace(b'version="1.1.1"',b'version="1.1.2-beta.1"')}
        with ZipFile(out,'w',ZIP_DEFLATED) as dst:
            for name in src.namelist()+[helper]:
                from zipfile import ZipInfo
                dst.writestr(ZipInfo(name),changes[name] if name in changes else src.read(name),ZIP_DEFLATED)
        with ZipFile(out) as dst:
            assert dst.testzip() is None and set(dst.namelist())==set(src.namelist())|{helper}
            assert all(dst.read(k)==(changes[k] if k in changes else src.read(k)) for k in dst.namelist())
            assert b'1.1.2-beta.1' in dst.read(meta)
    print(sha256(out.read_bytes()).hexdigest(),out)
