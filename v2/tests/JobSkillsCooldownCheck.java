package vn.isekai;
import java.util.ArrayList;
final class JobSkillsCooldownCheck {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  var kits=new ArrayList<PactJobSkills.Kit>();
  for(int base=1;base<=6;base++)for(int j=-1;j<3;j++)
   kits.add(PactJobSkills.kit(base,j<0?-1:(base-1)*3+j));
  for(int j=1;j<=8;j++)kits.add(PactJobSkills.journey(j));
  for(var kit:kits)for(var s:kit.skills()){
   int d=s.cooldown(),duration=s.stats(3).seconds();
   if(s.ultimate())check(d>=44&&d<=60,s.name()+" ultimate has distinct bounded downtime");
   else{
    check(d>=3&&d<=22,s.name()+" active cooldown in bounds");
    switch(s.effect()){
     case VEIL -> check(d>=12&&2*duration<=d,s.name()+" cannot maintain stealth");
     case ROOT -> check(d>=14&&4*duration<=d,s.name()+" cannot easily chain root");
     case WARD -> check(d>=19&&2*duration<d,s.name()+" has a clear shield downtime");
     case PET -> check(d>=18&&duration+6<d,s.name()+" summon expires before it recharges");
     case CLEANSE -> check(d>=16,s.name()+" cleansing is a committed action");
     case HEAL -> check(d>=12,s.name()+" healing cannot be spammed");
     case DASH -> check(d>=10,s.name()+" gap closer is not a basic attack");
     default -> {}
    }
   }
  }
  var shadow=PactJobSkills.journey(3).skills();
  check(shadow.get(0).cooldown()==12&&shadow.get(1).cooldown()==6&&shadow.get(2).cooldown()==10,"Ảnh sát: stealth 12s, ambush 6s, dash 10s");
  check(PactJobSkills.kit(1,-1).skills().get(0).cooldown()==3,"basic melee stays responsive");
  check(PactJobSkills.journey(7).skills().get(4).cooldown()>shadow.get(4).cooldown(),"party-wide ultimate slower than personal ultimate");
  System.out.println("JOB SKILLS COOLDOWN PASS "+kits.stream().mapToInt(k->k.skills().size()).sum()+" skills");
 }
}
