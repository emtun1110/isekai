"""Visual-only centered first-person pose of the charged Minecraft crossbow."""
from pathlib import Path
import copy,hashlib,json,os,subprocess,sys,tempfile,zipfile,math
ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'v2'),str(ROOT/'v2/celestial')]
from gear_geometry import held_display
from check_shield_pose import applied,mul,v,norm,add,scale,vertices
from check_held_pose import native,bounds
SELECTOR='vn/isekai/PactGearModelClient.class'
PREFIX='assets/isekai/models/item/'
PAIRS={f'{PREFIX}celestial/crossbow/{i}_{g}_4.json':f'{PREFIX}celestial/crossbow/{i}_{g}_3.json' for i in range(24) for g in range(1,13)}
PAIRS.update({f'{PREFIX}gear/f42_b{g}_d4.json':f'{PREFIX}gear/f42_b{g}_d3.json' for g in range(1,13)})
HANDS=['firstperson_righthand','firstperson_lefthand']
def variant(model):
 pose=held_display(42,4,'crossbow')
 model['display'].update({k:pose[k] for k in HANDS})
 return model
def check(model):
 pts=list(vertices(model))
 for sign,name in ((1,'right'),(-1,'left')):
  R,t,s=applied(model['display']['firstperson_'+name+'hand'],sign)
  b,N=native(sign,0,'cross',True)
  center=add(b,v(N,t))
  visual_axis=v(mul(N,R),(0,1,0))
  assert abs(center[0])<.0001 and abs(visual_axis[0])<.0001
  assert visual_axis[2]<-.96 and visual_axis[1]>.2
  x0,x1,y0,y1=bounds(model,pts,sign,'cross',0,True)
  assert x0<-.15 and x1>.15 and x0>-.85 and x1<.85 and abs(x0+x1)<.10 and -.45<y1<.12 and y0>-1.2,(x0,x1,y0,y1)
def verify(old,new):
 with zipfile.ZipFile(old) as a,zipfile.ZipFile(new) as b:
  before=set(a.namelist());after=set(b.namelist())
  assert after-before==set(PAIRS) and before<=after and b.testzip() is None
  assert {n for n in before if a.read(n)!=b.read(n)}=={SELECTOR}
  for k,source in PAIRS.items():
   m=json.loads(b.read(k))
   assert m==variant(json.loads(a.read(source))),k
   check(m)
 print('CROSSBOW VISUAL DELTA PASS',len(PAIRS),'charged display variants; only one client visual selector changed',flush=True)
def build(old,server,client,ecj,new):
 forge=client/'libraries/net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
 assert forge.is_file() and not new.exists()
 libs=[old,forge]+[p for d in (server/'libraries',client/'libraries',client/'overrides/mods',server/'mods') for p in sorted(d.rglob('*.jar')) if 'isekai-' not in p.name.lower() and not any(s in p.name for s in ('-slim','-extra','server-','installertools'))]
 with tempfile.TemporaryDirectory() as td:
  p=Path(td)
  subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,dict.fromkeys(libs))),'-d',str(p),str(ROOT/'v2/hud/PactGearModelClient.java')],check=True)
  assert {x.relative_to(p).as_posix() for x in p.rglob('*.class')}=={SELECTOR}
  new.parent.mkdir(parents=True,exist_ok=True)
  with zipfile.ZipFile(old) as src,zipfile.ZipFile(new,'x',zipfile.ZIP_DEFLATED,compresslevel=4) as dst:
   for info in src.infolist():dst.writestr(copy.copy(info),(p/info.filename).read_bytes() if info.filename==SELECTOR else src.read(info.filename))
   for k,source in PAIRS.items():dst.writestr(k,json.dumps(variant(json.loads(src.read(source))),separators=(',',':')).encode())
 verify(old,new)
if __name__=='__main__':
 if sys.argv[1]=='--verify':verify(*map(Path,sys.argv[2:4]))
 elif sys.argv[1]=='--models':
  with zipfile.ZipFile(sys.argv[2]) as z:
   for source in PAIRS.values():check(variant(json.loads(z.read(source))))
  print('300 charged models / 600 mirrored view checks PASS')
 else:build(*map(lambda p:Path(p).resolve(),sys.argv[1:6]))
