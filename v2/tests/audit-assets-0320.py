"""0.3.20 is stability remediation, not a visual/balance/data redesign.
Compare actual published 0.3.19 server JAR; preserve every model, texture,
registered sound resource, data filename, and unrelated datapack byte.
"""
from io import BytesIO
from zipfile import ZipFile
from pathlib import Path
import hashlib,re,sys
with ZipFile(sys.argv[1]) as old:
    matches=[n for n in old.namelist() if n.endswith('/mods/Isekai-0.3.19.jar')]
    assert len(matches)==1
    baseline=old.read(matches[0])
assert hashlib.sha256(baseline).hexdigest()=='06c29d544183547d44bb53206e142f36441ee4a0b84a009f27436b7e6d1de8b7'
with ZipFile(BytesIO(baseline)) as a,ZipFile(sys.argv[2]) as b:
    models={n for n in a.namelist() if n.startswith(('assets/isekai/models/','assets/isekai/textures/','assets/isekai/sounds/','assets/minecraft/models/')) or n=='assets/isekai/sounds.json'}
    candidate={n for n in b.namelist() if n.startswith(('assets/isekai/models/','assets/isekai/textures/','assets/isekai/sounds/','assets/minecraft/models/')) or n=='assets/isekai/sounds.json'}
    assert models==candidate,('changed model/audio/texture paths',models^candidate)
    assert all(a.read(n)==b.read(n) for n in models),'changed model/audio/texture bytes'
    aud=[n for n in models if n.endswith('.ogg')]; assert len(aud)==12
    assets={n for n in a.namelist() if n.startswith('assets/')}
    assert assets=={n for n in b.namelist() if n.startswith('assets/')} and all(a.read(n)==b.read(n) for n in assets), 'unexpected asset delta (including key defaults/lang/audio)'
    data={n for n in a.namelist() if n.startswith('data/')}
    assert data=={n for n in b.namelist() if n.startswith('data/')},'datapack path changes'
    affected=[]
    for n in sorted(data):
        before=a.read(n);expected=before;m=re.fullmatch(r'data/i2/functions/take/forge(\d+)\.mcfunction',n)
        if m:
            j=int(m.group(1));assert 0<=j<48
            tier=j//12;old=('Xưởng sao • Bậc '+str(tier+1)).encode();new=('Xưởng sao • Bậc '+('I','II','III','IV')[tier]).encode();assert before.count(old)==1
            expected=before.replace(old,new);affected.append(n)
        assert b.read(n)==expected,('unexpected datapack delta',n)
    assert len(affected)==48
    previous={n for n in a.namelist() if n.endswith('.class')};after={n for n in b.namelist() if n.endswith('.class')}
    assert previous<=after,('removed prior classes',previous-after)
    print('AUDIT REMEDIATION ASSET INVARIANTS PASS',len(models),'EXACT MODEL TEXTURE AUDIO FILES',len(aud),'SOUNDS',len(data)-48,'EXACT DATAPACK FILES 48 ROMAN ONLY',len(previous),'PRIOR CLASSES RETAINED')
