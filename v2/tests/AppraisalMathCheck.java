package vn.isekai;
final class AppraisalMathCheck {
 public static void main(String[] a){
  int q=PactAppraisalMath.price("sword",12,9,5,5,100,1_000_000,1);
  if(q<=PactAppraisalMath.price("sword",12,9,5,5,20,1_000_000,1))throw new AssertionError("durability");
  for(int n=1;n<=64;n++){
   if(PactAppraisalMath.price("bread",8,0,0,0,100,140,n)*100>140*n)throw new AssertionError("market cap");
  }
  if(PactAppraisalMath.price("bread",8,0,0,0,100,140,1)==0)throw new AssertionError("ordinary goods");
  for(int rank=2;rank<=12;rank++)if(PactAppraisalMath.rarityValue(rank)<=PactAppraisalMath.rarityValue(rank-1))throw new AssertionError("strictly growing rarity value");
  // At 500 xu per premium ticket, the usual two-ticket wheel must not
  // produce positive average cash even at the maximum quality/enchantment.
  int[] weights={2200,1900,1600,1300,1000,800,550,350,200,100};
  long upper=0;for(int i=0;i<weights.length;i++)upper+=(long)weights[i]*PactAppraisalMath.price("sword",18,i+1,180,20,100,1000000,1);
  if(upper>=1000L*10000)throw new AssertionError("wheel cash arbitrage");
  if(PactAppraisalMath.dailyResaleGuard(9,141,16)!=23)throw new AssertionError("coal whole-lot upper bound including margin");
  if(PactAppraisalMath.dailyResaleGuard(30,0,16)!=30)throw new AssertionError("existing legacy guard preserved");
  var coal=new PactDailyMarket.Item(72,9,30,PactAppraisalMath.dailyResaleGuard(9,141,16));
  if(PactDailyMarket.discounted(30,PactDailyMarket.highestSafeDiscount(coal))!=24)throw new AssertionError("coal discount bounded, no inflated normal price");
  var oldCoal=new PactDailyMarket.Item(72,9,30,9);var today=java.time.LocalDate.of(2027,7,2);
  var unsafe=new PactDailyMarket.Deal(today,oldCoal,30,21);
  if(PactDailyMarket.guarded(unsafe,coal).orElseThrow().price()!=24)throw new AssertionError("unsafe discount clamped");
  var safe=new PactDailyMarket.Deal(today,oldCoal,15,26);
  if(PactDailyMarket.guarded(safe,coal).orElseThrow().discount()!=15)throw new AssertionError("safe daily deal unchanged");
  System.out.println("APPRAISAL MATH PASS");
 }
}
