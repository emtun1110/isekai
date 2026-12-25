"""Geometry-only regression for the generated held shields on MC Forge 1.20.1.

Uses authored block-model vertices and vanilla ItemTransform.apply's
left-hand mirroring. First person is the settled equip frame, not a screenshot;
third person models the vanilla arm/layer pose. No game data or NBT is touched.
"""
import itertools
import math
import sys
import zipfile
import json
from pathlib import Path

sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from celestial_art import model
from gear_geometry import native_model

def mul(a,b):
 return tuple(tuple(sum(a[i][k]*b[k][j] for k in range(3)) for j in range(3)) for i in range(3))
def v(m,a):
 return tuple(sum(m[i][j]*a[j] for j in range(3)) for i in range(3))
def add(a,b):return tuple(x+y for x,y in zip(a,b))
def sub(a,b):return tuple(x-y for x,y in zip(a,b))
def scale(a,s):return tuple(x*s for x in a)
def dot(a,b):return sum(x*y for x,y in zip(a,b))
def norm(a):return math.sqrt(dot(a,a))
def r(axis,deg):
 c,s=math.cos(math.radians(deg)),math.sin(math.radians(deg))
 if axis=='x':return ((1,0,0),(0,c,-s),(0,s,c))
 if axis=='y':return ((c,0,s),(0,1,0),(-s,0,c))
 return ((c,-s,0),(s,c,0),(0,0,1))
def xyz(x,y,z):return mul(mul(r('x',x),r('y',y)),r('z',z))
LAYER=xyz(-90,180,0)
def applied(pose,sign):
 x,y,z=pose['rotation']
 tx,ty,tz=pose['translation']
 sx,sy,sz=pose['scale']
 assert sx==sy==sz
 return xyz(x,sign*y,sign*z),(sign*tx/16,ty/16,tz/16),sx
def vertices(m):
 for e in m['elements']:
  for pt in itertools.product(*zip(e['from'],e['to'])):
   if 'rotation' in e:
    p=e['rotation'];pt=add(v(r(p['axis'],p['angle']),sub(pt,p['origin'])),p['origin'])
   yield scale(sub(pt,(8,8,8)),1/16)
def arm(sign,block):
 # For BLOCK, the right arm pitches up by 0.9424779 radians and turns
 # inwards by 0.5235988; left yaw is mirrored by HumanoidModel.
 return mul(r('y',-sign*30 if block else 0),r('x',-54 if block else 0))
def first(m,sign):
 hand='right' if sign==1 else 'left'
 R,t,s=applied(m['display']['firstperson_'+hand+'hand'],sign)
 # ItemInHandRenderer.applyItemArmTransform at equipProgress=0.
 c=add(t,(sign*.56,-.52,-.72))
 normal=v(R,(0,0,1));up=v(R,(0,1,0))
 # Rear (toward player) surface must have a high projected area, and the
 # top must remain upright. The pre-fix left-hand model failed this dot test.
 assert dot(normal,scale(c,-1/norm(c)))<-.9
 assert up[1]>.96
 pts=[add(c,v(R,scale(a,s))) for a in vertices(m)]
 xy=[(a[0]/(-a[2]*math.tan(math.radians(35))*16/9),
      a[1]/(-a[2]*math.tan(math.radians(35)))) for a in pts]
 assert all(a[2]<-.35 for a in pts)
 # Bound against a normal 16:9 display and settled 70-degree hand FOV.
 assert min(x for x,y in xy)>=-1 and max(x for x,y in xy)<=1
 assert min(y for x,y in xy)>-1.03 and max(y for x,y in xy)<.62
 return c,xy
def third(m,sign,block):
 hand='right' if sign==1 else 'left'
 R,t,s=applied(m['display']['thirdperson_'+hand+'hand'],sign)
 # Pivot the grip onto the rendered hand, in model-relative coordinates.
 # Model's rear grip is at Z=~6.2; tolerance covers legacy variation.
 grip=add(t,v(R,(0,0,(6.2-8)/16*s)))
 assert norm(grip)<.035
 world=mul(mul(arm(sign,block),LAYER),R)
 up=v(world,(0,1,0));face=v(world,(0,0,1))
 # Humanoid model has +Y downward, -Z forward.
 assert up[1]<-.97
 assert face[2]<-.88
 if block:assert abs(face[0])<.05
 else:assert face[0]*sign<-.30
def check_pair(idle,block):
 for d,m in enumerate((idle,block)):
  for key in ('gui','ground','fixed','head'):assert m['display'][key]==idle['display'][key]
  for view in ('firstperson','thirdperson'):
   assert m['display'][view+'_righthand']==m['display'][view+'_lefthand']
  left,lxy=first(m,-1);right,rxy=first(m,1)
  assert abs(left[0]+right[0])<1e-9 and left[1:]==right[1:]
  # Compact guard stays outside the central reticle even while blocking.
  # Width / height use NDC where the full screen spans 2 units.
  for side,xy in [(-1,lxy),(1,rxy)]:
   xs=[side*x for x,y in xy];ys=[y for x,y in xy]
   assert min(xs)>=.07 and max(xs)<=.90
   assert (max(xs)-min(xs))/2 <= (.33 if d else .29)
   assert (max(ys)-min(ys))/2 <= (.55 if d else .45)
  for hand in (-1,1):third(m,hand,d)
 c0,_=first(idle,1);c1,_=first(block,1)
 assert c1[0]<c0[0]-.1 and c1[1]>c0[1]+.05
def check_jar(path):
 with zipfile.ZipFile(path) as jar:
  def read(key):return json.loads(jar.read('assets/isekai/models/item/'+key+'.json'))
  for i in range(24):
   for g in range(1,13):
    check_pair(read(f'celestial/shield/{i}_{g}_0'),read(f'celestial/shield/{i}_{g}_1'))
  for g in range(1,13):
   check_pair(read(f'gear/f12_b{g}'),read(f'gear/f12_b{g}_d1'))
def main():
 if len(sys.argv)>1:
  check_jar(sys.argv[1]);print('SHIELD POSE PASS 600 packed JSON states')
 else:
  for i in range(24):
   for g in range(1,13):
    check_pair(model('shield',i,g,0),model('shield',i,g,1))
  for g in range(1,13):
   check_pair(native_model(12,g,0,'isekai:item/gear/f12_b1'),native_model(12,g,1,'isekai:item/gear/f12_b1'))
  print('SHIELD POSE PASS 600 generated states / left+right / first+third / idle+block')
if __name__=='__main__':main()
