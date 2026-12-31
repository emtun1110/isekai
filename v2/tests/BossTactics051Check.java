package vn.isekai;
import java.util.*;
public final class BossTactics051Check {
 static void ck(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[]args){
  ck(PactBossRecovery.blocked(1.8,true,0,true),"melee pin at wall");
  ck(!PactBossRecovery.blocked(1.8,true,0,false),"ordinary melee standing still");
  ck(!PactBossRecovery.blocked(1.8,true,1,true),"moving clears pin");
  ck(PactBossMotionPlan.intensity(71,100)==0&&PactBossMotionPlan.intensity(70,100)==1&&PactBossMotionPlan.intensity(40,100)==2&&PactBossMotionPlan.intensity(15,100)==3,"phase markers");
  var mode=PactBossMotionPlan.Mode.RECOVER;
  ck(PactBossMotionPlan.tactic(0,0,false,true,1.8,true,2,true,0)==mode,"close pin recovers");
  ck(PactBossMotionPlan.tactic(0,0,true,true,1.8,true,2,true,0)==PactBossMotionPlan.Mode.HOLD,"never escape during cast");
  Set<String> patterns=new HashSet<>();for(int sig=0;sig<10;sig++){
   for(int stage=0;stage<4;stage++){
    int[] seq=new int[20];for(int i=0;i<seq.length;i++){seq[i]=PactBossMotionPlan.skill(sig,stage,i);ck(seq[i]>=0&&seq[i]<10,"valid geometry");if(i>0)ck(seq[i]!=seq[i-1],"no consecutive repeats");}
    patterns.add(Arrays.toString(seq));
   }
  }ck(patterns.size()>=30,"distinct signature + phase patterns");
  System.out.println("BOSS TACTICS 051 PASS");
 }
}
