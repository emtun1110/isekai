package vn.isekai;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntPredicate;
import static vn.isekai.PactTreeTxn.*;
final class SkillTreeServerTxnCheck {
 static void check(boolean b,String reason){if(!b)throw new AssertionError(reason);}
 public static void main(String[] a){
  check(level(15,true,BigInteger.valueOf(300))==15,"never let stale Ascension skip RPG");
  check(level(500,false,BigInteger.valueOf(300))==500,"inactive Ascension doesn't count");
  check(level(500,true,BigInteger.TEN)==510,"carry across actual RPG cap");
  check(level(600,true,BigInteger.TEN)==510&&level(500,true,BigInteger.TEN.pow(30))==Integer.MAX_VALUE,"bounded snapshot");
  var old=new PactTreeBalance.State(1,new int[PactTreeBalance.COUNT],0);
  var migrated=old.observe(level(24,false,BigInteger.ZERO));
  check(migrated.highest()==24&&migrated.available()==23,"existing Lv24 starts with 23 points");
  check(migrated.observe(24)==migrated&&migrated.observe(20)==migrated,"reopen/login/death never grant extra or retract");
  check(migrated.observe(25).available()==24,"one new highest earns exactly one point");
  var state=new PactTreeBalance.State(125,new int[PactTreeBalance.COUNT],0);
  var money=new AtomicInteger(11000);
  var spends=new AtomicInteger();
  IntPredicate debit=n->{if(n!=10000||money.get()<n)return false;spends.incrementAndGet();money.addAndGet(-n);return true;};
  var txn=new Session();
  var a1=txn.request(state,BUY,1,0,0,0,debit,true);
  check(a1.state().rank(1)==1&&a1.state().available()==123,"first buy");
  check(txn.request(a1.state(),BUY,8,0,0,0,debit,true).state()==a1.state(),"stale revision");
  check(txn.request(a1.state(),BUY,18,1,0,0,debit,true).state()==a1.state(),"locked node does not cost points");
  check(txn.request(a1.state(),BUY,PactTreeBalance.COUNT,1,0,0,debit,true).state()==a1.state(),"invalid node does not cost points");
  var reset=txn.request(a1.state(),PREVIEW,0,1,0,100,debit,true);
  check(reset.quote()>0&&reset.refund()==1&&money.get()==11000,"preview has no debit");
  check(txn.request(a1.state(),CONFIRM,0,1,reset.quote()+1,110,debit,true).state()==a1.state(),"wrong server token");
  var deny=txn.request(a1.state(),CONFIRM,0,1,reset.quote(),120,debit,false);
  check(deny.state()==a1.state()&&spends.get()==0,"state eligibility revalidated");
  var valid=txn.request(a1.state(),PREVIEW,0,1,0,190,debit,true);
  var x=txn.request(a1.state(),CONFIRM,0,1,valid.quote(),200,debit,true);
  check(x.state().spent()==0&&x.state().highest()==125&&x.state().available()==124&&money.get()==1000,"exact debit and preserve lifetime progress");
  txn.request(x.state(),CONFIRM,0,1,valid.quote(),210,debit,true);
  check(spends.get()==1,"repeat no charge");
  var again=x.state().buy(1,x.state().revision());
  var q=txn.request(again,PREVIEW,0,again.revision(),0,220,debit,true);
  check(txn.request(again,CONFIRM,0,again.revision(),q.quote(),221,debit,true).state()==again&&spends.get()==1,"insufficient funds keep allocation");
  var stale=txn.request(again,PREVIEW,0,again.revision(),0,230,debit,true);
  check(txn.request(again,CONFIRM,0,again.revision(),stale.quote(),230+QUOTE_NANOS,debit,true).state()==again,"expiry");
  var afterSave=decode(encode(again),again.highest(),again.revision());
  check(again.rank(1)==afterSave.rank(1)&&again.spent()==afterSave.spent(),"synchronized persisted rank encoding");
  System.out.println("SKILL TREE SERVER TRANSACTIONS PASS");
 }
}
