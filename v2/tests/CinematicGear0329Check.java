package vn.isekai;
import java.util.*;
public final class CinematicGear0329Check{
 static void ck(boolean t,String s){if(!t)throw new AssertionError(s);}
 static PactGearFxPlan.Cast cue(int kind,int f,int g,double x,double y,double z){return new PactGearFxPlan.Cast(kind,7,"minecraft:overworld",f,g,false,0,80,0,0,x,y,z);}
 static String shape(List<PactGearFxPlan.Quad> mesh){var s=new StringBuilder();for(var q:mesh)for(var v:List.of(q.a(),q.b(),q.c(),q.d()))s.append(Math.round(v.x()*100)).append('/').append(Math.round(v.y()*100)).append('/').append(Math.round(v.z()*100)).append(';');return s.toString();}
 static void safe(List<PactGearFxPlan.Quad> m,int cap){ck(m.size()<=cap,"mesh budget");for(var q:m)for(var v:List.of(q.a(),q.b(),q.c(),q.d())){
  ck(Double.isFinite(v.x())&&Double.isFinite(v.y())&&Double.isFinite(v.z())&&v.alpha()>=0&&v.alpha()<=1&&Float.isFinite(v.alpha()),"finite bounded opacity");
  ck(Math.abs(v.x())<=40&&Math.abs(v.y())<=40&&Math.abs(v.z())<=40,"bounded geometry");
 }}
 public static void main(String[] args){
  int total=0;var unique=new HashSet<String>();int n=0;
  for(int f=1;f<=46;f++)for(int g=1;g<=12;g++){
   if(PactGearCatalog.hasG(f,g)){
    var c=cue(PactGearFxPlan.G,f,g,3,.6,1);var s=PactCinematicGearFx.scene(c,0,2);
    ck(!s.parts().isEmpty()&&s.lifetime()<=20,"active scene");var before=PactCinematicGearFx.frame(s,1,0,128);var later=PactCinematicGearFx.frame(s,5,0,128);
    ck(!later.isEmpty()&&!shape(before).equals(shape(later)),"time changes geometry "+f);
    ck(PactCinematicGearFx.frame(s,s.lifetime(),0,128).isEmpty(),"expire");
    ck(PactCinematicGearFx.frame(s,3,2,128).isEmpty(),"minimal disables mesh");
    safe(before,128);safe(later,128);total++;
    if(g==12)ck(unique.add(shape(later)),"distinct actual G profile family "+f);
   }
   if(PactGearFxPlan.normalMelee(f)&&PactGearCatalog.valid(f,g)){
    var s=PactCinematicGearFx.scene(cue(PactGearFxPlan.NORMAL_SWING,f,g,0,0,0),0,2);var m=PactCinematicGearFx.frame(s,3,0,128);
    ck(!m.isEmpty()&&s.lifetime()<=12,"normal compact slash");safe(m,128);n++;
   }
  }
  ck(total==136&&unique.size()==17,"actual active catalog "+total+" / "+unique.size());
  var hit=PactCinematicGearFx.impact(1,12,0,false,2);safe(PactCinematicGearFx.frame(hit,2,0,64),64);
  ck(PactCinematicGearFx.frame(hit,2,0,64).stream().flatMap(q->java.util.stream.Stream.of(q.a(),q.b(),q.c(),q.d())).allMatch(v->Math.hypot(v.x(),v.z())<=1.5&&v.y()>=0&&v.y()<=2.25),"actual hit local sparks");
  var trail=PactCinematicGearFx.arrow(7,12,3,0,0,0);safe(trail,32);ck(!trail.isEmpty(),"moving thin trail");
  for(var q:trail)for(var v:List.of(q.a(),q.b(),q.c(),q.d()))ck(v.x()<=.03&&v.x()>=-3.7&&Math.hypot(v.y(),v.z())<.14,"trail behind arrow, narrow"); 
  ck(PactCinematicGearFx.arrow(7,12,0,0,0,0).isEmpty(),"resting arrow");
  ck(PactCinematicGearFx.arrow(7,12,3,0,0,2).isEmpty(),"minimal no arrow mesh");
  var invalid=PactCinematicGearFx.scene(cue(0,12,12,3,0,0),0,2);ck(invalid.parts().isEmpty(),"passive no G");
  var low=PactCinematicGearFx.scene(cue(0,1,5,3,0,0),0,2);
  var high=PactCinematicGearFx.scene(cue(0,1,12,3,0,0),0,2);
  ck(high.parts().size()>low.parts().size(),"rarity additional layers, not just color");
  for(int cap=1;cap<24;cap++)ck(PactCinematicGearFx.frame(high,5,0,cap).size()<=cap,"global render budget");
  // Candidate 1 passed identity metrics but was visually implausible: test 
  // silhouette width, active mid-peak tails and colored bright geometry too.
  for(int family:new int[]{2,8,9,41}){
   var s=PactCinematicGearFx.scene(cue(0,family,12,5,0,0),0,2);
   var m=PactCinematicGearFx.frame(s,7,0,288);
   var vertices=m.stream().flatMap(q->java.util.stream.Stream.of(q.a(),q.b(),q.c(),q.d())).toList();
   double lateral=vertices.stream().mapToDouble(v->Math.abs(v.z())).max().orElse(0);
   double height=vertices.stream().mapToDouble(v->v.y()).max().orElse(0);
   ck(m.size()>70&&lateral>.65&&height>1.25,"readable mid-peak geometry "+family+" q="+m.size()+" z="+lateral+" y="+height);
   ck(vertices.stream().anyMatch(v->v.alpha()>.16&&Math.max(Math.abs((v.color()>>16&255)-(v.color()>>8&255)),Math.abs((v.color()>>8&255)-(v.color()&255)))>40),"saturated mid-peak feather "+family);
  }
  System.out.println("CINEMATIC GEAR 0329 PURE PASS "+n+" ordinary profiles, "+total+" G grade profiles, "+unique.size()+" distinct G geometry");
 }
}
