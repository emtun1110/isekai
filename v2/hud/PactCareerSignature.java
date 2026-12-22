package vn.isekai;

/** 31 explicit class rotations; only successful, qualifying casts generate a temporary resource. */
final class PactCareerSignature {
 static final int HIT=1,AID=2,GUARD=4,MOVE=8,PET=16,LOW=32,STATUS=64,BURN=128,CHILL=256,POISON=512,MARK=1024,MULTI=2048,HIDDEN=4096,ALL=8191;
 enum Reward { DAMAGE, PIERCE, GUARD, HEAL, CONTROL, MANA, RECOVERY, DRAIN, HASTE }
 record Design(String name,int buildMask,int spendMask,int qualifying,int cap,int lifetime,boolean alternate,boolean sameTarget,Reward reward,int amount,String condition){
  boolean build(int slot){return slot>=0&&slot<5&&(buildMask&(1<<slot))!=0;}
  boolean spend(int slot){return slot>=0&&slot<5&&(spendMask&(1<<slot))!=0;}
 }
 record Progress(int charges,int previous,int target,long until){
  static final Progress EMPTY=new Progress(0,-1,-1,0);
 }
 private static Design d(String n,int build,int spend,int q,int cap,int seconds,boolean alternating,boolean same,Reward reward,int amount,String text){
  return new Design(n,build,spend,q,cap,seconds*20,alternating,same,reward,amount,text);
 }
 private static final Design[] DESIGNS={
  d("Thế thép",3,24,HIT,2,10,true,false,Reward.DAMAGE,22,"Đổi nhát đánh hoặc quét thép để tích thế; chiêu 4/5 dồn lực."),
  d("Pháp lượng",3,20,HIT,2,10,true,false,Reward.MANA,18,"Luân phiên phép đơn và băng; chiêu 3/5 hoàn mana khi trúng."),
  d("Vệt đêm",6,24,MOVE|HIDDEN,2,12,false,false,Reward.DAMAGE,30,"Lướt hoặc ẩn để tích vệt; kết liễu/Nguyệt nhận tiêu vệt."),
  d("Dấu tiễn",5,24,HIT|MARK,2,11,false,true,Reward.PIERCE,18,"Bắn dấu vào cùng mục tiêu; truy tiễn hoặc mưa tên xuyên giáp."),
  d("Nhịp tiếp sức",7,24,AID|GUARD,2,14,false,false,Reward.HEAL,25,"Hồi máu hoặc giúp đồng đội; tẩy độc/Đồng hành tăng hồi phục."),
  d("Linh lực",14,16,PET,2,12,false,false,Reward.DAMAGE,24,"Dùng Linh thể và đánh khi linh thể còn hoạt động; gọi trận linh thể."),
  d("Kiếm thế",7,24,HIT|MOVE,3,14,true,false,Reward.PIERCE,20,"Luân phiên kiếm tuyến, bán nguyệt, dấn kiếm; bẻ thế và vạn kiếm xuyên giáp."),
  d("Huyết nộ",7,24,HIT|LOW,3,14,true,false,Reward.DAMAGE,30,"Đánh và gầm tích huyết nộ; còn ít máu càng dễ tích khi ra đòn."),
  d("Thành lũy",7,24,GUARD,2,14,false,false,Reward.GUARD,3,"Khiêu khích/dựng thủ/hộ vệ; phản xung tạo thủ thế, Thành vàng kéo dài bảo vệ."),
  d("Chân hỏa",11,20,BURN,3,15,true,false,Reward.DAMAGE,32,"Gây cháy bằng tàn hỏa/vành than/hỏa vực; nổ tro hoặc Nhật giáng bùng cháy."),
  d("Tinh sương",11,20,CHILL,2,13,true,false,Reward.CONTROL,2,"Tích tinh băng từ hiệu ứng chậm; Vỡ băng/chiêu cuối tăng khống chế."),
  d("Nếp gấp",7,24,HIT|MOVE,3,14,true,false,Reward.RECOVERY,18,"Đổi ba phép không gian; Neo vực hoặc Nếp gãy khép vòng và giảm hồi."),
  d("Vệt tắt",13,18,MOVE|HIDDEN|STATUS,2,12,true,false,Reward.DAMAGE,31,"Bước vô thanh, đổi bóng và dập đèn; Ám kích/Vết chém tiêu vệt."),
  d("Độc ấn",11,20,POISON|STATUS,3,14,false,false,Reward.DAMAGE,28,"Gây độc và suy yếu; Ăn mòn/Dịch triều bộc phát."),
  d("Luân nhận",7,24,HIT|MOVE,3,13,true,false,Reward.RECOVERY,16,"Luân phiên nhị nhận, đảo lưỡi, lưỡi rút; kết chiêu rút hồi."),
  d("Tâm ngắm",7,24,HIT|GUARD,2,13,false,true,Reward.PIERCE,23,"Ngắm liên tục hoặc vào thế bắn; Hạ cánh chim/Đường tên xuyên sâu."),
  d("Dấu săn",11,20,MARK|PET|STATUS,3,15,true,false,Reward.DAMAGE,27,"Đánh dấu, đặt bẫy, triệu thú dẫn lối; Đuổi dấu/Cuộc săn dồn sát thương."),
  d("Nguyền tiễn",7,24,STATUS|BURN,3,12,true,false,Reward.CONTROL,2,"Tiễn nguyền, tiễn tro, dòng chảy tạo cộng hưởng; chuyển pha/vòm sao ghìm quái."),
  d("Tín niệm",7,24,AID|GUARD,2,14,false,false,Reward.HEAL,30,"Hồi phục, giải độc hoặc lá chắn; Tia răn và Phúc lành lớn hồi phục đội."),
  d("Hòa âm",11,20,AID|GUARD,3,15,true,false,Reward.HASTE,3,"Luân phiên nhịp chân, hùng ca, âm phục hồi; Âm dội/Khúc vang tăng nhịp đội."),
  d("Tầng ấn",7,24,GUARD|STATUS,3,15,true,false,Reward.GUARD,4,"Hộ ấn, tường dội, vùng bất động; Vành tĩnh/Lũy thiên không gia cố."),
  d("Hồn dư",7,24,PET|HIT,3,13,true,false,Reward.DRAIN,23,"Rút hồn, linh cốt, mộ chú; Tàn hồn/Triều âm hồn hồi sinh lực có giới hạn."),
  d("Khế huyết",7,24,PET|LOW|HIT,3,13,true,false,Reward.MANA,20,"Dấu khế, Hỏa hiến, hiến máu; Hồi khế/Đại khế hoàn một phần năng lượng."),
  d("Tố linh",7,24,HIT|AID|PET,3,15,true,false,Reward.HEAL,18,"Luân phiên nguyên tố, gió và tinh vệ; Suối sao/Bão hợp tố tiếp sức."),
  d("Kiếm khí",7,24,HIT,3,12,true,false,Reward.DAMAGE,26,"Ba thế kiếm khác nhau; vào thế chém hoặc Vòm kiếm giáng kích kiếm khí."),
  d("Luân tố",7,24,BURN|CHILL|HIT,3,14,true,false,Reward.MANA,17,"Luân phiên hỏa, sương và tro; bẻ hướng/Đại tuần hoàn tiết kiệm mana."),
  null,
  d("Truy tung",7,24,MARK|HIT,2,11,false,true,Reward.PIERCE,21,"Bắn ba nhịp vào cùng mục tiêu; trói tên hoặc Trận tiễn xuyên giáp."),
  d("Hồn linh",7,24,PET|STATUS|HIT,3,14,true,false,Reward.DRAIN,20,"Linh vệ, phù chân, rút hồn; dắt hồn/Bão ấn hoàn sinh lực."),
  d("Thánh quang",7,24,AID|GUARD,3,15,true,false,Reward.HEAL,32,"Chữa lành, tẩy uế, áo choàng; hành hương hoặc phúc lành hồi mạnh hơn."),
  d("Thủ thành",7,24,GUARD|HIT,3,15,true,false,Reward.GUARD,4,"Khiên, thủ thế và xung kích; che đội/Trấn thủ tăng thời gian bảo hộ."),
  d("Hắc ấn",7,24,LOW|STATUS|HIT,3,14,true,false,Reward.DAMAGE,33,"Ấn đêm, khế máu, kéo bóng; Thôn phệ/Nhật thực bùng nổ.")
 };
 private PactCareerSignature(){}
 static Design design(int kit){
  if(kit<0||kit>=DESIGNS.length||DESIGNS[kit]==null)throw new IllegalArgumentException("Non-shadow kit required");
  return DESIGNS[kit];
 }
 static Progress current(Progress p,long tick){return p.until<=tick?Progress.EMPTY:p;}
 static boolean ready(Design d,Progress p,int slot,long tick){return d.spend(slot)&&current(p,tick).charges>=d.cap;}
 static Progress after(Design d,Progress previous,int slot,long tick,boolean success,int flags,int target){
  Progress p=current(previous,tick);
  if(!success)return p;
  if(ready(d,p,slot,tick))return Progress.EMPTY;
  if(!d.build(slot)||(flags&d.qualifying)==0||(d.alternate&&p.previous==slot))return p;
  int charges=p.charges;
  if(d.sameTarget&&p.target>=0&&target>=0&&p.target!=target)charges=0;
  if(d.sameTarget&&target<0&&(flags&GUARD)==0)return p;
  int keep=target<0?p.target:target;
  return new Progress(Math.min(d.cap,charges+1),slot,keep,tick+d.lifetime);
 }
}
