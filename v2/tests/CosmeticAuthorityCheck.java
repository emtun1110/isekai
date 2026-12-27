package vn.isekai;
import java.math.BigInteger;
import java.util.*;
public final class CosmeticAuthorityCheck {
 static void need(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  var cfg=PactCosmeticAuthority.parse(List.of("# no sales by default"));
  need(cfg.isEmpty(),"default deny");
  try{PactCosmeticAuthority.parse(List.of("P138\twine_fox\thttps://example.test/permission"));throw new AssertionError("NC sale accepted");}catch(IllegalArgumentException ok){}
  try{PactCosmeticAuthority.parse(List.of("C005\ta @a\thttps://example.test/permission"));throw new AssertionError("command injection");}catch(IllegalArgumentException ok){}
  try{PactCosmeticAuthority.parse(List.of("C005\ta\thttps://example.test/permission","C005\tb\thttps://example.test/permission"));throw new AssertionError("duplicate");}catch(IllegalArgumentException ok){}
  cfg=PactCosmeticAuthority.parse(List.of("C005\tcatdad\thttps://example.test/permission"));
  var row=cfg.get("C005");need(row!=null&&row.price()==50000,"catalog price");
  var wallet=new Wallet(100000);
  need(PactCosmeticAuthority.purchase(wallet,row,false)==PactCosmeticAuthority.Result.UNAVAILABLE&&wallet.coin==100000,"unavailable no charge");
  need(PactCosmeticAuthority.purchase(wallet,row,true)==PactCosmeticAuthority.Result.PURCHASED&&wallet.coin==50000&&wallet.owned,"purchase once");
  need(PactCosmeticAuthority.purchase(wallet,row,true)==PactCosmeticAuthority.Result.OWNED&&wallet.coin==50000,"duplicate no charge");
  var poor=new Wallet(49999);need(PactCosmeticAuthority.purchase(poor,row,true)==PactCosmeticAuthority.Result.INSUFFICIENT&&!poor.owned&&poor.coin==49999,"no money");
  var broken=new Wallet(60000);broken.fail=true;need(PactCosmeticAuthority.purchase(broken,row,true)==PactCosmeticAuthority.Result.ERROR&&broken.coin==60000&&!broken.owned,"rollback");
  System.out.println("COSMETIC AUTHORITY PASS");
 }
 static final class Wallet implements PactCosmeticAuthority.Wallet{
  int coin;boolean owned,fail;
  Wallet(int c){coin=c;}
  public BigInteger balance(){return BigInteger.valueOf(coin);}
  public boolean owned(String key){return owned;}
  public void setBalance(BigInteger b){coin=b.intValueExact();}
  public void setOwned(String key,boolean owns){if(fail&&owns)throw new IllegalStateException();owned=owns;}
 }
}
