from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED
from pathlib import Path as P
import subprocess,hashlib
base=P('../run/b6.jar')
assert hashlib.sha256(base.read_bytes()).hexdigest()=='5a392343b182c500030ccba3a636500ad19175ef56af280dae32ff1da072bd01'
subprocess.run(['bash','compile'],check=True)
with ZipFile(base) as orig:
 d={k:orig.read(k) for k in orig.namelist()}
d["META-INF/mods.toml"]=d["META-INF/mods.toml"].replace(b"1.1.2-beta.6",b"1.1.2-beta.6.1")
for f in sorted(P("classes/vn/isekai").glob("Pact*.class")):d['vn/isekai/'+f.name]=f.read_bytes()
with ZipFile('../run/b61.jar','w') as z:
 for k,v in d.items():z.writestr(ZipInfo(k),v,ZIP_DEFLATED)
print(hashlib.sha256(P("../run/b61.jar").read_bytes()).hexdigest())
