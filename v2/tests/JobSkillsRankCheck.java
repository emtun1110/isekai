package vn.isekai;
import java.util.ArrayList;
final class JobSkillsRankCheck {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  var kits=new ArrayList<PactJobSkills.Kit>();
  for(int base=1;base<=6;base++)for(int job=-1;job<3;job++)
   kits.add(PactJobSkills.kit(base,job<0?-1:(base-1)*3+job));
  for(int j=1;j<=8;j++)kits.add(PactJobSkills.journey(j));
  for(var k:kits)for(var s:k.skills())for(int r=2;r<=3;r++){
   var from=s.stats(r-1);var to=s.stats(r);var base=s.stats(1);
   check(!to.equals(from),s.name()+" each rank must change something");
   int gains=(to.power()>from.power()?1:0)+(to.seconds()>from.seconds()?1:0)+(to.mana()<from.mana()?1:0)+(to.cooldown()<from.cooldown()?1:0);
   check(gains>=1&&gains<=2,s.name()+" has a clear but bounded benefit");
   check(to.power()<=base.power()*1.32f+.11f&&to.mana()>=6&&to.mana()<=48,s.name()+" ceiling");
   check(to.cooldown()>=(s.ultimate()?45:3)&&to.cooldown()>=base.cooldown()-2,s.name()+" cannot spam");
   switch(s.effect()){
    case VEIL -> check(to.seconds()*2<=to.cooldown(),s.name()+" cannot stay permanently invisible");
    case ROOT -> check(to.seconds()*4<=to.cooldown(),s.name()+" cannot chain hard control");
    case WARD -> check(to.seconds()*2<to.cooldown(),s.name()+" ward needs recovery");
    case PET -> check(to.seconds()+6<to.cooldown(),s.name()+" summon uptime limited");
    default -> {}
   }
  }
  var ash=PactJobSkills.journey(3).skills();
  check(ash.get(0).stats(3).equals(new PactJobSkills.Stats(7,11,0,4)),"stealth lasts longer and is cheaper at rank 3, not permanent");
  check(ash.get(1).stats(3).equals(new PactJobSkills.Stats(14,6,13,0)),"ambush pays extra mana for more force");
  check(ash.get(2).stats(3).equals(new PactJobSkills.Stats(14,9,8,0)),"dash improves utility rather than damage");
  check(PactJobSkills.journey(7).skills().get(3).stats(3).equals(new PactJobSkills.Stats(22,19,0,7)),"party protection adds duration with a mana tradeoff");
  System.out.println("JOB SKILLS RANK STATS PASS 480 profiles");
 }
}
