package vn.isekai;
import java.util.*;
final class CareerBurstCheck {
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  var variety=new HashSet<String>();
  for(int kit=0;kit<32;kit++)if(kit!=26){
   var plan=PactCareerBurstPlan.forKit(kit);var hits=plan.hits();
   ok(hits.size()>=2&&hits.size()<=5,"bounded sequence");
   int sum=0,last=-100;
   for(var h:hits){ok(h.tick()-last>=11&&h.tick()<=80,"I-frame-spaced hits");sum+=h.percent();last=h.tick();}
   ok(sum==100&&hits.get(0).tick()==0,"exact budget");
   variety.add(hits.toString());
  }
  ok(variety.size()>=18,"substantially distinct burst rhythms");
  System.out.println("CAREER ULTIMATE RHYTHMS EXACT BUDGET PASS");
 }
}
