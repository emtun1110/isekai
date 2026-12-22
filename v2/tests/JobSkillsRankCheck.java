package vn.isekai;
import java.util.ArrayList;
final class JobSkillsRankCheck {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  var kits=new ArrayList<PactJobSkills.Kit>();
  for(int base=1;base<=6;base++)for(int job=-1;job<3;job++)
   kits.add(PactJobSkills.kit(base,job<0?-1:(base-1)*3+job));
  for(int j=1;j<=8;j++)kits.add(PactJobSkills.journey(j));
  for(var k:kits)if(k.id()!=PactShadowCatalog.KIT)for(var s:k.skills())for(int r=2;r<=10;r++){
   var from=s.stats(r-1);var to=s.stats(r);
   check(!to.equals(from),s.name()+" each rank must change something");
   int gains=(to.power()>from.power()?1:0)+(to.seconds()>from.seconds()?1:0)+(to.cooldown()<from.cooldown()?1:0);
   check(gains>=0&&to.power()<=1800&&to.mana()>=16&&to.mana()<=160,s.name()+" bounded scaling");
   check(to.cooldown()>=(s.ultimate()?90:8),s.name()+" cannot spam");
  }
  var guard=PactJobSkills.journey(7).skills().get(3);
  check(guard.stats(10).seconds()==11&&guard.stats(10).mana()==90&&guard.stats(10).cooldown()==26,"party protection adds duration with a mana tradeoff");
  CareerCatalogTenCheck.mainCheck();
  CareerLedgerTenCheck.main(args);
  CareerCooldownTenCheck.main(args);
  ShadowCatalogCheck.main(args);
  System.out.println("JOB SKILLS RANK STATS PASS all ten tiers");
 }
}
