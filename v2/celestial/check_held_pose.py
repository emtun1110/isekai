"""Projection regression for MC 1.20.1 held gear. Not a live screenshot test."""
import json,math,sys,zipfile
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from celestial_art import FORM,DRAW,model
from gear_geometry import HELD_STYLE,LEGACY_HELD,HELD_STYLE,_grip,Mesh,display
from check_shield_pose import applied,vertices,mul,v,add,sub,scale,r,xyz,norm,check_pair

def native(sign,progress=0,style='',charged=False):
 # Exact settled ItemInHandRenderer arm pose. Native BOW and CROSSBOW
 # draw transforms from Forge 1.20.1's Minecraft implementation (fjt).
 # Official mapping a.c is Axis.YN (negative Y), not YP.
 b=(sign*.56,-.52,-.72);M=xyz(0,0,0)
 if style=='bow' and progress:
  b=add(b,(-sign*.2785682,.18344387,.15731531))
  R=mul(mul(r('x',-13.935),r('y',sign*35.3)),r('z',sign*-9.785))
  b=add(b,v(R,(0,0,progress*.04)))
  M=mul(mul(R,((1,0,0),(0,1,0),(0,0,1+progress*.2))),r('y',-sign*45))
 elif style=='trident' and progress:
  b=add(b,(-sign*.5,.7,.1))
  R=mul(mul(r('x',-55),r('y',sign*35.3)),r('z',sign*-9.785))
  b=add(b,v(R,(0,0,progress*.2)))
  M=mul(mul(R,((1,0,0),(0,1,0),(0,0,1+progress*.2))),r('y',-sign*45))
 elif style=='cross' and progress:
  b=add(b,(-sign*.4785682,-.094387,.05731531))
  R=mul(mul(r('x',-11.935),r('y',sign*65.3)),r('z',sign*-9.785))
  b=add(b,v(R,(0,0,progress*.04)))
  M=mul(mul(R,((1,0,0),(0,1,0),(0,0,1+progress*.2))),r('y',-sign*45))
 elif style=='cross' and charged:
  # A loaded native crossbow held in the main hand gets its additional
  # translate and yaw. The other hand's plain idle path is checked too.
  b=add(b,(-sign*.641864,0,0));M=r('y',sign*10)
 return b,M

def bounds(m,pts,sign,style,progress=0,charged=False):
 hand='right' if sign==1 else 'left'
 R,t,s=applied(m['display']['firstperson_'+hand+'hand'],sign)
 p,N=native(sign,progress,style,charged)
 C=add(p,v(N,t));A=mul(N,R)
 A=tuple(tuple(x*s for x in row) for row in A)
 xs=[];ys=[]
 for x,y,z in pts:
  X=C[0]+A[0][0]*x+A[0][1]*y+A[0][2]*z
  Y=C[1]+A[1][0]*x+A[1][1]*y+A[1][2]*z
  Z=C[2]+A[2][0]*x+A[2][1]*y+A[2][2]*z
  assert Z<-.25,(style,charged,Z)
  den=-Z*math.tan(math.radians(35))
  xs.append(sign*X/(den*16/9));ys.append(Y/den)
 return min(xs),max(xs),min(ys),max(ys)

