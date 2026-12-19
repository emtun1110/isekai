"""Parse every new function with Mojang's 1.20.1 command dispatcher, without running a server."""
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile
from urllib.request import urlretrieve
from subprocess import run
import hashlib,os
os.chdir(Path(__file__).resolve().parent)
server=Path('../work/run/parser-1.20.1.jar')
server.parent.mkdir(exist_ok=True)
sha='84194a2f286ef7c14ed7ce0090dba59902951553'
if not server.exists():
    urlretrieve(f'https://piston-data.mojang.com/v1/objects/{sha}/server.jar',server)
assert hashlib.sha1(server.read_bytes()).hexdigest()==sha
with TemporaryDirectory() as tmp:
    with ZipFile(server) as z:
        jars=[z.extract(p,tmp) for p in z.namelist() if p.endswith('.jar')]
    # The test harness and the default-package game classes share a class loader.
    with ZipFile(next(p for p in jars if 'server-1.20.1.jar' in p)) as z:
        z.extractall(tmp,[p for p in z.namelist() if p.endswith('.class')])
    cp=os.pathsep.join([tmp,*jars])
    run(['java','-jar','../work/ecj.jar','-17','-proc:none','-cp',cp,'-d',tmp,'Check.java'],check=True)
    jar=Path('../output/V2/Isekai-2.0.0-alpha.1.jar').resolve()
    run(['java','-cp',cp,'Check',str(jar)],cwd=tmp,check=True)
