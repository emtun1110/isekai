package vn.isekai;
import java.util.*;
/** Pure geometry, no server or render dependencies. Ordinary use includes empty aim. */
final class GearOrdinaryFxCheck{
 static void ck(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 static PactGearFxPlan.Cast cue(int kind,int f,int g,double x,double y,double z){
  return new PactGearFxPlan.Cast(kind,41,"minecraft:overworld",f,g,false,3,80,-2,.7,x,y,z);
 }
 static String geometry(List<PactGearFxPlan.Point> points){
  var s=new StringBuilder();for(var p:points)s.append(Math.round(p.x()*1000)).append(',').append(Math.round(p.y()*1000)).append(',').append(Math.round(p.z()*1000)).append(';');return s.toString();
 }
 static String meshGeometry(List<PactGearFxPlan.Quad> qs){
  var s=new StringBuilder();for(var q:qs)for(var v:List.of(q.a(),q.b(),q.c(),q.d()))s.append(Math.round(v.x()*1000)).append(',').append(Math.round(v.y()*1000)).append(',').append(Math.round(v.z()*1000)).append(';');return s.toString();
 }
 static void checkBounds(PactGearFxPlan.Cast c,int maxPoints,int maxMesh,double bound){
  var pts=PactGearFxPlan.frame(c);ck(!pts.isEmpty()&&pts.size()<=maxPoints,"bounded particles "+c.kind()+"/"+c.family()+"/"+c.grade());
  for(var p:pts)ck(PactGearFxPlan.finite(p.x(),p.y(),p.z())&&p.x()*p.x()+p.y()*p.y()+p.z()*p.z()<=bound*bound&&p.size()>0&&p.size()<=.80,"finite particle "+p);
  var full=PactGearFxPlan.ribbon(c,0);var reduced=PactGearFxPlan.ribbon(c,1);
  ck(!full.isEmpty()&&full.size()<=maxMesh&&!reduced.isEmpty()&&reduced.size()<=full.size()&&PactGearFxPlan.ribbon(c,2).isEmpty(),"bounded density mesh");
  for(var q:full)for(var v:List.of(q.a(),q.b(),q.c(),q.d()))ck(PactGearFxPlan.finite(v.x(),v.y(),v.z(),v.alpha())&&v.x()*v.x()+v.y()*v.y()+v.z()*v.z()<=(bound+.5)*(bound+.5)&&v.alpha()>=0&&v.alpha()<=1,"finite bounded vertex");
  // Ensure animation samples do not change geometry outside each quad.
  for(int i=0;i<full.size();i++)for(int motion=0;motion<=2;motion++)for(double age=0;age<12;age+=1.5){
   var q=CelestialFxMotion.sample(full.get(i),i,full.size(),age,motion);if(q==null)continue;
   for(var v:List.of(q.a(),q.b(),q.c(),q.d()))ck(PactGearFxPlan.finite(v.x(),v.y(),v.z(),v.alpha())&&v.alpha()>=0&&v.alpha()<=1,"animated bounded cue");
  }
 }
 public static void main(String[] args){
  int swings=0,launches=0,gs=0;var particleShapes=new HashSet<String>();var ribbonShapes=new HashSet<String>();var launchShapes=new HashSet<String>();
  for(int f=1;f<=PactGearCatalog.FAMILIES;f++)for(int g=1;g<=12;g++){
   var melee=cue(PactGearFxPlan.NORMAL_SWING,f,g,0,0,0);var launch=cue(PactGearFxPlan.NORMAL_LAUNCH,f,g,8,2,5);
   ck(melee.valid()==PactGearFxPlan.normalMelee(f),"ordinary family switch");
   ck(launch.valid()==PactGearFxPlan.normalLaunch(f),"launch family switch");
   ck(!(melee.valid()&&launch.valid()),"one ordinary use method per weapon family");
   if(melee.valid()){
    checkBounds(melee,28,16,4.5);swings++;
    ck(!cue(PactGearFxPlan.NORMAL_SWING,f,g,0,0,1).valid(),"air swing rejects synthetic target offset");
   }else ck(PactGearFxPlan.frame(melee).isEmpty()&&PactGearFxPlan.ribbon(melee,0).isEmpty(),"not a melee profile");
   if(launch.valid()){
    for(double[] end:new double[][]{{8,2,5},{0,12,0},{0,-5,0},{0,1.3,0}}){var c=cue(PactGearFxPlan.NORMAL_LAUNCH,f,g,end[0],end[1],end[2]);checkBounds(c,32,20,17);
     ck(PactGearFxPlan.frame(c).stream().anyMatch(p->Math.abs(p.x()-end[0])<1e-6&&Math.abs(p.y()-end[1])<1e-6&&Math.abs(p.z()-end[2])<1e-6),"ordinary launch carries actual endpoint");
     int duration=PactGearFxPlan.flightTicks(c);ck(duration>=3&&duration<=6,"bounded moving head lifetime");
     for(int density=0;density<3;density++)for(int i=0;i<=duration;i++){
      var flight=PactGearFxPlan.flightHead(c,i,density);ck(!flight.isEmpty()&&flight.size()<=(density==0?8:density==1?6:4),"moving head budget");
      var head=flight.get(0);double t=i/(double)duration;
      ck(Math.abs(head.x()-end[0]*t)<1e-7&&Math.abs(head.y()-(1.24+(end[1]-1.24)*t))<1e-7&&Math.abs(head.z()-end[2]*t)<1e-7,"orb follows actual server endpoint");
     }
     ck(PactGearFxPlan.flightHead(c,duration+1,0).isEmpty(),"ordinary launched animation expires");
    }
    ck(!cue(PactGearFxPlan.NORMAL_LAUNCH,f,g,80,0,0).valid()&&!cue(PactGearFxPlan.NORMAL_LAUNCH,f,g,Double.NaN,0,0).valid(),"unbounded and nonfinite launch denied");
    if(g==12)ck(launchShapes.add(geometry(PactGearFxPlan.frame(launch))),"distinct normal launch topology "+f);launches++;
   }else ck(PactGearFxPlan.frame(launch).isEmpty()&&PactGearFxPlan.ribbon(launch,0).isEmpty(),"not a launch profile");
   if(PactGearCatalog.hasG(f,g)){var c=cue(PactGearFxPlan.G,f,g,3,0,2);checkBounds(c,64,34,PactGearCatalog.range(f,g)+6);
    if(g==12){ck(particleShapes.add(geometry(PactGearFxPlan.frame(c))),"G family cannot be mere recolor "+f);ck(ribbonShapes.add(meshGeometry(PactGearFxPlan.ribbon(c,0))),"mesh geometry cannot be mere recolor "+f);}gs++;
   }
  }
  // Real arrows, passive shields and tools retain original visual methods.
  for(int f:new int[]{7,18,35,36,37,42,12,20,25})ck(!cue(PactGearFxPlan.NORMAL_SWING,f,12,0,0,0).valid()&&!cue(PactGearFxPlan.NORMAL_LAUNCH,f,12,0,1,3).valid(),"not a custom swing or launch");
  ck(swings>0&&launches==72&&gs>100&&particleShapes.size()==ribbonShapes.size()&&launchShapes.size()==6,"full coverage");
  // Queue, age and dimension isolation apply to ordinary cue packets too.
  var normal=cue(PactGearFxPlan.NORMAL_SWING,1,1,0,0,0);long now=123456789L;
  PactGearArrowState.clear();PactGearArrowState.cast(normal,"minecraft:the_end",now);ck(PactGearArrowState.nextCast(now)==null,"wrong world");
  PactGearArrowState.cast(normal,"minecraft:overworld",now);ck(PactGearArrowState.nextCast(now+PactGearArrowState.MAX_AGE_NS+1)==null,"late ordinary cue");
  for(int i=0;i<100;i++)PactGearArrowState.cast(normal,"minecraft:overworld",now);ck(PactGearArrowState.casts.size()==24,"ordinary queue cannot grow");
  ck(PactGearArrowState.takeCasts(5,now,41,3,80,-2).size()==5,"fair drain");PactGearArrowState.clear();
  System.out.println("GEAR ORDINARY FX PASS "+swings+" air melee + "+launches+" directed launch + "+gs+" G profiles, "+particleShapes.size()+" distinct G meshes/particles, 6 launch signatures, bounded geometry/density/world/age/queue.");
 }
}
