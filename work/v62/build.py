from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED
from pathlib import Path as P
import subprocess,hashlib
base=P('../run/b61.jar')
assert hashlib.sha256(base.read_bytes()).hexdigest()=='dbead407bed543796ce8036782494daf13c6dd6617ec8a49d6d44c7d2e0308f4'
subprocess.run(['bash','compile'],check=True)
with ZipFile(base) as orig:
 d={k:orig.read(k) for k in orig.namelist()}
d["META-INF/mods.toml"]=d["META-INF/mods.toml"].replace(b"1.1.2-beta.6.1",b"1.1.2-beta.6.2")
for f in sorted(P("classes/vn/isekai").glob("Pact*.class")):d['vn/isekai/'+f.name]=f.read_bytes()
with ZipFile('../run/b62.jar','w') as z:
 for k,v in d.items():z.writestr(ZipInfo(k),v,ZIP_DEFLATED)
print(hashlib.sha256(P("../run/b62.jar").read_bytes()).hexdigest())
