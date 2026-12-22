package vn.isekai;
import java.util.*;
final class CareerFxPlanCheck {
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  var shapes=new HashSet<String>();
  for(int kit=0;kit<32;kit++)if(kit!=26){
   var style=PactCareerFxPlan.style(kit);
   ok(style!=null&&style.lobes()>=2&&style.lobes()<=9,"valid style");
   shapes.add(style.motif()+":"+style.lobes()+":"+style.twist());
   for(int slot=0;slot<5;slot++)for(int age=0;age<80;age+=2){
    var frame=PactCareerFxPlan.frame(kit,slot,age,80,1,0,5,0,2,8);
    ok(frame.size()<=36,"per-scene particle budget");
    for(var p:frame)ok(Double.isFinite(p.x())&&Double.isFinite(p.y())&&Double.isFinite(p.z())&&Math.hypot(p.x(),p.z())<=32&&Math.abs(p.y())<=12,"finite bounded geometry");
   }
  }
  ok(shapes.size()==31,"each career has distinct procedural parameters, not just color");
  System.out.println("CAREER 31 CLIENT MOTIFS PARTICLE BUDGET PASS");
 }
}
