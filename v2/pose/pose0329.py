"""0.3.29 held-only visual refinement (no item data or geometry changed).

The native item renderer transforms model coordinates as T * Rx * Ry * Rz *
Scale. Grow the longitudinal axis independently of width/depth, keep exact
physical grip position when changing scales, and compensate bow/crossbow
vanilla use transforms in camera space. All non-held model properties stay
byte-identical at the semantic JSON level.
"""
import json,zipfile,sys,hashlib,copy,re,math,os
from pathlib import Path
from itertools import product
BASE=Path(os.environ.get('ISEKAI_SOURCE_ROOT',str(Path(__file__).resolve().parents[1])))
sys.path.insert(0,str(BASE))
from gear_geometry import HELD_STYLE,LEGACY_HELD,_grip
from celestial_art import FORM
PREFIX='assets/isekai/models/item/'
HAND={view+'_'+hand+'hand' for view in ('firstperson','thirdperson') for hand in ('left','right')}
def describe(n):
    m=re.fullmatch(PREFIX+r'celestial/([a-z_]+)/\d+_\d+_(\d+)\.json',n)
    l=re.fullmatch(PREFIX+r'gear/f(\d+)_b\d+(?:_d(\d+))?\.json',n)
    if m and (m[1] in HELD_STYLE or m[1]=='shield'):
        return m[1],FORM[m[1]],int(m[2]),HELD_STYLE.get(m[1],'shield')
    if l and (int(l[1]) in LEGACY_HELD or int(l[1])==12):
        f=int(l[1]);return None,f,int(l[2] or 0),LEGACY_HELD.get(f,'shield')
    return None
def add(a,b):return tuple(x+y for x,y in zip(a,b))
def sub(a,b):return tuple(x-y for x,y in zip(a,b))
def norm(a):return math.sqrt(sum(x*x for x in a))
def mv(m,a):return tuple(sum(m[i][j]*a[j] for j in range(3)) for i in range(3))
def matmul(a,b):return tuple(tuple(sum(a[i][k]*b[k][j] for k in range(3)) for j in range(3)) for i in range(3))
def inv3(m):
    a,b,c=m[0];d,e,f=m[1];g,h,i=m[2]
    adj=((e*i-f*h,c*h-b*i,b*f-c*e),(f*g-d*i,a*i-c*g,c*d-a*f),(d*h-e*g,b*g-a*h,a*e-b*d))
    det=a*adj[0][0]+b*adj[1][0]+c*adj[2][0]
    return tuple(tuple(x/det for x in row) for row in adj)
def rot(axis,degrees):
    c=math.cos(math.radians(degrees));s=math.sin(math.radians(degrees))
    return {'x':((1,0,0),(0,c,-s),(0,s,c)),'y':((c,0,s),(0,1,0),(-s,0,c)),'z':((c,-s,0),(s,c,0),(0,0,1))}[axis]
def xyz(x,y,z):return matmul(matmul(rot('x',x),rot('y',y)),rot('z',z))
def applied(p,sign):
    x,y,z=p['rotation']; tx,ty,tz=p['translation']
    return xyz(x,sign*y,sign*z),(sign*tx/16,ty/16,tz/16),p['scale']
def grip(f,kind,style):return (8,8,6.2) if style=='shield' else _grip(f,kind,style)
def native(sign,progress=0,style='',charged=False):
    b=(sign*.56,-.52,-.72);M=xyz(0,0,0)
    if style in ('bow','cross','trident') and progress:
        if style=='bow':dx,dy,dz,x,y=-.2785682,.18344387,.15731531,-13.935,35.3
        elif style=='cross':dx,dy,dz,x,y=-.4785682,-.094387,.05731531,-11.935,65.3
        else:dx,dy,dz,x,y=-.5,.7,.1,-55,35.3
        b=add(b,(sign*dx,dy,dz))
        R=xyz(x,sign*y,sign*-9.785)
        b=add(b,mv(R,(0,0,progress*(.20 if style=='trident' else .04))))
        M=matmul(matmul(R,((1,0,0),(0,1,0),(0,0,1+progress*.2))),rot('y',-sign*45))
    elif style=='cross' and charged:
        b=add(b,(-sign*.641864,0,0));M=rot('y',sign*10)
    return b,M
def vertices(m):
    out=[]
    for e in m['elements']:
        pts=product(*zip(e['from'],e['to']))
        r=e.get('rotation')
        if r: matrix=rot(r['axis'],r['angle']);origin=r['origin'];pts=(add(origin,mv(matrix,sub(v,origin))) for v in pts)
        out.extend(tuple((x-8)/16 for x in pt) for pt in pts)
    return out
def project(points,R,s,center,sign):
    # Fast affine vertex projection without third-party packages.
    m=tuple(tuple(R[i][j]*s[j] for j in range(3)) for i in range(3))
    xmin=ymin=1e9;xmax=ymax=zmax=-1e9;tan=math.tan(math.radians(35));aspect=16/9
    for a in points:
        x=center[0]+m[0][0]*a[0]+m[0][1]*a[1]+m[0][2]*a[2]
        y=center[1]+m[1][0]*a[0]+m[1][1]*a[1]+m[1][2]*a[2]
        z=center[2]+m[2][0]*a[0]+m[2][1]*a[1]+m[2][2]*a[2]
        den=-z*tan or .0001;x=sign*x/(den*aspect);y=y/den
        xmin=min(xmin,x);xmax=max(xmax,x);ymin=min(ymin,y);ymax=max(ymax,y);zmax=max(zmax,z)
    return xmin,xmax,ymin,ymax,zmax
