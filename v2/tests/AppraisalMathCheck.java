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
  int[] list={180,270,440,690,1150,1850,3000,4850,7700,12000};
  int[] old={42,70,120,200,360,590,980,1650,2800,4500,7600,12500};
  int[] oldCap={5670,8505,13860,21735,36225,58275,94500,152775,242550,378000,500000,800000};
  for(boolean earned:new boolean[]{false,true}){
   int lastMax=0,lastMin=0;
   for(int r=1;r<=12;r++){
    int cap=PactAppraisalMath.rarityCap(r,r<=10?list[r-1]:0,earned);
    int min=999999,max=0;
    for(int i=0;i<24;i++){
     int price=PactAppraisalMath.price("fixed rarity#"+i,18,r,0,0,100,cap,1);
     min=Math.min(min,price);max=Math.max(max,price);
     if(r>=6&&price<=oldCap[r-1]/100)throw new AssertionError("high-rank value not improved");
     if(r<=10&&!earned&&price*100>=45*list[r-1])throw new AssertionError("above discounted stock cost");
     if(r<=5&&cap!=oldCap[r-1])throw new AssertionError("low-rank cap changed");
     if(r<=5&&PactAppraisalMath.rarityValue(r)!=old[r-1])throw new AssertionError("low-rank base changed");
    }
    if(min<=lastMax||max<=lastMin)throw new AssertionError("full-condition tier ordering, "+r);
    lastMin=min;lastMax=max;
    if(r>=6)System.out.println("APPRAISAL rank "+r+" "+(earned?"earned":"buyback")+" "+min+".."+max+" xu (previous cap "+oldCap[r-1]/100+")");
   }
  }
  if(!PactAppraisalMath.earnedOrigin(true,"188",false,"")||
     !PactAppraisalMath.earnedOrigin(false,"",true,"1234567…12345678 (25 số)")||
     PactAppraisalMath.earnedOrigin(true,"Chợ đen",false,"")||
     PactAppraisalMath.earnedOrigin(true,"Tinh lộ",false,"")||
     PactAppraisalMath.earnedOrigin(false,"188",false,"")||
     PactAppraisalMath.earnedOrigin(true,"",true,"invalid"))throw new AssertionError("earned provenance");
  // At 500 xu per premium ticket, the usual two-ticket wheel must not
  // produce positive average cash even at the maximum quality/enchantment.
  int[] weights={2200,1900,1600,1300,1000,800,550,350,200,100};
  long upper=0;for(int i=0;i<weights.length;i++)upper+=(long)weights[i]*PactAppraisalMath.price("sword",18,i+1,180,20,100,1000000,1);
  if(upper>=1000L*10000)throw new AssertionError("wheel cash arbitrage");
  // Actual standard, festival and sky wheels: purchased stock is repriced
  // with the non-earned cap. Even worst possible condition, quality and
  // enchantment cannot yield net average xu. XI/XII only exist in the sky
  // wheel, whose paid entry is 60 premium tickets.
  int[] fest={2000,2400,2000,1500,1100,600,300,100};
  int[] sky={6000,3480,300,150,50,15,5};
  int[] floors={1,2,3,4,6},costs={1000,1500,2000,2500,30000};
  for(int mode=0;mode<floors.length;mode++){
   int[] odds=mode==0?weights:mode==4?sky:fest;long conservative=0;
   for(int i=0;i<odds.length;i++){
    int r=floors[mode]+i,cap=PactAppraisalMath.rarityCap(r,r<=10?list[r-1]:0,false);
    int cents=PactAppraisalMath.unitCents("max",300,r,180,20,100,cap,true);
    conservative+=(long)odds[i]*cents;
   }
   if(conservative>=costs[mode]*1_000_000L)throw new AssertionError("paid wheel "+mode);
  }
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
