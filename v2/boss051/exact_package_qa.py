"""Run native tests on exact packaged release bytes, with test probes only in QA jar."""
from zipfile import ZipFile, ZIP_DEFLATED
from pathlib import Path
import hashlib, sys
root=Path(sys.argv[1]); staging=Path(sys.argv[2]); version=sys.argv[3]
with ZipFile(staging/f'Isekai-{version}-Server.zip') as s, ZipFile(staging/f'ISEKAI-{version}-Client.mrpack') as c:
    binary=s.read(f'Server/mods/Isekai-{version}.jar')
    assert binary==c.read(f'overrides/mods/Isekai-{version}.jar')
exact=root/'exact.jar';exact.write_bytes(binary)
old=root/'candidate.jar';qa=root/'qa.jar';newqa=root/'exact-qa.jar'
with ZipFile(old) as a, ZipFile(exact) as b, ZipFile(qa) as q, ZipFile(newqa,'w',ZIP_DEFLATED,compresslevel=3) as out:
    names=set(a.namelist());assert names==set(b.namelist()) and names<=set(q.namelist())
    assert [n for n in a.namelist() if a.read(n)!=b.read(n)]==['META-INF/mods.toml']
    assert all(a.read(n)==q.read(n) for n in names)
    tests=set(q.namelist())-names;assert tests and all(n.endswith('.class') and ('ForgeCheck' in n) for n in tests),tests
    for e in b.infolist():out.writestr(e,b.read(e.filename))
    for n in sorted(tests):out.writestr(n,q.read(n))
with ZipFile(exact) as b, ZipFile(newqa) as q:
    assert all(b.read(n)==q.read(n) for n in b.namelist()) and q.testzip() is None
old.unlink();exact.rename(old);qa.unlink();newqa.rename(qa)
print('EXACT PACKAGED GAME JAR PASS',hashlib.sha256(binary).hexdigest(),len(tests),'disposable test probe entries only')
