package vn.isekai;
public final class PactWildBalanceCheck {
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 public static void main(String... args){
  check(PactWildBalance.level(0,0,55)==1,"unoccupied spawn placeholder");
  check(PactWildBalance.level(0,300,55)==5,"unoccupied mid region");
  for(int ref:new int[]{1,5,10,50,100,500,1000,5000}){
   int common=0,strong=0;
   for(int roll=0;roll<100;roll++){
    int l=PactWildBalance.level(ref,0,roll);
    check(l>=1,"positive");
    if(ref<=8)check(l<=10,"beginner safe");
    if(ref>=10&&roll<85){check(l>=Math.round(ref*.90)&&l<=Math.round(ref*1.15),"common comparable");common++;}
    if(ref>=10&&roll>=85){check(l>=Math.round(ref*1.20)&&l<=Math.round(ref*1.70),"strong encounter");strong++;}
   }
   if(ref>=10)check(common==85&&strong==15,"distribution");
  }
  check(PactWildBalance.level(500,0,99)>500,"advanced not protected by arbitrary cap");
  check(PactWildBalance.level(500,300,99)>500,"advanced mid region not capped");
  check(PactWildBalance.healthBonus(1,0,.1,0)==0,"level 1 regular");
  for(int lev:new int[]{1,50,500,850}){
   double prevH=-1,prevD=-1,prevA=-1;
   for(int star=0;star<=5;star++){
    double h=PactWildBalance.healthBonus(lev,lev-1,.1,star);
    double d=PactWildBalance.damageBonus(lev,lev-1,.05,star);
    double a=PactWildBalance.armorBonus(lev-1,.25,star);
    check(Double.isFinite(h)&&Double.isFinite(d)&&Double.isFinite(a),"finite");
    check(h>prevH&&d>prevD&&a>prevA,"stars independently stronger");
    prevH=h;prevD=d;prevA=a;
   }
  }
  check(PactWildBalance.healthBonus(500,499,.1,0)>49.9,"health progression target");
  double last=0;
  for(int star=0;star<=5;star++){
   double hp=20*(1+PactWildBalance.boundedHealthBonus(500,499,.1,star,20,1024));
   check(hp>last&&hp<1024&&hp>500,"actual advanced HP retains each star");
   check(PactWildBalance.armorBonus(499,.25,star)+2<30,"advanced armor not flattened");
   last=hp;
  }
  double high=20*(1+PactWildBalance.boundedHealthBonus(500,499,.1,0,20,4096));
  check(high>1024,"expanded attribute cap respected");
  for(int level:new int[]{500,850,1000,10000}){
   double hp=0,dmg=0;
   for(int star=0;star<=5;star++){
    double h=20*(1+PactWildBalance.boundedHealthBonus(level,level-1,.1,star,20,1024));
    double d=13*(1+PactWildBalance.boundedDamageBonus(level,level-1,.05,star,13,2048));
    check(h>hp&&d>dmg&&h<1024&&d<2048,"elite tiers remain distinct at "+level);
    hp=h;dmg=d;
   }
  }
  check(PactWildBalance.damageBonus(500,499,.05,0)>24.95,"damage progression");
  check(PactWildBalance.migrate(200,30)==200&&PactWildBalance.migrate(1,500)==500,"migration no downgrade");
  System.out.println("WILD BALANCE MODEL PASS");
 }
}
