"""Extend the existing physical-key test, including its server, mana, CD and capture gates."""
from pathlib import Path
import os,sys
assert os.environ['GITHUB_REF']=='refs/heads/qa/ultimate-stability-053-f621e36c'
p=Path('v2/visual0331/career_qa.py')
s=p.read_text()
i=s.index('   steps=')
j=s.index('   for kit,slot,label,key in steps:',i)
s=s[:i]+"""   first=int(os.environ['FIRST_KIT'])
   assert first in range(0,32,4)
   steps=[(kit,i,f'cast-{kit}-{i}',key) for kit in range(first,first+4) for i,key in enumerate('zxcvi')]
"""+s[j:]
s=s.replace("    time.sleep(3.8)", "    print('VERIFIED KEY + CAST + FRAME',request,flush=True)\n    time.sleep(3.8)")
s=s[:s.index('   assert len(shots)')]+"""   assert len(shots)==20 and len({hashlib.sha256(p.read_bytes()).digest() for p in shots})==20
   print('PHYSICAL MATRIX PASS',first,first+3,flush=True)
"""+s[s.index('\n finally:'):]
sys.path.insert(0,str(p.resolve().parent))
exec(compile(s,str(p),'exec'),dict(__name__='__main__',__file__=str(p.resolve())))
