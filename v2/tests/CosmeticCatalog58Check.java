package vn.isekai;
import java.util.*;
public final class CosmeticCatalog58Check {
 public static void main(String[] args){
  if(PactCosmeticCatalog.models().size()!=58)throw new AssertionError("58");
  int[] expected={4,5,12,7,8,10,9,3};
  int[] prices={50000,100000,250000,500000,1000000,2500000,5000000,25000000};
  Set<String> codes=new HashSet<>();
  for(int i=1;i<=8;i++){
   var rows=PactCosmeticCatalog.tier(i);if(rows.size()!=expected[i-1])throw new AssertionError("tier "+i);
   for(var r:rows)if(r.price()!=prices[i-1]||!codes.add(r.code())||r.saleEnabled())throw new AssertionError(r.toString());
  }
  if(PactCosmeticCatalog.tier(0).size()!=0||PactCosmeticCatalog.tier(9).size()!=0)throw new AssertionError("invalid tier");
  if(!PactCosmeticCatalog.search(8,"mash").stream().anyMatch(r->r.code().equals("F08")))throw new AssertionError("search");
  if(!PactCosmeticCatalog.search(7,"no-such-model").isEmpty())throw new AssertionError("empty search");
  System.out.println("COSMETIC CATALOG 58 PASS");
 }
}
