"""Structural and material acceptance for all native concept gear variations."""
import sys,json,hashlib,math
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import gear_models as art
import gear_geometry as geo

def require(b,m):
 if not b: raise AssertionError(m)
def signature(model):
 return hashlib.sha256(json.dumps([{k:v for k,v in e.items() if k!='faces'} for e in model['elements']],sort_keys=True).encode()).hexdigest()
def run():
 variants=list(art.expected());require(len(variants)==764,'all wearable tier states, including bows/shield block')
 signatures={};max_e=0;sum_e=0;original_faces=0;submitted_faces=0
 for f,g,d,key in variants:
  model=geo.native_model(f,g,d,'isekai:item/gear/'+key)
  require(model['parent']=='minecraft:block/block','actual explicit 3D model parent')
  require(set(model['display'])=={'gui','ground','fixed','thirdperson_righthand','thirdperson_lefthand','firstperson_righthand','firstperson_lefthand','head'},'all render contexts')
  elems=model['elements'];raw=geo.Mesh(f,g,d).build();original_faces+=sum(len(e['faces']) for e in raw);submitted_faces+=sum(len(e['faces']) for e in elems)
  # Keep all visible native silhouettes while excluding only fully hidden faces.
  require(elems==geo.visible_elements(raw),'exact conservative face optimization')
  require(3<=len(elems)<=88,(key,len(elems)))
  max_e=max(max_e,len(elems));sum_e+=len(elems)
  require(any(e['to'][2]-e['from'][2]>=.7 for e in elems),'actual thickness')
  for e in elems:
   require(all(math.isfinite(v) and -2<=v<=18 for v in e['from']+e['to']),'bounded coordinates')
   require(all(e['from'][i]<e['to'][i] for i in range(3)),'positive volume')
   if 'rotation' in e:require(e['rotation']['angle'] in (-45,-22.5,0,22.5,45),'native model rotation')
   require(bool(e['faces']) and set(e['faces'])<={'north','south','east','west','up','down'},'visible native faces')
   for face in e['faces'].values():
    require(face['texture']=='#mat' and all(0<=v<=16 for v in face['uv']),'texture atlas faces')
  signatures[(f,g,d)]=signature(model)
 for f in range(1,47):
  maximum=10 if f in art.ARMOR else 12
  require(len({signatures[(f,g,0)] for g in range(1,maximum+1)})==maximum,('tier geometry not recolors',f))
  if f in art.BOW:
   for g in range(1,13):require(len({signatures[(f,g,d)] for d in range(4)})==4,('bow draw geometry',f,g))
  if f==12:
   for g in range(1,13):
    require((12,g,1) in signatures,'shield blocking model')
 # All families have unique model geometry independent of color in their highest shared tier.
 require(len({signatures[(f,5,0)] for f in range(1,47)})==46,'distinct family geometry')
 # Known adversarial cases: nested opaque box can disappear, exposed /
 # merely touching and separated rotated shapes must keep their outer faces.
 mesh=geo.Mesh(1,1,0);mesh.box(2,2,2,14,14,14,'steel');mesh.box(5,5,5,8,8,8,'gem',45)
 require(len(geo.visible_elements(mesh.elements))==1,'fully buried rotated ornament')
 mesh.box(14,3,3,15,4,4,'gem');v=geo.visible_elements(mesh.elements)
 require(any(e['from'][0]==14 and 'east' in e['faces'] for e in v),'exposed ornament preserved')
 require(original_faces>submitted_faces and submitted_faces>original_faces*.65,'bounded conservative culling')
 print('CONCEPT OCCLUDED FACE PASS',original_faces,'SOURCE',submitted_faces,'VISIBLE',round(100*(1-submitted_faces/original_faces),1),'PERCENT REMOVED')
 print('CONCEPT GEAR GEOMETRY PASS',len(variants),'MODELS',max_e,'MAX CUBOIDS',round(sum_e/len(variants),1),'AVG')
if __name__=='__main__':run()
