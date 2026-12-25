"""Regression for screenshot complaint, verifying pack-wide visual changes vs official .27."""
import sys,zipfile,json,re
from pathlib import Path
sys.path[:0]=[str(Path(__file__).resolve().parents[1]),str(Path(__file__).resolve().parents[1]/'celestial')]
from gear_geometry import HELD_STYLE,LEGACY_HELD
from check_held_pose import bounds,vertices
prefix='assets/isekai/models/item/'
scales={};count=0
with zipfile.ZipFile(sys.argv[1]) as old,zipfile.ZipFile(sys.argv[2]) as new:
 for n in old.namelist():
  m=re.fullmatch(prefix+r'celestial/([a-z_]+)/\d+_\d+_(\d+)\.json',n)
  l=re.fullmatch(prefix+r'gear/f(\d+)_b\d+(?:_d(\d+))?\.json',n)
  if m:kind,d=m[1],int(m[2]);style=HELD_STYLE.get(kind,'shield' if kind=='shield' else '')
  elif l:kind,d='legacy',int(l[2] or 0);style=LEGACY_HELD.get(int(l[1]),'shield' if int(l[1])==12 else '')
  else:continue
  if not style:continue
  a,b=(json.loads(z.read(n)) for z in (old,new))
  ka,kb=a['display']['firstperson_righthand'],b['display']['firstperson_righthand']
  sa,sb=ka['scale'][0],kb['scale'][0]
  if style=='shield':
   assert sb<sa and kb['translation'][0]>ka['translation'][0],n
   if not d: assert kb['translation'][1]<ka['translation'][1],n
  elif style=='bow':
   if not d:
    assert kb['translation'][1]<ka['translation'][1],n
    assert abs(kb['rotation'][2])>abs(ka['rotation'][2]),n
   else:assert sb>=sa,n
  elif style=='cross' and d==4:
   assert ka==kb,n
  else:assert sb>=sa*1.05,n
  scales.setdefault(style,[]).append(sb/sa);count+=1
print('SCREENSHOT COMPLAINT DELTA PASS',count,'models')
for s,r in scales.items():print(s,round(min(r),3),round(max(r),3),len(r))
