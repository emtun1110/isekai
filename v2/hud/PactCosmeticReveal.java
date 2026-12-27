package vn.isekai;
/** Cosmetic-only timeline. No ownership, network, currency or game state. */
final class PactCosmeticReveal {
 record Profile(int durationMs,int rings,int particles,int motif,String title,String subtitle){}
 private static final Profile[] P={
  new Profile(1600,1,12,4,"Ánh Sao Khởi Nguyên","Tia sáng bạc"),
  new Profile(1900,1,18,6,"Lời Chúc Tinh Linh","Tinh thể lục bảo"),
  new Profile(2200,2,24,5,"Vọng Âm Thiên Thanh","Vòng sóng lam"),
  new Profile(2500,2,32,8,"Ấn Ký Huyền Bí","Pháp trận tím"),
  new Profile(2800,3,40,6,"Hào Quang Hoàng Kim","Vương miện ánh kim"),
  new Profile(3200,3,50,7,"Phượng Hoàng Thức Tỉnh","Lửa phượng hoàng"),
  new Profile(3700,4,64,9,"Thiên Môn Khai Mở","Bầu trời và tinh vân"),
  new Profile(4300,5,80,12,"VĨNH HẰNG GIÁNG THẾ","Vương miện thiên giới")
 };
 static Profile profile(int tier){if(tier<1||tier>8)throw new IllegalArgumentException("tier");return P[tier-1];}
 static double progress(int tier,long elapsed){return Math.max(0,Math.min(1,elapsed/(double)profile(tier).durationMs()));}
 static boolean ready(int tier,long elapsed){return elapsed>=profile(tier).durationMs();}
}
