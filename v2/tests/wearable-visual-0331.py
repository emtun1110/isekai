import sys,zipfile,hashlib
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import wearable_visual_0331 as w
from celestial.check_armor_visual import check,pixels
base=Path(sys.argv[1])
with zipfile.ZipFile(base) as old:
    overlay={}
    names=w.append(overlay,old)
    assert len(names)==232
    assert all('armor/' in n or '/gear/wings_b' in n or '/item/gear/f' in n for n in names)
    assert len({hashlib.sha256(b).digest() for b in overlay.values()})>200
    assert sum(old.read(n)!=b for n,b in overlay.items())>150
    for n,b in overlay.items():
        dims=(128,64) if '/armor/' in n else (64,32) if 'wings_b' in n else (64,64)
        assert [p[3] for p in pixels(b,*dims)]==[p[3] for p in pixels(old.read(n),*dims)],('mask changed',n)
    check(None,old)
    if len(sys.argv)>2:
        with zipfile.ZipFile(sys.argv[2]) as candidate:
            assert candidate.testzip() is None
            assert all(candidate.read(n)==overlay[n] for n in names)
            check(candidate,old)
    print('WEARABLE VISUAL 0331 PASS',len(names),'resources, alpha masks identical; named armor palettes, tier atlases and wing skins')
