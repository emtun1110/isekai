package vn.isekai;

import java.util.Locale;

/** Pure source eligibility; callers must establish real combat qualification and earned receipt. */
final class TreasureSourceRules {
 static final int MONSTER_ROLL_BOUND=10000, MONSTER_CHANCE=300;
 static boolean monster(boolean eligible,int roll){
  if(roll<0||roll>=MONSTER_ROLL_BOUND)throw new IllegalArgumentException("Invalid roll");
  return eligible&&roll<MONSTER_CHANCE;
 }
 static boolean boss(boolean contributed,boolean firstClear,boolean training,int floor){
  return contributed&&firstClear&&!training&&floor>=5&&floor%5==0;
 }
 // Guaranteed milestone grades still capped VII; elite eligible chests use a rare weighted pool.
 static String bossMilestoneKey(int floor){return floor>=10000?"tower_elite":"grade_"+TreasureConfig.ROMAN.get(bossMilestoneGrade(floor)-1).toLowerCase(Locale.ROOT);}
 static int bossMilestoneGrade(int floor){
  if(floor<5)throw new IllegalArgumentException("Invalid boss floor");
  return floor>=10000?7:floor>=2500?6:floor>=1500?5:floor>=500?4:floor>=100?3:floor>=25?2:1;
 }
 static String campaignKey(String code){
  if(code==null||!code.matches("[A-Za-z0-9_-]{1,48}"))throw new IllegalArgumentException("Invalid gift code");
  return "gift:"+code.toUpperCase(Locale.ROOT);
 }
}
