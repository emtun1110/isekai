package vn.isekai;
import java.util.*;
public final class PactJobSkillsCheck {
 static void check(boolean condition,String story){if(!condition)throw new AssertionError(story);}
 public static void main(String[] args){
  var names=new HashSet<String>();var skills=new HashSet<String>();
  for(int base=1;base<=6;base++)for(int j=-1;j<=2;j++){
   int job=j<0?-1:(base-1)*3+j;
   var kit=PactJobSkills.kit(base,job);
   check(kit!=null&&names.add(kit.name()),"each occupation has its own kit");
   check(kit.skills().size()==5,"4 bindable moves and 1 ultimate");
   int previous=0;
   for(var s:kit.skills()){
    check(skills.add(s.name()),"each skill has an original name");
    check(s.level(0)>previous && s.level(1)>s.level(0) && s.level(2)>s.level(1),"ascending level for each skill and rank");previous=s.level(0);
    check(s.mana()>0&&s.cooldown()>0&&s.targets()>=0&&s.targets()<=6,"bounded stats");
    for(int r=0;r<10;r++){
     check(PactJobSkills.check(s,r,r,s.level(r)-1,30)==PactJobSkills.Result.LEVEL,"under-level locked");
     check(PactJobSkills.check(s,r,r,s.level(r),s.cost(r)-1)==PactJobSkills.Result.SP,"insufficient SP locked");
     check(PactJobSkills.check(s,r,r,s.level(r),s.cost(r))==PactJobSkills.Result.OK,"exact level and SP permitted");
    }
    check(PactJobSkills.check(s,1,0,900,30)==PactJobSkills.Result.STALE,"duplicate cannot buy the next rank");
    check(PactJobSkills.check(s,10,10,9999,9999)==PactJobSkills.Result.MAX,"rank capped");
   }
  }
  for(int job=1;job<=8;job++){
   var kit=PactJobSkills.journey(job);
   check(kit!=null&&names.add(kit.name()),"each displayed Journey profession owns its kit");
   for(var skill:kit.skills())check(skills.add(skill.name()),"separate Journey skill");
  }
  check(skills.size()==160,"all 32x5 unique");
  check(PactJobSkills.journey(3).skills().get(0).level(0)<=29,"the exhibited Lv29 Ảnh sát can learn its own early skills");
  check(PactJobSkills.journey(0)==null&&PactJobSkills.journey(9)==null,"invalid Journey profession");

  check(PactJobSkills.kit(1,6)==null&&PactJobSkills.kit(0,-1)==null,"foreign and missing job rejected");
  var shadow=PactJobSkills.kit(3,6);check(shadow.skills().stream().anyMatch(s->s.effect()==PactJobSkills.Effect.VEIL),"shadow enters stealth");
  check(shadow.skills().stream().anyMatch(s->s.effect()==PactJobSkills.Effect.AMBUSH),"shadow uses stealth for damage");
  System.out.println("JOB SKILLS CATALOG PASS 32 kits / 160 skills");
 }
}
