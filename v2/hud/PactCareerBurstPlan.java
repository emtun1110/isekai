package vn.isekai;
import java.util.*;

/** Explicit attack rhythm, not additional damage: every sequence spends exactly 100% of its budget. */
final class PactCareerBurstPlan {
 record Hit(int tick,int percent){}
 record Plan(List<Hit> hits){int duration(){return hits.get(hits.size()-1).tick();}}
 private static Plan p(int... pairs){
  ArrayList<Hit> out=new ArrayList<>();
  for(int i=0;i<pairs.length;i+=2)out.add(new Hit(pairs[i],pairs[i+1]));
  return new Plan(List.copyOf(out));
 }
 private static final Plan[] PLANS={
  p(0,35,14,30,30,35),p(0,30,22,70),p(0,25,13,25,26,50),p(0,20,12,20,24,25,36,35),
  p(0,45,24,55),p(0,20,16,25,36,55),p(0,20,12,25,24,25,40,30),p(0,30,14,25,28,45),
  p(0,50,30,50),p(0,25,32,75),p(0,30,26,70),p(0,15,23,35,47,50),
  p(0,20,11,20,22,20,35,40),p(0,20,16,20,32,25,48,35),p(0,16,13,16,26,18,39,20,52,30),p(0,15,28,85),
  p(0,20,14,30,29,50),p(0,18,16,26,32,26,48,30),p(0,40,30,60),p(0,30,16,30,32,40),
  p(0,50,40,50),p(0,15,15,25,31,25,47,35),p(0,30,18,70),p(0,20,15,30,35,50),
  p(0,22,13,22,27,24,41,32),p(0,20,24,30,46,50),null,
  p(0,18,13,18,26,24,39,40),p(0,25,17,35,34,40),p(0,50,26,50),p(0,40,32,60),p(0,20,20,25,40,55)
 };
 static Plan forKit(int kit){
  if(kit<0||kit>=PLANS.length||PLANS[kit]==null)throw new IllegalArgumentException("Non-shadow kit required");
  return PLANS[kit];
 }
}
