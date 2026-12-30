package vn.isekai;
import java.util.*;
public class SidePlanProbe{
 static final UUID A=new UUID(1,1),B=new UUID(1,2);
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 static long seed(PactSidePlan.Kind k,int sign){
  for(long s=0;s<1000;s++)if(new PactSidePlan(s,sign).kind==k)return s;
  throw new AssertionError("missing "+k);
 }
 public static void main(String[] args){
  for(int sign:new int[]{-1,1}){
   long seed=seed(PactSidePlan.Kind.BELLS,sign);var p=new PactSidePlan(seed,sign);
   int wrong=(p.pattern[0]+1)%3;check(p.use(wrong,A)&&p.progress==0&&!p.done,"wrong bell");
   p.use(p.pattern[0],A);var saved=p.state();var resumed=new PactSidePlan(seed,sign);resumed.restore(saved);check(resumed.progress==1,"reconnect state");
   for(int j=1;j<resumed.pattern.length;j++)resumed.use(resumed.pattern[j],B);
   check(resumed.done&&resumed.helpers.containsAll(List.of(A,B))&&!resumed.use(0,A),"co-op and terminal repeat");
   seed=seed(PactSidePlan.Kind.MIRRORS,sign);p=new PactSidePlan(seed,sign);
   for(int j=0;j<3;j++)while(!p.done&&p.turns[j]!=p.pattern[j])p.use(j,A);
   check(p.done&&p.matched()==3&&p.helpers.equals(Set.of(A)),"solo mirror");
   resumed=new PactSidePlan(seed,sign);resumed.restore(p.state());check(resumed.done,"mirror reload");
   seed=seed(PactSidePlan.Kind.ESCORT,sign);p=new PactSidePlan(seed,sign);
   check(!p.arrive(1,A)&&!p.use(0,A),"no skipping waypoint / fake bell");
   check(p.arrive(0,A)&&!p.arrive(0,B),"stale arrival");
   resumed=new PactSidePlan(seed,sign);resumed.restore(p.state());
   check(resumed.arrive(1,B)&&resumed.arrive(2,B)&&resumed.done&&!resumed.arrive(2,A),"actual arrival sequence");
   try{new PactSidePlan(seed,sign).restore(new PactSidePlan.State(2,true,p.turns,List.of(A)));throw new AssertionError("accepted corrupt completion");}catch(IllegalArgumentException expected){}
  }
  System.out.println("Optional tower trial pure: both orientations, bells, mirror, escort, solo/co-op, replay & snapshot PASS");
 }
}
