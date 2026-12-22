package vn.isekai;
import java.util.ArrayList;
final class JobSkillsCooldownCheck {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  var kits=new ArrayList<PactJobSkills.Kit>();
  for(int base=1;base<=6;base++)for(int j=-1;j<3;j++)
   kits.add(PactJobSkills.kit(base,j<0?-1:(base-1)*3+j));
  for(int j=1;j<=8;j++)kits.add(PactJobSkills.journey(j));
  for(var kit:kits)if(kit.id()!=PactShadowCatalog.KIT)for(var s:kit.skills()){
   int d=s.stats(10).cooldown(),duration=s.stats(10).seconds();
   double reduced=d*.85;
   if(s.ultimate())check(d>=90&&d<=150,s.name()+" ultimate has distinct downtime");
   else{
    check(d>=8&&d<=40,s.name()+" active cooldown in bounds");
    switch(s.effect()){
     case VEIL -> check(reduced>duration,s.name()+" cannot maintain stealth");
     case ROOT -> check(reduced>=duration*4,s.name()+" cannot easily chain root");
     case WARD -> check(reduced>duration*2,s.name()+" shield downtime");
     case PET -> check(reduced>duration+6,s.name()+" summon expires before it recharges");
     case CLEANSE -> check(d>=16,s.name()+" cleansing commits");
     case HEAL -> check(d>=12,s.name()+" healing cannot be spammed");
     case DASH -> check(d>=10,s.name()+" gap closer is not a basic attack");
     default -> {}
    }
   }
  }
  var shadow=PactJobSkills.journey(3).skills();
  check(shadow.get(0).cooldown()==20&&shadow.get(1).cooldown()==14&&shadow.get(2).cooldown()==20,"Ảnh Bộ opening cooldowns follow approved table");
  check(PactJobSkills.kit(1,-1).skills().get(0).stats(10).cooldown()==8,"basic melee stays responsive");
  check(shadow.get(4).stats(10).cooldown()==120,"pilot ultimate remains a high-commitment move");
  System.out.println("JOB SKILLS COOLDOWN PASS "+kits.stream().mapToInt(k->k.skills().size()).sum()+" skills");
 }
}
