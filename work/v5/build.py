from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED
from pathlib import Path as P
import subprocess,hashlib
base=P('../run/b4.jar')
assert hashlib.sha256(base.read_bytes()).hexdigest()=='6ed04da16e577242c92ad18a9d0764830a2ae31b3a791967f5961b196a4a9b79'
subprocess.run(['bash','compile'],check=True)
with ZipFile(base) as orig:
 d={k:orig.read(k) for k in orig.namelist()}
for k in ('META-INF/mods.toml','vn/isekai/Fast.class'):
 d[k]=d[k].replace(b'1.1.2-beta.4',b'1.1.2-beta.5').replace(b'Beta 4',b'Beta 5')
for f in P('classes/vn/isekai').glob('Star*.class'):d['vn/isekai/'+f.name]=f.read_bytes()
with ZipFile('../run/b5.jar','w') as z:
 for k,v in d.items():z.writestr(ZipInfo(k),v,ZIP_DEFLATED)
print(hashlib.sha256(P('../run/b5.jar').read_bytes()).hexdigest())
