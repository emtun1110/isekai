package vn.isekai;
import java.math.BigInteger;
import java.util.*;
final class ReceiptProbe {
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 static final class Wallet implements PactCosmeticAuthority.Wallet{
  BigInteger balance=BigInteger.valueOf(100000);
  Set<String> rights=new HashSet<>();
  public BigInteger balance(){return balance;}
  public boolean owned(String key){return rights.contains(key);}
  public void setBalance(BigInteger value){balance=value;}
  public void setOwned(String key,boolean value){if(value)rights.add(key);else rights.remove(key);}
 }
 public static void main(String[] args){
  var e=new PactCosmeticAuthority.Entry("C005","fixture_model",50000,"fixture");
  var r=PactCosmeticReceipt.pending(42,0,e);
  need(r.equals(PactCosmeticReceipt.decode(r.encode()))&&r.matches(0,e),"stable receipt and model digest");
  need(!r.matches(1,e)&&!r.matches(0,new PactCosmeticAuthority.Entry("C005","other_model",50000,"fixture")),"catalog change rejected");
  var w=new Wallet();need(PactCosmeticAuthority.purchase(w,e,true)==PactCosmeticAuthority.Result.PURCHASED,"debit");
  need(w.balance().equals(BigInteger.valueOf(50000))&&w.owned(PactCosmeticAuthority.ownershipKey(e.code())),"reserved state");
  need(PactCosmeticAuthority.purchase(w,e,true)==PactCosmeticAuthority.Result.OWNED,"pending ownership blocks duplicate");
  need(r.result().equals("GRANT_WAIT"),"pending not success");
  var granted=r.granted();need(granted.result().equals("PURCHASED")&&granted.equals(PactCosmeticReceipt.decode(granted.encode())),"grant receipt");
  try{granted.refund(w,e,false);throw new AssertionError("grant cannot refund");}catch(IllegalStateException expected){}
  w.balance=w.balance.add(BigInteger.valueOf(123)); // unrelated later progress
  try{r.refund(w,e,false);throw new AssertionError("no refund without proven revoke");}catch(IllegalStateException expected){}
  need(w.balance().equals(BigInteger.valueOf(50123)),"uncertain permission no mutation");
  var refunded=r.refund(w,e,true);
  need(refunded.result().equals("REFUNDED")&&w.balance().equals(BigInteger.valueOf(100123))&&!w.owned(PactCosmeticAuthority.ownershipKey(e.code())),"only additive exact refund");
  try{refunded.refund(w,e,true);throw new AssertionError("repeat refund");}catch(IllegalStateException expected){}
  for(String invalid:List.of("","","-1:0:50000:PENDING:"+r.modelHash(),"42:58:50000:PENDING:"+r.modelHash(),"42:0:0:PENDING:"+r.modelHash(),"42:0:50000:UNKNOWN:"+r.modelHash(),"42:0:50000:PENDING:abc")){
   try{PactCosmeticReceipt.decode(invalid);throw new AssertionError("invalid receipt accepted");}catch(IllegalArgumentException expected){}
  }
  System.out.println("Receipt identity, pending, grant, proven refund, no duplicate debit/refund and malformed state PASS");
 }
}
