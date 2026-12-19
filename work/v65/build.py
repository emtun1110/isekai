from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED
from pathlib import Path as P
import subprocess,hashlib
base=P('../run/b64.jar')
assert hashlib.sha256(base.read_bytes()).hexdigest()=='c4d61926fcb9825c2137397b16307e0e6156626e2e2a703045394ab30dac90fa'
subprocess.run(['bash','compile'],check=True)
with ZipFile(base) as orig:
 d={k:orig.read(k) for k in orig.namelist()}
d["META-INF/mods.toml"]=d["META-INF/mods.toml"].replace(b"1.1.2-beta.6.4",b"1.1.2-beta.6.5")
for f in sorted(P("classes/vn/isekai").glob("Pact*.class")):d['vn/isekai/'+f.name]=f.read_bytes()
with ZipFile('../run/b65.jar','w') as z:
 for k,v in d.items():z.writestr(ZipInfo(k),v,ZIP_DEFLATED)
print(hashlib.sha256(P("../run/b65.jar").read_bytes()).hexdigest())
