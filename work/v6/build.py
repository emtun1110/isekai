from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED
from pathlib import Path as P
import subprocess,hashlib
base=P('../run/b5.jar')
assert hashlib.sha256(base.read_bytes()).hexdigest()=='771db22f2cd975380ac2ba5cec7624d892cf642e9bac316e11da49b26e84405f'
subprocess.run(['bash','compile'],check=True)
with ZipFile(base) as orig:
 d={k:orig.read(k) for k in orig.namelist()}
for k in ('META-INF/mods.toml','vn/isekai/Fast.class'):
 d[k]=d[k].replace(b'1.1.2-beta.5',b'1.1.2-beta.6').replace(b'Beta 5',b'Beta 6')
for f in P('classes/vn/isekai').glob('*.class'):d['vn/isekai/'+f.name]=f.read_bytes()
with ZipFile('../run/b6.jar','w') as z:
 for k,v in d.items():z.writestr(ZipInfo(k),v,ZIP_DEFLATED)
print(hashlib.sha256(P("../run/b6.jar").read_bytes()).hexdigest())
