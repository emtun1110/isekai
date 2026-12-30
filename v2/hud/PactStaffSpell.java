package vn.isekai;
/** Per-element costs and tempo; G is always free independent of character MP. */
final class PactStaffSpell {
 record Profile(String name,String effect,int mana,int ticks,double radius,int targets,float power,int color,int core){}
 record Primary(String name,int mana,int ticks,double splash,int targets){}
 record Ultimate(String name,String effect,int cast,int cooldown,double radius,int targets,float factor,int polygon){}
 static Profile profile(int family){return switch(family){
  case 8 -> new Profile("Băng ngục","đóng băng diện rộng",22,200,2.8,4,1.55f,0x3395ec,0xd0fbff);
  case 9 -> new Profile("Huyết ấn","hút sinh lực mục tiêu",30,240,2.1,3,1.65f,0xb41842,0xffc0c2);
  case 19 -> new Profile("Tinh môn","xuyên phòng thủ",24,180,1.5,2,1.85f,0x714bdc,0xc5beff);
  case 40 -> new Profile("Hỏa bạo","nổ lửa diện rộng",38,280,3.0,5,1.80f,0xe94718,0xffdfa1);
  case 41 -> new Profile("Lôi ấn","lan điện và làm chậm",28,220,2.6,4,1.60f,0x5c6ef9,0xe4efff);
  default -> null;
 };}
 static Primary primary(int family){return switch(family){
  case 8->new Primary("Hàn Châu",8,18,0,1);
  case 9->new Primary("Huyết Châu",12,20,0,1);
  case 19->new Primary("Tinh Châu",9,16,0,1);
  case 40->new Primary("Hỏa Cầu",15,24,1.8,2);
  case 41->new Primary("Lôi Châu",11,17,2.3,2);
  default->null;
 };}
 static int secondaryCast(int f){return switch(f){case 8->52;case 9->64;case 19->48;case 40->72;case 41->56;default->0;};}
 static Ultimate ultimate(int f){return switch(f){
  case 8->new Ultimate("Băng Liên Tuyệt Vực","Mở kết giới lớn, đóng băng chậm sâu tối đa 4 địch.",48,44,4,4,.95f,6);
  case 9->new Ultimate("Huyết Nguyệt Hấp Linh","Dồn lực vào địch gần tâm, hút sinh lực có trần.",40,42,2,1,1.38f,3);
  case 19->new Ultimate("Tinh Môn Phá Giới","Xuyên phòng thủ trên hai địch gần tâm pháp trận.",36,38,1.8,2,1.06f,5);
  case 40->new Ultimate("Phượng Viêm Thiên Hỏa","Vùng hỏa ngục rộng, tâm trận nặng nhất, đốt tối đa 5 địch.",60,58,4.5,5,1.04f,8);
  case 41->new Ultimate("Lôi Vực Thiên Dẫn","Lan sét giữa tối đa 4 địch, suy giảm lực mỗi nhánh.",44,50,3.6,4,.98f,4);
  default->null;
 };}
 static int recoveryTicks(int f){return switch(f){case 8->20;case 9->24;case 19->18;case 41->19;case 40->28;default->0;};}
 static float weight(int i){return i==0?1f:i==1?.45f:.25f;}
 static float ultimateWeight(int f,int i,double distance){
  var u=ultimate(f);if(u==null||i<0||i>=u.targets()||distance<0||!Double.isFinite(distance)||distance>u.radius())return 0;
  float w=switch(f){
   case 8->i==0?.66f:i==1?.48f:i==2?.39f:.30f;
   case 9->1f;
   case 19->i==0?1f:.40f;
   case 40->switch(i){case 0->1f;case 1->.42f;case 2->.25f;case 3->.16f;default->.10f;};
   case 41->switch(i){case 0->.85f;case 1->.52f;case 2->.34f;default->.20f;};
   default->0;
  };
  return w*u.factor()*(float)Math.max(.5,1-.5*distance/u.radius());
 }
 static boolean available(int family,int grade){return profile(family)!=null&&grade>=1&&grade<=12;}
 static boolean ready(long now,Long until){return until==null||now>=until;}
 private PactStaffSpell(){}
}
