"""Apply the local tower draft to a fully built official/combined ISEKAI 0.1.13 mod."""
from pathlib import Path
import hashlib
import os
from subprocess import run
import sys
from tempfile import TemporaryDirectory, NamedTemporaryFile
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED

ROOT = Path(__file__).resolve().parents[1]
base, server, dest = (Path(x).resolve() for x in sys.argv[1:4])
if base == dest:
    raise ValueError("Never overwrite the release input")
lib = server / 'libraries'
forge = list(lib.glob('net/minecraftforge/forge/*/*-server.jar'))
assert len(forge) == 1
java = os.getenv("JAVA", "java")
lib_cp = [*forge, *sorted(lib.rglob('*.jar')), *sorted((server/'mods').glob('rpgleveling-*.jar'))]
ecj = ROOT / 'work/ecj.jar'
assert hashlib.sha256(ecj.read_bytes()).hexdigest() == '97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e'
with ZipFile(base) as z:
    assert z.testzip() is None and len(z.namelist()) == len(set(z.namelist()))
    data = {p: z.read(p) for p in z.namelist()}
version = os.getenv('ISEKAI_TOWER_BUILD_VERSION', '0.1.13')
assert data['META-INF/mods.toml'].count(f'version="{version}"'.encode('ascii')) == 2
prefix = 'vn/isekai/'
hooks = ['Zones', 'Isekai', 'Combat', 'Menagerie$Warden']
assert not any(n.startswith(prefix+'PactTowerVariety') or n.startswith(prefix+'TowerProfiles') for n in data)
probe = sys.argv[4:] == ['--probe']
if sys.argv[4:] and not probe:
    raise ValueError('Optional flag: --probe')
with TemporaryDirectory() as temp:
    t = Path(temp)
    cp = os.pathsep.join(map(str, [t, base, *lib_cp]))
    inputs = ['v2/PatchTowerVariety.java','v2/PatchRoomExit.java','v2/PatchBossMotion.java','v2/hud/TowerProfiles.java','v2/hud/PactTowerVariety.java',
              'v2/tests/tower/TowerDiversityCheck.java']
    if probe:
        inputs.append('v2/tests/tower/TowerDiversityForgeCheck.java')
    run([java,'-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',temp,*inputs],cwd=ROOT,check=True)
    run([java,'-cp',temp,'vn.isekai.TowerDiversityCheck'],check=True)
    for name in hooks:
        p = prefix+name+'.class'
        (t/p).write_bytes(data[p])
    run([java,'-cp',cp,'PatchTowerVariety',temp],check=True)
    run([java,'-cp',cp,'PatchRoomExit',str(t/prefix/'Isekai.class')],check=True)
    run([java,'-cp',cp,'PatchBossMotion',str(t/prefix/'Menagerie$Warden.class')],check=True)
    for p in (t/prefix).glob('*.class'):
        if p.stem in hooks or p.stem.split('$')[0] in {'TowerProfiles','PactTowerVariety',*hooks,*(['TowerDiversityForgeCheck'] if probe else [])}:
            data[p.relative_to(t).as_posix()] = p.read_bytes()
# Old verified base classes still embed the prior menu opener in player hints.
from key_profile import apply_legacy_menu_hints
print("MENU N HINTS",apply_legacy_menu_hints(data))
dest.parent.mkdir(parents=True,exist_ok=True)
with NamedTemporaryFile(prefix='tower-draft-',suffix='.jar',dir=dest.parent,delete=False) as f:
    target = Path(f.name)
try:
    with ZipFile(target,'w') as z:
        for name, body in sorted(data.items()):
            z.writestr(ZipInfo(name),body,compress_type=ZIP_DEFLATED)
    with ZipFile(target) as z:
        assert z.testzip() is None and (prefix+'TowerDiversityForgeCheck.class' in z.namelist()) == probe
    target.replace(dest)
finally:
    target.unlink(missing_ok=True)
print("TOWER DIVERSITY DRAFT", hashlib.sha256(dest.read_bytes()).hexdigest())
