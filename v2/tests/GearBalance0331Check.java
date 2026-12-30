package vn.isekai;

/** Nominal full-cast power envelope, not empirical player DPS. Conditional
 * bonuses, range, control, aim precision and interruptions remain tradeoffs. */
public final class GearBalance0331Check {
 static void ck(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[]args){
  int profiles=0;
  for(int grade=5;grade<=12;grade++){
   int families=0;double max=0,min=Double.POSITIVE_INFINITY;
   for(int family=1;family<=PactGearCatalog.FAMILIES;family++){
    if(!PactGearCatalog.hasG(family,grade))continue;
    families++;profiles++;
    int power=PactGearCatalog.power(family,grade,0),cd=PactGearCatalog.cd(family,grade),hits=PactGearCatalog.hits(family,grade);
    double weight=1;var spell=PactStaffSpell.ultimate(family);if(spell!=null){weight=0;for(int i=0;i<spell.targets();i++)weight+=PactStaffSpell.ultimateWeight(family,i,0);}double rate=weight*power/cd;min=Math.min(min,rate);max=Math.max(max,rate);
    for(int n=1;n<=3;n++){double total=0;for(int i=0;i<n;i++)total+=PactGearCatalog.castWeight(family,n,i);ck(Math.abs(total-1)<.001,"target weight conservation");}
    double chain=0;for(int i=0;i<hits;i++)chain+=PactGearCatalog.chainWeight(family,hits,i);ck(Math.abs(chain-1)<.001,"multi-hit conservation");
    ck(PactGearCatalog.mana(family,grade)==0&&cd>=10&&power>0,"G still uses cooldown only");
    ck(PactGearCatalog.castLeech(family,grade)<=.10f&&PactGearCatalog.castExecute(family,.25)<=1.22f&&PactGearCatalog.castSelf(family,.25)<=1.10f,"bounded conditional effects");
   }
   ck(families==30,"all G families");ck(max/min<=1.50,"nominal power/CD spread "+grade+" "+max/min);
   System.out.printf("GRADE %d: nominal power/s %.2f–%.2f spread %.3f%n",grade,min,max,max/min);
  }
  ck(profiles==240,"all G grade combinations");
  System.out.println("GEAR BALANCE 0331 PASS");
 }
}
