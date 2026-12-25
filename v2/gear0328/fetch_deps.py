from pathlib import Path
import sys,subprocess,json,hashlib
out=Path(sys.argv[1]);out.mkdir(parents=True,exist_ok=True)
for d in json.loads(Path(__file__).with_name('dependencies.json').read_text()):
 p=out/d['name']
 subprocess.run(['curl','-fLsS','--retry','3','--max-time','180',d['url'],'-o',str(p)],check=True)
 assert hashlib.sha256(p.read_bytes()).hexdigest()==d['sha256']
 assert hashlib.sha512(p.read_bytes()).hexdigest()==d['sha512']
 print('PINNED EXTERNAL DEPENDENCY',p.name,flush=True)
