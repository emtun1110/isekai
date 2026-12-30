package vn.isekai;
import java.math.BigInteger;
import java.util.*;
/** In-memory only. No model, no grant commands, no live storage. */
final class AuthorityProbe implements PactCosmeticAuthority.Wallet {
 BigInteger money=BigInteger.ZERO;
 Set<String> rights=new HashSet<>();
 boolean fail;
 public BigInteger balance(){return money;}
 public boolean owned(String k){return rights.contains(k);}
 public void setBalance(BigInteger b){money=b;}
 public void setOwned(String k,boolean b){
  if(b&&fail)throw new IllegalStateException("simulated failure");
  if(b)rights.add(k);else rights.remove(k);
 }
 void attempt(PactCosmeticAuthority.Entry e,boolean available,String expected){
  String actual=PactCosmeticAuthority.purchase(this,e,available).name();
  if(!expected.equals(actual))throw new AssertionError(actual+" vs "+expected);
 }
 public static void main(String[] args){
  int[] prices={0,50000,100000,250000,500000,1000000,2500000,5000000,25000000};
  int[] counts=new int[9];
  var entries=PactCosmeticCatalog.models();
  assert entries.size()==58;
  var codes=new HashSet<String>();
  for(var m:entries){
   assert codes.add(m.code());
   assert m.price()==prices[m.tier()];
   counts[m.tier()]++;
  }
  assert Arrays.equals(counts,new int[]{0,4,5,12,7,8,10,9,3});
  for(int n:new int[]{2,5}){
   var users=new AuthorityProbe[n];
   Arrays.setAll(users,i->new AuthorityProbe());
   for(var m:entries){
    var e=new PactCosmeticAuthority.Entry(m.code(),"test_only",m.price(),"fixture");
    String key=PactCosmeticAuthority.ownershipKey(m.code());
    var cost=BigInteger.valueOf(m.price());
    for(int i=0;i<n;i++){
     var w=users[i];
     int old=w.rights.size();
     w.money=cost.subtract(BigInteger.ONE);
     w.attempt(e,true,"INSUFFICIENT");
     assert !w.owned(key)&&w.money.equals(cost.subtract(BigInteger.ONE));
     w.money=cost.add(BigInteger.TEN);
     w.attempt(e,false,"UNAVAILABLE");
     w.fail=true;w.attempt(e,true,"ERROR");w.fail=false;
     assert w.rights.size()==old&&!w.owned(key)&&w.money.equals(cost.add(BigInteger.TEN));
     w.attempt(e,true,"PURCHASED");
     for(int j=0;j<20;j++)w.attempt(e,true,"OWNED");
     assert w.money.equals(BigInteger.TEN)&&w.owned(key)&&w.rights.size()==old+1;
     for(int j=i+1;j<n;j++)assert !users[j].owned(key);
    }
   }
   System.out.println("In-memory wallets="+n+" entries=58 repeat=20 rollback and isolation PASS");
  }
 }
}
