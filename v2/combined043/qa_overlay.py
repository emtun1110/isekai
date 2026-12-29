"""Copy only test classes into the exact package jar for native QA."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import sys
exact, raw, test, out=map(Path,sys.argv[1:5])
with ZipFile(exact) as a, ZipFile(raw) as b, ZipFile(test) as c:
    assert set(a.namelist())==set(b.namelist())
    assert [n for n in a.namelist() if a.read(n)!=b.read(n)]==['META-INF/mods.toml']
    assert set(b.namelist()) <= set(c.namelist())
    assert all(c.read(n)==b.read(n) for n in b.namelist())
    extras=set(c.namelist())-set(b.namelist())
    assert extras and all(n.startswith('vn/isekai/') and n.endswith('.class') for n in extras)
    with ZipFile(out,'w',ZIP_DEFLATED,compresslevel=3) as z:
        for i in a.infolist():
            z.writestr(i,a.read(i))
        for n in sorted(extras):
            z.writestr(n,c.read(n))
with ZipFile(exact) as a, ZipFile(out) as b:
    assert b.testzip() is None
    assert all(b.read(n)==a.read(n) for n in a.namelist())
    assert set(b.namelist())-set(a.namelist())==extras
print('COMBINED EXACT NATIVE QA OVERLAY PASS',len(extras))
