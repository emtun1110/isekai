package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import static vn.isekai.Pact.*;
import static vn.isekai.Star.*;

final class PactJourney {
 static final String[] tasks=list("Hạ quái|Câu thành công|Đào quặng|Thắng Raid|Hoàn tất hợp đồng|Kết liên chiêu");
 static final String[] icons=list("iron_sword|fishing_rod|iron_pickaxe|nether_star|map|blaze_powder");
 static final int[] amounts={8,3,12,1,1,5};
 static final String[] badges=list("Thợ săn|Cần thủ|Thợ mỏ|Chinh phạt|Người giữ lời|Vũ điệu kiếm|Chăm chỉ|Người dẫn đường|Kiến trúc sư|Tri kỷ|Hộ tinh|Thủ thành");
 static final String[] goals64=list("Hạ 50 quái|Câu 20 lần|Đào 100 quặng|Thắng 3 Raid|Xong 5 hợp đồng|Kết 30 liên chiêu|Xong 7 việc ngày|Thắng 3 sự kiện|Góp 50 điểm đảo|Linh thú bậc 3|Dùng 20 kỹ năng thú|Thắng thủ thành");
 static final int[] need={50,20,100,3,5,30,7,3,50,3,20,1};
 static int day(int time){return (int)((time+25200L)/86400L);}
 static int[] draw(UUID id,int day){
  var rng=new Random(id.getLeastSignificantBits()^Long.rotateLeft(id.getMostSignificantBits(),17)^((long)day*0x9e3779b97f4a7c15L));
  int[] pool={0,1,2,3,4,5};
  // Two solo activities, then a raid, contract or skill challenge.
  for(int i=0;i<2;i++){int k=i+rng.nextInt(3-i),a=pool[k];pool[k]=pool[i];pool[i]=a;}
  return new int[]{pool[0],pool[1],3+rng.nextInt(3)};
 }
 static void daily(ServerPlayer p){
  int today=day(now());
  if(n(p,"day64")==today)return;
  int[] tasks=draw(id(p),today);
  for(int i=0;i<3;i++){set(p,"task64_"+i,tasks[i]);set(p,"count64_"+i,0);}
  set(p,"day64",today);
 }
 static int progress(ServerPlayer p,int i){
  return switch(i){
   case 3->Math.max(n(p,"life64_3"),get(p,"raid"));
   case 4->n(p,"done");
   case 9->get(p,"step");
   case 11->n(p,"def");
   default->n(p,"life64_"+i);
  };
 }
 static void badge(ServerPlayer p,int i){
  if(n(p,"medal64_"+i)!=0||progress(p,i)<need[i])return;
  set(p,"medal64_"+i,1);prize(p,2,"✦ Thành tựu • "+badges[i]);
 }
 static void count(ServerPlayer p,int i,int amount){
  set(p,"life64_"+i,(int)Math.min(Integer.MAX_VALUE,(long)n(p,"life64_"+i)+amount));badge(p,i);
 }
 static String title(ServerPlayer p){
  int a=n(p,"title64")-1;
  return a>=0&&a<badges.length&&n(p,"medal64_"+a)==1?badges[a]:"";
 }
 static void select(ServerPlayer p,int index){
  if(index==0||index>0&&index<=badges.length&&n(p,"medal64_"+(index-1))==1){
   set(p,"title64",index);say(p,index==0?"Đã ẩn danh hiệu":"✦ "+title(p));
  }else say(p,"Chưa mở danh hiệu.");
 }
 static void recordTask(ServerPlayer p,int kind){
  daily(p);count(p,kind,1);
  for(int i=0;i<3;i++)if(n(p,"task64_"+i)==kind){
   String k="count64_"+i;
   if(n(p,k)<amounts[kind]&&inc(p,k,1)==amounts[kind]){
    count(p,6,1);prize(p,kind>=3?4:2,"Việc ngày • "+tasks[kind]);
    Realm.credit(p,kind>=3?300:150);
   }
  }
 }
 static void record(ServerPlayer p,int kind){
  if(!free(p)||games.containsKey(id(p)))return;
  recordTask(p,kind);
  if(kind<=4)PactHall.contribute(p,kind);
  if(kind<3&&open(p))eventPoint(p,kind);
 }
 static final String[] events64=list("Đêm săn sao|Dòng sông bạc|Mạch pha lê");
 static final int[] quotas={10,4,16};
 static int kind(CompoundTag w){return Math.floorMod(w.m_128451_("season64"),3);}
 static boolean active(CompoundTag w,int time){
  return w.m_128451_("end64")>time&&!w.m_128471_("won64");
 }
 static void start(CompoundTag w,int time,int online){
  int serial=w.m_128451_("season64")+1;
  w.m_128405_("season64",serial);
  w.m_128405_("end64",time+600);w.m_128405_("next64",time+1800);
  w.m_128405_("goal64",quotas[kind(w)]*Math.min(8,Math.max(1,online)));
  w.m_128405_("score64",0);w.m_128379_("won64",false);w.m_128379_("closed64",false);
  w.m_128365_("players64",new CompoundTag());
 }
 static String status(CompoundTag w){
  if(!active(w,now()))return "Sự kiện tiếp theo • "+Math.max(0,w.m_128451_("next64")-now())+"s";
  return events64[kind(w)]+" • "+tasks[kind(w)]+" "+w.m_128451_("score64")+"/"+w.m_128451_("goal64")+" • "+(w.m_128451_("end64")-now())+"s";
 }
 static void collect(ServerPlayer p){
  String k="award64_"+uuid(p);
  int rounds=db(p).root.m_128451_(k);
  if(rounds<=0)return;
  world(p).m_128473_(k);
  prize(p,4*rounds,"Chung sức");count(p,7,rounds);
 }
 static boolean point(CompoundTag w,String user,int activity,int time){
  if(!active(w,time)||kind(w)!=activity)return false;
  var participants=w.m_128469_("players64");
  participants.m_128405_(user,participants.m_128451_(user)+1);
  int total=w.m_128451_("score64")+1;w.m_128405_("score64",total);
  if(total<w.m_128451_("goal64"))return false;
  w.m_128379_("won64",true);w.m_128379_("closed64",true);
  for(String u:participants.m_128431_()){
   String k="award64_"+u;w.m_128405_(k,w.m_128451_(k)+1);
  }
  return true;
 }
 static void eventPoint(ServerPlayer p,int activity){
  var w=db(p).root;
  if(!active(w,now())||kind(w)!=activity)return;
  if(point(world(p),uuid(p),activity,now())){
   announce("§6✦ "+events64[activity]+" • Máy chủ đã hoàn thành!");
   for(var q:all())collect(q);
  }else if(w.m_128451_("score64")%5==0)announce(status(w));
 }
 static void tickWorld(){
  if(all().isEmpty())return;
  var first=all().get(0);var w=db(first).root;int time=now();
  if(!active(w,time)&&!w.m_128471_("closed64")&&w.m_128451_("end64")>0){
   world(first).m_128379_("closed64",true);announce("Sự kiện kết thúc • chưa đủ điểm.");
  }
  if(time>=w.m_128451_("next64")){
   start(world(first),time,all().size());announce("§b✦ "+status(w)+" • Thế giới chính");
  }
 }
 static void menu(ServerPlayer p,Map<Integer,Link> l){
  daily(p);
  for(int i=0;i<3;i++){
   int k=n(p,"task64_"+i),a=n(p,"count64_"+i);
   l.put(10+i*3,new Link(tasks[k]+" "+a+"/"+amounts[k]+(a>=amounts[k]?" ✓":k>=3?" • 4★ + 300 xu":" • 2★ + 150 xu"),"menu 10",icons[k]));
  }
  var w=db(p).root;
  l.put(19,new Link("Sự kiện • góp sức ở thế giới chính • 4★","sukien","firework_rocket"));
  l.put(22,new Link(status(w)+" • bạn "+w.m_128469_("players64").m_128451_(uuid(p)),"menu 10","clock"));
  for(int i=0;i<badges.length;i++){
   boolean got=n(p,"medal64_"+i)==1;
   l.put(27+i,new Link((got?"✦ ":"")+badges[i]+" • "+goals64[i]+" "+Math.min(need[i],progress(p,i))+"/"+need[i],"hieu "+(i+1),got?"gold_ingot":"paper"));
  }
  l.put(45,new Link("Ẩn danh hiệu","hieu 0","barrier"));
  l.put(49,new Link("Linh thú","menu 11","bone"));
  l.put(53,new Link("Tìm đội","menu 9","compass"));
 }
}
