package vn.isekai;

import java.math.BigInteger;
import java.util.*;

/** Deterministic, player-count-independent floor director. No mutable RNG or grants. */
public final class TowerDirector {
 public enum Family { BATTLE,HUNT,PROTECT,SURVIVE,CAPTURE,ESCORT,RUNE,COLLAPSE,BREACH,MINI,TREASURE,REST,TRADE,RACE }
 public record Zone(String name,String hazard,String stone,String accent,String mob,String secondMob,String effect,int style) {
  public String safeHint(int turn){
   return switch(style){
    case 4->turn%2==0?"Tây (X<1)":"Đông (X>-1)";
    case 7->turn%2==0?"Dải chéo X=Z":"Dải chéo X=−Z";
    case 9->turn%2==0?"Trục X=0":"Trục Z=0";
    default->hazard;
   };
  }
  /** Coordinates must be inside the original walkable core. Always has a static visible safe region. */
  public boolean safe(double x,double z,int turn){
   return switch(style){
    case 0->Math.abs(x)<3||Math.abs(z)<3;
    case 1->Math.abs(x)<2.5||Math.abs(z-4)<2;
    case 2->Math.abs(z)<3||Math.abs(x-6)<2;
    case 3->Math.hypot(x,z)<4||Math.abs(x)>10;
    case 4->x*(turn%2==0?1:-1)<1;
    case 5->Math.abs(x)<3;
    case 6->Math.abs(z)<3||Math.abs(x)>8;
    case 7->Math.abs(x-z*(turn%2==0?1:-1))<4;
    case 8->Math.hypot(x,z)<6;
    default->turn%2==0?Math.abs(x)<3:Math.abs(z)<3;
   };
  }
 }
 public record Objective(Family family,int variant,String name,String goal,int seconds,int target) {}
 public record Encounter(Zone zone,Objective objective,int wave) {}
 private static final List<Zone> ZONES=List.of(
  new Zone("Rừng Tinh Linh","Né rễ • các đường trục an toàn","moss_block","mossy_stone_bricks","zombie","spider","slowness",0),
  new Zone("Băng Vực","Trượt băng • đường giữa hoặc vạch Nam an toàn","packed_ice","blue_ice","stray","zombie", "slowness",1),
  new Zone("Sa Mạc Phong Bạo","Bão cát • hành lang Đông và trục ngang","sandstone","cut_sandstone","husk","pillager","weakness",2),
  new Zone("Hỏa Sơn","Tro nóng • tâm và rìa an toàn","blackstone","magma_block","wither_skeleton","piglin_brute","weakness",3),
  new Zone("Hắc Ảnh","Bóng tràn • đổi nửa sân theo vạch xanh","deepslate_tiles","crying_obsidian","witch","skeleton","darkness",4),
  new Zone("Thiên Không","Gió ép • ở dải trung tâm","calcite","white_stained_glass","skeleton","pillager","slowness",5),
  new Zone("Hải Triều","Sóng • né ra trục ngang hoặc hai biên","prismarine_bricks","dark_prismarine","drowned","zombie","slowness",6),
  new Zone("Lôi Giới","Lôi tuyến • đứng dải chéo xanh","oxidized_copper","lightning_rod","pillager","witch","weakness",7),
  new Zone("Tinh Vân","Tinh quỹ • vào vòng an toàn 6 ô","purpur_block","amethyst_block","skeleton","vindicator","glowing",8),
  new Zone("Hỗn Mang","Đổi trục an toàn • xem dấu mỗi đợt","obsidian","red_nether_bricks","vindicator","wither_skeleton","weakness",9));
 private static Objective o(Family f,int v,String name,String goal,int time,int target){return new Objective(f,v,name,goal,time,target);}
 private static final Objective[][] VARIANTS={
  {o(Family.BATTLE,0,"Thanh trừng","Dọn hết quái",0,0),o(Family.BATTLE,1,"Giữ đội hình","Dọn quái và giữ tâm 4 giây",0,4)},
  {o(Family.HUNT,0,"Săn tinh anh","Hạ tinh anh và dọn địch",0,0),o(Family.HUNT,1,"Truy dấu tinh anh","Dọn địch và kích hoạt mốc truy dấu",0,1)},
  {o(Family.PROTECT,0,"Hộ vệ lõi","Giữ tâm 6 giây, đẩy quái khỏi lõi hoặc sửa lõi",0,6),o(Family.PROTECT,1,"Hộ vệ trạm","Giữ trạm màu 8 giây, ngăn quái phá lõi",0,8)},
  {o(Family.SURVIVE,0,"Trụ vững","Sống 12 giây và dọn địch",12,0),o(Family.SURVIVE,1,"Chống vây","Sống 18 giây và dọn địch",18,0)},
  {o(Family.CAPTURE,0,"Chiếm cứ điểm","Giữ ô màu 6 giây và dọn địch",0,6),o(Family.CAPTURE,1,"Chiếm liên hoàn","Giữ hai ô kế tiếp, mỗi ô 3 giây",0,6)},
  {o(Family.ESCORT,0,"Hộ tống đom đóm","Đi theo 4 điểm dẫn đường và dọn địch",0,4),o(Family.ESCORT,1,"Hộ tống tinh cầu","Đi theo 6 điểm và dọn địch",0,6)},
  {o(Family.RUNE,0,"Mật mã rune","Giải dãy rune; Shift nhấn nhả tại ô",60,4),o(Family.RUNE,1,"Tiếp năng lượng","Đổi ô năng lượng và tâm",60,4),o(Family.RUNE,2,"Nạp rune","Giữ từng rune 3 giây",60,4),o(Family.RUNE,3,"Thắp đèn","Thắp 3 màu khác nhau",60,4),o(Family.RUNE,4,"Tuần tra rune","Đi theo bốn hướng",60,4)},
  {o(Family.COLLAPSE,0,"Hành lang sụp đổ","Né vùng đỏ, sống và dọn địch",12,2),o(Family.COLLAPSE,1,"Đảo an toàn","Đổi ô an toàn ba lần, dọn địch",18,3)},
  {o(Family.BREACH,0,"Phá phong ấn","Nhả rồi Shift vào hai trụ và dọn địch",0,2),o(Family.BREACH,1,"Mở cổng tam ấn","Kích hoạt ba mốc và dọn địch",0,3)},
  {o(Family.MINI,0,"Tiểu vương chấn địa","Hạ tiểu vương, né tâm",0,0),o(Family.MINI,1,"Tiểu vương song luân","Hạ tiểu vương, né dải sáng",0,0)},
  {o(Family.TREASURE,0,"Kho báu ẩn","Tìm đúng ô: nhận ấn và rương khi thắng lần đầu",18,1),o(Family.TREASURE,1,"Bảo vật lạc","Tìm kho thất lạc: nhận ấn và rương khi thắng lần đầu",18,1)},
  {o(Family.REST,0,"Lửa trại","Chọn hồi máu/tốc độ/kháng đòn",18,1),o(Family.REST,1,"Suối tĩnh dưỡng","Chọn hồi máu mạnh hơn/tăng tốc/kháng đòn ngắn",18,1)},
  {o(Family.TRADE,0,"Thương nhân","Đổi ấn nhận +8% công hoặc giảm 8% sát thương",18,1),o(Family.TRADE,1,"Lữ khách tinh vân","Đổi ấn; Lam đỡ đòn, Đỏ tấn công",15,1)},
  {o(Family.RACE,0,"Đua giờ","Dọn quái trong 35 giây để nhận khiên",35,0),o(Family.RACE,1,"Xung kích","Dọn quái trong 25 giây để nhận khiên dài",25,0)}
 };
 private static final BigInteger TEN=BigInteger.TEN;
 static int mod(BigInteger d,int m){return d.mod(BigInteger.valueOf(m)).intValue();}
 public static Zone zone(BigInteger depth){
  if(depth.signum()<1)throw new IllegalArgumentException("depth");
  return ZONES.get(mod(depth.subtract(BigInteger.ONE).divide(TEN),ZONES.size()));
 }
 public static Encounter preview(BigInteger depth,int wave,int total,boolean boss,boolean training){
  if(depth.signum()<1||wave<1||total<1||wave>total)throw new IllegalArgumentException("tower preview bounds");
  Zone z=zone(depth);
  Objective standard=VARIANTS[0][0];
  if(training||depth.compareTo(BigInteger.valueOf(15))<0||wave==1||boss&&wave==total||wave==total)
   return new Encounter(z,standard,wave);
  // Deliberate breathing space: at most about one objective for 3 waves.
  int offset=mod(depth,3);
  if(Math.floorMod(wave-2+offset,3)!=0&&!(wave==2&&total<5))return new Encounter(z,standard,wave);
  int available=depth.compareTo(BigInteger.valueOf(50))<0?3:depth.compareTo(BigInteger.valueOf(100))<0?6:Family.values().length;
  int f=Math.floorMod(mod(depth,available)+(wave-2)/3,available);
  // A merchant must have an obtainable same-floor token; if its rotation
  // precedes all treasure, replace that slot with treasure. Never charge coins.
  if(f==Family.TRADE.ordinal()){
   boolean treasure=false;
   for(int prior=2;prior<wave;prior++)if(Math.floorMod(prior-2+offset,3)==0&&Math.floorMod(mod(depth,available)+(prior-2)/3,available)==Family.TREASURE.ordinal())treasure=true;
   if(!treasure)f=Family.TREASURE.ordinal();
  }
  // At full scope, one rotation spans all 14 families, not two forced treasure slots.
  int v=Math.floorMod(mod(depth.divide(BigInteger.valueOf(available)),VARIANTS[f].length)+wave,VARIANTS[f].length);
  return new Encounter(z,VARIANTS[f][v],wave);
 }
 static int kindTarget(Objective o){return o.target();}
}
