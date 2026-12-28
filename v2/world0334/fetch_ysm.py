"""Obtain only the official pinned native runtime, never community models."""
from pathlib import Path
import hashlib,json,sys,subprocess
out=Path(sys.argv[1]);out.mkdir(parents=True,exist_ok=True)
d=json.loads(Path(__file__).with_name('ysm-dependency.json').read_text())
p=out/d['name']
subprocess.run(['curl','-fLsS','--retry','3','--max-time','240',d['url'],'-o',str(p)],check=True)
assert p.stat().st_size==d['size']
for key in ('sha1','sha256','sha512'):assert hashlib.new(key,p.read_bytes()).hexdigest()==d[key]
print('EXACT NATIVE YSM',p.name,flush=True)
