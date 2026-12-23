package vn.isekai;
import java.util.*;
final class CareerFxPlanCheck {
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  var shapes=new HashSet<String>();
  var trajectories=new HashSet<String>();
  for(int kit=0;kit<32;kit++)if(kit!=26){
   var style=PactCareerFxPlan.style(kit);
   ok(style!=null&&style.lobes()>=2&&style.lobes()<=9,"valid style");
   shapes.add(style.motif()+":"+style.lobes()+":"+style.twist());
   for(int slot=0;slot<5;slot++){
    var signature=new StringBuilder();
    for(int age:new int[]{0,6,12,18,30,48,70}){
     var points=PactCareerFxPlan.frame(kit,slot,age,80,1,0,5,0,2,8);
     for(var p:points)signature.append(Math.round(p.x()*100)).append(',').append(Math.round(p.y()*100)).append(',').append(Math.round(p.z()*100)).append(';');
     signature.append('|');
    }
    ok(trajectories.add(signature.toString()),"every skill has a distinct geometric trajectory: "+kit+"/"+slot);
    // Start seal, strike and fading end are different silhouettes, not recolors.
    var start=PactCareerFxPlan.frame(kit,slot,0,80,1,0,5,0,2,8);
    var strike=PactCareerFxPlan.frame(kit,slot,30,80,1,0,5,0,2,8);
    var fade=PactCareerFxPlan.frame(kit,slot,76,80,1,0,5,0,2,8);
    ok(!start.isEmpty()&&!strike.isEmpty()&&!start.equals(strike)&&!strike.equals(fade),"distinct stages "+kit+"/"+slot);
    for(int age=0;age<80;age+=2){
    var frame=PactCareerFxPlan.frame(kit,slot,age,80,1,0,5,0,2,8);
    ok(frame.size()<=36,"per-scene particle budget");
    for(var p:frame)ok(Double.isFinite(p.x())&&Double.isFinite(p.y())&&Double.isFinite(p.z())&&Math.hypot(p.x(),p.z())<=32&&Math.abs(p.y())<=12,"finite bounded geometry");
   }
   }
  }
  int free=0,lock=0;
  for(int kit=0;kit<32;kit++)for(int slot=0;slot<5;slot++){
   var kind=PactCareerCatalog.castKind(kit,slot);
   if(kind==PactCareerCatalog.CastKind.LOCK_TARGET)lock++;else free++;
   if(kit==26||kind==PactCareerCatalog.CastKind.LOCK_TARGET)continue;
   var skill=PactCareerFxPlan.skill(kit,slot);var shape=PactCareerCatalog.target(kit,slot);
   for(int age:new int[]{0,12,30,76}){
    var miss=PactCareerFxPlan.frame(kit,slot,age,80,0,1,0,0,0,skill.range(),false);
    ok(!miss.isEmpty()&&miss.size()<=36,"real miss geometry "+kit+"/"+slot);
    for(var q:miss)ok(Double.isFinite(q.x())&&Double.isFinite(q.y())&&Double.isFinite(q.z())&&Math.hypot(q.x(),q.z())<=32,"bounded miss geometry");
    if(age==30&&(shape==PactCareerCatalog.Target.DIRECT||shape==PactCareerCatalog.Target.CHAIN||shape==PactCareerCatalog.Target.CLUSTER))
     ok(miss.stream().mapToDouble(PactCareerFxPlan.Point::z).max().orElse(0)>1.5,"miss aims forward "+kit+"/"+slot);
   }
  }
  ok(free==154&&lock==6,"classification count");
  System.out.println("CAREER FREE CAST CLASSIFICATION PASS 160 SKILLS 154 FREE 6 TARGET REQUIRED");
  ok(trajectories.size()==155,"all 155 non-Ảnh Bộ trajectories are distinct");
  ok(shapes.size()==31,"each career has distinct procedural parameters, not just color");
  System.out.println("CAREER 31 CLIENT MOTIFS PARTICLE BUDGET PASS");
 }
}
