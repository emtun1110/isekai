package vn.isekai;
public final class CosmeticQuoteCheck{
 static void need(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[]a){
  var q=new PactCosmeticNet.Quote(2,123,1000);
  var valid=new PactCosmeticNet.Request(2,2,1,123);
  need(valid.valid()&&q.matches(valid,999));need(!q.matches(valid,1000));
  need(!q.matches(new PactCosmeticNet.Request(2,3,1,123),999));
  need(!q.matches(new PactCosmeticNet.Request(2,2,1,124),999));
  need(!new PactCosmeticNet.Request(2,2,1,0).valid());
  need(!new PactCosmeticNet.Request(1,60,1,0).valid());
  need(!new PactCosmeticNet.Request(4,0,1,0).valid());
  need(!new PactCosmeticNet.Request(0,-1,1,5).valid());
  need(new PactCosmeticNet.Request(0,-1,1,0).valid());
  System.out.println("COSMETIC QUOTE PASS");
 }
}
