package vn.isekai;
import java.util.*;
final class MayaWorkProbe{
 static UUID id(int i){return new UUID(0,i);}
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args){
  UUID owner=id(1),friend=id(2),stranger=id(3);
  var p=PactMayaWorkPlan.begin(owner,0);
  need(p.step(owner,6)==p&&p.step(stranger,4)==p,"wrong site/visitor denied");
  p=p.step(owner,4);need(p.progress()==1,"market");
  need(p.step(friend,5)==p,"guest default visit only");
  p=p.permission(owner,friend,true);need(p.helpers().contains(friend),"owner grants only help");
  need(p.permission(friend,stranger,true)==p,"helper cannot grant");
  p=p.step(friend,5);need(p.progress()==2&&p.contributors().get(1).equals(friend),"actual helper contribution");
  need(p.step(friend,5)==p,"repeat does not advance");
  p=p.permission(owner,friend,false);need(p.step(friend,8)==p,"revocation checked at action");
  p=PactMayaWorkPlan.decode(p.encode());
  need(p.progress()==2&&!p.helpers().contains(friend)&&p.contributors().size()==2,"restart preserves progress and permissions");
  p=p.step(owner,8).step(owner,6);need(p.complete(),"solo can finish");
  need(p.step(owner,6)==p&&p.decorate(friend,1)==p,"finished cannot replay or guest edit");
  p=p.decorate(owner,2);need(p.decoration()==2&&PactMayaWorkPlan.decode(p.encode()).equals(p),"visual choice persists");
  need(p.decorate(owner,-1).decoration()==-1,"owner can remove visual choice");
  for(int task=0;task<3;task++){
   var q=PactMayaWorkPlan.begin(owner,task);while(!q.complete())q=q.step(owner,q.site());
   need(q.contributors().size()==4,"each optional work route solo");
  }
  var wind=PactMayaWorkPlan.begin(owner,2).step(owner,4);
  need(wind.needsWind()&&wind.correctWind(wind.wind())&&!wind.correctWind((wind.wind()+1)%4),"wind clue exact");
  need(PactMayaWorkPlan.decode(wind.encode()).wind()==wind.wind(),"wind stable after restart");
  need(PactMayaWorkPlan.suggested(true,0)==0&&PactMayaWorkPlan.suggested(false,3)==2&&PactMayaWorkPlan.suggested(false,1)==1,"weather advisory only");
  System.out.println("Maya work routes: solo, cooperation, owner-only permission, revoke, replay and persistence PASS");
 }
}
