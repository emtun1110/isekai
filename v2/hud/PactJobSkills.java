package vn.isekai;
import java.util.List;
import static vn.isekai.PactJobSkills.Effect.*;

/** Stable names, progression and effects used by both the server cast and its skill card. */
final class PactJobSkills {
 enum Effect {
  HIT("Gây sát thương"), SWEEP("Quét trúng nhiều quái"), PIERCE("Đánh xuyên một phần giáp"), BURN("Thiêu đốt"), DETONATE("Dồn sát thương lên quái đang cháy"), FROST("Làm chậm"), SHATTER("Tăng sát thương lên quái đang chậm"),
  VENOM("Gây độc"), CORRODE("Tăng sát thương lên quái đang nhiễm độc"), VEIL("Ẩn thân"), AMBUSH("Tăng sát thương rồi thoát ẩn thân nếu đang ẩn"), DASH("Lao một đoạn ngắn và đánh quái trước mặt"),
  WARD("Giảm sát thương cho cả đội trong tầm"), TAUNT("Khiêu khích quái, tự che chắn"), HEAL("Hồi máu cho cả đội trong tầm"), CLEANSE("Giải độc và hồi máu nhẹ cho cả đội"), HASTE("Tăng tốc di chuyển của cả đội"), INSPIRE("Tăng sức đánh của cả đội"),
  PULL("Kéo quái về gần"), PUSH("Đẩy quái ra xa"), WEAKEN("Làm suy yếu"), EXECUTE("Tăng sát thương lên quái dưới 35% máu"), DRAIN("Hồi máu bản thân khi đánh trúng"), RESOLVE("Tự che chắn"), MARK("Găm dấu phát sáng"), HUNT("Thưởng sát thương lên quái có dấu"), ROOT("Giữ chân ngắn"), FOCUS("Tăng sức đánh bản thân"),
  PET("Gọi linh thể hỗ trợ"), ELEMENT("Xung kích nguyên tố luân phiên lửa, băng và sét"), SACRIFICE("Đổi 2 máu bản thân lấy một đòn mạnh");
  final String label;
  Effect(String label){this.label=label;}
  boolean needsMob(){return switch(this){case VEIL,WARD,HEAL,CLEANSE,HASTE,INSPIRE,RESOLVE,FOCUS,PET,DASH->false;default->true;};}
 }
 /** Actual rank-specific combat values, also used to advertise the next rank. */
 record Stats(int mana,int cooldown,float power,int seconds){}
 private record Change(int powerPercent,int mana,int cooldown,int duration){}
 private static Change progression(Effect e,boolean ultimate,boolean third){
  if(ultimate)return switch(e){
   case WARD,HASTE,INSPIRE,RESOLVE -> new Change(0,third?4:2,0,third?2:1);
   case HEAL,CLEANSE -> new Change(third?22:12,third?6:3,0,0);
   default -> new Change(third?24:12,third?4:2,0,third?1:0);
  };
  return switch(e){
   case VEIL -> new Change(0,third?-1:0,third?-1:0,1);
   case DASH -> new Change(0,third?-2:0,-1,0);
   case AMBUSH -> new Change(third?30:15,third?2:1,0,0);
   case HIT,SWEEP,PIERCE -> new Change(third?20:10,third?2:0,0,0);
   case EXECUTE -> new Change(third?22:12,third?2:0,third?-1:0,0);
   case HEAL -> new Change(third?24:12,third?2:0,0,0);
   case CLEANSE -> new Change(0,-1,third?-1:0,0);
   case WARD -> new Change(0,third?2:1,0,third?2:1);
   case ROOT -> new Change(third?15:8,third?2:1,0,0);
   case HASTE,INSPIRE,FOCUS,RESOLVE -> new Change(0,third?1:0,third?-1:0,1);
   case BURN,FROST -> new Change(third?10:0,third?2:0,0,1);
   case VENOM -> new Change(third?10:0,third?2:1,0,1);
   case PET -> new Change(0,1,third?-1:0,third?2:1);
   case PUSH,PULL -> new Change(third?12:6,third?1:0,-1,0);
   case DETONATE,SHATTER,CORRODE,HUNT -> new Change(third?22:12,third?2:1,0,0);
   case DRAIN -> new Change(third?18:12,1,third?-1:0,0);
   case MARK,WEAKEN,TAUNT -> new Change(third?12:6,third?1:0,0,1);
   case SACRIFICE -> new Change(third?26:14,third?2:1,third?1:0,0);
   case ELEMENT -> new Change(third?16:8,third?2:0,0,third?1:0);
  };
 }
 record Skill(String name,Effect effect,int first,int mana,int cooldown,int range,int targets,float base,int duration,boolean ultimate,int shadowSlot) {
  Skill(String name,Effect effect,int first,int mana,int cooldown,int range,int targets,float base,int duration,boolean ultimate){
   this(name,effect,first,mana,cooldown,range,targets,base,duration,ultimate,-1);
  }
  int maxRank(){return shadowSlot>=0?PactShadowCatalog.MAX:3;}
  int level(int rank){return shadowSlot>=0?PactShadowCatalog.level(shadowSlot,rank):first+Math.max(0,rank)*(ultimate?15:6);}
  int cost(int rank){return shadowSlot>=0?PactShadowCatalog.cost(rank):ultimate||rank==2?2:1;}
  Stats stats(int rank){
   if(shadowSlot>=0)return PactShadowCatalog.stats(shadowSlot,rank);
   if(rank<=1)return new Stats(mana,cooldown,base,duration);
   var c=progression(effect,ultimate,rank>=3);
   return new Stats(mana+c.mana,cooldown+c.cooldown,Math.round(base*(100+c.powerPercent)/10f)/10f,duration==0?0:duration+c.duration);
  }
 }
 record Kit(int id,String name,List<Skill> skills) {}
 enum Result {OK,STALE,MAX,LEVEL,SP}
 static Result check(Skill s,int rank,int expected,int level,int sp){
  if(rank!=expected)return Result.STALE;
  if(rank<0||rank>=s.maxRank())return Result.MAX;
  if(level<s.level(rank))return Result.LEVEL;
  return sp>=s.cost(rank)?Result.OK:Result.SP;
 }
 record Move(String name,Effect effect,int range,int targets,int power,int duration) {}
 static Move m(String n,Effect e,int r,int t,int p,int d){return new Move(n,e,r,t,p,d);}
 /** Base cooldown is a property of the move, not of its menu/keyboard slot. */
 private static int cooldown(Move move,boolean ultimate){
  if(ultimate)return switch(move.effect()){
   case WARD -> 60;
   case HEAL,CLEANSE -> 56;
   case INSPIRE,HASTE,RESOLVE -> 54;
   case SACRIFICE -> 52;
   case PULL,PUSH,PET -> 50;
   case DETONATE,SHATTER,CORRODE,HUNT,EXECUTE,ELEMENT -> 48;
   case AMBUSH -> 46;
   default -> 45;
  };
  int base=switch(move.effect()){
   case HIT -> 3;
   case SWEEP -> 4;
   case PIERCE -> 5;
   case BURN,AMBUSH -> 6;
   case FROST,VENOM -> 7;
   case DETONATE,SHATTER,CORRODE,HUNT,MARK -> 8;
   case DASH,PUSH,PULL,WEAKEN,ELEMENT -> 10;
   case DRAIN -> 11;
   case VEIL,TAUNT,EXECUTE,HEAL -> 12;
   case HASTE,FOCUS -> 13;
   case ROOT,RESOLVE,SACRIFICE -> 14;
   case INSPIRE -> 15;
   case CLEANSE -> 16;
   case PET -> 18;
   case WARD -> 19;
  };
  int breadth=(move.targets()>=3?2:0)+(move.targets()>0&&move.range()>=17?1:0);
  int strongHeal=move.effect()==HEAL&&move.power()>=6?2:0;
  int maxDuration=move.duration()==0?0:move.duration()+2;
  int floor=switch(move.effect()){
   case VEIL -> maxDuration*2;
   case ROOT -> maxDuration*4;
   case WARD -> maxDuration*2+1;
   case PET -> maxDuration+6+5;
   default -> maxDuration+2;
  };
  return Math.max(base+breadth+strongHeal,floor);
 }
 static Kit k(int id,String name,Move... moves){
  int[] lv=id>=24?new int[]{5,15,25,38,55}:id<6?new int[]{1,8,18,30,40}:new int[]{50,58,70,82,100};
  int[] mana={8,12,16,20,42};
  var skills=new java.util.ArrayList<Skill>(5);
  for(int i=0;i<5;i++){
   Move x=moves[i];
   if(id==PactShadowCatalog.KIT){
    Stats start=PactShadowCatalog.stats(i,1);
    skills.add(new Skill(x.name,x.effect,PactShadowCatalog.level(i,0),start.mana(),start.cooldown(),x.range,x.targets,start.power(),start.seconds(),i==4,i));
   }else skills.add(new Skill(x.name,x.effect,lv[i],mana[i],cooldown(x,i==4),x.range,x.targets,x.power,x.duration,i==4));
  }
  return new Kit(id,name,List.copyOf(skills));
 }
 static Kit kit(int base,int job){
  if(base<1||base>6||job<-1||job>=18||job>=0&&job/3!=base-1)return null;
  return KITS[job<0?base-1:6+job];
 }
 static Kit journey(int job){return job>0&&job<=JOURNEY.length?JOURNEY[job-1]:null;}
 private static final Kit[] JOURNEY={
 k(24,"Kiếm sĩ Hội",m("Nhất tuyến",HIT,5,1,8,0),m("Kiếm rẽ sóng",SWEEP,5,3,8,0),m("Mũi kiếm phá giáp",PIERCE,6,2,10,0),m("Vào thế chém",FOCUS,0,0,0,4),m("Vòm kiếm giáng",PIERCE,7,5,20,0)),
 k(25,"Pháp sư Hội",m("Hỏa quang nguyên tố",BURN,12,1,8,3),m("Phấn sương lạnh",FROST,11,3,7,3),m("Cộng hưởng tro",DETONATE,12,2,11,0),m("Bẻ hướng pháp lực",PUSH,11,3,10,0),m("Đại tuần hoàn",ELEMENT,13,5,19,4)),
 k(26,"Sát thủ Hội",m("Ẩn Thân",VEIL,0,0,0,4),m("Ảnh sát đâm lén",AMBUSH,5,1,10,0),m("Lướt màn đêm",DASH,6,4,10,0),m("Thu lưỡi kết liễu",EXECUTE,10,1,20,0),m("Dư ảnh đoạn mệnh",AMBUSH,7,4,25,0)),
 k(27,"Cung thủ Hội",m("Tiễn mục kích",MARK,18,1,7,5),m("Xuyên mũi tên",PIERCE,18,1,10,0),m("Truy tiễn",HUNT,19,2,11,0),m("Trói bằng tên",ROOT,16,3,9,1),m("Trận tiễn truy tung",HUNT,21,5,19,0)),
 k(28,"Triệu hồi sư Hội",m("Linh vệ tầm gần",PET,0,0,0,6),m("Phù vướng chân",FROST,9,2,8,3),m("Rút hồn mục tiêu",DRAIN,10,1,11,0),m("Luồng dắt hồn",PULL,10,3,9,0),m("Bão ấn triệu linh",SWEEP,12,5,19,0)),
 k(29,"Tu sĩ Hội",m("Chữa lành tiếp sức",HEAL,12,0,4,0),m("Tẩy uế",CLEANSE,12,0,3,0),m("Áo choàng thánh",WARD,13,0,0,4),m("Nhịp chân hành hương",HASTE,13,0,0,6),m("Phúc lành tái sinh",HEAL,15,0,10,0)),
 k(30,"Kỵ sĩ Hội",m("Khiên tuyến đầu",TAUNT,5,2,6,3),m("Giữ vững trận tuyến",RESOLVE,0,0,0,5),m("Xung kích khiên",PUSH,6,3,11,0),m("Che đồng đội",WARD,13,0,0,5),m("Trấn thủ thành trì",WARD,15,0,0,7)),
 k(31,"Kẻ mang ấn Hội",m("Ấn màn đêm",WEAKEN,10,1,8,3),m("Khế ấn máu",SACRIFICE,10,2,13,0),m("Kéo bóng người",PULL,10,3,9,0),m("Thôn phệ ấn",DRAIN,11,2,11,0),m("Vết cắt nhật thực",SACRIFICE,12,5,23,0))
 };
 private static final Kit[] KITS={
 k(0,"Chiến binh",m("Đòn thép",HIT,4,1,7,0),m("Vung ngang",SWEEP,4,3,6,0),m("Trụ vững",RESOLVE,0,0,0,3),m("Xung kích",PUSH,5,2,11,0),m("Thế thép",PIERCE,5,2,16,0)),
 k(1,"Pháp sư",m("Pháp lưu",HIT,11,1,6,0),m("Sương phép",FROST,9,3,5,2),m("Hồi lưu",PUSH,7,2,8,0),m("Vệ quang",RESOLVE,0,0,0,4),m("Xung mana",SWEEP,10,4,13,0)),
 k(2,"Sát thủ",m("Dao chớp",HIT,4,1,7,0),m("Lách bóng",DASH,4,1,5,0),m("Màn khuya",VEIL,0,0,0,3),m("Cú kết",EXECUTE,4,1,11,0),m("Nguyệt nhận",AMBUSH,5,1,18,0)),
 k(3,"Cung thủ",m("Mũi tên thẳng",HIT,17,1,6,0),m("Ghìm bước",FROST,15,1,6,2),m("Đốm hiệu",MARK,18,1,5,4),m("Tiễn truy",HUNT,16,1,10,0),m("Trận mưa tên",SWEEP,17,4,14,0)),
 k(4,"Hỗ trợ",m("Tia nâng đỡ",HEAL,10,0,3,0),m("Che chở",WARD,10,0,0,3),m("Bước nhẹ",HASTE,10,0,0,4),m("Rửa độc",CLEANSE,10,0,2,0),m("Đồng hành",HEAL,13,0,8,0)),
 k(5,"Triệu hồi sư",m("Ấn tinh",HIT,10,1,6,0),m("Linh thể nhỏ",PET,0,0,0,5),m("Dây trói",ROOT,9,2,5,1),m("Thu sinh lực",DRAIN,9,1,9,0),m("Trận linh thể",SWEEP,10,4,13,0)),
 k(6,"Kiếm sĩ",m("Kiếm tuyến",PIERCE,5,1,9,0),m("Bán nguyệt",SWEEP,5,4,8,0),m("Dấn kiếm",DASH,5,2,8,0),m("Bẻ thế",WEAKEN,5,2,10,3),m("Vạn kiếm lạc",PIERCE,7,5,21,0)),
 k(7,"Cuồng chiến",m("Rìu phá thế",PUSH,5,2,10,0),m("Hút huyết",DRAIN,4,2,9,0),m("Tiếng gầm",FOCUS,0,0,0,4),m("Đoạt hơi",EXECUTE,5,2,14,0),m("Bão huyết",DRAIN,6,4,19,0)),
 k(8,"Kỵ sĩ",m("Khiên dẫn đường",TAUNT,5,2,6,2),m("Dựng thế thủ",RESOLVE,0,0,0,4),m("Hiệu lệnh bảo hộ",WARD,12,0,0,4),m("Phản xung",PUSH,6,3,10,0),m("Thành vàng",WARD,15,0,0,6)),
 k(9,"Hỏa pháp sư",m("Tàn hỏa",BURN,12,1,8,3),m("Vành than",BURN,10,3,6,4),m("Nổ tàn tro",DETONATE,11,2,11,0),m("Hỏa vực",BURN,10,4,10,5),m("Nhật giáng",DETONATE,13,5,18,0)),
 k(10,"Băng pháp sư",m("Kim sương",FROST,13,1,8,3),m("Giá tỏa",ROOT,10,2,7,1),m("Vỡ tinh băng",SHATTER,11,3,11,0),m("Màn tuyết trắng",FROST,11,4,9,4),m("Băng kỷ vỡ",SHATTER,12,5,19,0)),
 k(11,"Không gian sư",m("Mũi gấp",PIERCE,12,1,9,0),m("Bước gấp",DASH,6,1,7,0),m("Đảo cực",PUSH,9,3,10,0),m("Neo vực",PULL,11,4,9,0),m("Nếp gãy chân trời",PULL,13,5,18,0)),
 k(12,"Ảnh vệ",m("Bước vô thanh",VEIL,0,0,0,3),m("Ám kích",AMBUSH,5,1,11,0),m("Đổi bóng",DASH,5,1,8,0),m("Dập đèn",WEAKEN,6,2,11,3),m("Vết chém vô ảnh",AMBUSH,6,2,22,0)),
 k(13,"Độc sư",m("Mạch độc",VENOM,11,1,7,4),m("Sương úa",VENOM,10,3,6,5),m("Ăn mòn huyết",CORRODE,10,2,11,0),m("Dịch suy",WEAKEN,10,4,8,4),m("Dịch triều",CORRODE,12,5,18,0)),
 k(14,"Song đao",m("Nhị nhận",SWEEP,4,2,8,0),m("Đảo lưỡi",DASH,5,2,7,0),m("Lưỡi rút",DRAIN,5,1,10,0),m("Cắt mạch",EXECUTE,5,2,14,0),m("Ngàn lưỡi kết",EXECUTE,6,4,19,0)),
 k(15,"Xạ thủ",m("Tâm tiễn",HIT,21,1,9,0),m("Tiễn xuyên",PIERCE,20,1,11,0),m("Lấy tầm",FOCUS,0,0,0,5),m("Hạ cánh chim",FROST,19,2,12,3),m("Đường tên viễn",PIERCE,23,3,22,0)),
 k(16,"Thợ săn",m("Đánh dấu con mồi",MARK,18,1,7,5),m("Cước bẫy",ROOT,12,3,6,1),m("Đuổi dấu",HUNT,19,2,12,0),m("Thú dẫn lối",PET,0,0,0,7),m("Cuộc săn đêm",HUNT,21,5,18,0)),
 k(17,"Ma cung",m("Tiễn nguyền",WEAKEN,17,1,8,3),m("Tiễn tro",BURN,16,2,8,3),m("Tiễn dòng chảy",PUSH,16,2,10,0),m("Tiễn chuyển pha",ELEMENT,17,3,10,3),m("Vòm sao ma",ELEMENT,20,5,18,4)),
 k(18,"Mục sư",m("Ban phúc",HEAL,13,0,5,0),m("Ánh sạch",CLEANSE,12,0,3,0),m("Lá chắn thánh",WARD,13,0,0,4),m("Tia răn",WEAKEN,10,2,10,3),m("Phúc lành lớn",HEAL,15,0,11,0)),
 k(19,"Nhạc sĩ",m("Nhịp chân",HASTE,14,0,0,4),m("Bản hùng ca",INSPIRE,14,0,0,4),m("Âm dội",PUSH,10,3,9,0),m("Âm phục hồi",HEAL,14,0,6,0),m("Khúc vang cuối",INSPIRE,16,0,0,7)),
 k(20,"Kết giới sư",m("Hộ ấn",WARD,12,0,0,3),m("Tường dội",PUSH,8,3,8,0),m("Vùng bất động",ROOT,9,3,8,1),m("Vành tĩnh",CLEANSE,12,0,3,0),m("Lũy thiên không",WARD,17,0,0,7)),
 k(21,"Tử linh sư",m("Lời rút hồn",DRAIN,10,1,8,0),m("Linh cốt",PET,0,0,0,7),m("Mộ chú",WEAKEN,10,3,8,4),m("Tàn hồn trỗi",PULL,10,3,10,0),m("Triều âm hồn",DRAIN,12,5,18,0)),
 k(22,"Khế ước sư",m("Dấu gọi khế",PET,0,0,0,6),m("Hỏa hiến",BURN,10,2,9,3),m("Khế đoạt mạng",SACRIFICE,10,2,14,0),m("Hồi khế",DRAIN,10,2,10,0),m("Đại khế hiến",SACRIFICE,12,5,23,0)),
 k(23,"Tinh linh sư",m("Mạch sơ tố",ELEMENT,11,1,8,3),m("Gió tinh linh",HASTE,13,0,0,5),m("Tinh vệ nguyên tố",PET,0,0,0,6),m("Suối sao",HEAL,13,0,6,0),m("Bão hợp tố",ELEMENT,13,5,18,4))
 };
}
