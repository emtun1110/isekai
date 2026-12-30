package vn.isekai;
import java.util.*;
import java.lang.reflect.*;
import vn.isekai.PactCareerMeshPlan.*;
public final class HeroConceptTest{
 static final V TARGET=new V(4,0,0),VIEW=new V(2,3,8);
 static void check(boolean x,String s){if(!x)throw new AssertionError(s);}
 static List<Quad> get(int k,int s,double time,int mode,int motion,boolean cast,boolean impact,List<V> targets,V camera){
  return SigilFx.frameAt(k,s,time,30,1,0,5,targets,mode,motion,cast,impact,camera);
 }
 static int decals(List<Quad> q){return q instanceof SigilFx.Batch b?b.decals.size():0;}
 static List<Vertex> vertices(List<Quad> q){var l=new ArrayList<Vertex>(); for(var r:q)l.addAll(List.of(r.a(),r.b(),r.c(),r.d()));return l;}
 static double min(List<Vertex> v,int axis){return v.stream().mapToDouble(x->axis==0?x.p().x():axis==1?x.p().y():x.p().z()).min().orElse(0);}
 static double max(List<Vertex> v,int axis){return v.stream().mapToDouble(x->axis==0?x.p().x():axis==1?x.p().y():x.p().z()).max().orElse(0);}
 static boolean hasColor(List<Vertex> v,int rgb){return v.stream().anyMatch(p->p.color()==rgb);}
 static void approvedShapes(){
  FrameBudget.begin(100000000L,3,0,0);FrameBudget.quality=0;
  var moon=get(2,4,15,0,2,true,true,List.of(TARGET),VIEW);
  check(decals(moon)<=2,"moon still uses overlapping billboard decals");
  var m=vertices(moon);
  // The brightest leading outer edge must face the cast, not curl back toward caster.
  var edge=m.stream().filter(v->v.color()==0xd6fdff).toList();
  double mid=edge.stream().filter(v->v.p().y()>.9&&v.p().y()<1.7).mapToDouble(v->v.p().x()).average().orElse(-100);
  double ends=edge.stream().filter(v->v.p().y()<.46||v.p().y()>2.2).mapToDouble(v->v.p().x()).average().orElse(100);
  check(mid>ends+.22,"crescent leading edge points backward");
  check(moon.size()>=12&&max(m,1)-min(m,1)>1.2&&hasColor(m,0x2dbccc),"moon continuous tall cyan blade required");
  var bird=get(9,4,15,0,2,true,true,List.of(TARGET),VIEW);
  var p=vertices(bird);
  // Body and neck/head must share actual vertices, avoiding detached triangles.
  var body=new HashSet<V>();for(Vertex v:vertices(bird.subList(0,8)))body.add(v.p());
  check(vertices(bird.subList(8,Math.min(16,bird.size()))).stream().anyMatch(v->body.contains(v.p())),"phoenix detached head from body");
  check(decals(bird)==8&&((SigilFx.Batch)bird).decals.stream().allMatch(x->x.id()>=103&&x.id()<167)&&bird.size()>=22&&max(p,2)-min(p,2)>2.3&&max(p,0)-min(p,0)>3.0&&max(p,1)-min(p,1)>1.85&&hasColor(p,0xffae32),"phoenix should have wings, head and long tail");
  var frost=get(10,4,19,0,2,true,true,List.of(TARGET),VIEW);
  var f=vertices(frost);check(decals(frost)<=2&&frost.size()>=18&&min(f,1)>=-0.1&&max(f,1)>1.6&&min(f,0)>1.5&&hasColor(f,0x73c9ee)&&hasColor(f,0xa9f2ff),"frost crystals should rise near the real target");
 }
 static void crowdBudget(){
  for(int k:new int[]{2,9,10})for(int mode=0;mode<2;mode++)for(int count=1;count<=6;count++)for(double t:new double[]{13,16.6,19,23.8,26.1}){
   FrameBudget.begin(100000000L,mode,0,0);FrameBudget.quality=mode>0?1:0;var targets=new ArrayList<V>();for(int i=0;i<count;i++)targets.add(new V(4,.1,.21*i));
   List<Quad> q=get(k,4,t,mode,2,true,true,targets,VIEW);
   int n=q.size()+decals(q);check(n<=(mode==0?(k==9&&count==1?68:64):32),"crowd per-effect renderer share "+k+"/"+mode+"/"+count+" count="+n);
  }
 }
 static void exhaustive()throws Exception{
  Method old=SigilFx.class.getDeclaredMethod("frameAtBase",int.class,int.class,double.class,int.class,double.class,double.class,double.class,List.class,int.class,int.class,boolean.class,boolean.class,V.class);
  int frames=0,unchanged=0,peak=0;old.setAccessible(true);
  for(int k=0;k<32;k++)if(k!=26)for(int s=0;s<5;s++)for(int mode=0;mode<3;mode++)for(int motion=0;motion<3;motion++)for(int flags=0;flags<4;flags++){
   FrameBudget.begin(100000000L,mode,0,0);FrameBudget.quality=mode>0?1:0;
   for(double t:new double[]{0,5.2,9.7,14.2,18.7,23.3,28.9,30}){
    boolean cast=(flags&1)!=0,hit=(flags&2)!=0;
    List<V> targets=List.of(TARGET);
    var cam=new V(5,3,9);
    var q=get(k,s,t,mode,motion,cast,hit,targets,cam);
    boolean selected=s==4&&(k==2||k==9||k==10);
    if(!selected){@SuppressWarnings("unchecked") var b=(List<Quad>)old.invoke(null,k,s,t,30,1d,0d,5d,targets,mode,motion,cast,hit,cam);
     check(q.equals(b),"unrelated skill changed "+k+"/"+s);if(q instanceof SigilFx.Batch a&&b instanceof SigilFx.Batch bb)check(a.decals.equals(bb.decals),"unrelated decal changed");unchanged++;}
    else{
     int n=q.size()+decals(q);peak=Math.max(peak,n);check(n<=144,"frame cap");
     for(Vertex v:vertices(q))check(v.p().valid()&&Float.isFinite(v.alpha())&&v.alpha()>=0&&v.alpha()<=1&&v.p().norm()<40,"invalid mesh vertex");
     if(t==30||!cast&&!hit||mode==2)check(q.isEmpty()||mode==2,"disabled or expired");
     frames++;
    }
   }
  }
  for(int k:new int[]{2,9,10})for(double ang:new double[]{0,.4,1.4,3.14,4.4,6.28})for(V camera:new V[]{new V(0,1.6,0),new V(0,9,0),new V(45,2,3),null})for(int mode=0;mode<3;mode++){
   FrameBudget.begin(100000000L,mode,0,0);FrameBudget.quality=mode>0?1:0;for(double t:new double[]{3.2,9.4,15,20.5,27.9}){
    var q=SigilFx.frameAt(k,4,t,30,Math.cos(ang),Math.sin(ang),5,List.of(new V(4*Math.cos(ang),.5,4*Math.sin(ang))),mode,2,true,true,camera);
    for(Vertex v:vertices(q))check(v.p().valid()&&v.p().norm()<40&&Float.isFinite(v.alpha()),"orientation/LOD");
    frames++;
   }
  }
  System.out.printf("PASS exact other skill frames=%d; prototype edge frames=%d peak=%d%n",unchanged,frames,peak);
 }
 public static void main(String[] args)throws Exception{approvedShapes();if(args.length>0){crowdBudget();exhaustive();}System.out.println("PASS three concept silhouettes");}
}
