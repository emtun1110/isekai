package vn.isekai;
import java.math.BigInteger;
import java.util.*;
public final class ObjectiveCheck {
 static void req(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 public static void main(String[]args){
  var seen=new HashSet<String>();
  for(int floor=15;floor<800;floor++) for(int wave=2;wave<40;wave++){
   var q=TowerDirector.preview(BigInteger.valueOf(floor),wave,40,false,false);
   var o=q.objective();if(!seen.add(o.name()))continue;
   int target=o.target();
   if(TowerObjectiveRules.spatial(o)){
    for(int k=0;k<target;k++){
     var p=TowerObjectiveRules.point(o,k,1);
     req(TowerObjectiveRules.near(p,p.x(),p.z()),"unreachable");
     req(!TowerObjectiveRules.near(p,30,30),"remote accepted");
     req(Math.abs(p.x())<=7&&Math.abs(p.z())<=7,"outside walkable core");
    }
   }
   if(o.family()==TowerDirector.Family.COLLAPSE){
    for(int k=0;k<3;k++){var p=TowerObjectiveRules.point(o,k,1);req(TowerObjectiveRules.near(p,p.x(),p.z()),"safe lane unreachable");}
   }
   req(TowerObjectiveRules.done(o,target,Math.max(18,o.seconds()),true),"objective impossible "+o.name());
   if(TowerObjectiveRules.spatial(o)&&target>0)req(!TowerObjectiveRules.done(o,target-1,999,true),"mandatory objective bypass "+o.name());
   if(!TowerObjectiveRules.peace(o))req(!TowerObjectiveRules.done(o,target,999,false),"victory without clearing mobs");
   for(int party=1;party<=5;party++)req(TowerObjectiveRules.advance(0,target,party>0)==Math.min(1,target),"party inflated progress");
  }
  int core=100;for(int i=0;i<5;i++)core=TowerObjectiveRules.core(core,3,false);
  req(core==0&&!TowerObjectiveRules.coreReady(core,3),"core must fail under threat");
  for(int i=0;i<3;i++)core=TowerObjectiveRules.core(core,0,true);
  req(core==48&&TowerObjectiveRules.coreReady(core,0),"solo repair recovery");
  req(seen.size()>=24,"variant coverage");System.out.println("OBJECTIVE PASS "+seen.size()+" variants");
 }
}