# Axis multipliers: real length grows markedly while edge thickness remains
# restrained. Shields use their existing safe compact native pose.
AXIS={'blade':(1.08,1.44,.95),'pole':(1.04,1.25,.93),'heavy':(1.11,1.19,1.02),
      'compact':(1.06,1.14,.98),'wheel':(1.10,1.13,.96),'bow':(1.03,1.42,.90),
      'cross':(1.06,1.12,.98),'shield':(1,1,1)}
def expected_length(style):return AXIS[style][1]
def scale_pose(p,s,rotation,t,sign):
    return {'rotation':[round(x,5) for x in rotation],
            'translation':[round(t[0]*sign*16,5),round(t[1]*16,5),round(t[2]*16,5)],
            'scale':[round(x,5) for x in s]}
def refine(p,key,kind,f,draw,style):
    sign=1 if key.endswith('righthand') else -1
    if style=='shield':return p
    old_r,old_t,old_s=applied(p,sign)
    ratios=AXIS[style]
    if style=='bow' and key.startswith('firstperson'):
        if kind:ratios=(1.08,1.50,.90)
        else:
            fit={7:.95,18:1.00,35:.93,36:.90,37:.86}.get(f,.90)
            ratios=tuple(v*fit for v in AXIS['bow'])
    s=tuple(round(float(x)*q,5) for x,q in zip(old_s,ratios))
    angles=list(p['rotation']);g=grip(f,kind,style)
    gp=tuple((x-8)/16 for x in g)
    if key.startswith('thirdperson'):
        # Third-person attachment is a true hand-space pivot, not center of
        # mesh, including asymmetry (bow / scythe / katana) and left hand.
        newR=xyz(angles[0],sign*angles[1],sign*angles[2])
        t=mv(newR,tuple(-gp[i]*s[i] for i in range(3)))
        return scale_pose(p,s,angles,t,sign)
    # Preserve the projected grip point then re-pivot changed mesh scale.
    anchor=add(old_t,mv(old_r,tuple(gp[i]*old_s[i] for i in range(3))))
    if style=='blade':
        angles=[-8,-47,30]
        anchor=add(anchor,(sign*.045,-.015,-.04))
    elif style=='pole':
        angles[1]=-55;angles[2]=21 if kind!='trident' or not draw else angles[2]
        if not (kind=='trident' and draw):anchor=add(anchor,(sign*.035,-.025,-.05))
        else: angles=list(p['rotation'])
    elif style=='heavy':
        angles[1]=-50;angles[2]=24
        anchor=add(anchor,(sign*(.085 if kind=='scythe' or f==6 else .045),-.035,-.045))
    elif style=='compact':
        anchor=add(anchor,(sign*.015,-.015,-.025))
    elif style=='wheel':anchor=add(anchor,(sign*.025,-.025,-.035))
    elif style=='bow':
        # Fit the visible bow in the center-side corridor. A stronger long
        # silhouette is achieved by authored geometry scale, not by throwing
        # the entire model into the camera or obscuring radar/sidebar.
        if kind:
            angles=([31.884,-75.706,10.017] if sign>0 else [-148.116,75.706,169.983]) if draw else ([1.083,-7.258,1.083] if sign>0 else [181.083,7.258,178.917])
            target=(sign*(.249 if draw else .28),-.027 if draw else .015,-1.104 if draw else -1.07)
        else:
            angles=([30.326,-74.195,7.784] if sign>0 else [-149.674,74.195,172.216]) if draw else ([-14.095,-62,-4.49] if sign>0 else [165.905,62,184.49])
            target=(sign*((.232 if f==37 else .248) if draw else .22),(.000 if f==37 else -.006) if draw else -.008,-1.425)
        age=(0,4,11,18)[draw]
        progress=((age/20)**2+2*(age/20))/3
        b,N=native(sign,progress,'bow')
        anchor=mv(inv3(N),sub(target,b))
    elif style=='cross':
        anchor=add(anchor,(0,-.025,-.035))
    newR=xyz(angles[0],sign*angles[1],sign*angles[2])
    t=sub(anchor,mv(newR,tuple(gp[i]*s[i] for i in range(3))))
    return scale_pose(p,s,angles,t,sign)
def patch(source,out):
    counts={}
    with zipfile.ZipFile(source) as a,zipfile.ZipFile(out,'x') as b:
        for entry in a.infolist():
            n=entry.filename;data=a.read(n);spec=describe(n)
            if spec:
                kind,f,d,style=spec;m=json.loads(data)
                for k in HAND:m['display'][k]=refine(m['display'][k],k,kind,f,d,style)
                if m!=json.loads(data):data=json.dumps(m,separators=(',',':')).encode();counts[style]=counts.get(style,0)+1
            b.writestr(copy.copy(entry),data)
    print('POSE0329 HELD-ONLY',counts,hashlib.sha256(Path(out).read_bytes()).hexdigest(),flush=True)
if __name__=='__main__':patch(*sys.argv[1:3])