def test_model(m,f,kind,d):
 style=HELD_STYLE.get(kind) if kind else LEGACY_HELD.get(f)
 if not style:return 0
 pts=list(vertices(m))
 if style!='bow':assert m['display']['firstperson_righthand']==m['display']['firstperson_lefthand']
 for hand in (-1,1):
  name='right' if hand==1 else 'left'
  R,t,s=applied(m['display']['thirdperson_'+name+'hand'],hand)
  grip=_grip(f,kind,style)
  actual=add(t,v(R,scale(sub(grip,(8,8,8)),s/16)))
  assert norm(actual)<.00015,(kind,f,d,hand,actual)
  if style=='bow':
   # Native BowItem.getPowerForTime curves draw age t/20 to (u²+2u)/3.
   # PactGearVisualProfile.draw chooses states 1: age 1..7, 2: 8..14,
   # 3: >=15. Check the entire draw range at both boundaries and midpoint.
   ages={0:(0,),1:(1,4,7),2:(8,11,14),3:(15,18,20)}[d]
   cases=[((a/20)**2/3+2*(a/20)/3,False) for a in ages]
  elif kind=='trident' and d:
   cases=[(x,False) for x in (.05,.25,.5,.75,1)]
  elif style=='cross' and d:
   cases=[(x,False) for x in {1:(.03,.17,.32),2:(.34,.5,.66),3:(.67,.83,1)}[d]]
   if d==3:cases.extend([(0,True),(0,False)])
  else:cases=[(0,False)]
  for progress,charged in cases:
   xmin,xmax,ymin,ymax=bounds(m,pts,hand,'trident' if kind=='trident' and d else style,progress,charged)
   if style=='bow':
    assert xmin>.015 and xmax<1.08 and ymin>(-1.48 if not progress else -1.18) and ymax<1.06,(kind,f,d,hand,progress,(xmin,xmax,ymin,ymax))
    assert ymax-ymin>.65
    if progress:
     # In full native view, the model arrow's local -X axis must point
     # mainly into depth, slightly upward and inward, never horizontally
     # across the screen. Verify both hand variants at every draw age.
     R,_,_=applied(m['display']['firstperson_'+name+'hand'],hand)
     _,N=native(hand,progress,style)
     arrow=v(mul(N,R),(-1,0,0))
     assert -arrow[2]/norm(arrow)>.90 and hand*arrow[0]<0 and arrow[1]>0,(kind,f,d,hand,progress,arrow)
   elif kind=='trident' and d:
    assert xmin>.05 and xmax<.95 and ymin>-1.08 and ymax<1.0 and ymax-ymin>.55,(kind,d,hand,progress,(xmin,xmax,ymin,ymax))
   elif style=='cross' and d:
    # A natively charged crossbow moves near center. Keep the model low
    # enough to aim; only the lower stock may crop while charging.
    assert ymax<.09 and ymax-ymin>.55,(style,d,hand,progress,charged,(xmin,xmax,ymin,ymax))
   else:
    assert xmin>.025 and xmax<1.16 and ymin>-1.33 and ymax<1.12,(kind,f,d,hand,(xmin,xmax,ymin,ymax))
    assert ymax-ymin>.46
 return len(cases)*2

def check_resource_jar(path):
 count=0;cases=0
 with zipfile.ZipFile(path) as jar:
  def read(k):return json.loads(jar.read('assets/isekai/models/item/'+k+'.json'))
  for kind,f in FORM.items():
   if kind=='shield':
    for i in range(24):
     for g in range(1,13):check_pair(read(f'celestial/shield/{i}_{g}_0'),read(f'celestial/shield/{i}_{g}_1'))
    count+=576;continue
   for i in range(24):
    for g in range(1,13):
     for d in range(DRAW.get(kind,0)+1):
      cases+=test_model(read(f'celestial/{kind}/{i}_{g}_{d}'),f,kind,d);count+=1
  for f in LEGACY_HELD:
   for g in range(1,13):
    for d in range(4 if LEGACY_HELD[f] in ('bow','cross') else 1):
     cases+=test_model(read(f'gear/f{f}_b{g}'+(f'_d{d}' if d else '')),f,None,d);count+=1
  for g in range(1,13):check_pair(read(f'gear/f12_b{g}'),read(f'gear/f12_b{g}_d1'))
  count+=24
 print('HELD POSE PACKED PASS',count,'model states,',cases,'non-shield projection/grip scenarios')

def check_generated():
 count=cases=0
 for kind,f in FORM.items():
  for i in (0,1,6,23):
   for g in (1,8,12):
    if kind=='shield':check_pair(model(kind,i,g,0),model(kind,i,g,1));count+=2;continue
    for d in range(DRAW.get(kind,0)+1):
     cases+=test_model(model(kind,i,g,d),f,kind,d);count+=1
 for f in LEGACY_HELD:
  for g in (1,6,12):
   for d in range(4 if LEGACY_HELD[f] in ('bow','cross') else 1):
    m={'display':display(f,d),'elements':Mesh(f,g,d).build()}
    cases+=test_model(m,f,None,d);count+=1
 print('HELD POSE GENERATED PASS',count,'representative states,',cases,'non-shield projection/grip scenarios')

if __name__=='__main__':
 if len(sys.argv)>1:check_resource_jar(sys.argv[1])
 else:check_generated()
