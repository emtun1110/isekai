package vn.isekai;
import static vn.isekai.PactTreeProtection.*;
import static vn.isekai.PactTreeBalance.Stat.*;
public final class SkillTreeProtectionCheck {
 static void check(boolean x,String description){if(!x)throw new AssertionError(description);}
 public static void main(String[]args){
  int[] ranks=new int[PactTreeBalance.COUNT];
  for(int i=1;i<ranks.length;i++)ranks[i]=PactTreeBalance.node(i).mastery()?5:1;
  var full=new PactTreeBalance.State(4000,ranks,1);
  check(incoming(full,80,Defense.FALL)<80&&incoming(full,80,Defense.HAZARD)<80&&incoming(full,80,Defense.WITHER)<80,"three distinct incoming cases");
  check(incoming(full,80,Defense.EXCLUDED)==80&&incoming(null,80,Defense.FALL)==80,"unsupported and absent unchanged");
  check(incoming(full,80,Defense.WITHER)>=76,"single 5% defensive cap");
  check(rescue(full,60)==59&&rescue(full,40)==39&&rescue(null,60)==60,"actual threshold and normal role floor");
  check(rescue(full,1)==1,"cannot reduce to zero");
  double ward=basis(full,SUPPORT_WARD,165);
  float pool=shield(full,4);
  check(wardTicks(full,120)==121&&wardTicks(null,120)==120,"only active duration adds bounded ticks");
  check(ward>0&&pool>0&&pool<=.2f,"actual bounded allied ward");
  check(shield(null,4)==0&&shield(full,-4)==0,"no phantom ward");
  check(keep(2,.2f,100)&&!keep(.2f,2,999)&&!keep(.2f,.2f,0)&&keep(.2f,.2f,1),"strongest shield wins; equal may refresh");
  var chunks=mana(full,6,0);check(chunks>=1&&chunks<10_000&&mana(null,6,100)==100,"fractional bounded mana transfer");
  check(mana(full,0,10)==10&&mana(full,100_000,10)<30_001,"no multiplier beyond actual 100 max");
  System.out.println("TREE PROTECTION LOGIC PASS");
 }
}
