package vn.isekai;
import java.util.*;
import java.util.function.DoubleFunction;
/** Render-only staff glyphs, projectiles and bursts; no combat authority. */
final class PactStaffFx{
 private record V(double x,double y,double z){
  V add(V b){return new V(x+b.x,y+b.y,z+b.z);}
  V sub(V b){return new V(x-b.x,y-b.y,z-b.z);}
  V mul(double a){return new V(x*a,y*a,z*a);}
  double norm(){return Math.sqrt(x*x+y*y+z*z);}
  V cross(V b){return new V(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x);}
  V unit(){double n=norm();return n<1e-8?new V(0,1,0):mul(1/n);}
 }
 private static final V UP=new V(0,1,0);
 private static V lerp(V a,V b,double t){return a.add(b.sub(a).mul(t));}
 private static PactGearFxPlan.Vertex v(V p,int color,float alpha){return new PactGearFxPlan.Vertex(p.x,p.y,p.z,color,alpha);}
 private static PactGearFxPlan.Quad q(PactGearFxPlan.Vertex a,PactGearFxPlan.Vertex b,PactGearFxPlan.Vertex c,PactGearFxPlan.Vertex d){return new PactGearFxPlan.Quad(a,b,c,d);}
 private static PactCinematicGearFx.Part strip(int n,double width,int color,int core,double start,double grow,double end,boolean loop,boolean floor,DoubleFunction<V> path){
  var qs=new ArrayList<PactGearFxPlan.Quad>(n*2);PactGearFxPlan.Vertex left=null,mid=null,right=null;V prev=null;
  for(int i=0;i<=n;i++){
   double t=i/(double)n;
   V p=path.apply(t),tan=path.apply(Math.min(1,t+.004)).sub(path.apply(Math.max(0,t-.004))).unit();
   V side=tan.cross(UP);if(side.norm()<.03)side=tan.cross(new V(1,0,0));
   side=side.unit();
   if(!floor){V across=side.cross(tan).unit();side=side.mul(.65).add(across.mul(.76)).unit();}
   if(prev!=null&&prev.x*side.x+prev.y*side.y+prev.z*side.z<0)side=side.mul(-1);prev=side;
   double taper=loop?1:Math.max(.10,Math.sin(Math.PI*t));double w=width*taper;
   var l=v(p.add(side.mul(w)),color,.22f);var m=v(p,core,.98f);var r=v(p.sub(side.mul(w)),color,.30f);
   if(i>0){qs.add(q(left,l,m,mid));qs.add(q(mid,m,r,right));}left=l;mid=m;right=r;
  }
  return new PactCinematicGearFx.Part(List.copyOf(qs),start,grow,end,loop?1:.85);
 }
 private static PactCinematicGearFx.Part ring(V c,V u,V w,double radius,int sides,double phase,double width,int color,int light,double start,double grow,double end){
  return strip(24,width,color,light,start,grow,end,true,Math.abs(w.y)<.1,t->{
   double a=2*Math.PI*t+phase,radiusAt=radius;
   if(sides>0){double span=2*Math.PI/sides;double angle=((a+Math.PI*2)%span)-span/2;radiusAt*=Math.cos(span/2)/Math.cos(angle);}
   return c.add(u.mul(Math.cos(a)*radiusAt)).add(w.mul(Math.sin(a)*radiusAt));
  });
 }
 static PactCinematicGearFx.Scene scene(PactGearFxPlan.Cast c,int density,int motion){
  if(c==null||!c.valid()||density>=2||!PactStaffSpell.available(c.family(),c.grade()))return new PactCinematicGearFx.Scene(List.of(),0,0);
  var s=PactStaffSpell.profile(c.family());boolean second=c.kind()==PactGearFxPlan.STAFF_SECONDARY;
  if(c.kind()==PactGearFxPlan.G){
   V center=new V(c.dx(),c.dy()+.12,c.dz());V x=new V(1,0,0),z=new V(0,0,1);
   var parts=new ArrayList<PactCinematicGearFx.Part>();
   int color=s.color(),core=s.core(),life=28;
   var spell=PactStaffSpell.ultimate(c.family());
   double radius=spell.radius(),inner=radius*.72,crest=radius*.46;
   parts.add(ring(center,x,z,radius,0,0,.055,color,core,0,3,life));
   parts.add(ring(center.add(UP.mul(.025)),x,z,inner,spell.polygon(),.3,.085,color,core,0,3,life));
   parts.add(ring(center.add(UP.mul(.05)),x,z,crest,3,Math.PI/2,.075,color,core,0,3,life));
   for(int i=0;i<6;i++){double a=i*Math.PI/3;V top=center.add(UP.mul(4.8)).add(new V(crest*Math.cos(a),0,crest*Math.sin(a)));
    V end=center.add(new V(radius*.88*Math.cos(a),.22,radius*.88*Math.sin(a)));
    parts.add(strip(14,.11,color,core,0,3,life,false,false,t->lerp(top,center,t)));
    parts.add(strip(12,.15,color,core,3.5,2,life,false,false,t->lerp(center,end,t).add(UP.mul(.65*Math.sin(Math.PI*t)))));
   }
   return new PactCinematicGearFx.Scene(List.copyOf(parts),life,Math.max(0,Math.min(2,motion)));
  }

  int duration=second?19:9;motion=Math.max(0,Math.min(2,motion));
  double yaw=c.yaw();V forward=new V(Math.cos(yaw),0,Math.sin(yaw)),right=new V(-Math.sin(yaw),0,Math.cos(yaw));
  V a=UP.mul(1.26).add(forward.mul(.35)),b=new V(c.dx(),c.dy(),c.dz());var parts=new ArrayList<PactCinematicGearFx.Part>();
  int color=s.color(),core=s.core(),family=c.family();
  // Staff launch packet is a muzzle-only cue; actual flight particles now
  // follow server collision positions. The secondary cue has its origin at
  // the collision point, not at the remote caster.
  boolean impact=second&&b.norm()<.001;
  if(!second&&b.norm()<=2){
   parts.add(ring(a,right,UP,.34,6,.1,.075,color,core,0,1.8,5));
   return new PactCinematicGearFx.Scene(List.copyOf(parts),duration,motion);
  }
  if(impact){a=UP.mul(.08);b=UP.mul(.35);}

  parts.add(ring(a,right,UP,second?.68:.34,family==19?4:6,.1,.075,color,core,0,1.8,second?9:5));
  double launch=second?2.7:1.8;
  // The primary spell is a compact moving bolt, with a regular staff glyph
  // at the caster's hand; the secondary is a visibly heavier release.
  final V from=a,to=b;
  if(!impact)parts.add(strip(24,second?.19:.09,color,core,0,launch,duration,false,false,t->lerp(from,to,t)));
  int trails=impact?0:second?3:1;
  for(int i=0;i<trails;i++){
   final double phase=i*2*Math.PI/trails;
   parts.add(strip(22,second?.08:.045,color,0xf6ffff,.4,launch+1,duration-1,false,false,t->{double wave=Math.sin(Math.PI*t),theta=phase+t*Math.PI*(family==41?6:3);return lerp(from,to,t).add(right.mul(wave*(second?.38:.13)*Math.cos(theta))).add(UP.mul(wave*(second?.38:.13)*Math.sin(theta)));}));
  }
  if(!second){parts.add(ring(b,right,UP,.23,0,0,.05,color,core,1.6,1.4,7));return new PactCinematicGearFx.Scene(List.copyOf(parts),duration,motion);}
  double scale=Math.min(1.7,s.radius()*.7),start=2.2;
  V floor=b.add(UP.mul(-.30));
  parts.add(ring(floor,right,forward,scale,0,0,.13,color,core,start,3.6,duration));
  parts.add(ring(floor.add(UP.mul(.045)),right,forward,scale*.73,family==19?4:family==8?6:3,.4,.085,color,core,start+.5,3.8,duration));
  if(family==8){
   // Crown of angular ice spires rising from the rune.
   for(int i=0;i<6;i++){double angle=i*Math.PI/3;V foot=floor.add(new V(Math.cos(angle)*scale*.79,0,Math.sin(angle)*scale*.79));V tip=foot.add(UP.mul(1.24+(i%2)*.38)).sub(new V(Math.cos(angle)*.26,0,Math.sin(angle)*.26));
    parts.add(strip(10,.15,color,core,start+.2+i*.16,2.4,duration,false,false,t->lerp(foot,tip,t)));}
  }else if(family==9){
   // Two crimson coils curl UP into a suspended blood seal.
   for(int i=0;i<2;i++){final int turn=i;parts.add(strip(26,.16,color,core,start+.35+i*.25,4,duration,false,false,t->{double angle=t*2*Math.PI+turn*Math.PI;return floor.add(new V(scale*(1-t*.45)*Math.cos(angle),t*2,scale*(1-t*.45)*Math.sin(angle)));}));}
   parts.add(ring(b.add(UP.mul(.65)),right,UP,.66,0,0,.13,color,core,3,2.9,duration));
  }else if(family==19){
   // Nested diamond gates cut across the point like a planar portal.
   parts.add(ring(b,right,UP,1.08,4,Math.PI/4,.19,color,core,start,3,duration));
   parts.add(ring(b,forward,UP,.87,4,0,.12,color,core,start+.8,3,duration));
  }else if(family==40){
   // Rising hot-edged tongues around the impact, not generic dust.
   for(int i=0;i<5;i++){double angle=i*2*Math.PI/5;V radial=new V(Math.cos(angle),0,Math.sin(angle));parts.add(strip(18,.18,color,core,start+i*.2,3.6,duration,false,false,t->floor.add(radial.mul(scale*(.48+t*.5))).add(UP.mul(1.85*Math.sin(Math.PI*t)))));}
  }else{
   // Jagged branches spread from the actual point, not guessed enemy locations.
   for(int i=0;i<5;i++){double angle=i*2*Math.PI/5;V end=b.add(new V(Math.cos(angle)*scale,((i%3)-1)*.40,Math.sin(angle)*scale));final int salt=i;parts.add(strip(18,.09,color,core,start+i*.15,2.4,duration-2,false,false,t->lerp(to,end,t).add(UP.mul(Math.sin(t*Math.PI*8+salt)*.25*Math.sin(Math.PI*t)))));}
  }
  return new PactCinematicGearFx.Scene(List.copyOf(parts),duration,motion);
 }
 static List<PactGearFxPlan.Point> points(PactGearFxPlan.Cast c){
  if(!c.valid()||c.kind()!=PactGearFxPlan.STAFF_SECONDARY)return List.of();var s=PactStaffSpell.profile(c.family());
  var out=new ArrayList<PactGearFxPlan.Point>();int n=18;
  for(int i=0;i<n;i++){double a=2*Math.PI*i/n,rad=s.radius()*.45;out.add(new PactGearFxPlan.Point(c.dx()+Math.cos(a)*rad,c.dy()+.14+.24*(i%3),c.dz()+Math.sin(a)*rad,i%3==0?s.core():s.color(),.73f));}
  return List.copyOf(out);
 }
}
