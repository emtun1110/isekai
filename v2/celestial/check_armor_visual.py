"""Validate exact worn armor/fallback-wing PNG resources, including no new opaque skin."""
from pathlib import Path
import struct,zlib,sys,zipfile,hashlib
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import gear_models as g

def pixels(data,w,h):
 assert data[:8]==b'\x89PNG\r\n\x1a\n'
 off=8;raw=b'';size=None
 while off<len(data):
  n=struct.unpack('>I',data[off:off+4])[0];tag=data[off+4:off+8];chunk=data[off+8:off+8+n]
  assert struct.unpack('>I',data[off+8+n:off+12+n])[0]==zlib.crc32(tag+chunk)&0xffffffff
  if tag==b'IHDR':size=struct.unpack('>IIBBBBB',chunk)
  if tag==b'IDAT':raw+=chunk
  off+=12+n
 assert size==(w,h,8,6,0,0,0)
 raw=zlib.decompress(raw);assert len(raw)==h*(w*4+1)
 result=[]
 for y in range(h):
  a=y*(w*4+1);assert raw[a]==0
  result.extend(tuple(raw[i:i+4]) for i in range(a+1,a+1+w*4,4))
 return result

def resources():
 for f in sorted(g.ARMOR):
  for rank in range(1,11):
   yield f'assets/isekai/textures/models/armor/base_f{f}_b{rank}.png',g.armor_base(f,rank)
   if rank>=5:yield f'assets/isekai/textures/models/armor/gear_f{f}_b{rank}.png',g.armor(f,rank)
 for rank in range(1,13):yield f'assets/isekai/textures/entity/gear/wings_b{rank}.png',g.wings(rank)

def check(candidate=None,baseline=None):
 seen=set()
 for f in sorted(g.ARMOR):
  slot=(f-43 if f>=43 else f-13);rank_hash=set()
  for rank in range(1,11):
   name=f'assets/isekai/textures/models/armor/base_f{f}_b{rank}.png';expect=g.armor_base(f,rank)
   if candidate is not None:assert candidate.read(name)==expect,name
   base=pixels(expect,128,64);alpha=[x[3] for x in base]
   expected_mask=set()
   for x,y,w,h in g.armor_faces(slot):
    for j in range(2*h):
     for i in range(2*w):
      if g.armor_mask(slot,x,y,i//2,j//2,w,h):expected_mask.add((2*y+j)*128+2*x+i)
   assert all((i in expected_mask)==bool(a) and a in (0,255) for i,a in enumerate(alpha)),name
   if baseline is not None:assert alpha==[x[3] for x in pixels(baseline.read(name),128,64)],('changed alpha',name)
   rank_hash.add(hashlib.sha256(expect).digest())
   seen.add(name)
   if rank>=5:
    name=f'assets/isekai/textures/models/armor/gear_f{f}_b{rank}.png';expect=g.armor(f,rank)
    if candidate is not None:assert candidate.read(name)==expect,name
    glow=[x[3] for x in pixels(expect,128,64)]
    assert 0<sum(bool(x) for x in glow)<=12 and all(not x or y for x,y in zip(glow,alpha)),name
    seen.add(name)
  assert len(rank_hash)==10,('distinct ranks',f)
 wing_hash=set()
 for rank in range(1,13):
  name=f'assets/isekai/textures/entity/gear/wings_b{rank}.png';expect=g.wings(rank)
  if candidate is not None:assert candidate.read(name)==expect,name
  wing_hash.add(hashlib.sha256(expect).digest());q=pixels(expect,64,32)
  assert all(bool(q[y*64+x][3])==((y<22 and g.WING_ROWS[y][0]<=x<=g.WING_ROWS[y][1]) or (x==22 and 11<=y<=21))
             for y in range(32) for x in range(64)),name
  seen.add(name)
 assert len(wing_hash)==12 and len(seen)==140
 print('ARMOR VISUAL RESOURCE PASS 80 base (open skin preserved) / 48 sparse gem / 12 exact Elytra UV / 10 distinct ranks',flush=True)
 return seen
if __name__=='__main__':
 if len(sys.argv)>1:
  with zipfile.ZipFile(sys.argv[1]) as candidate:
   if len(sys.argv)>2:
    with zipfile.ZipFile(sys.argv[2]) as baseline:check(candidate,baseline)
   else:check(candidate)
 else:check()
