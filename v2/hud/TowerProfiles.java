package vn.isekai;

import java.math.BigInteger;

/** Deterministic tower rotations. Existing checkpoint bosses never use a new profile. */
final class TowerProfiles {
 enum Move {
   RING("vào tâm hoặc lùi ra ngoài"), POOL("rời vòng tròn"), BEAM("né sang hai bên"),
   CROSS("đứng chéo góc"), SPLIT("đổi sang nửa sàn không sáng"), ISLANDS("chạy vào vòng xanh"),
   CHECKER("đổi sang ô tối"), CORRIDOR("vào làn giữa hai vạch xanh"),
   TWIN("rời cả hai vòng"), QUADRANT("rời góc sáng"), PINWHEEL("chạy ra khỏi hai cánh sáng"),
   ORBITS("né hai vành sáng"), LANES("đổi làn giữa hai tia"), DIAGONALS("rời hai đường chéo");
   final String cue;
   Move(String cue){this.cue=cue;}
 }
 enum Hit { SLOW, WEAK, STRIKE, STAGGER, GLOW, BREAK, HASTE, FORTIFY }
 record Profile(String name, Move move, Hit hit, int color) {}
 private static Profile p(String n, Move m, Hit h, int c){return new Profile(n,m,h,c);}
 private static final Profile[] ORIGINAL={
   p("Kiếm Vệ Bụi Sắt",Move.BEAM,Hit.STRIKE,0xfc925d),p("Nấm Bẫy Hổ Phách",Move.POOL,Hit.SLOW,0xffb038),
   p("Dạ Hành Mù Sương",Move.POOL,Hit.WEAK,0xc28aff),p("Thạch Vệ Vành Đai",Move.RING,Hit.STAGGER,0xe9a76f),
   p("Xạ Thủ Tia Lam",Move.BEAM,Hit.GLOW,0x53bafb),p("Cốt Binh Trống Trận",Move.CROSS,Hit.HASTE,0xf89f50),
   p("Nhện Tơ Song Nguyệt",Move.TWIN,Hit.SLOW,0xf49cdd),p("Lính Khiên Chạng Vạng",Move.CORRIDOR,Hit.FORTIFY,0xff974f),
   p("Cú Bóng Rừng Đêm",Move.QUADRANT,Hit.WEAK,0xa198ff),p("Gác Cổng Đá Đỏ",Move.CROSS,Hit.STRIKE,0xff7563),
   p("Ma Trơi Đầm Lạnh",Move.SPLIT,Hit.GLOW,0x78d3ff),p("Thợ Rèn Đoản Mạch",Move.BEAM,Hit.BREAK,0xffce70),
   p("Hiệp Sĩ Bão Cát",Move.RING,Hit.BREAK,0xffb856),p("Vệ Binh Hoa Gió",Move.PINWHEEL,Hit.STAGGER,0xff8fc4),
   p("Thư Lại Bùa Tro",Move.CHECKER,Hit.WEAK,0xf9a684),p("Kẻ Gọi Vết Nứt",Move.SPLIT,Hit.STRIKE,0xff576d),
   p("Dơi Phấn Tinh Vân",Move.TWIN,Hit.GLOW,0xc186ff),p("Kiêu Binh Bàn Cờ",Move.CHECKER,Hit.HASTE,0xfb9e64)
 };
 // 74 regional variants. A species has a fixed attack geometry, role and aura.

