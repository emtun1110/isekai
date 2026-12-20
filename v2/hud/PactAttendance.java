package vn.isekai;

import net.minecraft.server.level.ServerPlayer;
import static vn.isekai.Pact.*;

final class PactAttendance {
 static int slot(int streak){return streak<=0?0:1+(streak-1)%30;}
 static int bonus(int day){
  return switch(day){case 1->100;case 3->300;case 7->700;case 15->1500;case 30->3000;default->0;};
 }
 static int gold(int day){return switch(day){case 3->1;case 7->3;case 15->5;case 30->10;default->0;};}
 static int tier(int day){return day==7?1:day==15?2:day==30?3:0;}
 static final String[] boxes={"","Hiếm","Sử thi","Huyền thoại"};
 static final String[] titles={"","Tinh Tú Bền Chí","Lữ Khách Sao Mai","Sứ Giả Bình Minh","Hộ Thần Ngân Hà","Huyền Thoại Vĩnh Hằng"};
 static int rank(int total,boolean cycle){
  return total>=365?5:total>=180?4:total>=90?3:total>=60?2:cycle?1:0;
 }
 static String title(ServerPlayer p){return titles[rank(n(p,"days35"),n(p,"cycle35")>0)];}
 static boolean bridge(int last,int today,int passes){
  return last>0&&today-last==2&&passes>0;
 }
 static int nextSlot(int last,int today,int chain,int passes){
  if(last>=today)return slot(chain);
  return slot(bridge(last,today,passes)?chain+2:last==today-1?chain+1:1);
 }
 // Legacy saves know the latest real claim, but not which earlier slots used a pass.
 static int bit(int slot){return slot>=1&&slot<=30?1<<(slot-1):0;}
 static int marks(ServerPlayer p,int chain){
  return n(p,"marksReady35")>0?n(p,"marked35"):bit(slot(chain));
 }
 static int[] advanceMarks(int oldChain,int marked,int excused,boolean reset,boolean bridge){
  int prev=reset?0:oldChain;
  if(reset){marked=0;excused=0;}
  if(bridge){
   int target=slot(++prev);
   if(target==1){marked=0;excused=0;}
   excused|=bit(target);
  }
  int target=slot(prev+1);
  if(target==1){marked=0;excused=0;}
  int flag=bit(target);
  return new int[]{marked|flag,excused&~flag};
 }
 static String profile(ServerPlayer p){
  int today=Cycle.day(),last=n(p,"date35"),chain=n(p,"chain35"),passes=n(p,"pass35");
  int status=last>=today?2:Star.free(p)&&p.m_19880_().contains("i2ready")?1:0;
  return chain+","+n(p,"best35")+","+n(p,"days35")+","+passes+","+
    n(p,"chest351")+","+n(p,"chest352")+","+n(p,"chest353")+","+n(p,"cycle35")+","+n(p,"open35")+","+
    status+","+today+","+nextSlot(last,today,chain,passes)+","+(Realm.get(Shop14.bag(p),"free")<today?1:0)+","+marks(p,chain)+","+n(p,"excused35");
 }
 static int claimToday(ServerPlayer p,int requestDay){
  int today=Cycle.day();
  if(requestDay!=today||!Star.free(p)||!p.m_19880_().contains("i2ready")){
   Isekai.say(p,"§eChưa thể điểm danh. Mở lại bảng để cập nhật ngày hoặc trạng thái.");
   PactStatus.send(p,true);return 0;
  }
  if(n(p,"date35")>=today){
   Isekai.say(p,"§eBạn đã điểm danh hôm nay.");
   PactStatus.send(p,true);return 0;
  }
  boolean received=claim(p,today);
  if(!received)Isekai.say(p,"§eĐiểm danh chưa sẵn sàng. Thử lại sau.");
  PactStatus.send(p,true);return received?1:0;
 }
 static void milestone(ServerPlayer p,int day){
  if(bonus(day)==0)return;
  Realm.credit(p,bonus(day));
  Shop14.add(Shop14.bag(p),Luck.key[day==1?0:1],day==1?2:gold(day));
  int t=tier(day);
  if(t>0)inc(p,"chest35"+t,1);
  if(day==7)set(p,"pass35",Math.min(3,n(p,"pass35")+1));
  if(day==30)set(p,"cycle35",1);
  Isekai.say(p,"§6Mốc "+day+" • +"+bonus(day)+" xu • "+(day==1?"2 vé thường":gold(day)+" vé cao cấp")+(t>0?" • Rương "+boxes[t]:""));
 }
 static boolean claim(ServerPlayer p,int today){
  int last=n(p,"date35");
  if(today<=last)return false;
  var b=p.m_20194_().m_129896_();
  var coin=b.m_83477_("i2coin");
  if(coin==null)return false;
  var bag=Shop14.bag(p);
  String before=title(p);
  int chain=n(p,"chain35");
  boolean bridge=bridge(last,today,n(p,"pass35"));
  if(last==0)set(p,"pass35",1);
  boolean reset=!bridge&&today-last!=1;
  int[] marks=advanceMarks(chain,marks(p,chain),n(p,"excused35"),reset,bridge);
  if(reset)chain=0;
  set(p,"date35",today);
  if(bridge){
   inc(p,"pass35",-1);
   milestone(p,slot(++chain));
   Isekai.say(p,"§bĐã dùng 1 vé bù để giữ chuỗi.");
  }
  set(p,"chain35",++chain);
  set(p,"marked35",marks[0]);set(p,"excused35",marks[1]);set(p,"marksReady35",1);
  set(p,"best35",Math.max(chain,n(p,"best35")));
  inc(p,"days35",1);
  Realm.credit(p,50);
  b.m_83471_(name(p),coin).m_83393_(5);
  boolean free=Realm.get(bag,"free")<today;
  if(free){Realm.put(bag,"free",today);Shop14.add(bag,Luck.key[0],1);}
  milestone(p,slot(chain));
  Isekai.say(p,"§aĐiểm danh "+slot(chain)+"/30 • +50 xu • +5 Tinh sa"+(free?" • +1 vé thường":"")+" • M → Điểm danh");
  if(!title(p).equals(before))Isekai.say(p,"§6Danh hiệu vĩnh viễn • "+title(p));
  return true;
 }
 // A sequence number prevents duplicate clicks from consuming a second chest.
 static int open(ServerPlayer p,int t,int seq){
  if(t<1||t>3||seq!=n(p,"open35")||n(p,"chest35"+t)<1)return 0;
  var b=p.m_20194_().m_129896_();
  String item=t==1?"qshop17":t==2?"qshop16":"qshop3";
  String[] keys={item,"pending"};
  for(String k:keys)if(b.m_83477_("i2"+k)==null||PactStatus.personal(p,k)>10000-t){
   Isekai.say(p,"§eHộp thư đầy hoặc chưa sẵn sàng. Rương vẫn được giữ.");return 0;
  }
  inc(p,"open35",1);inc(p,"chest35"+t,-1);
  for(String k:keys)b.m_83471_(name(p),b.m_83477_("i2"+k)).m_83393_(t);
  Shop14.add(Shop14.bag(p),Luck.key[5+t-1],1);
  Isekai.say(p,"§aĐã gửi vật phẩm vào thư và cộng rương "+(t==1?"Gỗ":t==2?"Bạc":"Sao")+" vào VQMM.");
  PactStatus.send(p,true);return 1;
 }
}
