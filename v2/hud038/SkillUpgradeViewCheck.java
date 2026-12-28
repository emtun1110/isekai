package vn.isekai;
final class SkillUpgradeViewCheck {
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  int count=0;
  for(int kit=0;kit<32;kit++)for(int slot=0;slot<5;slot++)for(int rank=0;rank<=10;rank++){
   var skill=PactCareerFxPlan.skill(kit,slot);
   var rows=SkillUpgradeView.rows(kit,slot,rank);
   var mp=rows.get(0);var cd=rows.get(1);
   ok(mp.before().equals(rank==0?"—":skill.stats(rank).mana()+" MP"),"MP current");
   ok(mp.after().equals(rank==10?"—":skill.stats(rank+1).mana()+" MP"),"MP next");
   ok(cd.before().equals(rank==0?"—":skill.stats(rank).cooldown()+"s"),"CD current");
   ok(cd.after().equals(rank==10?"—":skill.stats(rank+1).cooldown()+"s"),"CD next");
   if(rank==0||rank==10)ok(rows.stream().allMatch(r->r.delta().equals("—")),"not comparing unavailable rank");
   else {ok(mp.tone()==Integer.compare(skill.stats(rank).mana(),skill.stats(rank+1).mana()),"MP direction");ok(cd.tone()==Integer.compare(skill.stats(rank).cooldown(),skill.stats(rank+1).cooldown()),"CD direction");}
   ok(SkillUpgradeView.summary(kit,slot,rank).equals(rank==0?"Chưa học":skill.stats(rank).mana()+" MP · "+skill.stats(rank).cooldown()+"s"),"summary");
   count++;
  }
  ok(SkillUpgradeView.action(10,10,"MAX").equals("MAX"),"MAX");
  ok(SkillUpgradeView.action(1,10,"Cần Lv10").equals("Cần Lv10"),"level locked");
  ok(SkillUpgradeView.action(1,10,"Thiếu SP").equals("Thiếu SP"),"SP locked");
  ok(SkillUpgradeView.action(0,10,"Học · 5 SP").equals("↑ Học"),"rank zero");
  ok(SkillUpgradeView.action(1,10,"Nâng · 5 SP").equals("↑ Nâng cấp"),"ready");
  ok(SkillUpgradeView.rows(-1,0,0).isEmpty(),"invalid kit");
  System.out.println("Skill comparison: "+count+" states PASS");
 }
}
