package vn.isekai;
import java.util.concurrent.atomic.AtomicInteger;
final class SkillTreeResetCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 public static void main(String[] a){
  var empty=new PactTreeBalance.State(50,new int[PactTreeBalance.COUNT],0);
  var saved=empty.buy(1,0).buy(2,1).buy(9,2);
  var preview=PactTreeReset.quote(saved);
  var funds=new AtomicInteger(9999);var charges=new AtomicInteger();
  java.util.function.IntPredicate pay=c->{charges.incrementAndGet();if(funds.get()<c)return false;funds.addAndGet(-c);return true;};
  check(preview.cost()==10000&&preview.refund()==5&&preview.after()==49,"exact price and refund");
  check(charges.get()==0&&saved.available()==44,"preview changes nothing");
  check(PactTreeReset.commit(saved,null,pay).state()==saved&&charges.get()==0,"never charge without confirmation");
  check(PactTreeReset.commit(saved.buy(17,3),preview,pay).status()==PactTreeReset.Status.STALE&&charges.get()==0,"changed build requires fresh confirmation");
  check(PactTreeReset.commit(saved,preview,pay).status()==PactTreeReset.Status.NOT_ENOUGH&&funds.get()==9999,"wallet checked before reset");
  funds.set(10000);var result=PactTreeReset.commit(saved,preview,pay);
  check(result.status()==PactTreeReset.Status.APPLIED&&funds.get()==0,"exactly one 10000 xu charge");
  check(result.state().highest()==50&&result.state().spent()==0&&result.state().available()==49,"all allocated points returned, level preserved");
  check(PactTreeReset.commit(result.state(),preview,pay).status()==PactTreeReset.Status.NOTHING&&charges.get()==2,"duplicate click cannot charge twice");
  check(PactTreeReset.quote(empty)==null,"empty tree is free and has no pay button");
  System.out.println("SKILL TREE RESET PASS");
 }
}