 static Profile[] roster(){
   var all=java.util.Arrays.copyOf(ORIGINAL,92);
   String[] forms={"Vòng Vệ","Độc Sư","Thương Kỵ","Chấp Kiếm","Song Nhận","Hộ Đảo","Kỳ Sĩ","Môn Vệ","Song Hồn","Du Kích","Phong Xa","Song Luân","Tuần Lộ","Ảnh Chéo"};
   String[] clans={"Sương Bạc","Tàn Tro","Lôi Đình","Địa Chấn","Tinh Quang","Hắc Thiết","Cuồng Phong","Kim Cương"};
   int[] colors={0x91d5ff,0xca83eb,0xff6959,0xdca25e,0xfce981,0xbb99ff,0x55eee0,0x82e965};
   var used=new java.util.HashSet<String>();
   for(var group:new Profile[][]{ORIGINAL,ELITE})for(var p:group)used.add(p.move()+"/"+p.hit());
   int next=ORIGINAL.length;
   for(int n=0;n<forms.length*clans.length&&next<all.length;n++){
     int shape=n%forms.length,role=(n/forms.length+shape*3)%clans.length;
     var move=Move.values()[shape];var hit=Hit.values()[role];
     if(used.add(move+"/"+hit))all[next++]=p(forms[shape]+" "+clans[role],move,hit,colors[role]);
   }
   if(next!=all.length)throw new IllegalStateException("Incomplete tower roster");
   return all;
 }
 private static final Profile[] ELITE={
   p("Chấp Pháp Hỏa Ấn",Move.TWIN,Hit.STRIKE,0xff724f),p("Đốc Chiến Tàn Tinh",Move.PINWHEEL,Hit.HASTE,0xeac16e),
   p("Thiết Tướng Áo Lam",Move.CROSS,Hit.FORTIFY,0x69c4ff),p("Mộc Vệ Cuồng Triều",Move.CORRIDOR,Hit.STAGGER,0xeb73ab),
   p("Phán Quan Đồng Hồ",Move.CHECKER,Hit.BREAK,0xffb360),p("Ngự Ảnh Sư",Move.DIAGONALS,Hit.WEAK,0xce8bff),
   p("Nữ Tướng Đoạn Hải",Move.SPLIT,Hit.SLOW,0x75bcff),p("Tinh Kỵ Đuôi Sao",Move.LANES,Hit.STRIKE,0xffab77)
 };
 private static final Profile[] COMMON=roster();
 static int model(Profile p){
   for(int i=0;i<COMMON.length;i++)if(COMMON[i]==p)return 731000+i;
   for(int i=0;i<ELITE.length;i++)if(ELITE[i]==p)return 731092+i;
   throw new IllegalArgumentException("Not a tower caster");
 }
 private static final Profile[] BOSS={
   p("Quỹ Đạo Vương",Move.RING,Hit.STAGGER,0xff8d54),p("Lõi Sấm Tứ Hướng",Move.CROSS,Hit.STRIKE,0xfbb95d),
   p("Hải Chủ Phân Triều",Move.SPLIT,Hit.SLOW,0x64b8ff),p("Gác Gương Tinh Đồ",Move.ISLANDS,Hit.WEAK,0xbba3ff),
   p("Ma Kỳ Chủ",Move.CHECKER,Hit.BREAK,0xfe78a7),p("Vua Bão Hành Lang",Move.CORRIDOR,Hit.STAGGER,0xffb660),
   p("Cung Vương Xuyên Lõi",Move.BEAM,Hit.STRIKE,0xff6657),p("Nữ Hoàng Thiên Luân",Move.PINWHEEL,Hit.GLOW,0xd595ff)
 };
 // Native archetypes use distinct geometry and bounded essential warning
 // in addition to their native movement and attacks.
 static Profile nativeBoss(String kind){return switch(kind){
   case "mutant_zombie"->p("Địa Chấn Hồi Sinh",Move.RING,Hit.STAGGER,0x93d783);
   case "mutant_creeper"->p("Lõi Nổ Tinh Vân",Move.ISLANDS,Hit.STRIKE,0x9dff6f);
   case "mutant_skeleton"->p("Mưa Tên Xương",Move.BEAM,Hit.BREAK,0xe9ddbf);
   case "mutant_enderman"->p("Hư Không Xuyên Giới",Move.SPLIT,Hit.WEAK,0xba76ef);
   default->throw new IllegalArgumentException(kind);
 };}
 private static final BigInteger FIVE=BigInteger.valueOf(5), TWENTY_FIVE=BigInteger.valueOf(25);
 static Profile pick(BigInteger depth,int wave,boolean boss,boolean elite,int slot){
   if(slot!=(boss||elite?0:1)||wave<1)return null;
   if(boss){
     if(depth.compareTo(BigInteger.valueOf(105))<0||depth.mod(FIVE).signum()!=0||depth.mod(TWENTY_FIVE).signum()==0)
       return null;
     BigInteger orbit=depth.divide(FIVE);
     return !orbit.testBit(0)?null:BOSS[orbit.shiftRight(1).mod(BigInteger.valueOf(BOSS.length)).intValue()];
   }
   if(elite){
     if(wave!=1||depth.compareTo(BigInteger.valueOf(80))<0)return null;
     int unlocked=depth.compareTo(BigInteger.valueOf(150))<0?4:8;
     return ELITE[(depth.mod(BigInteger.valueOf(unlocked)).intValue()+wave)%unlocked];
   }
   if(depth.compareTo(BigInteger.valueOf(35))<0||wave==1&&depth.compareTo(BigInteger.valueOf(80))>=0
     ||depth.testBit(0)==(wave%2==0))return null;
   int unlocked=depth.compareTo(BigInteger.valueOf(70))<0?6:depth.compareTo(BigInteger.valueOf(110))<0?12:depth.compareTo(BigInteger.valueOf(200))<0?18:COMMON.length;
   return COMMON[(depth.shiftRight(1).mod(BigInteger.valueOf(unlocked)).intValue()+wave)%unlocked];
 }
 static int mobCooldown(boolean elite,int party){return (elite?16:20)-Math.min(4,Math.max(0,party-1));}
 // Five logarithmic pressure bands after the main campaign. Only shorten
 // downtime; tell/cast duration, dodge geometry and reward pools stay intact.
 static int endlessPressure(BigInteger depth){
   int pressure=0;
   for(long threshold=10_000;pressure<5&&depth.compareTo(BigInteger.valueOf(threshold))>=0;threshold*=10)pressure++;
   return pressure;
 }
 static int mobCooldown(boolean elite,int party,BigInteger depth){
   return mobCooldown(elite,party)-endlessPressure(depth);
 }
 static int bossDelay(int base,BigInteger depth){
   return base<=4?base:Math.max(4,base-Math.min(3,endlessPressure(depth)));
 }
 static double clamp(double n){return Math.max(-9.4,Math.min(9.4,n));}
 static boolean inRoom(double x,double y,double z){return Math.abs(x)<14.75&&Math.abs(z)<14.75&&y>=79.5&&y<89.5;}
 static boolean danger(Profile p,double x,double z,double a,double b,int round,int phase){
   double radius=Math.hypot(x,z), impact=Math.hypot(x-a,z-b);
   boolean flip=(round&1)==0;
   return switch(p.move()){
     case ORBITS -> Math.abs(radius-(flip?4:3))<1||Math.abs(radius-(flip?9:8))<1;
     case LANES -> Math.abs(Math.abs(flip?x:z)-4)<1.5;
     case DIAGONALS -> Math.abs(Math.abs(x)-Math.abs(z))<1.5;
     case RING -> {double middle=round%3==1?4.8:round%3==2?7.2:6.0; yield Math.abs(radius-middle)<1.25+phase*.17;}
     case POOL -> impact<3.0;
     case BEAM -> {
       double scale=Math.hypot(a,b);
       double side=scale<1?Math.abs(z):Math.abs((x*b-z*a)/scale);
       yield side<(phase>=3?2.0:1.45);
     }
     case CROSS -> Math.min(Math.abs(x),Math.abs(z))<1.6+phase*.18;
     case SPLIT -> (round%4<2?x:z)*(flip?1:-1)>0.8;
     case ISLANDS -> {
       double spread=round%3==1?5.8:4.4, radiusSafe=phase>=3?3.5:3.9;
       double dx=Math.abs(x+(flip?0.7:-0.7))-spread, dz=Math.abs(z)-spread;
       yield Math.hypot(dx,dz)>radiusSafe;
     }
     case CHECKER -> (((int)Math.floor((x+2.5)/5)+(int)Math.floor((z+2.5)/5)+round)&1)==0;
     case CORRIDOR -> Math.abs((flip?x:z)-(round%4<2?-3:3))>3.4;
     case TWIN -> impact<2.75||Math.hypot(x+a,z+b)<2.75;
     case QUADRANT -> (flip?x:-x)>0.75&&(round%4<2?z:-z)>0.75;
     case PINWHEEL -> {
       double angle=Math.atan2(z,x)+round*Math.PI/4;
       yield radius>=2.4&&Math.abs(Math.sin(angle))<(phase>=3?.62:.49);
     }
   };
 }
 private TowerProfiles(){}
}
