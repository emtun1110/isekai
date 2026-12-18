from pathlib import Path as P
from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED
import hashlib
base=P('../run/b3.jar')
assert hashlib.sha256(base.read_bytes()).hexdigest()=='8e3c938860a1372e3c98daa2a107c1b472cdb3cc57ca798a1f1e77a2a560c14c'
with ZipFile(base) as z:data={n:z.read(n) for n in z.namelist()}
k='META-INF/mods.toml'
data[k]=data[k].replace(b'1.1.2-beta.3',b'1.1.2-beta.4')
k='vn/isekai/Fast.class'
assert data[k].count(b'Beta 3')==1
data[k]=data[k].replace(b'Beta 3',b'Beta 4')
for n in ['Keeper','ArenaCache','Warm']:
 k='vn/isekai/'+n+'.class'
 data[k]=(P('classes')/k).read_bytes()
with ZipFile('../run/b4.jar','w') as z:
 for k,v in data.items():z.writestr(ZipInfo(k),v,ZIP_DEFLATED)
