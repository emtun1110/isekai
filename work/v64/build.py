from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED
from pathlib import Path as P
import subprocess,hashlib
base=P('../run/b63.jar')
assert hashlib.sha256(base.read_bytes()).hexdigest()=='7e86d4df5ffccde0e209c26503e196f4d44c1d92d26206bfc3f24ed7f5d08646'
subprocess.run(['bash','compile'],check=True)
with ZipFile(base) as orig:
 d={k:orig.read(k) for k in orig.namelist()}
d["META-INF/mods.toml"]=d["META-INF/mods.toml"].replace(b"1.1.2-beta.6.3",b"1.1.2-beta.6.4")
for f in sorted(P("classes/vn/isekai").glob("Pact*.class")):d['vn/isekai/'+f.name]=f.read_bytes()
with ZipFile('../run/b64.jar','w') as z:
 for k,v in d.items():z.writestr(ZipInfo(k),v,ZIP_DEFLATED)
print(hashlib.sha256(P("../run/b64.jar").read_bytes()).hexdigest())
