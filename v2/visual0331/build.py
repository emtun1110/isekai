"""Apply the 0.3.31 overlays and store patch to the verified 0.3.30 base."""
from pathlib import Path
import hashlib,json,os,subprocess,sys,zipfile
root=Path(__file__).resolve().parents[2]
base,server,client,ecj,out,deps=map(lambda x:Path(x).resolve(),sys.argv[1:7])
assert hashlib.sha256(base.read_bytes()).hexdigest()=='4856e5a7a82703c82737b380d8896476767579ed393a002eccc1bf70878d3e18'
forge=client/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
assert forge.is_file(), 'install exact Forge client first'
ext=json.loads((root/'v2/gear0328/dependencies.json').read_text())
for d in ext:assert hashlib.sha256((deps/d['name']).read_bytes()).hexdigest()==d['sha256']
libs=[base,forge]+[deps/d['name'] for d in ext]+[f for d in (client/'libraries',server/'libraries',server/'mods',client/'overrides/mods',client/'mods') for f in sorted(d.rglob('*.jar')) if 'isekai-' not in f.name.lower() and not any(s in f.name for s in ('-slim','-extra','server-','installertools'))]
cp=os.pathsep.join(str(f.resolve()) for f in dict.fromkeys(libs))
out.mkdir(parents=True,exist_ok=False);classes=out/'classes';classes.mkdir()
names=(Path(__file__).with_name('sources.txt')).read_text().split()
names.append('PactStore')
assert len(names)==len(set(names))
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),*[str(root/'v2/hud'/(n+'.java')) for n in names]],check=True)
overlay={f.relative_to(classes).as_posix():f.read_bytes() for f in classes.rglob('*.class')}
assert overlay and all(n.startswith('vn/isekai/') for n in overlay)
def replaced(n):return n.startswith('vn/isekai/') and n.endswith('.class') and n.split('/')[-1].split('$')[0].removesuffix('.class') in names
sys.path.insert(0,str(root/'v2'))
from bow_release_audio import append as bow
from wearable_visual_0331 import append as wearable
from combat_audio import append as combat
target=out/'Isekai-0.3.32.jar'
with zipfile.ZipFile(base) as src:
    toml=src.read('META-INF/mods.toml');assert toml.count(b'version="0.3.30"')==2
    overlay['META-INF/mods.toml']=toml.replace(b'version="0.3.30"',b'version="0.3.32"')
    config='isekai.structures.mixins.json'
    mixins=json.loads(src.read(config))
    additions=json.loads(Path(__file__).with_name('mixin-additions.json').read_text())
    for key,values in additions.items():
        assert key in ('mixins','client')
        for name in values:
            assert 'vn/isekai/mixin/'+name+'.class' in overlay and name not in mixins[key]
            mixins[key].append(name)
    overlay[config]=json.dumps(mixins,separators=(',',':')).encode()
    bow(overlay,src);combat(overlay,src);wearable(overlay,src)
    with zipfile.ZipFile(target,'w',zipfile.ZIP_DEFLATED,compresslevel=3) as dst:
        for info in src.infolist():
            if info.filename not in overlay and not replaced(info.filename):dst.writestr(info,src.read(info.filename))
        for n,b in sorted(overlay.items()):dst.writestr(n,b)
with zipfile.ZipFile(target) as z:
    assert z.testzip() is None and len(z.namelist())==len(set(z.namelist()))
print('CORE RELEASE CANDIDATE BUILD PASS',hashlib.sha256(target.read_bytes()).hexdigest(),len(overlay),flush=True)
