package vn.isekai;
/** Reviewed, bounded spell profiles. The left-click launcher and G stay independent. */
final class PactStaffSpell {
 static final int PRIMARY_MANA=10, PRIMARY_TICKS=16, SECONDARY_CAST=60, ULTIMATE_CAST=40, ULTIMATE_MANA=100, ULTIMATE_CD=50;
 record Profile(String name,String effect,int mana,int ticks,double radius,int targets,float power,int color,int core){}
 static Profile profile(int family){return switch(family){
  case 8 -> new Profile("Băng ngục","đóng băng diện rộng",25,200,2.8,4,1.55f,0x3395ec,0xd0fbff);
  case 9 -> new Profile("Huyết ấn","hút sinh lực mục tiêu",25,200,2.1,3,1.65f,0xb41842,0xffc0c2);
  case 19 -> new Profile("Tinh môn","xuyên phòng thủ",25,200,1.5,2,1.85f,0x714bdc,0xc5beff);
  case 40 -> new Profile("Hỏa bạo","nổ lửa diện rộng",25,200,3.0,5,1.80f,0xe94718,0xffdfa1);
  case 41 -> new Profile("Lôi ấn","lan điện và làm chậm",25,200,2.6,4,1.60f,0x5c6ef9,0xe4efff);
  default -> null;
 };}
 // At least one full ordinary cast interval after secondary release;
 // slightly slower than the rapid primary bolts, and still independent of G.
 static int recoveryTicks(int f){return switch(f){case 8,9,19,41->20;case 40->24;default->0;};}
 static float weight(int index){return index==0?1f:index==1?.45f:.25f;}
 static float ultimateWeight(int i,double distance,double radius){float fall=(float)Math.max(.5,1-.5*Math.max(0,distance)/Math.max(.01,radius));return fall*switch(i){case 0->1f;case 1->.45f;case 2->.25f;case 3->.15f;case 4->.10f;default->0f;};}
 static boolean available(int family,int grade){return profile(family)!=null&&grade>=1&&grade<=12;}
 static boolean ready(long now,Long until){return until==null||now>=until;}
 private PactStaffSpell(){}
}
