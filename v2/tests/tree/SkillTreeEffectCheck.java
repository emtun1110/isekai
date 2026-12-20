package vn.isekai;
import static vn.isekai.PactTreeBalance.*;
import static vn.isekai.PactTreeImpact.*;
final class SkillTreeEffectCheck{
 static void check(boolean a,String s){if(!a)throw new AssertionError(s);}
 static boolean close(float a,float b){return Math.abs(a-b)<.00001f;}
 public static void main(String[] args){
  int[] ranks=new int[COUNT];ranks[1]=1;ranks[2]=1;ranks[33]=1;ranks[39]=1;ranks[40]=1;
  ranks[9]=1;ranks[75]=1;ranks[81]=1;ranks[82]=1;ranks[25]=1;ranks[159]=1;
  var state=new State(500,ranks,1);
  check(close(outgoing(state,100,Kind.MELEE),101.45f),"only melee route and common damage");
  check(close(outgoing(state,100,Kind.PROJECTILE),101.51f),"only actual ranged route and common damage");
  check(close(outgoing(state,100,Kind.EXCLUDED),100),"PvP/boss/excluded case not touched");
  check(close(incoming(state,100,Kind.MELEE),99.55f)&&close(incoming(state,100,Kind.PROJECTILE),99.49f),"only appropriate PvE guard route");
  check(close(heal(state,100,false),100)&&close(heal(state,100,true),100.45f),"only valid allied outgoing skill");
  check(outgoing(state,0,Kind.MELEE)==0&&incoming(state,0,Kind.PROJECTILE)==0,"does not lift scripted zero");
  check(PactTreeTxn.enabled(1)&&PactTreeTxn.enabled(39)&&PactTreeTxn.enabled(81)&&PactTreeTxn.enabled(17)&&PactTreeTxn.enabled(250)&&!PactTreeTxn.enabled(-1)&&!PactTreeTxn.enabled(COUNT),"real effect and map nodes are enabled; invalid IDs remain rejected");
  System.out.println("SKILL TREE SCOPED EFFECTS PASS");
 }
}
