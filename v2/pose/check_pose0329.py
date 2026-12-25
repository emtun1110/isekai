"""Regression for 0.3.29: longer/lighter held silhouettes, true grips,
arrow corridor and unobstructed camera. Compare exact .28 resources.
Run: python v2/pose/check_pose0329.py official-0.3.28.jar candidate.jar
"""
from pathlib import Path
import sys,os,math,json,zipfile
sys.path.insert(0,str(Path(__file__).resolve().parent))
from pose0329 import describe, HAND, applied, native, mv, add, sub, norm, matmul, grip, vertices, project, expected_length
def check(old,new):
    counts={}; scenarios=0; scale_min={}; scale_max={}; bow_local={}
    with zipfile.ZipFile(old) as a,zipfile.ZipFile(new) as b:
        assert set(a.namelist())<=set(b.namelist())
        for n in a.namelist():
            spec=describe(n)
            if not spec:continue
            kind,f,d,style=spec
            aa,bb=(json.loads(z.read(n)) for z in (a,b))
            for k in set(aa['display'])-HAND:assert aa['display'][k]==bb['display'][k],(n,k)
            aa0={k:v for k,v in aa.items() if k!='display'}
            bb0={k:v for k,v in bb.items() if k!='display'}
            if style=='bow':
                # Mesh geometry is deliberately regenerated from checked
                # generator, but identity/textures/other model fields stay.
                assert {k:v for k,v in aa0.items() if k!='elements'}=={k:v for k,v in bb0.items() if k!='elements'},n
                assert bb0['elements'] and len(bb0['elements'])<=78,n
            else:assert aa0==bb0,n
            p0=aa['display']['firstperson_righthand'];p1=bb['display']['firstperson_righthand']
            if style!='shield':
                ratio=p1['scale'][1]/p0['scale'][1]
                if style=='bow':
                    # absolute model scale is chosen against the vanilla
                    # reference depth, not a misleading prior far-eye ratio.
                    expected=1.061 if kind else {7:.83,18:.83,35:.72,36:.70,37:.63}.get(f,.72)*1.03
                    assert abs(p1['scale'][1]-expected)<.00002,(n,p1)
                    assert p1['scale'][0]<p1['scale'][1] and p1['scale'][2]<p1['scale'][1],n
                    # All draw models must have EXACT same first-person local
                    # transform, like vanilla bow_pulling_0/1/2 inherit bow.
                    key=n.rsplit('_',1)[0] if kind else n.split('_d')[0].replace('.json','')
                    values=tuple(json.dumps(bb['display'][k],sort_keys=True) for k in ('firstperson_righthand','firstperson_lefthand'))
                    assert bow_local.setdefault(key,values)==values,(n,key)
                else:
                    length=expected_length(style)
                    assert length-.002<=ratio<=length+.002,(n,ratio)
                    assert p1['scale'][0]/p0['scale'][0]<ratio+.001,n
                    assert p1['scale'][2]/p0['scale'][2]<ratio+.001,n
                scale_min[style]=min(scale_min.get(style,100),ratio);scale_max[style]=max(scale_max.get(style,0),ratio)
            pv=vertices(bb)
            for sign in (-1,1):
                hand='right' if sign==1 else 'left'
                key='thirdperson_'+hand+'hand'
                R,t,s=applied(bb['display'][key],sign)
                g=grip(f,kind,style)
                anchor=add(t,mv(R,tuple((g[i]-8)*s[i]/16 for i in range(3))))
                assert norm(anchor)<(.035 if style=='shield' else .00025),(n,hand,anchor)
                p=bb['display']['firstperson_'+hand+'hand']
                # First-person held state variants match vanilla's native
                # ItemInHandRenderer power transform for each draw stage.
                progress_set=[(0,False)]
                if style=='bow' and d:
                    progress_set=[(((age/20)**2+2*(age/20))/3,False) for age in {1:(1,4,7),2:(8,11,14),3:(15,18,20)}[d]]
                elif style=='cross' and d:
                    progress_set=[(v,False) for v in {1:(.03,.17,.32),2:(.34,.50,.66),3:(.67,.83,1),4:()}[d]]
                    if d==4:progress_set=[(0,True)]
                    elif d==3:progress_set.append((0,False))
                elif kind=='trident' and d:progress_set=[(v,False) for v in (.05,.50,1)]
                for progress,charged in progress_set:
                    view='trident' if kind=='trident' and d else style
                    R,t,s=applied(p,sign); anchor0,N=native(sign,progress,view,charged)
                    center=add(anchor0,mv(N,t)); M=matmul(N,R)
                    # All corners must be well in front of the near plane.
                    bnd=project(pv,M,s,center,sign)
                    xmin,xmax,ymin,ymax,zmax=bnd
                    assert zmax<(-.19 if style=='bow' else -.21),(n,hand,progress,bnd)
                    if style=='bow':
                        # Vanilla itself occupies the peripheral viewport and
                        # is partially cropped. Retain that natural pose,
                        # rather than force an upright full-in-frame gallery.
                        assert xmin>.025 and xmax<=1.65 and ymax<1.35 and ymin>-2.35,(n,hand,progress,bnd)
                        assert ymax-ymin>.72,(n,bnd)
                        grip_point=add(center,mv(M,tuple((g[i]-8)*s[i]/16 for i in range(3))))
                        rest=(sign*.53,-.27,-.84) if kind else (sign*.51,-.24,-1.02)
                        off=sub(rest,(sign*.56,-.52,-.72));target=add(anchor0,mv(N,off))
                        assert norm(sub(grip_point,target))<.00005,(n,progress,grip_point,target)
                        if d:
                            # Actual native pull moves up/in/to camera; no
                            # stage-specific pose fixes or synthetic arms.
                            assert sign*(rest[0]-grip_point[0])>.15 and grip_point[1]-rest[1]>.045 and grip_point[2]-rest[2]>.045,(n,hand,progress,grip_point)
                            av=mv(M,(-1,0,0)); length=norm(av)
                            assert -av[2]/length>.82 and av[1]>-.25,(n,hand,progress,av)
                            # Broad plausible direction, not artificially
                            # rigid reticle projection. Actual projectile aim
                            # and native gameplay are untouched.
                            a0=(.55 if kind else 4.0,8.28,8.68 if kind else 8.86)
                            b0=(12,8.28,8.68 if kind else 8.86)
                            def shaft(pt):
                                xyz=add(center,mv(M,tuple((pt[i]-8)*s[i]/16 for i in range(3))))
                                return (xyz[0]/(-xyz[2]*math.tan(math.radians(35))*16/9),xyz[1]/(-xyz[2]*math.tan(math.radians(35))))
                            a1,b1=shaft(a0),shaft(b0)
                            distance=abs(a1[0]*b1[1]-a1[1]*b1[0])/max(.001,math.hypot(b1[0]-a1[0],b1[1]-a1[1]))
                            assert distance<.15,(n,hand,progress,distance)
                    elif style=='shield':
                        assert xmin>.035 and xmax<.97 and ymax<.72 and ymin>-1.32,(n,hand,bnd)
                    elif style=='cross' and d: assert ymax<.13 and ymax-ymin>.54,(n,hand,bnd)
                    else:
                        assert xmin>.005 and xmax<1.25 and ymax<1.18 and ymin>-1.55,(n,hand,progress,bnd)
                    scenarios+=1
            counts[style]=counts.get(style,0)+1
    assert sum(counts.values())>=12400
    print('POSE0329 VERIFIED',sum(counts.values()),'model states;',scenarios,'real vanilla projection/anchor scenarios',counts)
    print('longitudinal growth ratios',scale_min,scale_max)
if __name__=='__main__':check(*sys.argv[1:3])
