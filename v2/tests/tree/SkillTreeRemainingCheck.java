package vn.isekai;
import static vn.isekai.PactTreeRemainingMath.*;
final class SkillTreeRemainingCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 public static void main(String[] args){
  var bought=new PactTreeBalance.State(4_000,java.util.stream.IntStream.generate(()->1).limit(PactTreeBalance.COUNT).toArray(),1);
  check(hp(bought)>0&&hp(bought)<.01&&hp(null)==0,"real capped max-health percent");
  check(knockback(bought,1)<1&&knockback(bought,1)>.95f&&knockback(null,1)==1,"bounded strength, unused untouched");
  check(!direction(0,0,1,0)&&direction(1,0,2,-.1)&&!direction(1,0,-1,0)&&!direction(1,0,.01,1),"unrelated pushes excluded");
  check(!inAid(bought,32*32)&&inAid(bought,32.1*32.1)&&!inAid(bought,33*33)&&!inAid(null,32.1*32.1),"tiny extension only");
  int t=cleanseWindow(bought,9);
  check(t>=50&&t<100&&cleanseWindow(null,9)==0,"brief real window");
  long end=20_000;
  check(!early(19_000,end,end-t-1,t)&&early(19_000,end,end-t,t)&&early(19_000,end,end-1,t)&&!early(19_000,end,end,t),"one bounded before-ready window");
  check(!early(19_999,end,19_950,t)&&!early(15_000,end,19_950,0),"stale or unlearned never executes");
  System.out.println("TREE REMAINING LOGIC PASS");
 }
}
