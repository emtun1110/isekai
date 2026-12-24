from pathlib import Path as P
import hashlib,sys,shutil
sys.path.insert(0,str(P.cwd()))
from v2.release_assets import verify
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
old=P('old');candidate=P('candidate');stage=P('staging')
assert (old/'SHA256.txt').read_bytes().splitlines()==P('qa6/official-0324-before.txt').read_bytes().splitlines()
assert len(verify(old,'0.3.24'))==10
stage.mkdir()
for p in old.iterdir():shutil.copy2(p,stage/p.name)
names=['CAP-NHAT-'+s+'.bat' for s in ['CLIENT','SERVER','BOTH']]
for name in names:
 p=candidate/name
 assert sha(p)+'  '+name in (candidate/'SHA256.txt').read_text().splitlines()
 assert p.read_bytes().splitlines()[1]==('::ISEKAI '+name[9:-4].lower()+' 6.0').encode()
 shutil.copy2(p,stage/name)
rows=[]
for line in (old/'SHA256.txt').read_text().splitlines():
 digest,name=line.split('  ',1)
 if name in names: digest=sha(stage/name)
 else: assert digest==sha(stage/name)
 rows.append(digest+'  '+name)
(stage/'SHA256.txt').write_bytes(('\n'.join(rows)+'\n').encode())
assert len(verify(stage,'0.3.24'))==10
print('Staged 3 BATs, verified 6 unchanged game payloads and 10 complete release assets')
